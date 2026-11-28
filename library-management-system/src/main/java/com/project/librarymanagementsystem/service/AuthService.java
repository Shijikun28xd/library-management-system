
package com.project.librarymanagementsystem.service;

import java.util.Locale;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.project.librarymanagementsystem.dto.LoginRequest;
import com.project.librarymanagementsystem.security.JwtService;

@Service // Indica que esta clase contiene lógica de servicio y es administrada por Spring
public class AuthService {

    // Se encarga de realizar el proceso de autenticación.
    private final AuthenticationManager authenticationManager;

    // Se encarga de generar y posteriormente validar los JWT.
    private final JwtService jwtService;

    // Constructor de inyección de dependencias.
    // Spring proporciona automáticamente ambas dependencias.
    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // Recibe las credenciales y devuelve un JWT si la autenticación es correcta.
    public String login(LoginRequest request) {

        // Normaliza el email sin modificar la contraseña.
        String normalizedEmail = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Empaqueta el email y la contraseña introducidos por el usuario.
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(
                        normalizedEmail,
                        request.getPassword()
                );

        // Spring Security comprueba las credenciales.
        Authentication authentication =
                authenticationManager.authenticate(authenticationToken);

        // Obtenemos el usuario que acaba de autenticarse.
        // getPrincipal() devuelve el objeto que representa al usuario.
        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        // Generamos el JWT utilizando los datos del usuario autenticado.
        return jwtService.generateToken(userDetails);
    }
}
