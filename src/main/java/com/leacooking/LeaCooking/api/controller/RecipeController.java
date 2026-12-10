package com.leacooking.LeaCooking.api.controller;

import com.leacooking.LeaCooking.api.dto.recipe.RecipeImageUploadResponseDTO;
import com.leacooking.LeaCooking.api.dto.recipe.RecipeRequestDTO;
import com.leacooking.LeaCooking.api.dto.recipe.RecipeResponseDTO;
import com.leacooking.LeaCooking.api.exception.ApiException;
import com.leacooking.LeaCooking.api.service.RecipeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/recipe")
public class RecipeController {
    private final RecipeService recipeService;

    @PostMapping
    public ResponseEntity<RecipeResponseDTO> createRecipe(@RequestBody @Valid RecipeRequestDTO recipeToSave) {
        return ResponseEntity.ok(recipeService.saveRecipe(recipeToSave));
    }

    @GetMapping
    public ResponseEntity<List<RecipeResponseDTO>> getAllRecipes() throws ApiException {
        return ResponseEntity.ok(recipeService.getAllRecipes());
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecipeResponseDTO> updateRecipe(@PathVariable UUID id,
                                                          @RequestBody RecipeRequestDTO subcategoryToSave) throws ApiException {
        return ResponseEntity.ok(this.recipeService.updateRecipe(id, subcategoryToSave));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipeById(@PathVariable UUID id) throws ApiException {
        this.recipeService.deleteRecipeById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RecipeImageUploadResponseDTO> uploadRecipePhoto(@RequestPart("file") MultipartFile file) throws ApiException {
        return ResponseEntity.ok(recipeService.uploadRecipePhoto(file));
    }
}
