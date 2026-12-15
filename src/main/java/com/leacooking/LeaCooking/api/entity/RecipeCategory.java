package com.leacooking.LeaCooking.api.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "recipe_category")
public class RecipeCategory extends AuditableEntity {

    @Column(name = "label", nullable = false)
    private String recipeCategoryLabel;

    @Column(name = "img", nullable = false)
    private String recipeCategoryImg;

    @OneToMany(mappedBy = "recipeCategory")
    private Set<RecipeSubcategory> recipeSubcategories = new LinkedHashSet<>();
}
