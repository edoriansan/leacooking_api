package com.leacooking.LeaCooking.api.service;

import com.leacooking.LeaCooking.api.config.error.ErrorEnum;
import com.leacooking.LeaCooking.api.dto.ingredient.IngredientDTO;
import com.leacooking.LeaCooking.api.entity.Ingredient;
import com.leacooking.LeaCooking.api.exception.ApiException;
import com.leacooking.LeaCooking.api.mapper.IngredientMapper;
import com.leacooking.LeaCooking.api.repository.IngredientRepository;
import com.leacooking.LeaCooking.api.sync.SyncLogService;
import com.leacooking.LeaCooking.api.sync.SyncOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class IngredientService {
    private static final String ENTITY_INGREDIENT = "ingredient";

    private final IngredientRepository ingredientRepository;
    private final IngredientMapper ingredientMapper;
    private final SyncLogService syncLogService;

    @Transactional(rollbackFor = Exception.class)
    public IngredientDTO saveIngredient(IngredientDTO ingredientToSave) {
        Ingredient ingredient = ingredientRepository.save(
                ingredientMapper.toEntity(ingredientToSave)
        );
        syncLogService.record(ENTITY_INGREDIENT, ingredient.getId(), SyncOperation.CREATE, ingredient.getVersion(), null);
        return ingredientMapper.toDTO(ingredient);
    }

    @Transactional(readOnly = true)
    public List<IngredientDTO> getAllIngredients() throws ApiException {
        List<Ingredient> ingredients = ingredientRepository.findByDeletedFalse();

        if (ingredients.isEmpty()) {
            throw new ApiException(ErrorEnum.E404, "No ingredients found");
        }

        return ingredients.stream()
                .map(ingredientMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public IngredientDTO updateIngredient(UUID ingredientId, IngredientDTO ingredientToSave) throws ApiException {
        Ingredient ingredient = ingredientRepository.findById(ingredientId)
                .orElseThrow(() -> new ApiException(ErrorEnum.E404, "No ingredient not found for id : " + ingredientId));

        ingredientMapper.fromDTO(ingredientToSave, ingredient);

        Ingredient updatedIngredient = ingredientRepository.saveAndFlush(ingredient);
        syncLogService.record(ENTITY_INGREDIENT, updatedIngredient.getId(), SyncOperation.UPDATE, updatedIngredient.getVersion(), null);

        return ingredientMapper.toDTO(updatedIngredient);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteIngredientById(UUID ingredientId) throws ApiException {
        Ingredient ingredient = ingredientRepository.findById(ingredientId)
                .orElseThrow(() -> new ApiException(ErrorEnum.E404, "No ingredient not found for id : " + ingredientId));

        ingredient.setDeleted(true);
        Ingredient saved = ingredientRepository.saveAndFlush(ingredient);
        syncLogService.record(ENTITY_INGREDIENT, saved.getId(), SyncOperation.DELETE, saved.getVersion(), null);
    }
}