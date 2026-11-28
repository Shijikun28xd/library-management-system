package com.project.librarymanagementsystem.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

import com.project.librarymanagementsystem.entity.enums.Language;

@Getter
@Setter
@Entity 
@Table(name = "books")
public class Book {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	private String title;

	@NotBlank
	private String isbn;

	@NotNull
	@PastOrPresent
	private LocalDate publicationDate;

	@Enumerated(EnumType.STRING)
	@NotNull
	private Language language;

	@NotNull
	@Min(1)
	private Integer pages;

	@NotNull
	@PositiveOrZero
	private Integer totalCopies;

	@NotNull
	@PositiveOrZero
	private Integer availableCopies;
	
	private boolean active;
	
	@Version
	private Long version;

}