package com.expensetracker.expense.expenses.dto;

import com.expensetracker.expense.expenses.PaymentMethod;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateExpenseRequest(
        @NotNull @DecimalMin(value = "0.001", message = "doit être supérieur à 0")
        @Digits(integer = 9, fraction = 3, message = "3 décimales au maximum")
        BigDecimal amount,

        @NotNull
        @JsonProperty("category_id")
        UUID categoryId,
        @Pattern(regexp = "^[A-Z]{3}$", message = "doit être un code devise ISO, ex. TND")
        String currency,
        @JsonProperty("expense_date")
        LocalDate expenseDate,
        @Size(max = 255)
        String description,
        @Size(max = 100)
        String merchant,
        @JsonProperty("payment_method")
        PaymentMethod paymentMethod) {
}