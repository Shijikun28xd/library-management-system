
package com.project.librarymanagementsystem.config;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.project.librarymanagementsystem.security.JwtAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CorsConfigurationSource corsConfigurationSource;

    // Inyección de dependencias necesarias para la seguridad.
    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            CorsConfigurationSource corsConfigurationSource) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.corsConfigurationSource = corsConfigurationSource;
    }

    // Configuración principal de seguridad de la aplicación.
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // Deshabilita CSRF porque la autenticación utiliza JWT.
            .csrf(csrf -> csrf.disable())

            // Aplica la configuración CORS definida en la aplicación.
            .cors(cors -> cors.configurationSource(corsConfigurationSource))

            // Define qué solicitudes pueden acceder sin autenticación
            // y cuáles requieren permisos específicos.
            .authorizeHttpRequests(auth -> auth

                // Documentación Swagger y especificación OpenAPI públicas.
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**"
                ).permitAll()

                // Login público.
                .requestMatchers("/auth/**").permitAll()

                // Registro público de usuarios normales.
                .requestMatchers(HttpMethod.POST, "/users").permitAll()

                // Solamente ADMIN_MASTER puede crear usuarios administrativos.
                .requestMatchers(HttpMethod.POST, "/users/admin")
                .hasRole("ADMIN_MASTER")

                // Todas las demás rutas requieren autenticación.
                .anyRequest().authenticated()
            )

            // Incorpora el filtro JWT antes del filtro de autenticación estándar.
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            )

            // Manejo de errores de autenticación y autorización.
            .exceptionHandling(exception -> exception

                // Responde 401 cuando no existe una autenticación válida.
                .authenticationEntryPoint(
                    (request, response, authException) ->
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED)
                )

                // Responde 403 cuando el usuario autenticado no tiene permisos.
                .accessDeniedHandler(
                    (request, response, accessDeniedException) ->
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN)
                )
            );

        return http.build();
    }

    // Codificador BCrypt utilizado para almacenar contraseñas de forma segura.
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Administrador de autenticación utilizado durante el inicio de sesión.
    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }
}
