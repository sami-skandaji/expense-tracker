package com.expensetracker.expense.category;

public class InvalidCategoryHierarchyException extends RuntimeException {

    public InvalidCategoryHierarchyException() {
        super("Une sous-catégorie ne peut pas avoir elle-même de sous-catégories");
    }
}