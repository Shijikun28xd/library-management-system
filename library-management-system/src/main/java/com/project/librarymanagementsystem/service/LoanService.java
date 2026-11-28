
package com.project.librarymanagementsystem.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.librarymanagementsystem.dto.CreateLoanRequest;
import com.project.librarymanagementsystem.dto.LoanResponse;
import com.project.librarymanagementsystem.dto.LoanSearchRequest;
import com.project.librarymanagementsystem.entity.Book;
import com.project.librarymanagementsystem.entity.Loan;
import com.project.librarymanagementsystem.entity.User;
import com.project.librarymanagementsystem.entity.enums.Role;
import com.project.librarymanagementsystem.exception.BookNotFoundException;
import com.project.librarymanagementsystem.exception.InvalidBookCopiesException;
import com.project.librarymanagementsystem.exception.InvalidLoanUserException;
import com.project.librarymanagementsystem.exception.LoanAccessDeniedException;
import com.project.librarymanagementsystem.exception.LoanAlreadyActiveException;
import com.project.librarymanagementsystem.exception.LoanAlreadyReturnedException;
import com.project.librarymanagementsystem.exception.LoanNotFoundException;
import com.project.librarymanagementsystem.exception.NoCopiesAvailableException;
import com.project.librarymanagementsystem.exception.UserNotFoundException;
import com.project.librarymanagementsystem.repository.BookRepository;
import com.project.librarymanagementsystem.repository.LoanRepository;
import com.project.librarymanagementsystem.repository.UserRepository;
import com.project.librarymanagementsystem.specification.LoanSpecification;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    // Inyección de dependencias.
    public LoanService(
            LoanRepository loanRepository,
            BookRepository bookRepository,
            UserRepository userRepository) {

        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    // Crea un préstamo para el usuario autenticado o para otro usuario autorizado.
    @Transactional
    public LoanResponse createLoan(CreateLoanRequest request) {

        // 1. Buscar libro activo.
        Book book = bookRepository.findByIdAndActiveTrue(request.getBookId())
                .orElseThrow(() ->
                        new BookNotFoundException("Book not found")
                );

        // 2. Comprobar copias disponibles.
        if (book.getAvailableCopies() <= 0) {
            throw new NoCopiesAvailableException("No copies available");
        }

        // 3. Obtener usuario autenticado.
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        // Busca al usuario sin distinguir mayúsculas y minúsculas.
        User authenticatedUser = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        // 4. Determinar para quién será el préstamo.
        User user;

        if (authenticatedUser.getRole() == Role.USER) {

            // USER solamente puede prestarse un libro a sí mismo.
            user = authenticatedUser;

        } else {

            if (request.getUserId() == null) {
                throw new InvalidLoanUserException(
                        "User ID is required"
                );
            }

            // Los usuarios administrativos pueden crear préstamos
            // para otro usuario.
            user = userRepository.findById(request.getUserId())
                    .orElseThrow(() ->
                            new UserNotFoundException("User not found")
                    );
        }

        // Solamente los usuarios con rol USER pueden recibir préstamos.
        if (user.getRole() != Role.USER) {
            throw new InvalidLoanUserException(
                    "Only users can receive loans"
            );
        }

        // Comprueba que el usuario esté activo.
        if (!user.isActive()) {
            throw new InvalidLoanUserException(
                    "User is inactive"
            );
        }

        // Comprueba que el usuario no tenga ya un préstamo activo del mismo libro.
        boolean alreadyHasBook =
                loanRepository.existsByUserAndBookAndReturnDateIsNull(
                        user,
                        book
                );

        if (alreadyHasBook) {
            throw new LoanAlreadyActiveException(
                    "User already has an active loan for this book"
            );
        }

        // 5. Calcular fechas del préstamo.
        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.plusDays(14);

        // 6. Crear préstamo.
        Loan loan = new Loan(
                book,
                user,
                loanDate,
                dueDate
        );

        // 7. Reducir copias disponibles.
        book.setAvailableCopies(
                book.getAvailableCopies() - 1
        );

        // 8. Guardar cambios.
        bookRepository.save(book);
        loanRepository.save(loan);

        // 9. Crear respuesta.
        LoanResponse response = new LoanResponse();

        response.setLoanId(loan.getId());
        response.setBookId(book.getId());
        response.setUserId(user.getId());
        response.setUserEmail(user.getEmail());
        response.setLoanDate(loan.getLoanDate());
        response.setDueDate(loan.getDueDate());

        return response;
    }

    // Consulta los préstamos del usuario autenticado.
    public List<LoanResponse> getMyLoans() {

        // 1. Obtener el usuario autenticado.
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        // 2. Buscar al usuario sin distinguir mayúsculas y minúsculas.
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        // 3. Buscar todos los préstamos de ese usuario.
        List<Loan> loans = loanRepository.findByUser(user);

        // 4. Convertir cada Loan en LoanResponse.
        return loans.stream()
                .map(loan -> {

                    LoanResponse response = new LoanResponse();

                    response.setLoanId(loan.getId());
                    response.setBookId(loan.getBook().getId());
                    response.setUserId(loan.getUser().getId());
                    response.setUserEmail(loan.getUser().getEmail());
                    response.setLoanDate(loan.getLoanDate());
                    response.setDueDate(loan.getDueDate());
                    response.setReturnDate(loan.getReturnDate());

                    return response;
                })
                .toList();
    }

    // Registra la devolución de un préstamo y devuelve la copia al inventario.
    @Transactional
    public LoanResponse returnLoan(Long loanId) {

        // 1. Buscar el préstamo.
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() ->
                        new LoanNotFoundException(
                                "Loan with id " + loanId + " not found"
                        )
                );

        // 2. Comprobar que el préstamo todavía esté activo.
        if (loan.getReturnDate() != null) {
            throw new LoanAlreadyReturnedException(
                    "Loan has already been returned"
            );
        }

        // 3. Obtener el usuario autenticado.
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        // Buscar al usuario sin distinguir mayúsculas y minúsculas.
        User authenticatedUser = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        // 4. Comprobar permisos para devolver el préstamo.
        Role role = authenticatedUser.getRole();

        if (role == Role.USER
                && !loan.getUser().getId().equals(authenticatedUser.getId())) {

            throw new LoanAccessDeniedException(
                    "You are not allowed to return this loan"
            );
        }

        // 5. Registrar la fecha de devolución.
        loan.setReturnDate(LocalDate.now());

        // 6. Obtener el libro asociado al préstamo.
        Book book = loan.getBook();

        // Evita que las copias disponibles superen el total de copias.
        if (book.getAvailableCopies() >= book.getTotalCopies()) {
            throw new InvalidBookCopiesException(
                    "Available copies cannot be greater than total copies"
            );
        }

        // La copia vuelve a estar disponible.
        book.setAvailableCopies(
                book.getAvailableCopies() + 1
        );

        // 7. Guardar los cambios del libro.
        bookRepository.save(book);

        // 8. Guardar los cambios del préstamo.
        Loan updatedLoan = loanRepository.save(loan);

        // 9. Crear la respuesta.
        LoanResponse response = new LoanResponse();

        response.setLoanId(updatedLoan.getId());
        response.setBookId(updatedLoan.getBook().getId());
        response.setUserId(updatedLoan.getUser().getId());
        response.setUserEmail(updatedLoan.getUser().getEmail());
        response.setLoanDate(updatedLoan.getLoanDate());
        response.setDueDate(updatedLoan.getDueDate());
        response.setReturnDate(updatedLoan.getReturnDate());

        return response;
    }

    // Busca préstamos aplicando filtros y paginación.
    public Page<LoanResponse> searchLoans(
            LoanSearchRequest request,
            Pageable pageable) {

        // 1. Construir los filtros de búsqueda.
        Specification<Loan> specification =
                LoanSpecification.withFilters(request);

        // 2. Buscar préstamos aplicando filtros y paginación.
        Page<Loan> loans =
                loanRepository.findAll(specification, pageable);

        // 3. Convertir cada Loan en LoanResponse.
        return loans.map(loan -> {

            LoanResponse response = new LoanResponse();

            response.setLoanId(loan.getId());
            response.setBookId(loan.getBook().getId());
            response.setUserId(loan.getUser().getId());
            response.setUserEmail(loan.getUser().getEmail());
            response.setLoanDate(loan.getLoanDate());
            response.setDueDate(loan.getDueDate());
            response.setReturnDate(loan.getReturnDate());

            return response;
        });
    }
}
