
package com.project.librarymanagementsystem.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.librarymanagementsystem.entity.User;
import com.project.librarymanagementsystem.entity.enums.Role;

public interface UserRepository extends JpaRepository<User, Long> {

    // Busca usuarios por email exacto.
    Optional<User> findByEmail(String email);

    // Busca usuarios por email sin distinguir mayúsculas y minúsculas.
    Optional<User> findByEmailIgnoreCase(String email);

    // Busca todos los usuarios que tengan un rol específico.
    List<User> findAllByRole(Role role);
}
