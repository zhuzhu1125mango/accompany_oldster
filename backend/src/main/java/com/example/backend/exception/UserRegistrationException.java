package com.example.backend.exception;

public class UserRegistrationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public UserRegistrationException(String message) {
        super(message);
    }
}