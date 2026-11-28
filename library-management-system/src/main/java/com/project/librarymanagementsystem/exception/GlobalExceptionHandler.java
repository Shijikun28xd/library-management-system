package com.project.librarymanagementsystem.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;


// Indica que esta clase manejará excepciones de forma global
// para todos los Controllers de nuestra aplicación.
@ControllerAdvice
public class GlobalExceptionHandler {


    // Indica que este método se ejecutará cuando ocurra
    // una BookNotFoundException en cualquier Controller.
    @ExceptionHandler(BookNotFoundException.class)
    public ResponseEntity<String> handleBookNotFound(
            BookNotFoundException exception) {

        // Devuelve HTTP 404 NOT FOUND porque el libro
        // que se estaba buscando no existe.
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)

                // Devuelve como cuerpo de la respuesta
                // el mensaje de la excepción.
                .body(exception.getMessage());
    }


    // Se ejecuta cuando intentamos registrar un usuario
    // utilizando un email que ya existe.
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<String> handleEmailAlreadyExists(
            EmailAlreadyExistsException exception) {

        // HTTP 409 CONFLICT indica que existe un conflicto
        // con el estado actual de los datos.
        return ResponseEntity
                .status(HttpStatus.CONFLICT)

                // Ejemplo:
                // "Email already exists"
                .body(exception.getMessage());
    }


    // Se ejecuta cuando un usuario intenta solicitar
    // un libro que no tiene copias disponibles.
    @ExceptionHandler(NoCopiesAvailableException.class)
    public ResponseEntity<String> handleNoCopiesAvailable(
            NoCopiesAvailableException exception) {

        // HTTP 409 CONFLICT porque el libro existe,
        // pero su estado actual impide realizar el préstamo.
        return ResponseEntity
                .status(HttpStatus.CONFLICT)

                // Devuelve:
                // "No copies available"
                .body(exception.getMessage());
    }


    // Se ejecuta cuando @Valid encuentra datos inválidos
    // en un @RequestBody.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        // HTTP 400 BAD REQUEST significa que los datos
        // enviados por el cliente no cumplen las validaciones.
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)

                // Mensaje que devolveremos al cliente.
                .body("Invalid request data");
    }


    // Se ejecuta cuando intentamos buscar un préstamo
    // que no existe.
    @ExceptionHandler(LoanNotFoundException.class)
    public ResponseEntity<String> handleLoanNotFound(
            LoanNotFoundException exception) {

        // HTTP 404 NOT FOUND porque el préstamo solicitado
        // no existe en la base de datos.
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)

                // Devuelve el mensaje de la excepción.
                // Ejemplo:
                // "Loan with id 999 not found"
                .body(exception.getMessage());
    }
    
    @ExceptionHandler(LoanAlreadyReturnedException.class)
    public ResponseEntity<String> handleLoanAlreadyReturned(
            LoanAlreadyReturnedException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }
    
    @ExceptionHandler(LoanAccessDeniedException.class)
    public ResponseEntity<String> handleLoanAccessDenied(
            LoanAccessDeniedException exception) {

        // 403 Forbidden indica que el usuario está autenticado,
        // pero no tiene permiso para realizar esta operación.
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(exception.getMessage());
    }
    
    @ExceptionHandler(LoanAlreadyActiveException.class)
    public ResponseEntity<String> handleLoanAlreadyActive(
            LoanAlreadyActiveException exception) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }
    
    @ExceptionHandler(InvalidLoanUserException.class)
    public ResponseEntity<String> handleInvalidLoanUser(
            InvalidLoanUserException exception) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }
    
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> handleUserNotFound(
            UserNotFoundException exception) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(exception.getMessage());
    }
    
    @ExceptionHandler(InvalidBookCopiesException.class)
    public ResponseEntity<String> handleInvalidBookCopies(
    		InvalidBookCopiesException exception) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }
    
    @ExceptionHandler(InvalidUserUpdateException.class)
    public ResponseEntity<String> handleInvalidUserUpdate(
    		InvalidUserUpdateException exception) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(exception.getMessage());
    }
    
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<String> handleOptimisticLockingFailure(
            ObjectOptimisticLockingFailureException exception) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body("The resource was modified by another request. Please try again.");
    }
}