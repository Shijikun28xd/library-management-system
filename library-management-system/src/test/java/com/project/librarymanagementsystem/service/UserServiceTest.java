
package com.project.librarymanagementsystem.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.project.librarymanagementsystem.dto.CreateAdministrativeUserRequest;
import com.project.librarymanagementsystem.dto.CreateUserRequest;
import com.project.librarymanagementsystem.dto.UpdateAdministrativeUserRequest;
import com.project.librarymanagementsystem.dto.UpdateUserRequest;
import com.project.librarymanagementsystem.dto.UserResponse;
import com.project.librarymanagementsystem.entity.User;
import com.project.librarymanagementsystem.entity.enums.Role;
import com.project.librarymanagementsystem.exception.EmailAlreadyExistsException;
import com.project.librarymanagementsystem.exception.InvalidUserUpdateException;
import com.project.librarymanagementsystem.exception.UserNotFoundException;
import com.project.librarymanagementsystem.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // =========================================
    // CREATE USER
    // =========================================

    @Test
    void shouldCreateUserSuccessfully() {
        CreateUserRequest request = createUserRequest(
            "John", "Smith", "john@test.com", "password123"
        );

        when(userRepository.findByEmailIgnoreCase("john@test.com"))
            .thenReturn(Optional.empty());

        when(passwordEncoder.encode("password123"))
            .thenReturn("encoded-password");

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UserResponse response = userService.createUser(request);

        assertEquals(1L, response.getId());
        assertEquals("John", response.getName());
        assertEquals("Smith", response.getLastname());
        assertEquals("john@test.com", response.getEmail());
        assertEquals(Role.USER, response.getRole());
        assertTrue(response.isActive());

        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldNormalizeEmailWhenCreatingUser() {
        CreateUserRequest request = createUserRequest(
            "John", "Smith", "  JOHN@TEST.COM  ", "password123"
        );

        when(userRepository.findByEmailIgnoreCase("john@test.com"))
            .thenReturn(Optional.empty());

        when(passwordEncoder.encode("password123"))
            .thenReturn("encoded-password");

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UserResponse response = userService.createUser(request);

        assertEquals("john@test.com", response.getEmail());

        verify(userRepository).findByEmailIgnoreCase("john@test.com");
    }

    @Test
    void shouldThrowExceptionWhenCreatingUserWithExistingEmail() {
        CreateUserRequest request = createUserRequest(
            "John", "Smith", "john@test.com", "password123"
        );

        User existingUser = createUser(
            1L, "John", "Smith", "john@test.com", Role.USER, true
        );

        when(userRepository.findByEmailIgnoreCase("john@test.com"))
            .thenReturn(Optional.of(existingUser));

        assertThrows(
            EmailAlreadyExistsException.class,
            () -> userService.createUser(request)
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    // =========================================
    // CREATE ADMINISTRATIVE USER
    // =========================================

    @Test
    void shouldCreateAdministrativeUserSuccessfullyAsMaster() {
        authenticateAs("master@test.com", Role.ADMIN_MASTER);

        CreateAdministrativeUserRequest request =
            createAdministrativeUserRequest(
                "Jane", "Smith", "jane@test.com",
                "password123", Role.ADMIN
            );

        when(userRepository.findByEmailIgnoreCase("jane@test.com"))
            .thenReturn(Optional.empty());

        when(passwordEncoder.encode("password123"))
            .thenReturn("encoded-password");

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(2L);
            return user;
        });

        UserResponse response = userService.createAdministrativeUser(request);

        assertEquals(2L, response.getId());
        assertEquals("jane@test.com", response.getEmail());
        assertEquals(Role.ADMIN, response.getRole());
        assertTrue(response.isActive());

        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenAdminTriesToCreateAdministrativeUser() {
        authenticateAs("admin@test.com", Role.ADMIN);

        CreateAdministrativeUserRequest request =
            createAdministrativeUserRequest(
                "Jane", "Smith", "jane@test.com",
                "password123", Role.EMPLOYEE
            );

        assertThrows(
            AccessDeniedException.class,
            () -> userService.createAdministrativeUser(request)
        );

        verifyNoInteractions(userRepository);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void shouldThrowExceptionWhenCreatingAnotherMasterAccount() {
        authenticateAs("master@test.com", Role.ADMIN_MASTER);

        CreateAdministrativeUserRequest request =
            createAdministrativeUserRequest(
                "Another", "Master", "another@test.com",
                "password123", Role.ADMIN_MASTER
            );

        assertThrows(
            InvalidUserUpdateException.class,
            () -> userService.createAdministrativeUser(request)
        );

        verifyNoInteractions(userRepository);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void shouldThrowExceptionWhenCreatingAdministrativeUserWithDuplicateEmail() {
        authenticateAs("master@test.com", Role.ADMIN_MASTER);

        CreateAdministrativeUserRequest request =
            createAdministrativeUserRequest(
                "Jane", "Smith", "jane@test.com",
                "password123", Role.EMPLOYEE
            );

        User existingUser = createUser(
            1L, "Jane", "Smith", "jane@test.com", Role.USER, true
        );

        when(userRepository.findByEmailIgnoreCase("jane@test.com"))
            .thenReturn(Optional.of(existingUser));

        assertThrows(
            EmailAlreadyExistsException.class,
            () -> userService.createAdministrativeUser(request)
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    // =========================================
    // GET USERS
    // =========================================

    @Test
    void shouldGetAllUsersSuccessfully() {
        User user = createUser(
            1L, "John", "Smith", "john@test.com", Role.USER, true
        );

        User employee = createUser(
            2L, "Jane", "Smith", "jane@test.com", Role.EMPLOYEE, true
        );

        when(userRepository.findAll()).thenReturn(List.of(user, employee));

        List<UserResponse> responses = userService.getUsers(null);

        assertEquals(2, responses.size());
        assertEquals("john@test.com", responses.get(0).getEmail());
        assertEquals(Role.USER, responses.get(0).getRole());
        assertEquals("jane@test.com", responses.get(1).getEmail());
        assertEquals(Role.EMPLOYEE, responses.get(1).getRole());

        verify(userRepository).findAll();
        verify(userRepository, never()).findAllByRole(any(Role.class));
    }

    @Test
    void shouldFilterUsersByRole() {
        User admin = createUser(
            1L, "admin@test.com", "Admin", "User", Role.ADMIN, true
        );

        when(userRepository.findAllByRole(Role.ADMIN))
            .thenReturn(List.of(admin));

        List<UserResponse> responses = userService.getUsers(Role.ADMIN);

        assertEquals(1, responses.size());
        assertEquals(Role.ADMIN, responses.get(0).getRole());

        verify(userRepository).findAllByRole(Role.ADMIN);
        verify(userRepository, never()).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoUsersMatchRole() {
        when(userRepository.findAllByRole(Role.EMPLOYEE))
            .thenReturn(List.of());

        List<UserResponse> responses = userService.getUsers(Role.EMPLOYEE);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    // =========================================
    // GET USER BY ID
    // =========================================

    @Test
    void shouldGetUserByIdSuccessfully() {
        User user = createUser(
            1L, "John", "Smith", "john@test.com", Role.USER, true
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponse response = userService.getUserById(1L);

        assertEquals(1L, response.getId());
        assertEquals("John", response.getName());
        assertEquals("john@test.com", response.getEmail());
        assertEquals(Role.USER, response.getRole());
        assertTrue(response.isActive());
    }

    @Test
    void shouldThrowExceptionWhenUserIdDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
            UserNotFoundException.class,
            () -> userService.getUserById(99L)
        );
    }

    // =========================================
    // UPDATE MY USER
    // =========================================

    @Test
    void shouldUpdateMyProfileSuccessfully() {
        User user = createUser(
            1L, "John", "Smith", "john@test.com", Role.USER, true
        );

        authenticateAs("john@test.com", Role.USER);

        UpdateUserRequest request = new UpdateUserRequest();
        request.setName("Jonathan");
        request.setLastname("Brown");
        request.setEmail("  NEW@TEST.COM  ");
        request.setPassword("newpassword123");

        when(userRepository.findByEmailIgnoreCase("john@test.com"))
            .thenReturn(Optional.of(user));

        when(userRepository.findByEmailIgnoreCase("new@test.com"))
            .thenReturn(Optional.empty());

        when(passwordEncoder.encode("newpassword123"))
            .thenReturn("new-encoded-password");

        when(userRepository.save(user)).thenReturn(user);

        UserResponse response = userService.updateMyUser(request);

        assertEquals("Jonathan", response.getName());
        assertEquals("Brown", response.getLastname());
        assertEquals("new@test.com", response.getEmail());
        assertEquals(Role.USER, response.getRole());

        assertEquals("new-encoded-password", user.getPassword());

        verify(passwordEncoder).encode("newpassword123");
        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingMyProfileWithEmptyRequest() {
        UpdateUserRequest request = new UpdateUserRequest();

        assertThrows(
            InvalidUserUpdateException.class,
            () -> userService.updateMyUser(request)
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldThrowExceptionWhenAuthenticatedUserDoesNotExist() {
        authenticateAs("missing@test.com", Role.USER);

        UpdateUserRequest request = new UpdateUserRequest();
        request.setName("New Name");

        when(userRepository.findByEmailIgnoreCase("missing@test.com"))
            .thenReturn(Optional.empty());

        assertThrows(
            UserNotFoundException.class,
            () -> userService.updateMyUser(request)
        );
    }

    @Test
    void shouldThrowExceptionWhenUpdatingMyEmailToAnotherUsersEmail() {
        User user = createUser(
            1L, "John", "Smith", "john@test.com", Role.USER, true
        );

        User anotherUser = createUser(
            2L, "Jane", "Smith", "jane@test.com", Role.USER, true
        );

        authenticateAs("john@test.com", Role.USER);

        UpdateUserRequest request = new UpdateUserRequest();
        request.setEmail("jane@test.com");

        when(userRepository.findByEmailIgnoreCase("john@test.com"))
            .thenReturn(Optional.of(user));

        when(userRepository.findByEmailIgnoreCase("jane@test.com"))
            .thenReturn(Optional.of(anotherUser));

        assertThrows(
            EmailAlreadyExistsException.class,
            () -> userService.updateMyUser(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldAllowKeepingTheSameEmailWhenUpdatingMyProfile() {
        User user = createUser(
            1L, "John", "Smith", "john@test.com", Role.USER, true
        );

        authenticateAs("john@test.com", Role.USER);

        UpdateUserRequest request = new UpdateUserRequest();
        request.setEmail(" JOHN@TEST.COM ");

        when(userRepository.findByEmailIgnoreCase("john@test.com"))
            .thenReturn(Optional.of(user));

        when(userRepository.save(user)).thenReturn(user);

        UserResponse response = userService.updateMyUser(request);

        assertEquals("john@test.com", response.getEmail());

        verify(userRepository, times(2)).findByEmailIgnoreCase("john@test.com");
        verify(userRepository).save(user);
    }

    // =========================================
    // UPDATE ADMINISTRATIVE USER
    // =========================================

    @Test
    void shouldAllowMasterToPromoteUserToAdmin() {
        authenticateAs("master@test.com", Role.ADMIN_MASTER);

        User user = createUser(
            1L, "John", "Smith", "john@test.com", Role.USER, true
        );

        UpdateAdministrativeUserRequest request =
            new UpdateAdministrativeUserRequest();

        request.setRole(Role.ADMIN);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        UserResponse response =
            userService.updateAdministrativeUser(1L, request);

        assertEquals(Role.ADMIN, response.getRole());
        assertEquals(Role.ADMIN, user.getRole());

        verify(userRepository).save(user);
    }

    @Test
    void shouldAllowMasterToModifyAdministrativeUser() {
        authenticateAs("master@test.com", Role.ADMIN_MASTER);

        User admin = createUser(
            2L, "Jane", "Smith", "jane@test.com", Role.ADMIN, true
        );

        UpdateAdministrativeUserRequest request =
            new UpdateAdministrativeUserRequest();

        request.setName("Janet");

        when(userRepository.findById(2L)).thenReturn(Optional.of(admin));
        when(userRepository.save(admin)).thenReturn(admin);

        UserResponse response =
            userService.updateAdministrativeUser(2L, request);

        assertEquals("Janet", response.getName());
        verify(userRepository).save(admin);
    }

    @Test
    void shouldAllowAdminToModifyRegularUser() {
        authenticateAs("admin@test.com", Role.ADMIN);

        User user = createUser(
            1L, "John", "Smith", "john@test.com", Role.USER, true
        );

        UpdateAdministrativeUserRequest request =
            new UpdateAdministrativeUserRequest();

        request.setName("Jonathan");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        UserResponse response =
            userService.updateAdministrativeUser(1L, request);

        assertEquals("Jonathan", response.getName());
        verify(userRepository).save(user);
    }

    @Test
    void shouldAllowAdminToDeactivateUser() {
        authenticateAs("admin@test.com", Role.ADMIN);

        User user = createUser(
            1L, "John", "Smith", "john@test.com", Role.USER, true
        );

        UpdateAdministrativeUserRequest request =
            new UpdateAdministrativeUserRequest();

        request.setActive(false);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        UserResponse response =
            userService.updateAdministrativeUser(1L, request);

        assertFalse(user.isActive());
        assertFalse(response.isActive());

        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowExceptionWhenAdminTriesToModifyAnotherAdmin() {
        authenticateAs("admin@test.com", Role.ADMIN);

        User anotherAdmin = createUser(
            2L, "Jane", "Smith", "jane@test.com", Role.ADMIN, true
        );

        UpdateAdministrativeUserRequest request =
            new UpdateAdministrativeUserRequest();

        request.setName("New Name");

        when(userRepository.findById(2L))
            .thenReturn(Optional.of(anotherAdmin));

        assertThrows(
            AccessDeniedException.class,
            () -> userService.updateAdministrativeUser(2L, request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenAdminTriesToPromoteUserToAdmin() {
        authenticateAs("admin@test.com", Role.ADMIN);

        User user = createUser(
            1L, "John", "Smith", "john@test.com", Role.USER, true
        );

        UpdateAdministrativeUserRequest request =
            new UpdateAdministrativeUserRequest();

        request.setRole(Role.ADMIN);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(
            AccessDeniedException.class,
            () -> userService.updateAdministrativeUser(1L, request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenTryingToAssignAdminMasterRole() {
        authenticateAs("master@test.com", Role.ADMIN_MASTER);

        User user = createUser(
            1L, "John", "Smith", "john@test.com", Role.USER, true
        );

        UpdateAdministrativeUserRequest request =
            new UpdateAdministrativeUserRequest();

        request.setRole(Role.ADMIN_MASTER);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(
            InvalidUserUpdateException.class,
            () -> userService.updateAdministrativeUser(1L, request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenTryingToModifyMasterAccount() {
        authenticateAs("admin@test.com", Role.ADMIN);

        User master = createUser(
            99L, "Master", "Account", "master@test.com",
            Role.ADMIN_MASTER, true
        );

        UpdateAdministrativeUserRequest request =
            new UpdateAdministrativeUserRequest();

        request.setName("Modified Master");

        when(userRepository.findById(99L)).thenReturn(Optional.of(master));

        assertThrows(
            AccessDeniedException.class,
            () -> userService.updateAdministrativeUser(99L, request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenRegularUserTriesAdministrativeUpdate() {
        authenticateAs("user@test.com", Role.USER);

        UpdateAdministrativeUserRequest request =
            new UpdateAdministrativeUserRequest();

        request.setName("New Name");

        assertThrows(
            AccessDeniedException.class,
            () -> userService.updateAdministrativeUser(1L, request)
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldThrowExceptionWhenAdministrativeUpdateRequestIsEmpty() {
        authenticateAs("master@test.com", Role.ADMIN_MASTER);

        UpdateAdministrativeUserRequest request =
            new UpdateAdministrativeUserRequest();

        assertThrows(
            InvalidUserUpdateException.class,
            () -> userService.updateAdministrativeUser(1L, request)
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldThrowExceptionWhenAdministrativeTargetDoesNotExist() {
        authenticateAs("master@test.com", Role.ADMIN_MASTER);

        UpdateAdministrativeUserRequest request =
            new UpdateAdministrativeUserRequest();

        request.setName("New Name");

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
            UserNotFoundException.class,
            () -> userService.updateAdministrativeUser(99L, request)
        );
    }

    @Test
    void shouldThrowExceptionWhenAdministrativeEmailBelongsToAnotherUser() {
        authenticateAs("master@test.com", Role.ADMIN_MASTER);

        User user = createUser(
            1L, "John", "Smith", "john@test.com", Role.USER, true
        );

        User anotherUser = createUser(
            2L, "Jane", "Smith", "jane@test.com", Role.USER, true
        );

        UpdateAdministrativeUserRequest request =
            new UpdateAdministrativeUserRequest();

        request.setEmail("jane@test.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        when(userRepository.findByEmailIgnoreCase("jane@test.com"))
            .thenReturn(Optional.of(anotherUser));

        assertThrows(
            EmailAlreadyExistsException.class,
            () -> userService.updateAdministrativeUser(1L, request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    // =========================================
    // TEST HELPERS
    // =========================================

    private void authenticateAs(String email, Role role) {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                email,
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))
            )
        );
    }

    private User createUser(
        Long id,
        String name,
        String lastname,
        String email,
        Role role,
        boolean active
    ) {
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setLastname(lastname);
        user.setEmail(email);
        user.setPassword("encoded-password");
        user.setRole(role);
        user.setActive(active);
        return user;
    }

    private CreateUserRequest createUserRequest(
        String name,
        String lastname,
        String email,
        String password
    ) {
        CreateUserRequest request = new CreateUserRequest();
        request.setName(name);
        request.setLastname(lastname);
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }

    private CreateAdministrativeUserRequest createAdministrativeUserRequest(
        String name,
        String lastname,
        String email,
        String password,
        Role role
    ) {
        CreateAdministrativeUserRequest request =
            new CreateAdministrativeUserRequest();

        request.setName(name);
        request.setLastname(lastname);
        request.setEmail(email);
        request.setPassword(password);
        request.setRole(role);

        return request;
    }
}
