package com.project.librarymanagementsystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserRequest {
	
	@NotBlank
	@Size(min = 2, max = 50)
	private String name;
	
    @NotBlank
    @Size(min = 2, max = 50)
    private String lastname;
    
    @NotBlank
    @Email
    private String email;
    
    @NotBlank
    @Size(min = 8, max = 25)
    private String password;
    
}
