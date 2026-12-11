package com.bookworm.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String identifier) {
        super("No user found: " + identifier);
    }
}
