package com.bookworm.exception;

public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(String id) {
        super("No book found with id: " + id);
    }
}
