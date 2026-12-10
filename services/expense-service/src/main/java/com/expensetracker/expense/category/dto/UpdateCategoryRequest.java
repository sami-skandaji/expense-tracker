package com.expensetracker.expense.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateCategoryRequest(
        @NotBlank @Size(max = 50)
        String name,

        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "doit être une couleur au format #RRGGBB")
        String color) {
}