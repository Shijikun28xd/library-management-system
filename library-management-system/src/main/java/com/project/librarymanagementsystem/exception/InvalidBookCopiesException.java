
package com.project.librarymanagementsystem.exception;

public class InvalidBookCopiesException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidBookCopiesException(String message) {
        super(message);
    }
}