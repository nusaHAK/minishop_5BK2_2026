package at.hakspittal.minishop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import at.hakspittal.minishop.entity.User;
import at.hakspittal.minishop.form.LoginForm;
import at.hakspittal.minishop.form.RegistrationForm;
import at.hakspittal.minishop.service.AuthService;
import at.hakspittal.minishop.service.CsrfTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class AuthController {

    private final AuthService authService;
    private final CsrfTokenService csrfTokenService;

    // Erstellt den Authentifizierungs-Controller mit den benötigten Services.
    public AuthController(AuthService authService, CsrfTokenService csrfTokenService) {
        this.authService = authService;
        this.csrfTokenService = csrfTokenService;
    }

    // Zeigt das Anmeldeformular mit einem CSRF-Token für die Sitzung an.
    @GetMapping("/login")
    public String showLogin(Model model, HttpSession session) {
        model.addAttribute("loginForm", new LoginForm());
        model.addAttribute("csrfToken", csrfTokenService.getToken(session));
        return "auth/login";
    }

    // Prüft Anmeldung und CSRF-Token, erneuert die Sitzung und leitet zur Bestellung weiter.
    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginForm") LoginForm form,
            BindingResult result, @RequestParam String csrfToken, Model model,
            HttpServletRequest request, HttpSession session) {
        requireValidToken(session, csrfToken);
        if (result.hasErrors()) {
            model.addAttribute("csrfToken", csrfTokenService.getToken(session));
            return "auth/login";
        }

        User user = authService.authenticate(form.getEmail(), form.getPassword()).orElse(null);
        if (user == null) {
            result.reject("login.invalid", "E-Mail-Adresse oder Passwort ist nicht korrekt.");
            model.addAttribute("csrfToken", csrfTokenService.getToken(session));
            return "auth/login";
        }

        request.changeSessionId();
        session.setAttribute(AuthService.USER_ID_SESSION_KEY, user.getId());
        session.removeAttribute("csrfToken");
        return "redirect:/order/new";
    }

    // Zeigt das Registrierungsformular mit einem CSRF-Token für die Sitzung an.
    @GetMapping("/register")
    public String showRegistration(Model model, HttpSession session) {
        model.addAttribute("registrationForm", new RegistrationForm());
        model.addAttribute("csrfToken", csrfTokenService.getToken(session));
        return "auth/register";
    }

    // Validiert die Registrierung, erstellt das Konto und meldet den neuen Kunden an.
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
            BindingResult result, @RequestParam String csrfToken, Model model,
            HttpServletRequest request, HttpSession session) {
        requireValidToken(session, csrfToken);
        if (form.getEmail() != null && !form.getEmail().isBlank()
                && authService.findByEmail(form.getEmail()).isPresent()) {
            result.rejectValue("email", "email.exists", "Diese E-Mail-Adresse ist bereits registriert.");
        }
        if (result.hasErrors()) {
            model.addAttribute("csrfToken", csrfTokenService.getToken(session));
            return "auth/register";
        }

        User user = authService.register(form);
        request.changeSessionId();
        session.setAttribute(AuthService.USER_ID_SESSION_KEY, user.getId());
        session.removeAttribute("csrfToken");
        return "redirect:/order/new";
    }

    // Prüft das CSRF-Token und beendet die aktuelle Sitzung.
    @PostMapping("/logout")
    public String logout(@RequestParam String csrfToken, HttpSession session) {
        requireValidToken(session, csrfToken);
        session.invalidate();
        return "redirect:/login";
    }

    // Bricht die Anfrage ab, wenn das übermittelte CSRF-Token ungültig ist.
    private void requireValidToken(HttpSession session, String csrfToken) {
        if (!csrfTokenService.isValid(session, csrfToken)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Das Formular ist abgelaufen. Bitte erneut laden.");
        }
    }
}
