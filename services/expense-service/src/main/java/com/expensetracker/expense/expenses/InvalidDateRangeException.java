package com.expensetracker.expense.expenses;

public class InvalidDateRangeException extends RuntimeException {

    public InvalidDateRangeException() {
        super("La date de début ne peut pas être antérieure ou égale à la date de fin");
    }
}
