package com.project.librarymanagementsystem.exception;

public class InvalidLoanUserException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidLoanUserException(String message) {
        super(message);
    }
}