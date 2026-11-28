
package com.project.librarymanagementsystem.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.project.librarymanagementsystem.dto.BookResponse;
import com.project.librarymanagementsystem.dto.CreateBookRequest;
import com.project.librarymanagementsystem.entity.Book;
import com.project.librarymanagementsystem.entity.enums.Language;
import com.project.librarymanagementsystem.repository.BookRepository;
import com.project.librarymanagementsystem.exception.BookNotFoundException;
import com.project.librarymanagementsystem.exception.InvalidBookCopiesException;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void shouldCreateBookSuccessfully() {

        // Arrange: preparar los datos de entrada.
        CreateBookRequest request = new CreateBookRequest();

        request.setTitle("Clean Code");
        request.setIsbn("9780132350884");
        request.setPublicationDate(LocalDate.of(2008, 8, 1));
        request.setLanguage(Language.ENGLISH);
        request.setPages(464);
        request.setTotalCopies(5);

        // Simular el comportamiento del repositorio.
        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> {
                    Book book = invocation.getArgument(0);
                    book.setId(1L);
                    return book;
                });

        // Act: ejecutar el método que queremos probar.
        BookResponse response = bookService.createBook(request);

        // Assert: comprobar los resultados.
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Clean Code", response.getTitle());
        assertEquals(5, response.getTotalCopies());
        assertEquals(5, response.getAvailableCopies());

        // Verificar que el libro fue guardado.
        verify(bookRepository, times(1)).save(any(Book.class));
    }
    
    @Test
    void shouldThrowExceptionWhenBookDoesNotExist() {

        // Arrange: simular que el libro no existe.
        Long bookId = 999L;

        when(bookRepository.findByIdAndActiveTrue(bookId))
                .thenReturn(java.util.Optional.empty());

        // Act + Assert: comprobar que se lanza la excepción.
        assertThrows(
                BookNotFoundException.class,
                () -> bookService.getBookById(bookId)
        );

        // Verificar que se consultó el repositorio.
        verify(bookRepository, times(1))
                .findByIdAndActiveTrue(bookId);
    }
    
    @Test
    void shouldUpdateBookSuccessfully() {

        // Arrange: preparar un libro existente.
        Long bookId = 1L;

        Book existingBook = new Book();
        existingBook.setId(bookId);
        existingBook.setTitle("Clean Code");
        existingBook.setIsbn("9780132350884");
        existingBook.setPublicationDate(LocalDate.of(2008, 8, 1));
        existingBook.setLanguage(Language.ENGLISH);
        existingBook.setPages(464);
        existingBook.setTotalCopies(5);
        existingBook.setAvailableCopies(3);
        existingBook.setActive(true);

        CreateBookRequest request = new CreateBookRequest();
        request.setTitle("Clean Code Updated");
        request.setIsbn("9780132350884");
        request.setPublicationDate(LocalDate.of(2008, 8, 1));
        request.setLanguage(Language.ENGLISH);
        request.setPages(500);
        request.setTotalCopies(6);

        when(bookRepository.findByIdAndActiveTrue(bookId))
                .thenReturn(java.util.Optional.of(existingBook));

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: actualizar el libro.
        BookResponse response = bookService.updateBook(bookId, request);

        // Assert: comprobar los cambios.
        assertNotNull(response);
        assertEquals("Clean Code Updated", response.getTitle());
        assertEquals(500, response.getPages());
        assertEquals(6, response.getTotalCopies());

        // Los 2 ejemplares prestados se mantienen.
        assertEquals(4, response.getAvailableCopies());

        verify(bookRepository, times(1)).findByIdAndActiveTrue(bookId);
        verify(bookRepository, times(1)).save(any(Book.class));
    }
    
    @Test
    void shouldThrowExceptionWhenTotalCopiesIsLessThanBorrowedCopies() {

        // Arrange: preparar un libro con 2 ejemplares prestados.
        Long bookId = 1L;

        Book existingBook = new Book();
        existingBook.setId(bookId);
        existingBook.setTitle("Clean Code");
        existingBook.setIsbn("9780132350884");
        existingBook.setPublicationDate(LocalDate.of(2008, 8, 1));
        existingBook.setLanguage(Language.ENGLISH);
        existingBook.setPages(464);
        existingBook.setTotalCopies(5);
        existingBook.setAvailableCopies(3);
        existingBook.setActive(true);

        CreateBookRequest request = new CreateBookRequest();
        request.setTitle("Clean Code");
        request.setIsbn("9780132350884");
        request.setPublicationDate(LocalDate.of(2008, 8, 1));
        request.setLanguage(Language.ENGLISH);
        request.setPages(464);
        request.setTotalCopies(1);

        when(bookRepository.findByIdAndActiveTrue(bookId))
                .thenReturn(java.util.Optional.of(existingBook));

        // Act + Assert: comprobar que se lanza la excepción.
        assertThrows(
                InvalidBookCopiesException.class,
                () -> bookService.updateBook(bookId, request)
        );

        // Verificar que no se guardó ningún cambio.
        verify(bookRepository, never()).save(any(Book.class));
    }
    
    @Test
    void shouldDeleteBookLogically() {

        // Arrange: preparar un libro activo.
        Long bookId = 1L;

        Book existingBook = new Book();
        existingBook.setId(bookId);
        existingBook.setTitle("Clean Code");
        existingBook.setIsbn("9780132350884");
        existingBook.setPublicationDate(LocalDate.of(2008, 8, 1));
        existingBook.setLanguage(Language.ENGLISH);
        existingBook.setPages(464);
        existingBook.setTotalCopies(5);
        existingBook.setAvailableCopies(5);
        existingBook.setActive(true);

        when(bookRepository.findByIdAndActiveTrue(bookId))
                .thenReturn(java.util.Optional.of(existingBook));

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: ejecutar la eliminación lógica.
        bookService.deleteBook(bookId);

        // Assert: comprobar que el libro quedó inactivo.
        assertFalse(existingBook.isActive());

        // Verificar las operaciones del repositorio.
        verify(bookRepository, times(1))
                .findByIdAndActiveTrue(bookId);

        verify(bookRepository, times(1))
                .save(existingBook);
    }
    
    @Test
    void shouldGetAllBooksSuccessfully() {

        // Arrange: preparar dos libros de ejemplo.
        Book book1 = new Book();
        book1.setId(1L);
        book1.setTitle("Clean Code");
        book1.setIsbn("9780132350884");
        book1.setPublicationDate(LocalDate.of(2008, 8, 1));
        book1.setLanguage(Language.ENGLISH);
        book1.setPages(464);
        book1.setTotalCopies(5);
        book1.setAvailableCopies(5);

        Book book2 = new Book();
        book2.setId(2L);
        book2.setTitle("Effective Java");
        book2.setIsbn("9780134685991");
        book2.setPublicationDate(LocalDate.of(2017, 1, 6));
        book2.setLanguage(Language.ENGLISH);
        book2.setPages(416);
        book2.setTotalCopies(3);
        book2.setAvailableCopies(2);

        java.util.List<Book> books = java.util.List.of(book1, book2);

        when(bookRepository.findAll(
                org.mockito.ArgumentMatchers.<org.springframework.data.jpa.domain.Specification<Book>>any()
        )).thenReturn(books);

        // Act: consultar todos los libros sin filtros.
        java.util.List<BookResponse> responses =
                bookService.getAllBooks(null, null, null, null);

        // Assert: comprobar los resultados.
        assertNotNull(responses);
        assertEquals(2, responses.size());

        assertEquals("Clean Code", responses.get(0).getTitle());
        assertEquals("Effective Java", responses.get(1).getTitle());

        assertEquals(5, responses.get(0).getAvailableCopies());
        assertEquals(2, responses.get(1).getAvailableCopies());

        // Verificar que se consultó el repositorio.
        verify(bookRepository, times(1)).findAll(
                org.mockito.ArgumentMatchers.<org.springframework.data.jpa.domain.Specification<Book>>any()
        );
    }
    
    @Test
    void shouldGetBookByIdSuccessfully() {

        // Arrange: preparar un libro existente.
        Long bookId = 1L;

        Book existingBook = new Book();
        existingBook.setId(bookId);
        existingBook.setTitle("Clean Code");
        existingBook.setIsbn("9780132350884");
        existingBook.setPublicationDate(LocalDate.of(2008, 8, 1));
        existingBook.setLanguage(Language.ENGLISH);
        existingBook.setPages(464);
        existingBook.setTotalCopies(5);
        existingBook.setAvailableCopies(3);
        existingBook.setActive(true);

        when(bookRepository.findByIdAndActiveTrue(bookId))
                .thenReturn(java.util.Optional.of(existingBook));

        // Act: consultar el libro.
        BookResponse response = bookService.getBookById(bookId);

        // Assert: comprobar los datos.
        assertNotNull(response);
        assertEquals(bookId, response.getId());
        assertEquals("Clean Code", response.getTitle());
        assertEquals(5, response.getTotalCopies());
        assertEquals(3, response.getAvailableCopies());

        verify(bookRepository, times(1))
                .findByIdAndActiveTrue(bookId);
    }
    
    @Test
    void shouldThrowExceptionWhenUpdatingNonexistentBook() {

        // Arrange: preparar un ID que no existe.
        Long bookId = 999L;

        CreateBookRequest request = new CreateBookRequest();
        request.setTitle("Clean Code Updated");
        request.setIsbn("9780132350884");
        request.setPublicationDate(LocalDate.of(2008, 8, 1));
        request.setLanguage(Language.ENGLISH);
        request.setPages(500);
        request.setTotalCopies(5);

        when(bookRepository.findByIdAndActiveTrue(bookId))
                .thenReturn(java.util.Optional.empty());

        // Act + Assert: comprobar que se lanza la excepción.
        assertThrows(
                BookNotFoundException.class,
                () -> bookService.updateBook(bookId, request)
        );

        // Verificar que no se intentó guardar.
        verify(bookRepository, never()).save(any(Book.class));

        // Verificar que se buscó el libro.
        verify(bookRepository, times(1))
                .findByIdAndActiveTrue(bookId);
    }
    
    @Test
    void shouldThrowExceptionWhenDeletingNonexistentBook() {

        // Arrange: preparar un ID que no existe.
        Long bookId = 999L;

        when(bookRepository.findByIdAndActiveTrue(bookId))
                .thenReturn(java.util.Optional.empty());

        // Act + Assert: comprobar que se lanza la excepción.
        assertThrows(
                BookNotFoundException.class,
                () -> bookService.deleteBook(bookId)
        );

        // Verificar que no se intentó guardar.
        verify(bookRepository, never()).save(any(Book.class));

        // Verificar que se buscó el libro.
        verify(bookRepository, times(1))
                .findByIdAndActiveTrue(bookId);
    }
    
    @Test
    void shouldCreateBookAsActive() {

        CreateBookRequest request = new CreateBookRequest();
        request.setTitle("Clean Code");
        request.setIsbn("9780132350884");
        request.setPublicationDate(LocalDate.of(2008, 8, 1));
        request.setLanguage(Language.ENGLISH);
        request.setPages(464);
        request.setTotalCopies(5);

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> {
                    Book book = invocation.getArgument(0);
                    book.setId(1L);

                    assertTrue(book.isActive());
                    assertEquals(5, book.getAvailableCopies());

                    return book;
                });

        BookResponse response = bookService.createBook(request);

        assertNotNull(response);
        verify(bookRepository, times(1)).save(any(Book.class));
    }

    @Test
    void shouldReduceTotalCopiesWhilePreservingBorrowedCopies() {

        Long bookId = 1L;

        Book existingBook = new Book();
        existingBook.setId(bookId);
        existingBook.setTitle("Clean Code");
        existingBook.setIsbn("9780132350884");
        existingBook.setPublicationDate(LocalDate.of(2008, 8, 1));
        existingBook.setLanguage(Language.ENGLISH);
        existingBook.setPages(464);
        existingBook.setTotalCopies(5);
        existingBook.setAvailableCopies(3);
        existingBook.setActive(true);

        CreateBookRequest request = new CreateBookRequest();
        request.setTitle("Clean Code Updated");
        request.setIsbn("9780132350884");
        request.setPublicationDate(LocalDate.of(2008, 8, 1));
        request.setLanguage(Language.ENGLISH);
        request.setPages(500);
        request.setTotalCopies(4);

        when(bookRepository.findByIdAndActiveTrue(bookId))
                .thenReturn(java.util.Optional.of(existingBook));

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BookResponse response = bookService.updateBook(bookId, request);

        assertEquals(4, response.getTotalCopies());
        assertEquals(2, response.getAvailableCopies());

        verify(bookRepository, times(1)).save(existingBook);
    }

    @Test
    void shouldReturnEmptyListWhenNoBooksExist() {

        when(bookRepository.findAll(
                org.mockito.ArgumentMatchers.<org.springframework.data.jpa.domain.Specification<Book>>any()
        )).thenReturn(java.util.Collections.emptyList());

        java.util.List<BookResponse> responses =
                bookService.getAllBooks(null, null, null, null);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(bookRepository, times(1)).findAll(
                org.mockito.ArgumentMatchers.<org.springframework.data.jpa.domain.Specification<Book>>any()
        );
    }
}
