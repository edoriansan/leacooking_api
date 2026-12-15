package com.leacooking.LeaCooking.api.sync.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Data
public class RecipeSyncPayloadDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String title;
    private String description;
    private Integer parts;
    private String recipeImg;
    private UUID recipeSubcategoryId;
    private List<RecipeIngredientSyncPayloadDTO> recipeIngredients;
}
