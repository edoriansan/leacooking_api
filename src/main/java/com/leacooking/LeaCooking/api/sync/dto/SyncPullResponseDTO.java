package com.leacooking.LeaCooking.api.sync.dto;

import com.leacooking.LeaCooking.api.dto.ingredient.IngredientDTO;
import com.leacooking.LeaCooking.api.dto.recipe.RecipeResponseDTO;
import com.leacooking.LeaCooking.api.dto.recipecategory.RecipeCategoryDTO;
import com.leacooking.LeaCooking.api.dto.recipeingredient.RecipeIngredientResponseDTO;
import com.leacooking.LeaCooking.api.dto.recipesubcategory.RecipeSubcategoryDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SyncPullResponseDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /** timestamp the client must persist and send back as the next call's lastSyncDate */
    private Instant serverTime;
    private List<RecipeCategoryDTO> categories;
    private List<RecipeSubcategoryDTO> subcategories;
    private List<IngredientDTO> ingredients;
    private List<RecipeResponseDTO> recipes;
    private List<RecipeIngredientResponseDTO> recipeIngredients;
}
