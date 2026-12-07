package com.expensetracker.auth.authentication.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password) {

    // Ne jamais afficher le mot de passe, même dans les logs
    @Override
    public String toString() {
        return "LoginRequest[email=" + email + "]";
    }
}