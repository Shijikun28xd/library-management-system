package com.project.librarymanagementsystem.dto;

import com.project.librarymanagementsystem.entity.enums.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateAdministrativeUserRequest {
	
	@Size(min = 2, max = 50)
	private String name;
	
    @Size(min = 2, max = 50)
    private String lastname;
    
    @Email
    private String email;
    
    @Size(min = 8, max = 25)
    private String password;
    
    private Role role; 
    
    private Boolean active;

}
