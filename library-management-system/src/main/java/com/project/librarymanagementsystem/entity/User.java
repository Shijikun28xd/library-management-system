package com.project.librarymanagementsystem.entity;

import com.project.librarymanagementsystem.entity.enums.Role;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity 
@Table(name = "users")
public class User {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	private String name;

	@NotBlank
	private String lastname;

	@NotBlank
	//indica que la variable debe cumplir con la 
	//estructura de un email
	@Email
	//indica que no puede faltar en la BD y
	//no puede haber dos user con el mismo email
	@Column(nullable = false, unique = true)
	private String email;
	
	@NotBlank
	@Column(nullable = false, length = 100)
	private String password;

	@Enumerated(EnumType.STRING)
	@NotNull
	private Role role;
	
	private boolean active;

}
