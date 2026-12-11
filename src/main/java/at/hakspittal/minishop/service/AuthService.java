package at.hakspittal.minishop.service;

import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import at.hakspittal.minishop.entity.User;
import at.hakspittal.minishop.form.RegistrationForm;
import at.hakspittal.minishop.repository.UserRepository;
import jakarta.servlet.http.HttpSession;

@Service
public class AuthService {

    public static final String USER_ID_SESSION_KEY = "authenticatedUserId";

    private final UserRepository userRepository;
    private final PasswordHashService passwordHashService;

    // Erstellt den Authentifizierungs-Service mit Benutzer-Repository und Passwort-Hasher.
    public AuthService(UserRepository userRepository, PasswordHashService passwordHashService) {
        this.userRepository = userRepository;
        this.passwordHashService = passwordHashService;
    }

    // Sucht ein Konto anhand der normalisierten E-Mail-Adresse.
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(normalizeEmail(email));
    }

    // Erstellt ein Benutzerkonto, normalisiert die Daten und speichert das Passwort gehasht.
    @Transactional
    public User register(RegistrationForm form) {
        User user = new User();
        user.setFirstname(form.getFirstname().trim());
        user.setLastname(form.getLastname().trim());
        user.setEmail(normalizeEmail(form.getEmail()));
        user.setRole("ROLE_USER");
        user.setPasswordHash(passwordHashService.hash(form.getPassword()));
        return userRepository.save(user);
    }

    // Prüft E-Mail und Passwort und liefert bei Erfolg das Benutzerkonto zurück.
    public Optional<User> authenticate(String email, String password) {
        Optional<User> user = findByEmail(email);
        if (user.isPresent()
                && passwordHashService.matches(password, user.get().getPasswordHash())) {
            return user;
        }
        return Optional.empty();
    }

    // Lädt das angemeldete Benutzerkonto anhand der Sitzungs-ID.
    public User getAuthenticatedUser(HttpSession session) {
        Object storedId = session.getAttribute(USER_ID_SESSION_KEY);
        if (!(storedId instanceof Integer)) {
            throw new IllegalStateException("Es ist kein Kunde angemeldet.");
        }
        return userRepository.findById((Integer) storedId)
                .orElseThrow(() -> new IllegalStateException("Der angemeldete Kunde existiert nicht."));
    }

    // Entfernt Leerzeichen und vereinheitlicht die E-Mail-Adresse für Vergleiche.
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
