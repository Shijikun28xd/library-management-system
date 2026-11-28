
package com.project.librarymanagementsystem.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.librarymanagementsystem.dto.CreateLoanRequest;
import com.project.librarymanagementsystem.dto.LoanResponse;
import com.project.librarymanagementsystem.dto.LoanSearchRequest;
import com.project.librarymanagementsystem.service.LoanService;

import jakarta.validation.Valid;

// Controller REST para gestionar préstamos.
@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;

    // Inyección de LoanService.
    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    // Crear un préstamo.
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'EMPLOYEE', 'ADMIN', 'ADMIN_MASTER')")
    public ResponseEntity<LoanResponse> createLoan(
            @Valid @RequestBody CreateLoanRequest request) {

        LoanResponse response = loanService.createLoan(request);

        // 201 Created: el préstamo fue creado correctamente.
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Registrar la devolución de un préstamo.
    @PatchMapping("/{id}")
    public LoanResponse returnLoan(@PathVariable Long id) {

        return loanService.returnLoan(id);
    }

    // Consultar los préstamos del usuario autenticado.
    @GetMapping("/my/loans")
    @PreAuthorize("hasRole('USER')")
    public List<LoanResponse> getMyLoans() {

        return loanService.getMyLoans();
    }

    // Consultar préstamos con filtros y paginación.
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE', 'ADMIN_MASTER')")
    public Page<LoanResponse> searchLoans(
            @ModelAttribute LoanSearchRequest request,
            Pageable pageable) {

        return loanService.searchLoans(request, pageable);
    }
}
