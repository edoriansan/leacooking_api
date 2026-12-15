package com.leacooking.LeaCooking.api.sync.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Data
public class RecipeIngredientSyncPayloadDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private UUID id;
    private UUID ingredientId;
    // Sent so an ingredient the client created offline (unknown here) can be created on the fly
    private String ingredientLabel;
    private String quantity;
}
