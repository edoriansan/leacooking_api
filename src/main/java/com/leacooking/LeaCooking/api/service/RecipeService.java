package com.leacooking.LeaCooking.api.service;

import com.leacooking.LeaCooking.api.config.error.ErrorEnum;
import com.leacooking.LeaCooking.api.dto.recipe.RecipeImageUploadResponseDTO;
import com.leacooking.LeaCooking.api.dto.recipe.RecipeRequestDTO;
import com.leacooking.LeaCooking.api.dto.recipe.RecipeResponseDTO;
import com.leacooking.LeaCooking.api.entity.Recipe;
import com.leacooking.LeaCooking.api.entity.RecipeIngredient;
import com.leacooking.LeaCooking.api.exception.ApiException;
import com.leacooking.LeaCooking.api.mapper.RecipeIngredientMapper;
import com.leacooking.LeaCooking.api.mapper.RecipeMapper;
import com.leacooking.LeaCooking.api.mapper.RecipeSubcategoryMapper;
import com.leacooking.LeaCooking.api.repository.RecipeRepository;
import com.leacooking.LeaCooking.api.sync.SyncLogService;
import com.leacooking.LeaCooking.api.sync.SyncOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class RecipeService {
    private static final String ENTITY_RECIPE = "recipe";

    private final RecipeRepository recipeRepository;
    private final RecipeMapper recipeMapper;
    private final RecipeSubcategoryMapper recipeSubcategoryMapper;
    private final RecipeIngredientMapper recipeIngredientMapper;
    private final SyncLogService syncLogService;
    private final ImageStorageService imageStorageService;
    private final RecipeImageUrlResolver recipeImageUrlResolver;

    @Transactional(rollbackFor = Exception.class)
    public RecipeResponseDTO saveRecipe(RecipeRequestDTO recipeToSave) {
        recipeToSave.setRecipeImg(recipeImageUrlResolver.toStoragePath(recipeToSave.getRecipeImg()));
        Recipe recipe = recipeMapper.toEntity(recipeToSave);

        if (recipeToSave.getRecipeIngredients() != null) {
            Set<RecipeIngredient> ingredients = recipeToSave.getRecipeIngredients().stream()
                    .map(recipeIngredientMapper::toEntity)
                    .collect(Collectors.toSet());

            ingredients.forEach(ingredient -> ingredient.setRecipe(recipe));
            recipe.setRecipeIngredients(ingredients);
        }

        Recipe saved = recipeRepository.save(recipe);
        syncLogService.record(ENTITY_RECIPE, saved.getId(), SyncOperation.CREATE, saved.getVersion(), null);
        return resolveForOutput(recipeMapper.toDTO(saved));
    }

    @Transactional(readOnly = true)
    public List<RecipeResponseDTO> getAllRecipes() throws ApiException {
        List<Recipe> recipes = recipeRepository.findByDeletedFalse();

        if (recipes.isEmpty()) {
            throw new ApiException(ErrorEnum.E500, "No recipes found.");
        }

        return recipes.stream()
                .map(recipeMapper::toDTO)
                .map(this::resolveForOutput)
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public RecipeResponseDTO updateRecipe(UUID recipeId, RecipeRequestDTO recipeToSave) throws ApiException {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ApiException(ErrorEnum.E404, "No recipe found for id : " + recipeId));

        String previousRecipeImg = recipe.getRecipeImg();
        recipeToSave.setRecipeImg(recipeImageUrlResolver.toStoragePath(recipeToSave.getRecipeImg()));
        recipeMapper.fromDTO(recipeToSave, recipe);

        if (recipeToSave.getRecipeIngredients() != null) {
            recipe.getRecipeIngredients().clear();
            recipeRepository.saveAndFlush(recipe); // DELETE des anciens

            Set<RecipeIngredient> ingredients = recipeToSave.getRecipeIngredients().stream()
                    .map(recipeIngredientMapper::toEntity)
                    .collect(Collectors.toSet());

            ingredients.forEach(ingredient -> ingredient.setRecipe(recipe));
            recipe.getRecipeIngredients().addAll(ingredients);
        }

        Recipe saved = recipeRepository.saveAndFlush(recipe);
        syncLogService.record(ENTITY_RECIPE, saved.getId(), SyncOperation.UPDATE, saved.getVersion(), null);

        if (previousRecipeImg != null && !previousRecipeImg.equals(saved.getRecipeImg())) {
            imageStorageService.deleteAfterCommit(previousRecipeImg);
        }

        return resolveForOutput(recipeMapper.toDTO(saved));
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteRecipeById(UUID recipeId) throws ApiException {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ApiException(ErrorEnum.E404, "No recipe not found for id : " + recipeId));

        recipe.setDeleted(true);
        Recipe saved = recipeRepository.saveAndFlush(recipe);
        syncLogService.record(ENTITY_RECIPE, saved.getId(), SyncOperation.DELETE, saved.getVersion(), null);

        imageStorageService.deleteAfterCommit(saved.getRecipeImg());
    }

    public RecipeImageUploadResponseDTO uploadRecipePhoto(MultipartFile file) throws ApiException {
        String relativePath = imageStorageService.store(file);
        return new RecipeImageUploadResponseDTO(recipeImageUrlResolver.toPublicUrl(relativePath));
    }

    private RecipeResponseDTO resolveForOutput(RecipeResponseDTO dto) {
        dto.setRecipeImg(recipeImageUrlResolver.toPublicUrl(dto.getRecipeImg()));
        return dto;
    }
}
