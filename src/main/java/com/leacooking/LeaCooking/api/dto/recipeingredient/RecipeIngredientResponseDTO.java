    package com.leacooking.LeaCooking.api.dto.recipeingredient;

    import lombok.Data;
    import java.io.Serial;
    import java.io.Serializable;
    import java.time.Instant;
    import java.util.UUID;

    @Data
    public class RecipeIngredientResponseDTO implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private UUID id;
        private UUID recipeId;
        private UUID ingredientId;
        private String quantity;
        private Instant createdAt;
        private Instant updatedAt;
        private Long version;
        private boolean deleted;
    }
