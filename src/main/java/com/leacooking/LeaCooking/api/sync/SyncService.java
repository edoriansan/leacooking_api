package com.leacooking.LeaCooking.api.sync;

import com.leacooking.LeaCooking.api.dto.recipe.RecipeResponseDTO;
import com.leacooking.LeaCooking.api.entity.Recipe;
import com.leacooking.LeaCooking.api.mapper.IngredientMapper;
import com.leacooking.LeaCooking.api.mapper.RecipeCategoryMapper;
import com.leacooking.LeaCooking.api.mapper.RecipeIngredientMapper;
import com.leacooking.LeaCooking.api.mapper.RecipeMapper;
import com.leacooking.LeaCooking.api.mapper.RecipeSubcategoryMapper;
import com.leacooking.LeaCooking.api.repository.IngredientRepository;
import com.leacooking.LeaCooking.api.repository.RecipeCategoryRepository;
import com.leacooking.LeaCooking.api.repository.RecipeIngredientRepository;
import com.leacooking.LeaCooking.api.repository.RecipeRepository;
import com.leacooking.LeaCooking.api.repository.RecipeSubcategoryRepository;
import com.leacooking.LeaCooking.api.service.RecipeImageUrlResolver;
import com.leacooking.LeaCooking.api.sync.dto.SyncChangeDTO;
import com.leacooking.LeaCooking.api.sync.dto.SyncConflictDTO;
import com.leacooking.LeaCooking.api.sync.dto.SyncPullResponseDTO;
import com.leacooking.LeaCooking.api.sync.dto.SyncPushRequestDTO;
import com.leacooking.LeaCooking.api.sync.dto.SyncPushResponseDTO;
import com.leacooking.LeaCooking.api.sync.dto.SyncResultDTO;
import com.leacooking.LeaCooking.api.sync.entity.SyncLogEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

@RequiredArgsConstructor
@Service
public class SyncService {

    private static final String ENTITY_RECIPE_CATEGORY = "recipe_category";
    private static final String ENTITY_RECIPE_SUBCATEGORY = "recipe_subcategory";
    private static final String ENTITY_INGREDIENT = "ingredient";
    private static final String ENTITY_RECIPE = "recipe";
    private static final String ENTITY_RECIPE_INGREDIENT = "recipe_ingredient";

    /**
     * A sync_log row is timestamped when it is written, not when its transaction commits. A push
     * still in flight while a pull runs writes rows dated before that pull's serverTime that the
     * pull can't see yet; without an overlap, the next pull (since serverTime) would skip them
     * forever. Re-sending a few already-delivered entities is harmless: clients overwrite them
     * with identical data. Must stay well above the duration of a push transaction.
     */
    private static final Duration PULL_OVERLAP = Duration.ofMinutes(1);

    private final SyncLogRepository syncLogRepository;
    private final SyncChangeApplier syncChangeApplier;

    private final RecipeCategoryRepository recipeCategoryRepository;
    private final RecipeSubcategoryRepository recipeSubcategoryRepository;
    private final IngredientRepository ingredientRepository;
    private final RecipeRepository recipeRepository;
    private final RecipeIngredientRepository recipeIngredientRepository;

    private final RecipeCategoryMapper recipeCategoryMapper;
    private final RecipeSubcategoryMapper recipeSubcategoryMapper;
    private final IngredientMapper ingredientMapper;
    private final RecipeMapper recipeMapper;
    private final RecipeIngredientMapper recipeIngredientMapper;
    private final RecipeImageUrlResolver recipeImageUrlResolver;

    public SyncPushResponseDTO push(SyncPushRequestDTO request) {
        List<SyncResultDTO> success = new ArrayList<>();
        List<SyncConflictDTO> conflicts = new ArrayList<>();

        List<SyncChangeDTO> changes = request.getChanges() != null ? request.getChanges() : List.of();

        for (SyncChangeDTO change : changes) {
            if (!ENTITY_RECIPE.equalsIgnoreCase(change.getEntity())) {
                conflicts.add(new SyncConflictDTO(change.getId(), "UNSUPPORTED_ENTITY", null));
                continue;
            }

            SyncChangeApplier.ApplyResult result = syncChangeApplier.applyRecipeChange(change, request.getDeviceId());
            if (result.conflict() != null) {
                conflicts.add(result.conflict());
            } else {
                success.add(result.success());
            }
        }

        return new SyncPushResponseDTO(success, conflicts);
    }

    @Transactional(readOnly = true)
    public SyncPullResponseDTO pull(Instant lastSyncDate) {
        Instant serverTime = Instant.now();

        if (lastSyncDate == null) {
            return new SyncPullResponseDTO(
                    serverTime,
                    recipeCategoryRepository.findAll().stream().map(recipeCategoryMapper::toDTO).toList(),
                    recipeSubcategoryRepository.findAll().stream().map(recipeSubcategoryMapper::toDTO).toList(),
                    ingredientRepository.findAll().stream().map(ingredientMapper::toDTO).toList(),
                    recipeRepository.findAll().stream().map(this::toRecipeDTO).toList(),
                    recipeIngredientRepository.findAll().stream().map(recipeIngredientMapper::toDTO).toList()
            );
        }

        List<SyncLogEntity> logs = syncLogRepository.findByCreatedAtAfterOrderByCreatedAtAsc(lastSyncDate.minus(PULL_OVERLAP));

        Map<String, Set<UUID>> idsByEntity = new HashMap<>();
        for (SyncLogEntity log : logs) {
            idsByEntity.computeIfAbsent(log.getEntityName(), key -> new LinkedHashSet<>()).add(log.getEntityId());
        }

        return new SyncPullResponseDTO(
                serverTime,
                hydrate(idsByEntity.get(ENTITY_RECIPE_CATEGORY), recipeCategoryRepository, recipeCategoryMapper::toDTO),
                hydrate(idsByEntity.get(ENTITY_RECIPE_SUBCATEGORY), recipeSubcategoryRepository, recipeSubcategoryMapper::toDTO),
                hydrate(idsByEntity.get(ENTITY_INGREDIENT), ingredientRepository, ingredientMapper::toDTO),
                hydrate(idsByEntity.get(ENTITY_RECIPE), recipeRepository, this::toRecipeDTO),
                hydrate(idsByEntity.get(ENTITY_RECIPE_INGREDIENT), recipeIngredientRepository, recipeIngredientMapper::toDTO)
        );
    }

    private <E, D> List<D> hydrate(Set<UUID> ids, JpaRepository<E, UUID> repository, Function<E, D> mapper) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return repository.findAllById(ids).stream().map(mapper).toList();
    }

    private RecipeResponseDTO toRecipeDTO(Recipe recipe) {
        RecipeResponseDTO dto = recipeMapper.toDTO(recipe);
        dto.setRecipeImg(recipeImageUrlResolver.toPublicUrl(dto.getRecipeImg()));
        return dto;
    }
}
