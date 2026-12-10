package com.expensetracker.expense.category;

public class CategoryNameAlreadyUsedException extends RuntimeException {

    public CategoryNameAlreadyUsedException(String name) {
        super("Une catégorie nommée « " + name + " » existe déjà à cet endroit");
    }
}