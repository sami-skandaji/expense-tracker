package com.expensetracker.expense.category.dto;

import com.expensetracker.expense.category.Category;

import java.util.List;
import java.util.UUID;

public record CategoryTreeResponse(
        UUID id,
        String name,
        String color,
        List<CategoryResponse> subcategories) {

    public static CategoryTreeResponse from(Category category, List<Category> subcategories) {
        return new CategoryTreeResponse(
                category.getId(),
                category.getName(),
                category.getColor(),
                subcategories.stream().map(CategoryResponse::from).toList());
    }
}