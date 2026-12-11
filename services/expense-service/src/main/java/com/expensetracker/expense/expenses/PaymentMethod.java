package com.expensetracker.expense.expenses;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

public enum PaymentMethod {
    CASH, CARD, TRANSFER, OTHER;

    @JsonValue
    public String toJson() {
        return name().toLowerCase(Locale.ROOT);
    }

    @JsonCreator
    public static PaymentMethod fromJson(String value) {
        return PaymentMethod.valueOf(value.toUpperCase(Locale.ROOT));
    }
}
