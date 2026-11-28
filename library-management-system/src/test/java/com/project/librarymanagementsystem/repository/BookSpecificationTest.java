package com.project.librarymanagementsystem.repository;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.project.librarymanagementsystem.entity.Book;
import com.project.librarymanagementsystem.entity.enums.Language;
import com.project.librarymanagementsystem.specification.BookSpecification;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class BookSpecificationTest {

    @Autowired
    private BookRepository bookRepository;

    @Test
    void shouldFilterBooksByTitleIgnoringCaseAndExcludeInactiveBooks() {

        Book book1 = createBook("Clean Code", true);
        Book book2 = createBook("Clean Architecture", true);
        Book book3 = createBook("Clean Java", false);

        bookRepository.saveAll(List.of(book1, book2, book3));

        List<Book> results = bookRepository.findAll(
                BookSpecification.withFilters("CLEAN", null, null, null)
        );

        assertEquals(2, results.size());
    }

    private Book createBook(String title, boolean active) {

        Book book = new Book();

        book.setTitle(title);
        book.setIsbn("1234567890123");
        book.setPublicationDate(LocalDate.of(2020, 1, 1));
        book.setLanguage(Language.ENGLISH);
        book.setPages(200);
        book.setTotalCopies(5);
        book.setAvailableCopies(5);
        book.setActive(active);

        return book;
    }
    
    @Test
    void shouldFilterBooksByLanguage() {

        Book englishBook = createBook("Clean Code", true);

        Book spanishBook = createBook("Código Limpio", true);
        spanishBook.setLanguage(Language.SPANISH);

        bookRepository.saveAll(List.of(englishBook, spanishBook));

        List<Book> results = bookRepository.findAll(
                BookSpecification.withFilters(null, Language.SPANISH, null, null)
        );

        assertEquals(1, results.size());
        assertEquals(Language.SPANISH, results.get(0).getLanguage());
    }
    
    @Test
    void shouldFilterBooksByIsbn() {

        Book book1 = createBook("Clean Code", true);
        book1.setIsbn("1234567890123");

        Book book2 = createBook("Clean Architecture", true);
        book2.setIsbn("9876543210987");

        bookRepository.saveAll(List.of(book1, book2));

        List<Book> results = bookRepository.findAll(
                BookSpecification.withFilters(null, null, "1234567890123", null)
        );

        assertEquals(1, results.size());
        assertEquals("1234567890123", results.get(0).getIsbn());
    }
    
    @Test
    void shouldFilterBooksById() {

        Book book1 = createBook("Clean Code", true);
        Book book2 = createBook("Clean Architecture", true);

        bookRepository.saveAll(List.of(book1, book2));

        Long targetId = book1.getId();

        List<Book> results = bookRepository.findAll(
                BookSpecification.withFilters(null, null, null, targetId)
        );

        assertEquals(1, results.size());
        assertEquals(targetId, results.get(0).getId());
    }
    
    @Test
    void shouldFilterBooksByTitleAndLanguageTogether() {

        Book book1 = createBook("Clean Code", true);
        book1.setLanguage(Language.ENGLISH);

        Book book2 = createBook("Clean Architecture", true);
        book2.setLanguage(Language.ENGLISH);

        Book book3 = createBook("Código Limpio", true);
        book3.setLanguage(Language.SPANISH);

        bookRepository.saveAll(List.of(book1, book2, book3));

        List<Book> results = bookRepository.findAll(
                BookSpecification.withFilters(
                        "Clean",
                        Language.ENGLISH,
                        null,
                        null
                )
        );

        assertEquals(2, results.size());

        for (Book book : results) {
            assertEquals(Language.ENGLISH, book.getLanguage());
            // El título debe contener "Clean", sin importar mayúsculas.
            org.junit.jupiter.api.Assertions.assertTrue(
                    book.getTitle().toLowerCase().contains("clean")
            );
        }
    }
    
    @Test
    void shouldExcludeInactiveBooksWhenCombiningFilters() {

        // Libro activo que cumple ambos filtros.
        Book book1 = createBook("Clean Code", true);
        book1.setLanguage(Language.ENGLISH);

        // Libro inactivo que también cumple ambos filtros.
        Book book2 = createBook("Clean Architecture", false);
        book2.setLanguage(Language.ENGLISH);

        // Libro activo que no cumple el filtro de idioma.
        Book book3 = createBook("Clean Java", true);
        book3.setLanguage(Language.SPANISH);

        bookRepository.saveAll(List.of(book1, book2, book3));

        List<Book> results = bookRepository.findAll(
                BookSpecification.withFilters(
                        "Clean",
                        Language.ENGLISH,
                        null,
                        null
                )
        );

        assertEquals(1, results.size());
        assertEquals("Clean Code", results.get(0).getTitle());
        assertEquals(Language.ENGLISH, results.get(0).getLanguage());
        org.junit.jupiter.api.Assertions.assertTrue(results.get(0).isActive());
    }
}