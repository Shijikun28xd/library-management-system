
package com.project.librarymanagementsystem.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Filtro encargado de autenticar las peticiones mediante JWT.
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // Servicio encargado de leer y trabajar con el JWT.
    private final JwtService jwtService;

    // Servicio encargado de buscar usuarios en la base de datos.
    private final CustomUserDetailsService userDetailsService;

    // Inyección de dependencias mediante constructor.
    public JwtAuthenticationFilter(
            JwtService jwtService,
            CustomUserDetailsService userDetailsService) {

        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    // Excluye las rutas públicas de Swagger del filtro JWT.
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getServletPath();

        return path.startsWith("/swagger-ui/")
                || path.equals("/swagger-ui.html")
                || path.startsWith("/v3/api-docs");
    }

    // Método ejecutado para las peticiones que requieren procesamiento JWT.
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // Obtiene el encabezado Authorization.
        String authHeader = request.getHeader("Authorization");

        // Si no hay JWT, continúa con los siguientes filtros.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extrae el JWT eliminando el prefijo Bearer.
        String jwt = authHeader.substring(7);

        // Extrae el email o username almacenado en el JWT.
        String username = jwtService.extractUsername(jwt);

        // Busca los datos del usuario en la base de datos.
        UserDetails userDetails =
                userDetailsService.loadUserByUsername(username);

        // Comprueba que la cuenta del usuario esté habilitada.
        if (!userDetails.isEnabled()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // Construye el objeto de autenticación con los roles del usuario.
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        // Guarda la autenticación en el contexto de seguridad.
        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        // Continúa con la petición.
        filterChain.doFilter(request, response);
    }
}
