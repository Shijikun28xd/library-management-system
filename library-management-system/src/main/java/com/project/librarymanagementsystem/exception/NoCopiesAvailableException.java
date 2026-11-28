package com.project.librarymanagementsystem.exception;

public class NoCopiesAvailableException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public NoCopiesAvailableException(String message) {
        super(message);
    }
}
