package com.leacooking.LeaCooking.api.dto.recipe;

import com.leacooking.LeaCooking.api.dto.recipeingredient.RecipeIngredientResponseDTO;
import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Data
public class RecipeResponseDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private UUID id;
    private String title;
    private String description;
    private Integer parts;
    private String recipeImg;
    private UUID recipeSubcategoryId;
    private Set<RecipeIngredientResponseDTO> recipeIngredients;
    private Instant createdAt;
    private Instant updatedAt;
    private Long version;
    private boolean deleted;
}
