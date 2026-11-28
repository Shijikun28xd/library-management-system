package com.project.librarymanagementsystem.security;

import java.util.Locale;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.project.librarymanagementsystem.entity.User;
import com.project.librarymanagementsystem.repository.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    // Permite acceder al repositorio de usuarios.
    private final UserRepository userRepository;

    // Inyección de dependencias.
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Spring Security utiliza este método para buscar un usuario.
    // En nuestra aplicación, "username" representa el email.
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        // Normaliza el email antes de realizar la búsqueda.
        String normalizedEmail = username.trim().toLowerCase(Locale.ROOT);

        // Busca el usuario sin distinguir mayúsculas y minúsculas.
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found")
                );

        // Convierte nuestra entidad User en CustomUserDetails.
        return new CustomUserDetails(user);
    }
}