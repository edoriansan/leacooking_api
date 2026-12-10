package com.leacooking.LeaCooking.api.repository;

import com.leacooking.LeaCooking.api.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, UUID> {
    List<Recipe> findByDeletedFalse();

    @Query("select r.recipeImg from Recipe r where r.deleted = false and r.recipeImg is not null")
    List<String> findActiveRecipeImgs();
}
