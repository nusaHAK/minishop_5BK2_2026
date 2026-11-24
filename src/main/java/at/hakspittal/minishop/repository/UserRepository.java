package at.hakspittal.minishop.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import at.hakspittal.minishop.entity.User;

@Repository
// Stellt die Datenbankabfragen für Benutzer, Benutzernamen und E-Mail-Adressen bereit.
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUsername(String username);

    Optional<User> findByUsernameOrEmail(String username, String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
