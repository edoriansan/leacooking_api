package com.leacooking.LeaCooking.api.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "recipe_subcategory")
public class RecipeSubcategory extends AuditableEntity {

    @Column(name = "label", nullable = false)
    private String recipeSubcategoryLabel;

    @Column(name = "img", nullable = false)
    private String recipeSubcategoryImg;

    @OneToMany(mappedBy = "recipeSubcategory")
    private Set<Recipe> recipes = new LinkedHashSet<>();

    @ManyToOne
    @JoinColumn(name = "id_recipe_category", nullable = false)
    private RecipeCategory recipeCategory;
}
