package com.expensetracker.expense.category.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateCategoryRequest(
        @NotBlank @Size(max = 50)
        String name,

        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "doit être une couleur au format #RRGGBB")
        String color,

        // Vide pour une catégorie principale, rempli pour créer une sous-catégorie
        @JsonProperty("parent_id")
        UUID parentId) {
}