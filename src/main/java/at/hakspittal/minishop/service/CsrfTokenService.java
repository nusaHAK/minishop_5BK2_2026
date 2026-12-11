package at.hakspittal.minishop.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpSession;

@Service
public class CsrfTokenService {

    private static final String SESSION_KEY = "csrfToken";
    private final SecureRandom secureRandom = new SecureRandom();

    // Gibt das Sitzungstoken zurück oder erzeugt ein kryptografisch zufälliges neues Token.
    public String getToken(HttpSession session) {
        Object storedToken = session.getAttribute(SESSION_KEY);
        if (storedToken instanceof String) {
            return (String) storedToken;
        }

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        session.setAttribute(SESSION_KEY, token);
        return token;
    }

    // Vergleicht das Formular-Token sicher mit dem in der Sitzung gespeicherten Token.
    public boolean isValid(HttpSession session, String submittedToken) {
        if (session == null || submittedToken == null) {
            return false;
        }
        Object storedToken = session.getAttribute(SESSION_KEY);
        if (!(storedToken instanceof String)) {
            return false;
        }
        byte[] expected = ((String) storedToken).getBytes(StandardCharsets.UTF_8);
        byte[] submitted = submittedToken.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, submitted);
    }
}
