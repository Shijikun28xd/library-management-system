package com.project.librarymanagementsystem.exception;

public class LoanAlreadyActiveException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public LoanAlreadyActiveException(String message) {
        super(message);
    }
}