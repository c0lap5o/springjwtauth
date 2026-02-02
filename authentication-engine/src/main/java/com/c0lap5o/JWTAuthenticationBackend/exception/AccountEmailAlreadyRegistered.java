package com.c0lap5o.JWTAuthenticationBackend.exception;

/**
 * Thrown when attempting to register an email address that is already associated with an account.
 */
public class AccountEmailAlreadyRegistered extends RuntimeException {
    public AccountEmailAlreadyRegistered() {
        super();
    }

    public AccountEmailAlreadyRegistered(String message) {
        super(message);
    }

    public AccountEmailAlreadyRegistered(String message, Throwable cause) {
        super(message, cause);
    }
}
