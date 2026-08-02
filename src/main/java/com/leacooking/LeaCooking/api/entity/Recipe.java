package com.leacooking.LeaCooking.api.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "recipe")
public class Recipe extends AuditableEntity {

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "parts", nullable = false)
    private Integer parts;

    @Column(name = "img", nullable = false)
    private String recipeImg;

    @ManyToOne
    @JoinColumn(name = "id_recipe_subcategory", nullable = false)
    private RecipeSubcategory recipeSubcategory;

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Set<RecipeIngredient> recipeIngredients = new LinkedHashSet<>();
}
