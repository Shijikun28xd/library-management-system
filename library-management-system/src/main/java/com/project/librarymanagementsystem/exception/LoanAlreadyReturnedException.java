package com.project.librarymanagementsystem.exception;


// Excepción específica para indicar que un préstamo
// ya fue devuelto anteriormente.
public class LoanAlreadyReturnedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    // Constructor que recibe el mensaje del error
    public LoanAlreadyReturnedException(String message) {
        super(message);
    }
}