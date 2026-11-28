package com.project.librarymanagementsystem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateLoanRequest {

	@NotNull
	@Positive
    private Long bookId;
	@Positive
    private Long userId;
}
