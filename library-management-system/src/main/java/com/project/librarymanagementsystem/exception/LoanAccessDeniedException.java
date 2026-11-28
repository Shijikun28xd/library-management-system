package com.project.librarymanagementsystem.exception;


// Excepción utilizada cuando un usuario intenta
// realizar una operación sobre un préstamo que no le pertenece.
public class LoanAccessDeniedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    // Constructor que recibe el mensaje del error
    public LoanAccessDeniedException(String message) {
        super(message);
    }
}