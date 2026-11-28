package com.project.librarymanagementsystem.exception;

public class InvalidUserUpdateException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidUserUpdateException(String message) {
        super(message);
    }
}
