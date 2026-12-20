package at.hakspittal.minishop.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import at.hakspittal.minishop.entity.Role;
import at.hakspittal.minishop.entity.User;
import at.hakspittal.minishop.repository.UserRepository;

@Service
// Enthält die Geschäftslogik für Registrierung, Duplikatprüfung und Benutzerverwaltung.
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Kurzform der Registrierung für Aufrufe ohne Vor- und Nachname.
    public User registerUser(String username, String email, String password) {
        // Ältere Aufrufer ohne Namensfelder verwenden den Benutzernamen als Ersatz.
        return registerUser(username, username, null, username, email, password);
    }

    public User registerUser(
            String firstname,
            String lastname,
            String gender,
            String username,
            String email,
            String password) {
        // Duplikate werden bereits vor dem Erstellen des Benutzerobjekts geprüft.
        if (existsByUsername(username)) {
            throw new IllegalArgumentException("Dieser Benutzername ist bereits vergeben.");
        }
        if (existsByEmail(email)) {
            throw new IllegalArgumentException("Diese E-Mail-Adresse ist bereits vergeben.");
        }

        User user = new User();
        user.setFirstname(firstname);
        user.setLastname(lastname);
        user.setGender(gender);
        user.setUsername(username);
        user.setEmail(email);
        // Das Passwort wird gehasht und nie im Klartext gespeichert.
        String encodedPassword = passwordEncoder.encode(password);
        user.setPasswordHash(encodedPassword);
        user.setPassword(encodedPassword);
        // Eine öffentliche Registrierung erstellt immer einen normalen Kunden.
        user.setRole(Role.CUSTOMER);
        // Erst hier wird der Benutzer tatsächlich in der Datenbank gespeichert.
        return userRepository.save(user);
    }

    // Externe Konten bekommen einen lokalen Benutzernamen für Bestellungen und die Rolle CUSTOMER.
    public User registerExternalCustomer(String provider, String firstname, String lastname) {
        String username = provider + "-" + UUID.randomUUID();
        return registerUser(firstname, lastname, null, username, username + "@minishop.invalid",
                UUID.randomUUID().toString());
    }

    // Diese Hilfsmethoden leiten einfache Abfragen an das Repository weiter.
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmailIgnoreCase(email);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findByUsernameOrEmail(String identifier) {
        return identifier.contains("@")
                ? userRepository.findByEmailIgnoreCase(identifier)
                : userRepository.findByUsername(identifier);
    }

    // Wird typischerweise beim Einrichten der Anwendung aufgerufen.
    // So wird ein Administrator nur einmal angelegt und nicht bei jedem Start dupliziert.
    public User createAdminIfMissing(String username, String email, String password) {
        Optional<User> existing = userRepository.findByUsername(username);
        if (existing.isPresent()) {
            return existing.get();
        }

        User user = new User();
        // Vor- und Nachname sind in der vorhandenen Tabelle Pflichtfelder.
        user.setFirstname(username);
        user.setLastname(username);
        user.setUsername(username);
        user.setEmail(email);
        // Auch beim Administrator wird ausschließlich der Passwort-Hash gespeichert.
        String encodedPassword = passwordEncoder.encode(password);
        user.setPasswordHash(encodedPassword);
        user.setPassword(encodedPassword);
        user.setRole(Role.ADMIN);
        return userRepository.save(user);
    }
}
