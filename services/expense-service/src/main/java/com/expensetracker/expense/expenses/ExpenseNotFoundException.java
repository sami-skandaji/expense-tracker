package com.expensetracker.expense.expenses;

public class ExpenseNotFoundException extends RuntimeException {

    public ExpenseNotFoundException() {
        super("Dépense introuvable");
    }
}