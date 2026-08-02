    package com.leacooking.LeaCooking.api.dto.recipeingredient;

    import lombok.Data;
    import java.io.Serial;
    import java.io.Serializable;
    import java.util.UUID;

    @Data
    public class RecipeIngredientRequestDTO implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private UUID id;
        private UUID ingredientId;
        private String quantity;
    }
