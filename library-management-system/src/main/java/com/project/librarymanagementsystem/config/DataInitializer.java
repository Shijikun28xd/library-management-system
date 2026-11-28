
package com.project.librarymanagementsystem.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.project.librarymanagementsystem.entity.User;
import com.project.librarymanagementsystem.entity.enums.Role;
import com.project.librarymanagementsystem.repository.UserRepository;

// Crea y verifica la cuenta ADMIN_MASTER al iniciar la aplicación.
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.master.name:Admin}")
    private String masterName;

    @Value("${admin.master.lastname:Master}")
    private String masterLastname;

    @Value("${admin.master.email}")
    private String masterEmail;

    @Value("${admin.master.password}")
    private String masterPassword;

    public DataInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        // Verificar que las credenciales de configuración estén completas.
        if (masterEmail == null || masterEmail.isBlank()
                || masterPassword == null || masterPassword.isBlank()) {

            throw new IllegalStateException(
                    "ADMIN_MASTER email and password must be configured.");
        }

        // Buscar las cuentas que tengan el rol ADMIN_MASTER.
        List<User> masterUsers =
                userRepository.findAllByRole(Role.ADMIN_MASTER);

        // No permitir inconsistencias en la cantidad de cuentas maestras.
        if (masterUsers.size() > 1) {
            throw new IllegalStateException(
                    "Multiple ADMIN_MASTER accounts were found.");
        }

        // Si ya existe una cuenta maestra, verificar que esté activa.
        if (masterUsers.size() == 1) {

            User master = masterUsers.get(0);

            if (!master.isActive()) {
                throw new IllegalStateException(
                        "ADMIN_MASTER account is inactive. "
                        + "Manual intervention is required.");
            }

            log.info("ADMIN_MASTER account verified successfully.");
            return;
        }

        // Evitar conflictos con otro usuario que tenga el mismo correo.
        if (userRepository.findByEmailIgnoreCase(masterEmail).isPresent()) {
            throw new IllegalStateException(
                    "The configured ADMIN_MASTER email is already in use.");
        }

        // Crear la cuenta maestra cuando todavía no existe.
        User master = new User();

        master.setName(masterName);
        master.setLastname(masterLastname);
        master.setEmail(masterEmail);
        master.setPassword(passwordEncoder.encode(masterPassword));
        master.setRole(Role.ADMIN_MASTER);
        master.setActive(true);

        userRepository.save(master);

        log.info("ADMIN_MASTER account created successfully.");
    }
}
