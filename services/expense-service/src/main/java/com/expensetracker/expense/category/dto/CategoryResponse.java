package com.expensetracker.expense.category.dto;

import com.expensetracker.expense.category.Category;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record CategoryResponse(
        UUID id,
        String name,
        String color,
        @JsonProperty("parent_id") UUID parentId) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(), category.getName(), category.getColor(), category.getParentId());
    }
}