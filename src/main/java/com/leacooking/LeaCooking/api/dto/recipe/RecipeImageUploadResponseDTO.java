package com.leacooking.LeaCooking.api.dto.recipe;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class RecipeImageUploadResponseDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String url;

    public RecipeImageUploadResponseDTO(String url) {
        this.url = url;
    }
}
