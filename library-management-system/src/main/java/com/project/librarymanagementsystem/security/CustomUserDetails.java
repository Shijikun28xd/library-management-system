package com.project.librarymanagementsystem.security;

import java.util.Collection;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.project.librarymanagementsystem.entity.User;

// Esta clase adapta nuestra entidad User al formato que
// Spring Security necesita para trabajar con usuarios.
public class CustomUserDetails implements UserDetails {

    // Identificador utilizado por Java para la serialización.
    private static final long serialVersionUID = 1L;

    // Guardamos una referencia al usuario de nuestra aplicación.
    // Gracias a este objeto podemos obtener email, password y role.
    private final User user;

    // Constructor: recibe nuestro User y lo guarda dentro de
    // CustomUserDetails.
    public CustomUserDetails(User user) {
        this.user = user;
    }

    // Spring Security utiliza este método para obtener las
    // autoridades/permisos que tiene el usuario.
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        // Creamos una lista que contiene la autoridad del usuario.
        return List.of(
            new SimpleGrantedAuthority(
                "ROLE_" + user.getRole().name()
            )
        );
    }

    // Spring Security utiliza este método para obtener
    // la contraseña almacenada del usuario.
    @Override
    public @Nullable String getPassword() {
        return user.getPassword();
    }

    // Spring Security utiliza este método para identificar
    // al usuario durante la autenticación.

    @Override
    public String getUsername() {
        return user.getEmail();
    }
    
    @Override
    public boolean isEnabled() {
        return user.isActive();
    }
}