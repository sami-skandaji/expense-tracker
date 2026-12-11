package com.expensetracker.expense.expenses.dto;

import com.expensetracker.expense.expenses.Expense;
import com.expensetracker.expense.expenses.PaymentMethod;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ExpenseResponse(
        UUID id,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal amount,
        String currency,
        @JsonProperty("category_id") UUID categoryId,
        @JsonProperty("expense_date") LocalDate expenseDate,
        String description,
        String merchant,
        @JsonProperty("payment_method") PaymentMethod paymentMethod,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("updated_at") Instant updatedAt) {

    public static ExpenseResponse from(Expense expense) {
        return new ExpenseResponse(
                expense.getId(), expense.getAmount(), expense.getCurrency(), expense.getCategoryId(),
                expense.getExpenseDate(), expense.getDescription(), expense.getMerchant(),
                expense.getPaymentMethod(), expense.getCreatedAt(), expense.getUpdatedAt());
    }
}