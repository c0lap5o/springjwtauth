package com.c0lap5o.JWTAuthenticationBackend.exception;

public class AccountEmailAlreadyRegistered extends RuntimeException {
    public AccountEmailAlreadyRegistered(String message) {
        super(message);
    }
}
