
package com.project.librarymanagementsystem.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.project.librarymanagementsystem.dto.CreateLoanRequest;
import com.project.librarymanagementsystem.dto.LoanResponse;
import com.project.librarymanagementsystem.dto.LoanSearchRequest;
import com.project.librarymanagementsystem.entity.Book;
import com.project.librarymanagementsystem.entity.Loan;
import com.project.librarymanagementsystem.entity.User;
import com.project.librarymanagementsystem.entity.enums.Language;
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

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LoanService loanService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // =========================================
    // CREATE LOAN
    // =========================================

    @Test
    void shouldCreateLoanSuccessfullyForAuthenticatedUser() {
        User user = createUser(1L, "user@test.com", Role.USER, true);
        Book book = createBook(1L, 5, 3);

        authenticateAs(user.getEmail());

        when(bookRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(book));
        when(userRepository.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(loanRepository.existsByUserAndBookAndReturnDateIsNull(user, book)).thenReturn(false);

        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> {
            Loan loan = invocation.getArgument(0);
            loan.setId(10L);
            return loan;
        });

        CreateLoanRequest request = new CreateLoanRequest();
        request.setBookId(1L);
        request.setUserId(99L);

        LoanResponse response = loanService.createLoan(request);

        assertEquals(10L, response.getLoanId());
        assertEquals(1L, response.getBookId());
        assertEquals(1L, response.getUserId());
        assertEquals(user.getEmail(), response.getUserEmail());
        assertEquals(LocalDate.now(), response.getLoanDate());
        assertEquals(LocalDate.now().plusDays(14), response.getDueDate());
        assertEquals(2, book.getAvailableCopies());

        verify(bookRepository).save(book);
        verify(loanRepository).save(any(Loan.class));
        verify(userRepository, never()).findById(anyLong());
    }

    @Test
    void shouldCreateLoanForAnotherUserWhenAuthenticatedAsEmployee() {
        User employee = createUser(2L, "employee@test.com", Role.EMPLOYEE, true);
        User recipient = createUser(3L, "recipient@test.com", Role.USER, true);
        Book book = createBook(1L, 5, 3);

        authenticateAs(employee.getEmail());

        when(bookRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(book));
        when(userRepository.findByEmailIgnoreCase(employee.getEmail())).thenReturn(Optional.of(employee));
        when(userRepository.findById(3L)).thenReturn(Optional.of(recipient));
        when(loanRepository.existsByUserAndBookAndReturnDateIsNull(recipient, book)).thenReturn(false);

        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> {
            Loan loan = invocation.getArgument(0);
            loan.setId(10L);
            return loan;
        });

        CreateLoanRequest request = new CreateLoanRequest();
        request.setBookId(1L);
        request.setUserId(3L);

        LoanResponse response = loanService.createLoan(request);

        assertEquals(3L, response.getUserId());
        assertEquals(recipient.getEmail(), response.getUserEmail());
        assertEquals(2, book.getAvailableCopies());

        verify(userRepository).findById(3L);
        verify(loanRepository).save(any(Loan.class));
    }

    @Test
    void shouldThrowExceptionWhenBookDoesNotExist() {
        CreateLoanRequest request = new CreateLoanRequest();
        request.setBookId(1L);

        when(bookRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () -> loanService.createLoan(request));

        verifyNoInteractions(loanRepository);
    }

    @Test
    void shouldThrowExceptionWhenNoCopiesAreAvailable() {
        Book book = createBook(1L, 5, 0);

        CreateLoanRequest request = new CreateLoanRequest();
        request.setBookId(1L);

        when(bookRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(book));

        assertThrows(NoCopiesAvailableException.class, () -> loanService.createLoan(request));

        verifyNoInteractions(loanRepository);
    }

    @Test
    void shouldThrowExceptionWhenAuthenticatedUserDoesNotExist() {
        Book book = createBook(1L, 5, 3);

        authenticateAs("missing@test.com");

        when(bookRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(book));
        when(userRepository.findByEmailIgnoreCase("missing@test.com")).thenReturn(Optional.empty());

        CreateLoanRequest request = new CreateLoanRequest();
        request.setBookId(1L);

        assertThrows(UserNotFoundException.class, () -> loanService.createLoan(request));
    }

    @Test
    void shouldThrowExceptionWhenEmployeeDoesNotProvideUserId() {
        User employee = createUser(2L, "employee@test.com", Role.EMPLOYEE, true);
        Book book = createBook(1L, 5, 3);

        authenticateAs(employee.getEmail());

        when(bookRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(book));
        when(userRepository.findByEmailIgnoreCase(employee.getEmail())).thenReturn(Optional.of(employee));

        CreateLoanRequest request = new CreateLoanRequest();
        request.setBookId(1L);

        assertThrows(InvalidLoanUserException.class, () -> loanService.createLoan(request));
    }

    @Test
    void shouldThrowExceptionWhenRecipientUserDoesNotExist() {
        User employee = createUser(2L, "employee@test.com", Role.EMPLOYEE, true);
        Book book = createBook(1L, 5, 3);

        authenticateAs(employee.getEmail());

        when(bookRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(book));
        when(userRepository.findByEmailIgnoreCase(employee.getEmail())).thenReturn(Optional.of(employee));
        when(userRepository.findById(3L)).thenReturn(Optional.empty());

        CreateLoanRequest request = new CreateLoanRequest();
        request.setBookId(1L);
        request.setUserId(3L);

        assertThrows(UserNotFoundException.class, () -> loanService.createLoan(request));
    }

    @Test
    void shouldThrowExceptionWhenRecipientIsNotRegularUser() {
        User employee = createUser(2L, "employee@test.com", Role.EMPLOYEE, true);
        User recipient = createUser(3L, "otheremployee@test.com", Role.EMPLOYEE, true);
        Book book = createBook(1L, 5, 3);

        authenticateAs(employee.getEmail());

        when(bookRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(book));
        when(userRepository.findByEmailIgnoreCase(employee.getEmail())).thenReturn(Optional.of(employee));
        when(userRepository.findById(3L)).thenReturn(Optional.of(recipient));

        CreateLoanRequest request = new CreateLoanRequest();
        request.setBookId(1L);
        request.setUserId(3L);

        assertThrows(InvalidLoanUserException.class, () -> loanService.createLoan(request));
    }

    @Test
    void shouldThrowExceptionWhenRecipientIsInactive() {
        User employee = createUser(2L, "employee@test.com", Role.EMPLOYEE, true);
        User recipient = createUser(3L, "recipient@test.com", Role.USER, false);
        Book book = createBook(1L, 5, 3);

        authenticateAs(employee.getEmail());

        when(bookRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(book));
        when(userRepository.findByEmailIgnoreCase(employee.getEmail())).thenReturn(Optional.of(employee));
        when(userRepository.findById(3L)).thenReturn(Optional.of(recipient));

        CreateLoanRequest request = new CreateLoanRequest();
        request.setBookId(1L);
        request.setUserId(3L);

        assertThrows(InvalidLoanUserException.class, () -> loanService.createLoan(request));
    }

    @Test
    void shouldThrowExceptionWhenUserAlreadyHasActiveLoanForBook() {
        User user = createUser(1L, "user@test.com", Role.USER, true);
        Book book = createBook(1L, 5, 3);

        authenticateAs(user.getEmail());

        when(bookRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(book));
        when(userRepository.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(loanRepository.existsByUserAndBookAndReturnDateIsNull(user, book)).thenReturn(true);

        CreateLoanRequest request = new CreateLoanRequest();
        request.setBookId(1L);

        assertThrows(LoanAlreadyActiveException.class, () -> loanService.createLoan(request));

        verify(bookRepository, never()).save(any(Book.class));
        verify(loanRepository, never()).save(any(Loan.class));
    }

    // =========================================
    // GET MY LOANS
    // =========================================

    @Test
    void shouldGetMyLoansSuccessfully() {
        User user = createUser(1L, "user@test.com", Role.USER, true);
        Book book = createBook(1L, 5, 3);

        Loan loan = createLoan(
            10L, book, user,
            LocalDate.now().minusDays(5),
            LocalDate.now().plusDays(9),
            null
        );

        authenticateAs(user.getEmail());

        when(userRepository.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(loanRepository.findByUser(user)).thenReturn(List.of(loan));

        List<LoanResponse> responses = loanService.getMyLoans();

        assertEquals(1, responses.size());
        assertEquals(10L, responses.get(0).getLoanId());
        assertEquals(1L, responses.get(0).getBookId());
        assertEquals(1L, responses.get(0).getUserId());
        assertEquals(user.getEmail(), responses.get(0).getUserEmail());
        assertEquals(loan.getLoanDate(), responses.get(0).getLoanDate());
        assertEquals(loan.getDueDate(), responses.get(0).getDueDate());
        assertNull(responses.get(0).getReturnDate());
    }

    @Test
    void shouldThrowExceptionWhenAuthenticatedUserDoesNotExistWhileGettingMyLoans() {
        authenticateAs("missing@test.com");

        when(userRepository.findByEmailIgnoreCase("missing@test.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> loanService.getMyLoans());
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoLoans() {
        User user = createUser(1L, "user@test.com", Role.USER, true);

        authenticateAs(user.getEmail());

        when(userRepository.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(loanRepository.findByUser(user)).thenReturn(List.of());

        List<LoanResponse> responses = loanService.getMyLoans();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    // =========================================
    // RETURN LOAN
    // =========================================

    @Test
    void shouldReturnLoanSuccessfullyWhenAuthenticatedAsAdmin() {
        User admin = createUser(2L, "admin@test.com", Role.ADMIN, true);
        User borrower = createUser(1L, "user@test.com", Role.USER, true);
        Book book = createBook(1L, 5, 2);

        Loan loan = createLoan(
            10L, book, borrower,
            LocalDate.now().minusDays(5),
            LocalDate.now().plusDays(9),
            null
        );

        authenticateAs(admin.getEmail());

        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));
        when(userRepository.findByEmailIgnoreCase(admin.getEmail())).thenReturn(Optional.of(admin));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LoanResponse response = loanService.returnLoan(10L);

        assertEquals(10L, response.getLoanId());
        assertEquals(1L, response.getBookId());
        assertEquals(1L, response.getUserId());
        assertEquals(LocalDate.now(), response.getReturnDate());
        assertEquals(3, book.getAvailableCopies());

        verify(bookRepository).save(book);
        verify(loanRepository).save(loan);
    }

    @Test
    void shouldReturnLoanSuccessfullyWhenAuthenticatedAsOwner() {
        User user = createUser(1L, "user@test.com", Role.USER, true);
        Book book = createBook(1L, 5, 2);

        Loan loan = createLoan(
            10L, book, user,
            LocalDate.now().minusDays(5),
            LocalDate.now().plusDays(9),
            null
        );

        authenticateAs(user.getEmail());

        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));
        when(userRepository.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LoanResponse response = loanService.returnLoan(10L);

        assertEquals(LocalDate.now(), response.getReturnDate());
        assertEquals(3, book.getAvailableCopies());

        verify(bookRepository).save(book);
        verify(loanRepository).save(loan);
    }

    @Test
    void shouldThrowExceptionWhenLoanDoesNotExist() {
        when(loanRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(LoanNotFoundException.class, () -> loanService.returnLoan(10L));

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldThrowExceptionWhenLoanWasAlreadyReturned() {
        User user = createUser(1L, "user@test.com", Role.USER, true);
        Book book = createBook(1L, 5, 3);

        Loan loan = createLoan(
            10L, book, user,
            LocalDate.now().minusDays(5),
            LocalDate.now().plusDays(9),
            LocalDate.now().minusDays(1)
        );

        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));

        assertThrows(LoanAlreadyReturnedException.class, () -> loanService.returnLoan(10L));

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldThrowExceptionWhenAuthenticatedUserDoesNotExistWhileReturningLoan() {
        User borrower = createUser(1L, "user@test.com", Role.USER, true);
        Book book = createBook(1L, 5, 2);

        Loan loan = createLoan(
            10L, book, borrower,
            LocalDate.now().minusDays(5),
            LocalDate.now().plusDays(9),
            null
        );

        authenticateAs("missing@test.com");

        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));
        when(userRepository.findByEmailIgnoreCase("missing@test.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> loanService.returnLoan(10L));
    }

    @Test
    void shouldThrowExceptionWhenUserTriesToReturnAnotherUsersLoan() {
        User authenticatedUser = createUser(1L, "user@test.com", Role.USER, true);
        User borrower = createUser(2L, "another@test.com", Role.USER, true);
        Book book = createBook(1L, 5, 2);

        Loan loan = createLoan(
            10L, book, borrower,
            LocalDate.now().minusDays(5),
            LocalDate.now().plusDays(9),
            null
        );

        authenticateAs(authenticatedUser.getEmail());

        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));
        when(userRepository.findByEmailIgnoreCase(authenticatedUser.getEmail()))
            .thenReturn(Optional.of(authenticatedUser));

        assertThrows(LoanAccessDeniedException.class, () -> loanService.returnLoan(10L));

        verify(bookRepository, never()).save(any(Book.class));
        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void shouldThrowExceptionWhenAvailableCopiesAreAlreadyEqualToTotalCopies() {
        User admin = createUser(2L, "admin@test.com", Role.ADMIN, true);
        User borrower = createUser(1L, "user@test.com", Role.USER, true);
        Book book = createBook(1L, 5, 5);

        Loan loan = createLoan(
            10L, book, borrower,
            LocalDate.now().minusDays(5),
            LocalDate.now().plusDays(9),
            null
        );

        authenticateAs(admin.getEmail());

        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));
        when(userRepository.findByEmailIgnoreCase(admin.getEmail())).thenReturn(Optional.of(admin));

        assertThrows(InvalidBookCopiesException.class, () -> loanService.returnLoan(10L));

        verify(bookRepository, never()).save(any(Book.class));
        verify(loanRepository, never()).save(any(Loan.class));
    }

    // =========================================
    // SEARCH LOANS
    // =========================================

    @Test
    void shouldSearchLoansSuccessfullyWithPagination() {
        User user = createUser(1L, "user@test.com", Role.USER, true);
        Book book = createBook(1L, 5, 3);

        Loan loan = createLoan(
            10L, book, user,
            LocalDate.now().minusDays(5),
            LocalDate.now().plusDays(9),
            null
        );

        LoanSearchRequest request = new LoanSearchRequest();
        request.setUserId(1L);
        request.setBookId(1L);
        request.setFrom(LocalDate.now().minusDays(10));
        request.setTo(LocalDate.now());

        Pageable pageable = PageRequest.of(0, 10);
        Page<Loan> loanPage = new PageImpl<>(List.of(loan), pageable, 1);

        when(loanRepository.findAll(
            ArgumentMatchers.<Specification<Loan>>any(),
            eq(pageable)
        )).thenReturn(loanPage);

        Page<LoanResponse> response = loanService.searchLoans(request, pageable);

        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getContent().size());
        assertEquals(10L, response.getContent().get(0).getLoanId());
        assertEquals(1L, response.getContent().get(0).getBookId());
        assertEquals(1L, response.getContent().get(0).getUserId());
        assertEquals(user.getEmail(), response.getContent().get(0).getUserEmail());
    }

    @Test
    void shouldReturnEmptyPageWhenNoLoansMatchSearch() {
        LoanSearchRequest request = new LoanSearchRequest();
        Pageable pageable = PageRequest.of(0, 10);

        Page<Loan> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(loanRepository.findAll(
            ArgumentMatchers.<Specification<Loan>>any(),
            eq(pageable)
        )).thenReturn(emptyPage);

        Page<LoanResponse> response = loanService.searchLoans(request, pageable);

        assertNotNull(response);
        assertTrue(response.getContent().isEmpty());
        assertEquals(0, response.getTotalElements());
    }

    // =========================================
    // TEST HELPERS
    // =========================================

    private void authenticateAs(String email) {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(email, "password")
        );
    }

    private Book createBook(Long id, int totalCopies, int availableCopies) {
        Book book = new Book();
        book.setId(id);
        book.setTitle("Test Book");
        book.setIsbn("9781234567890");
        book.setPublicationDate(LocalDate.of(2020, 1, 1));
        book.setLanguage(Language.ENGLISH);
        book.setPages(200);
        book.setTotalCopies(totalCopies);
        book.setAvailableCopies(availableCopies);
        book.setActive(true);
        return book;
    }

    private User createUser(Long id, String email, Role role, boolean active) {
        User user = new User();
        user.setId(id);
        user.setName("Test");
        user.setLastname("User");
        user.setEmail(email);
        user.setPassword("encoded-password");
        user.setRole(role);
        user.setActive(active);
        return user;
    }

    private Loan createLoan(
        Long id,
        Book book,
        User user,
        LocalDate loanDate,
        LocalDate dueDate,
        LocalDate returnDate
    ) {
        Loan loan = new Loan(book, user, loanDate, dueDate);
        loan.setId(id);
        loan.setReturnDate(returnDate);
        return loan;
    }
}
