package com.project.librarymanagementsystem.dto;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoanSearchRequest {
	
    private Long userId;
    private Long bookId;
    private LocalDate from;
    private LocalDate to;

}
