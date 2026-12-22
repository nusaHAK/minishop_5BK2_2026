package at.hakspittal.minishop.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import at.hakspittal.minishop.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {

    // Sucht ein Benutzerkonto unabhängig von Groß- und Kleinschreibung der E-Mail-Adresse.
    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmailIgnoreCase(String email);
}
