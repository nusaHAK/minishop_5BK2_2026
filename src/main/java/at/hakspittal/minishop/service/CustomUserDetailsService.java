package at.hakspittal.minishop.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import at.hakspittal.minishop.entity.User;

@Service
// Übersetzt einen Datenbankbenutzer in das von Spring Security benötigte Anmeldeobjekt.
public class CustomUserDetailsService implements UserDetailsService {

    private final UserService userService;

    public CustomUserDetailsService(UserService userService) {
        this.userService = userService;
    }

    // Lädt einen Benutzer und stellt Rolle sowie Passwort für die Anmeldung bereit.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Die Anmeldung akzeptiert sowohl Benutzername als auch E-Mail-Adresse.
        User user = userService.findByUsernameOrEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Benutzer nicht gefunden"));

        // Spring Security erwartet das Präfix ROLE_ vor der Rolle.
        String authority = "ROLE_" + user.getRole().name();

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(authority)
                .build();
    }
}
