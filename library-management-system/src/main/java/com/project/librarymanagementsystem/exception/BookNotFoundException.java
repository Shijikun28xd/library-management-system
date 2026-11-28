package com.project.librarymanagementsystem.exception;

public class BookNotFoundException extends RuntimeException {

	//serializacion supuestamente no necesaria
	private static final long serialVersionUID = 1L;

	public BookNotFoundException(String message) {
        super(message);
    }

}
