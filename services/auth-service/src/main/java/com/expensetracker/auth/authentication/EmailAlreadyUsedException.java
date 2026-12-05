package com.expensetracker.auth.authentication;

public class EmailAlreadyUsedException extends RuntimeException {

    public EmailAlreadyUsedException() {
        super("Cet email est déjà utilisé par un autre compte");
    }
}