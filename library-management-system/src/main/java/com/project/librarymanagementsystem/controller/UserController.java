
package com.project.librarymanagementsystem.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.librarymanagementsystem.dto.CreateAdministrativeUserRequest;
import com.project.librarymanagementsystem.dto.CreateUserRequest;
import com.project.librarymanagementsystem.dto.UpdateAdministrativeUserRequest;
import com.project.librarymanagementsystem.dto.UpdateUserRequest;
import com.project.librarymanagementsystem.dto.UserResponse;
import com.project.librarymanagementsystem.entity.enums.Role;
import com.project.librarymanagementsystem.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Registro público de usuarios USER.
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody CreateUserRequest request) {

        UserResponse response = userService.createUser(request);

        // 201 Created: usuario registrado correctamente.
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Solamente ADMIN_MASTER puede crear usuarios administrativos.
    @PostMapping("/admin")
    @PreAuthorize("hasRole('ADMIN_MASTER')")
    public ResponseEntity<UserResponse> createAdministrativeUser(
            @Valid @RequestBody CreateAdministrativeUserRequest request) {

        UserResponse response =
                userService.createAdministrativeUser(request);

        // 201 Created: usuario administrativo creado correctamente.
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ADMIN, EMPLOYEE y ADMIN_MASTER pueden consultar usuarios.
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE', 'ADMIN_MASTER')")
    public List<UserResponse> getUsers(
            @RequestParam(required = false) Role role) {

        return userService.getUsers(role);
    }

    // Consulta individual de usuarios.
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE', 'ADMIN_MASTER')")
    public UserResponse getUserById(@PathVariable Long id) {

        return userService.getUserById(id);
    }

    // Cada usuario autenticado puede modificar sus propios datos personales.
    @PatchMapping("/me")
    public UserResponse updateMyUser(
            @Valid @RequestBody UpdateUserRequest request) {

        return userService.updateMyUser(request);
    }

    // ADMIN y ADMIN_MASTER pueden solicitar modificaciones administrativas.
    // UserService comprueba qué cuentas puede modificar cada uno.
    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_MASTER')")
    public UserResponse updateAdministrativeUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAdministrativeUserRequest request) {

        return userService.updateAdministrativeUser(id, request);
    }
}
