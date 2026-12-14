package at.hakspittal.minishop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
// Konfiguriert Login, Logout, Rollenrechte und die Passwortverschlüsselung.
public class SecurityConfig {

    // BCrypt speichert keine Klartextpasswörter, sondern gesalzene Hashes.
    // Spring verwendet diesen Encoder sowohl beim Speichern als auch beim Login-Vergleich.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Legt fest, wohin Benutzer nach erfolgreichem Login weitergeleitet werden.
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        SimpleUrlAuthenticationSuccessHandler handler =
                new SimpleUrlAuthenticationSuccessHandler();
        // Standardziel nach der Anmeldung ist die Startseite.
        handler.setDefaultTargetUrl("/");
        return handler;
    }

    // Baut die zentrale Spring-Security-Regelkette für alle HTTP-Anfragen.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Startseite, Login, Registrierung und statische Dateien sind öffentlich.
                .requestMatchers("/", "/login", "/register", "/css/**", "/js/**", "/images/**")
                .permitAll()
                // Admin-Seiten sind nur für Benutzer mit der Rolle ADMIN verfügbar.
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // Shop- und Bestellfunktionen sind nur für CUSTOMER freigegeben.
                .requestMatchers("/shop/**", "/cart", "/cart/**", "/order/**").hasRole("CUSTOMER")
                // Alle übrigen URLs erfordern eine Anmeldung.
                .anyRequest().authenticated())
            .formLogin(form -> form
                // Verwendet die eigene Login-Seite und verarbeitet deren Formular.
                .loginPage("/login")
                .loginProcessingUrl("/login")
                // Diese Parameternamen müssen mit den Feldnamen im Login-Formular übereinstimmen.
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler(authenticationSuccessHandler())
                // Bei falschen Zugangsdaten zurück zum Login mit einem Fehlerparameter.
                .failureUrl("/login?error"))
            .logout(logout -> logout
                // Logout-URL, Weiterleitung danach und Beenden der aktuellen Sitzung.
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true));

        // Erstellt aus den oben gesetzten Regeln die ausführbare Sicherheitskonfiguration.
        return http.build();
    }
}
