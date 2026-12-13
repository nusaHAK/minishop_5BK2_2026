package at.hakspittal.minishop.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import at.hakspittal.minishop.entity.User;
import at.hakspittal.minishop.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// Kontrolliert den Zugriff auf den Adminbereich.
@Component
public class AdminInterceptor implements HandlerInterceptor {

    // Verwendet den bestehenden Service für die Anmeldung.
    private final AuthService authService;

    // Übergibt den Authentifizierungs-Service an den Interceptor.
    public AdminInterceptor(AuthService authService) {
        this.authService = authService;
    }

    // Wird vor dem Aufruf eines geschützten Controllers ausgeführt.
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // Ruft die bestehende Sitzung des Benutzers ab.
        HttpSession session = request.getSession(false);

        // Leitet nicht angemeldete Benutzer zur Login-Seite weiter.
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        // Variable für den angemeldeten Benutzer.
        User user;

        // Lädt den angemeldeten Benutzer über den AuthService.
        try {
            user = authService.getAuthenticatedUser(session);
        } catch (IllegalStateException e) {

            // Leitet den Benutzer bei einer ungültigen Anmeldung
            // zur Login-Seite weiter.
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        // Prüft, ob der angemeldete Benutzer die Rolle ROLE_ADMIN besitzt.
        if (!"ROLE_ADMIN".equals(user.getRole())) {

            // Verweigert normalen Benutzern den Zugriff mit HTTP 403.
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Zugriff nur für Administratoren erlaubt.");
            return false;
        }

        // Erlaubt Administratoren den Zugriff.
        return true;
    }
}