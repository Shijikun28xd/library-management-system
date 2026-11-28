package com.project.librarymanagementsystem.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.project.librarymanagementsystem.entity.Book;

//JpaRepository contiene los metodos de un CRUD basicos
//Evitando el codigo repetitivo
public interface BookRepository extends JpaRepository<Book, Long>,
        JpaSpecificationExecutor<Book> {

    List<Book> findByActiveTrue();

    List<Book> findByTitleContainsIgnoreCaseAndActiveTrue(String title);

    Optional<Book> findByIdAndActiveTrue(Long id);
}
