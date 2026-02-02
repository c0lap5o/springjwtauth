package com.c0lap5o.JWTAuthenticationBackend.exception;

/**
 * Thrown when attempting to register a username that is already taken.
 */
public class UsernameTakenException extends RuntimeException {
    public UsernameTakenException() {
        super();
    }

    public UsernameTakenException(String message) {
        super(message);
    }

    public UsernameTakenException(String message, Throwable cause) {
        super(message, cause);
    }
}
