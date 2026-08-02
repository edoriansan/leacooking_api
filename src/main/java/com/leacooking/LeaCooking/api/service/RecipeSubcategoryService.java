package com.leacooking.LeaCooking.api.service;

import com.leacooking.LeaCooking.api.config.error.ErrorEnum;
import com.leacooking.LeaCooking.api.dto.recipesubcategory.RecipeSubcategoryDTO;
import com.leacooking.LeaCooking.api.entity.RecipeSubcategory;
import com.leacooking.LeaCooking.api.exception.ApiException;
import com.leacooking.LeaCooking.api.mapper.RecipeMapper;
import com.leacooking.LeaCooking.api.mapper.RecipeSubcategoryMapper;
import com.leacooking.LeaCooking.api.repository.RecipeSubcategoryRepository;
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
public class RecipeSubcategoryService {
    private static final String ENTITY_RECIPE_SUBCATEGORY = "recipe_subcategory";

    private final RecipeSubcategoryRepository recipeSubcategoryRepository;
    private final RecipeSubcategoryMapper recipeSubcategoryMapper;
    private final RecipeMapper recipeMapper;
    private final SyncLogService syncLogService;

    @Transactional(rollbackFor = Exception.class)
    public RecipeSubcategoryDTO saveSubcategory(RecipeSubcategoryDTO subcategoryToSave) {
        RecipeSubcategory recipeSubcategory  = recipeSubcategoryRepository.save(
                recipeSubcategoryMapper.toEntity(subcategoryToSave)
        );
        syncLogService.record(ENTITY_RECIPE_SUBCATEGORY, recipeSubcategory.getId(), SyncOperation.CREATE, recipeSubcategory.getVersion(), null);
        return recipeSubcategoryMapper.toDTO(recipeSubcategory);
    }

    @Transactional(readOnly = true)
    public List<RecipeSubcategoryDTO> getAllSubcategories() throws ApiException {
        List<RecipeSubcategory> subcategories = recipeSubcategoryRepository.findByDeletedFalse();

        if (subcategories.isEmpty()) {
            throw new ApiException(ErrorEnum.E404, "No subcategories found.");
        }

        return subcategories.stream()
                            .map(recipeSubcategoryMapper::toDTO)
                            .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public RecipeSubcategoryDTO updateSubcategory(UUID subcategoryId, RecipeSubcategoryDTO subcategoryToSave)
            throws ApiException {
        RecipeSubcategory subcategory = recipeSubcategoryRepository.findById(subcategoryId)
                .orElseThrow(() -> new ApiException(
                        ErrorEnum.E404,
                        "No subcategory not found for id : " + subcategoryId
                ));

        recipeSubcategoryMapper.fromDTO(subcategoryToSave, subcategory);
        RecipeSubcategory updatedSubcategory = recipeSubcategoryRepository.saveAndFlush(subcategory);
        syncLogService.record(ENTITY_RECIPE_SUBCATEGORY, updatedSubcategory.getId(), SyncOperation.UPDATE, updatedSubcategory.getVersion(), null);

        return recipeSubcategoryMapper.toDTO(updatedSubcategory);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSubcategoryById(UUID subcategoryId) throws ApiException {
        RecipeSubcategory subcategory = recipeSubcategoryRepository.findById(subcategoryId)
                .orElseThrow(() -> new ApiException(ErrorEnum.E404, "No subcategory not found for id : " + subcategoryId));

        subcategory.setDeleted(true);
        RecipeSubcategory saved = recipeSubcategoryRepository.saveAndFlush(subcategory);
        syncLogService.record(ENTITY_RECIPE_SUBCATEGORY, saved.getId(), SyncOperation.DELETE, saved.getVersion(), null);
    }
}
