package com.leacooking.LeaCooking.api.repository;

import com.leacooking.LeaCooking.api.entity.RecipeSubcategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RecipeSubcategoryRepository extends JpaRepository<RecipeSubcategory, UUID> {
    List<RecipeSubcategory> findByDeletedFalse();
}
