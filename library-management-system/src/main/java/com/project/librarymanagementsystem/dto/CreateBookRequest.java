package com.project.librarymanagementsystem.dto;

import java.time.LocalDate;

import com.project.librarymanagementsystem.entity.enums.Language;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateBookRequest {
	
	@NotBlank
	@Size(max = 200)
	private String title;
	
    @NotBlank
    @Size(min = 13, max = 13)
    @Pattern(regexp = "^[0-9]+$")
    private String isbn;
    
    @NotNull
    @PastOrPresent
    private LocalDate publicationDate;
    
	@NotNull
	private Language language;
    
    @NotNull
    @Min(1)
    private Integer pages;
    
    @NotNull
    @PositiveOrZero
    private Integer totalCopies;

}
