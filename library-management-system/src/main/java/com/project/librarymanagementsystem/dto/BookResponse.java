package com.project.librarymanagementsystem.dto;

import java.time.LocalDate;

import com.project.librarymanagementsystem.entity.enums.Language;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookResponse {

    private Long id;
    private String title;
    private String isbn;
    private LocalDate publicationDate;
    private Language language;
    private Integer pages;
    private Integer totalCopies;
    private Integer availableCopies;

}
