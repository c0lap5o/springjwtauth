package com.c0lap5o.JWTAuthenticationBackend.exception;

public class UsernameTakenException extends RuntimeException {
    public UsernameTakenException(String message) {
        super(message);
    }
}
