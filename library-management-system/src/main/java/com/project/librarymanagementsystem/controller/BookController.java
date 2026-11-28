
package com.project.librarymanagementsystem.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.librarymanagementsystem.dto.BookResponse;
import com.project.librarymanagementsystem.dto.CreateBookRequest;
import com.project.librarymanagementsystem.entity.enums.Language;
import com.project.librarymanagementsystem.service.BookService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/books")
public class BookController {

    // Referencia al Service que ejecuta la lógica de negocio
    private final BookService bookService;

    // Inyección de dependencias mediante constructor
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // Crear un nuevo libro
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE', 'ADMIN_MASTER')")
    public ResponseEntity<BookResponse> createBook(
            @Valid @RequestBody CreateBookRequest request) {

        // Delegar la creación al Service
        BookResponse response = bookService.createBook(request);

        // 201 Created indica que el recurso fue creado
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Obtener todos los libros aplicando filtros opcionales
    @GetMapping
    public List<BookResponse> getAllBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Language language,
            @RequestParam(required = false) String isbn,
            @RequestParam(required = false) Long id) {

        return bookService.getAllBooks(title, language, isbn, id);
    }

    // Obtener un libro por su identificador
    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBookById(
            @PathVariable Long id) {

        BookResponse response = bookService.getBookById(id);

        return ResponseEntity.ok(response);
    }

    // Actualizar un libro
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE', 'ADMIN_MASTER')")
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody CreateBookRequest request) {

        // Delegar la actualización al Service
        BookResponse response = bookService.updateBook(id, request);

        // 200 OK indica que la actualización fue procesada correctamente
        return ResponseEntity.ok(response);
    }

    // Eliminar lógicamente un libro
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE', 'ADMIN_MASTER')")
    public ResponseEntity<Void> deleteBook(
            @PathVariable Long id) {

        // Delegar la eliminación al Service
        bookService.deleteBook(id);

        // 204 No Content indica que la operación terminó correctamente
        return ResponseEntity.noContent().build();
    }
}
