
package com.project.librarymanagementsystem.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.project.librarymanagementsystem.dto.BookResponse;
import com.project.librarymanagementsystem.dto.CreateBookRequest;
import com.project.librarymanagementsystem.entity.Book;
import com.project.librarymanagementsystem.entity.enums.Language;
import com.project.librarymanagementsystem.exception.BookNotFoundException;
import com.project.librarymanagementsystem.exception.InvalidBookCopiesException;
import com.project.librarymanagementsystem.repository.BookRepository;
import com.project.librarymanagementsystem.specification.BookSpecification;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // METODO PARA CREAR UN LIBRO
    public BookResponse createBook(CreateBookRequest request) {

        // 1. Crear la Entity
        Book book = new Book();

        // 2. Mapear CreateBookRequest → Book
        book.setTitle(request.getTitle());
        book.setIsbn(request.getIsbn());
        book.setPublicationDate(request.getPublicationDate());
        book.setLanguage(request.getLanguage());
        book.setPages(request.getPages());
        book.setTotalCopies(request.getTotalCopies());
        book.setAvailableCopies(request.getTotalCopies());
        book.setActive(true);

        // 3. Guardar la Entity en la base de datos
        Book savedBook = bookRepository.save(book);

        // 4. Mapear Book → BookResponse
        BookResponse response = new BookResponse(
            savedBook.getId(),
            savedBook.getTitle(),
            savedBook.getIsbn(),
            savedBook.getPublicationDate(),
            savedBook.getLanguage(),
            savedBook.getPages(),
            savedBook.getTotalCopies(),
            savedBook.getAvailableCopies()
        );

        // 5. Devolver el DTO de salida
        return response;
    }

    // METODO PARA OBTENER TODOS LOS LIBROS
    public List<BookResponse> getAllBooks(
            String title, Language language, String isbn, Long id) {

        // Construir los filtros de búsqueda
        Specification<Book> specification =
                BookSpecification.withFilters(title, language, isbn, id);

        List<Book> books = bookRepository.findAll(specification);

        // Lista donde almacenaremos los DTO de respuesta
        List<BookResponse> responses = new ArrayList<>();

        // Recorrer cada libro obtenido
        for (Book book : books) {

            // Convertir la Entity en un DTO de salida
            BookResponse response = new BookResponse(
                    book.getId(),
                    book.getTitle(),
                    book.getIsbn(),
                    book.getPublicationDate(),
                    book.getLanguage(),
                    book.getPages(),
                    book.getTotalCopies(),
                    book.getAvailableCopies()
            );

            responses.add(response);
        }

        return responses;
    }

    // METODO PARA BUSCAR UN LIBRO POR ID
    public BookResponse getBookById(Long id) {

        Book book = bookRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new BookNotFoundException(
                        "Book with id " + id + " not found"
                ));

        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getIsbn(),
                book.getPublicationDate(),
                book.getLanguage(),
                book.getPages(),
                book.getTotalCopies(),
                book.getAvailableCopies()
        );
    }

    // METODO PARA ACTUALIZAR UN LIBRO
    public BookResponse updateBook(Long id, CreateBookRequest request) {

        // 1. Buscar únicamente libros activos
        Book book = bookRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new BookNotFoundException(
                        "Book with id " + id + " not found"
                ));

        // 2. Actualizar los datos del libro
        book.setTitle(request.getTitle());
        book.setIsbn(request.getIsbn());
        book.setPublicationDate(request.getPublicationDate());
        book.setLanguage(request.getLanguage());
        book.setPages(request.getPages());

        int borrowedCopies = book.getTotalCopies() - book.getAvailableCopies();

        int newTotalCopies = request.getTotalCopies();

        if (newTotalCopies < borrowedCopies) {
            throw new InvalidBookCopiesException(
                    "Total copies cannot be less than borrowed copies"
            );
        }

        book.setTotalCopies(newTotalCopies);
        book.setAvailableCopies(newTotalCopies - borrowedCopies);

        // 3. Guardar los cambios en la base de datos
        Book updatedBook = bookRepository.save(book);

        // 4. Convertir la Entity en un DTO de salida
        return new BookResponse(
                updatedBook.getId(),
                updatedBook.getTitle(),
                updatedBook.getIsbn(),
                updatedBook.getPublicationDate(),
                updatedBook.getLanguage(),
                updatedBook.getPages(),
                updatedBook.getTotalCopies(),
                updatedBook.getAvailableCopies()
        );
    }

    // METODO PARA ELIMINAR LOGICAMENTE UN LIBRO
    public void deleteBook(Long id) {

        // 1. Buscar únicamente libros activos
        Book book = bookRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new BookNotFoundException(
                        "Book with id " + id + " not found"
                ));

        // 2. Marcar el libro como inactivo
        book.setActive(false);

        // 3. Guardar el cambio en la base de datos
        bookRepository.save(book);
    }
}
