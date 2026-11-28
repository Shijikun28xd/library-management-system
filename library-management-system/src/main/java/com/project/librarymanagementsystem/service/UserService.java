
package com.project.librarymanagementsystem.service;

import java.util.List;
import java.util.Locale;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Inyección de dependencias.
    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Comprueba el rol del usuario autenticado.
    private boolean hasRole(Role role) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_" + role.name())
                );
    }

    // Convierte una entidad User en su DTO de respuesta.
    private UserResponse toUserResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getLastname(),
                user.getEmail(),
                user.getRole(),
                user.isActive()
        );
    }

    // Crea usuarios normales con rol USER.
    public UserResponse createUser(CreateUserRequest request) {

        // Normaliza el correo antes de comprobar su existencia.
        String normalizedEmail = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Comprueba que el correo no esté registrado.
        userRepository.findByEmailIgnoreCase(normalizedEmail)
                .ifPresent(user -> {
                    throw new EmailAlreadyExistsException("Email already exists");
                });

        User user = new User();

        user.setName(request.getName());
        user.setLastname(request.getLastname());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        return toUserResponse(savedUser);
    }

    // Crea usuarios administrativos exclusivamente desde ADMIN_MASTER.
    public UserResponse createAdministrativeUser(
            CreateAdministrativeUserRequest request) {

        // Comprueba que el usuario autenticado sea ADMIN_MASTER.
        if (!hasRole(Role.ADMIN_MASTER)) {
            throw new AccessDeniedException(
                    "Only ADMIN_MASTER can create administrative users"
            );
        }

        // No se permite crear otra cuenta ADMIN_MASTER.
        if (request.getRole() != Role.ADMIN
                && request.getRole() != Role.EMPLOYEE) {

            throw new InvalidUserUpdateException(
                    "Only ADMIN or EMPLOYEE roles can be created here"
            );
        }

        // Normaliza el correo antes de comprobar su existencia.
        String normalizedEmail = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Comprueba que el correo no esté registrado.
        userRepository.findByEmailIgnoreCase(normalizedEmail)
                .ifPresent(user -> {
                    throw new EmailAlreadyExistsException("Email already exists");
                });

        User user = new User();

        user.setName(request.getName());
        user.setLastname(request.getLastname());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setActive(true);

        User savedUser = userRepository.save(user);

        return toUserResponse(savedUser);
    }

    // Consulta todos los usuarios o filtra por rol.
    public List<UserResponse> getUsers(Role role) {

        List<User> users = (role == null)
                ? userRepository.findAll()
                : userRepository.findAllByRole(role);

        return users.stream()
                .map(this::toUserResponse)
                .toList();
    }

    // Consulta un usuario mediante su identificador.
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        return toUserResponse(user);
    }

    // Permite modificar los datos personales del usuario autenticado.
    public UserResponse updateMyUser(UpdateUserRequest request) {

        // Comprueba que se haya enviado al menos un campo.
        if (request.getName() == null
                && request.getLastname() == null
                && request.getEmail() == null
                && request.getPassword() == null) {

            throw new InvalidUserUpdateException(
                    "At least one field must be provided"
            );
        }

        // Obtiene el correo del usuario autenticado.
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        // Busca al usuario sin distinguir mayúsculas y minúsculas.
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        // Actualiza el nombre si fue proporcionado.
        if (request.getName() != null) {
            user.setName(request.getName());
        }

        // Actualiza el apellido si fue proporcionado.
        if (request.getLastname() != null) {
            user.setLastname(request.getLastname());
        }

        // Actualiza el correo si fue proporcionado.
        if (request.getEmail() != null) {

            String newEmail = request.getEmail()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            // Comprueba que el correo no pertenezca a otro usuario.
            userRepository.findByEmailIgnoreCase(newEmail)
                    .ifPresent(existingUser -> {

                        if (!existingUser.getId().equals(user.getId())) {
                            throw new EmailAlreadyExistsException(
                                    "Email already exists"
                            );
                        }
                    });

            user.setEmail(newEmail);
        }

        // Actualiza la contraseña si fue proporcionada.
        if (request.getPassword() != null) {
            user.setPassword(
                    passwordEncoder.encode(request.getPassword())
            );
        }

        User updatedUser = userRepository.save(user);

        return toUserResponse(updatedUser);
    }

    // Aplica las restricciones según el rol del usuario autenticado.
    public UserResponse updateAdministrativeUser(
            Long id,
            UpdateAdministrativeUserRequest request) {

        // Comprueba que se haya enviado al menos un campo.
        if (request.getName() == null
                && request.getLastname() == null
                && request.getEmail() == null
                && request.getPassword() == null
                && request.getRole() == null
                && request.getActive() == null) {

            throw new InvalidUserUpdateException(
                    "At least one field must be provided"
            );
        }

        boolean isMaster = hasRole(Role.ADMIN_MASTER);
        boolean isAdmin = hasRole(Role.ADMIN);

        // Comprueba que el usuario tenga permisos administrativos.
        if (!isMaster && !isAdmin) {
            throw new AccessDeniedException(
                    "Insufficient administrative permissions"
            );
        }

        // Busca el usuario que se desea modificar.
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        // La cuenta maestra nunca puede modificarse desde la aplicación.
        if (user.getRole() == Role.ADMIN_MASTER) {
            throw new AccessDeniedException(
                    "ADMIN_MASTER cannot be modified"
            );
        }

        // ADMIN normal no puede modificar cuentas ADMIN.
        if (!isMaster && user.getRole() == Role.ADMIN) {
            throw new AccessDeniedException(
                    "Only ADMIN_MASTER can modify ADMIN accounts"
            );
        }

        // Ningún usuario puede asignar el rol ADMIN_MASTER desde esta operación.
        if (request.getRole() == Role.ADMIN_MASTER) {
            throw new InvalidUserUpdateException(
                    "ADMIN_MASTER cannot be assigned through this operation"
            );
        }

        // ADMIN normal no puede promover usuarios a ADMIN.
        if (!isMaster && request.getRole() == Role.ADMIN) {
            throw new AccessDeniedException(
                    "Only ADMIN_MASTER can assign the ADMIN role"
            );
        }

        // Actualiza el nombre si fue proporcionado.
        if (request.getName() != null) {
            user.setName(request.getName());
        }

        // Actualiza el apellido si fue proporcionado.
        if (request.getLastname() != null) {
            user.setLastname(request.getLastname());
        }

        // Actualiza el correo si fue proporcionado.
        if (request.getEmail() != null) {

            String newEmail = request.getEmail()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            // Comprueba que el correo no pertenezca a otro usuario.
            userRepository.findByEmailIgnoreCase(newEmail)
                    .ifPresent(existingUser -> {

                        if (!existingUser.getId().equals(user.getId())) {
                            throw new EmailAlreadyExistsException(
                                    "Email already exists"
                            );
                        }
                    });

            user.setEmail(newEmail);
        }

        // Actualiza la contraseña si fue proporcionada.
        if (request.getPassword() != null) {
            user.setPassword(
                    passwordEncoder.encode(request.getPassword())
            );
        }

        // Actualiza el rol cuando esté permitido.
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }

        // Actualiza el estado activo o inactivo.
        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }

        User updatedUser = userRepository.save(user);

        return toUserResponse(updatedUser);
    }
}
