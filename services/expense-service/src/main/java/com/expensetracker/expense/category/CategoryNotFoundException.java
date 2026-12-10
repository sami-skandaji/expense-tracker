package com.expensetracker.expense.category;

public class CategoryNotFoundException extends RuntimeException {
    public CategoryNotFoundException() {
        super("Catégorie introuvable");
    }
}
