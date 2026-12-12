package com.leacooking.LeaCooking.api.sync;

import com.leacooking.LeaCooking.api.dto.recipe.RecipeResponseDTO;
import com.leacooking.LeaCooking.api.entity.Ingredient;
import com.leacooking.LeaCooking.api.entity.Recipe;
import com.leacooking.LeaCooking.api.entity.RecipeIngredient;
import com.leacooking.LeaCooking.api.entity.RecipeSubcategory;
import com.leacooking.LeaCooking.api.mapper.RecipeMapper;
import com.leacooking.LeaCooking.api.repository.IngredientRepository;
import com.leacooking.LeaCooking.api.repository.RecipeRepository;
import com.leacooking.LeaCooking.api.service.ImageStorageService;
import com.leacooking.LeaCooking.api.service.RecipeImageUrlResolver;
import com.leacooking.LeaCooking.api.sync.dto.RecipeIngredientSyncPayloadDTO;
import com.leacooking.LeaCooking.api.sync.dto.RecipeSyncPayloadDTO;
import com.leacooking.LeaCooking.api.sync.dto.SyncChangeDTO;
import com.leacooking.LeaCooking.api.sync.dto.SyncConflictDTO;
import com.leacooking.LeaCooking.api.sync.dto.SyncResultDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Applies one push change at a time in its own transaction so that a failing/conflicting item
 * never rolls back the others in the same push request. Kept as a separate bean from
 * {@link SyncService} so the {@code REQUIRES_NEW} propagation actually goes through Spring's proxy
 * (self-invocation would otherwise silently run in the caller's transaction)
 */
@RequiredArgsConstructor
@Service
public class SyncChangeApplier {

    private static final String ENTITY_RECIPE = "recipe";
    private static final String ENTITY_RECIPE_INGREDIENT = "recipe_ingredient";
    private static final String ENTITY_INGREDIENT = "ingredient";

    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;
    private final RecipeMapper recipeMapper;
    private final SyncLogService syncLogService;
    private final SyncConflictResolver conflictResolver;
    private final RecipeImageUrlResolver recipeImageUrlResolver;
    private final ImageStorageService imageStorageService;

    public record ApplyResult(SyncResultDTO success, SyncConflictDTO conflict) {
        static ApplyResult ofSuccess(SyncResultDTO result) {
            return new ApplyResult(result, null);
        }

        static ApplyResult ofConflict(SyncConflictDTO conflict) {
            return new ApplyResult(null, conflict);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public ApplyResult applyRecipeChange(SyncChangeDTO change, String deviceId) {
        Optional<Recipe> existing = recipeRepository.findById(change.getId());
        boolean isCreate = change.getOperation() == SyncOperation.CREATE;

        SyncConflictResolver.Decision decision = conflictResolver.resolve(
                existing.isPresent(),
                change.getVersion(),
                existing.map(Recipe::getVersion).orElse(0L),
                change.getUpdatedAt(),
                existing.map(Recipe::getUpdatedAt).orElse(null),
                isCreate
        );

        return switch (decision) {
            case CONFLICT_NOT_FOUND -> ApplyResult.ofConflict(new SyncConflictDTO(change.getId(), "NOT_FOUND", null));
            case CONFLICT_SERVER_WINS -> ApplyResult.ofConflict(
                    new SyncConflictDTO(change.getId(), "SERVER_WINS", toResponseDTO(existing.orElseThrow())));
            case APPLY, APPLY_CLIENT_WINS -> {
                Recipe recipe = existing.orElseGet(() -> {
                    Recipe created = new Recipe();
                    created.setId(change.getId());
                    created.setRecipeIngredients(new LinkedHashSet<>());
                    return created;
                });

                String previousRecipeImg = recipe.getRecipeImg();
                List<Ingredient> createdIngredients = applyOperation(recipe, change);
                // @PreUpdate (which bumps version) only fires when a column of the recipe row itself
                // changed. An ingredients-only edit leaves it untouched, so the version would stay put
                // and a concurrent edit from another device would overwrite it without any conflict.
                // Touching updatedAt marks the row dirty so every accepted change gets a new version
                if (existing.isPresent()) {
                    recipe.setUpdatedAt(Instant.now());
                }
                // saveAndFlush (not save) -> @PreUpdate only runs at flush time and we need the
                // post-increment version immediately below for the sync log and response
                Recipe saved = recipeRepository.saveAndFlush(recipe);

                syncLogService.record(ENTITY_RECIPE, saved.getId(), change.getOperation(), saved.getVersion(), deviceId);

                // ingredients created from this push must reach the other devices' pull as well
                for (Ingredient ingredient : createdIngredients) {
                    syncLogService.record(ENTITY_INGREDIENT, ingredient.getId(), SyncOperation.CREATE, ingredient.getVersion(), deviceId);
                }

                // the image is dropped (replaced, or the recipe deleted): remove the file once committed
                if (previousRecipeImg != null && (saved.isDeleted() || !previousRecipeImg.equals(saved.getRecipeImg()))) {
                    imageStorageService.deleteAfterCommit(previousRecipeImg);
                }

                // recipe pushes always resend the full ingredient list, so log every current child here
                // (not just the ones that changed), otherwise a delta pull (idsByEntity keyed off this log)
                // never learns about recipe_ingredient rows and silently drops them for other devices
                for (RecipeIngredient recipeIngredient : saved.getRecipeIngredients()) {
                    SyncOperation ingredientOperation = recipeIngredient.isDeleted()
                            ? SyncOperation.DELETE
                            : recipeIngredient.getVersion() == 0L ? SyncOperation.CREATE : SyncOperation.UPDATE;
                    syncLogService.record(
                            ENTITY_RECIPE_INGREDIENT,
                            recipeIngredient.getId(),
                            ingredientOperation,
                            recipeIngredient.getVersion(),
                            deviceId
                    );
                }

                String resolvedBy = decision == SyncConflictResolver.Decision.APPLY_CLIENT_WINS ? "LWW_CLIENT_WIN" : null;
                yield ApplyResult.ofSuccess(new SyncResultDTO(saved.getId(), saved.getVersion(), resolvedBy));
            }
        };
    }

    /** Returns the ingredients the payload created (see {@link #resolveIngredient}). */
    private List<Ingredient> applyOperation(Recipe recipe, SyncChangeDTO change) {
        if (change.getOperation() == SyncOperation.DELETE) {
            recipe.setDeleted(true);
            return List.of();
        }
        return applyPayload(recipe, change.getData());
    }

    private List<Ingredient> applyPayload(Recipe recipe, RecipeSyncPayloadDTO data) {
        recipe.setTitle(data.getTitle());
        recipe.setDescription(data.getDescription());
        recipe.setParts(data.getParts());
        recipe.setRecipeImg(recipeImageUrlResolver.toStoragePath(data.getRecipeImg()));

        RecipeSubcategory subcategory = new RecipeSubcategory();
        subcategory.setId(data.getRecipeSubcategoryId());
        recipe.setRecipeSubcategory(subcategory);

        List<RecipeIngredientSyncPayloadDTO> incoming = data.getRecipeIngredients() != null
                ? data.getRecipeIngredients()
                : List.of();

        Map<UUID, RecipeIngredient> existingById = recipe.getRecipeIngredients().stream()
                .filter(ri -> ri.getId() != null)
                .collect(Collectors.toMap(RecipeIngredient::getId, Function.identity()));

        Set<UUID> keptIds = new HashSet<>();
        Map<UUID, Ingredient> createdIngredients = new HashMap<>();

        for (RecipeIngredientSyncPayloadDTO dto : incoming) {
            RecipeIngredient recipeIngredient = dto.getId() != null ? existingById.get(dto.getId()) : null;
            if (recipeIngredient == null) {
                recipeIngredient = new RecipeIngredient();
                if (dto.getId() != null) {
                    recipeIngredient.setId(dto.getId());
                }
                recipeIngredient.setRecipe(recipe);
                recipe.getRecipeIngredients().add(recipeIngredient);
            }

            recipeIngredient.setIngredient(resolveIngredient(dto, createdIngredients));
            recipeIngredient.setQuantity(dto.getQuantity());
            recipeIngredient.setDeleted(false);

            if (recipeIngredient.getId() != null) {
                keptIds.add(recipeIngredient.getId());
            }
        }

        // Soft-delete children the client no longer lists - physical removal would defeat the
        // pull-tombstone mechanism (relies on orphanRemoval being unused here)
        for (RecipeIngredient recipeIngredient : recipe.getRecipeIngredients()) {
            if (recipeIngredient.getId() != null && !keptIds.contains(recipeIngredient.getId())) {
                recipeIngredient.setDeleted(true);
            }
        }

        return new ArrayList<>(createdIngredients.values());
    }

    /**
     * References the ingredient by id, creating it first when the client added it offline (typed a
     * label that wasn't in its list) and the server doesn't know it yet. It's created with the
     * client's id, so the device's local row and the server row stay the same ingredient.
     */
    private Ingredient resolveIngredient(RecipeIngredientSyncPayloadDTO dto, Map<UUID, Ingredient> createdIngredients) {
        UUID ingredientId = dto.getIngredientId();
        Ingredient alreadyCreated = createdIngredients.get(ingredientId);
        if (alreadyCreated != null) {
            return alreadyCreated;
        }

        String label = dto.getIngredientLabel() != null ? dto.getIngredientLabel().trim() : "";
        if (ingredientId != null && !label.isEmpty() && !ingredientRepository.existsById(ingredientId)) {
            Ingredient created = new Ingredient();
            created.setId(ingredientId);
            created.setLabel(label);
            Ingredient saved = ingredientRepository.saveAndFlush(created);
            createdIngredients.put(ingredientId, saved);
            return saved;
        }

        Ingredient reference = new Ingredient();
        reference.setId(ingredientId);
        return reference;
    }

    private RecipeResponseDTO toResponseDTO(Recipe recipe) {
        RecipeResponseDTO dto = recipeMapper.toDTO(recipe);
        dto.setRecipeImg(recipeImageUrlResolver.toPublicUrl(dto.getRecipeImg()));
        return dto;
    }
}
