package com.project.librarymanagementsystem.dto;

import com.project.librarymanagementsystem.entity.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String name;
    private String lastname;
    private String email;
    private Role role;
    private boolean active;
}