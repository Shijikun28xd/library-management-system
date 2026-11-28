package com.project.librarymanagementsystem.exception;

public class LoanNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public LoanNotFoundException(String message) {
        super(message);
    }
}