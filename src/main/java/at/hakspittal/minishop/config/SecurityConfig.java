package at.hakspittal.minishop.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import at.hakspittal.minishop.service.GithubUserService;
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
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            ObjectProvider<ClientRegistrationRepository> registrations, GithubUserService githubUserService)
            throws Exception {
        http
            // Stripe hat keine Browser-Session. Nur dieses POST-Ziel verwendet die Stripe-Signatur.
            .csrf(csrf -> csrf.ignoringRequestMatchers(
                    PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/stripe/webhook")))
            .authorizeHttpRequests(auth -> auth
                // Startseite, Login, Registrierung und statische Dateien sind öffentlich.
                .requestMatchers("/", "/login", "/register", "/css/**", "/js/**", "/images/**", "/oauth2/**", "/login/oauth2/**")
                .permitAll()
                .requestMatchers(HttpMethod.POST, "/stripe/webhook").permitAll()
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

        // Das Profil github stellt die Zugangsdaten bereit. Spring übernimmt den Rückruf von GitHub.
        if (registrations.getIfAvailable() != null) {
            http.oauth2Login(oauth -> oauth
                    .loginPage("/login")
                    // Unser Service ordnet das geladene GitHub-Profil einem MiniShop-Konto zu.
                    .userInfoEndpoint(info -> info.userService(githubUserService))
                    .successHandler(authenticationSuccessHandler())
                    .failureUrl("/login?oauthError"));
        }

        // Erstellt aus den oben gesetzten Regeln die ausführbare Sicherheitskonfiguration.
        return http.build();
    }
}
