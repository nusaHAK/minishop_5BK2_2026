package at.hakspittal.minishop.controller;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import at.hakspittal.minishop.form.RegistrationForm;
import at.hakspittal.minishop.service.UserService;
import jakarta.validation.Valid;

@Controller
public class AuthController {

    private final UserService userService;

    private final ObjectProvider<ClientRegistrationRepository> registrations;

    public AuthController(UserService userService, ObjectProvider<ClientRegistrationRepository> registrations) {
        this.userService = userService;
        this.registrations = registrations;
    }

    // Beide Ansichten verwenden denselben GitHub-Client, auch wenn das Formular Fehler enthält.
    @ModelAttribute("githubEnabled")
    public boolean isGithubEnabled() {
        return isProviderEnabled("github");
    }

    @ModelAttribute("googleEnabled")
    public boolean isGoogleEnabled() {
        return isProviderEnabled("google");
    }

    private boolean isProviderEnabled(String registrationId) {
        ClientRegistrationRepository clients = registrations.getIfAvailable();
        return clients != null && clients.findByRegistrationId(registrationId) != null;
    }

    @GetMapping("/login")
    public String showLogin() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegistration(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form, BindingResult result) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        if (form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            result.rejectValue("password", "password.tooLong", "Das Passwort darf höchstens 72 UTF-8-Bytes lang sein.");
        }
        if (!form.getPassword().equals(form.getPasswordRepeat())) {
            result.rejectValue("passwordRepeat", "password.mismatch", "Die Passwörter stimmen nicht überein.");
        }
        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            userService.registerUser(form.getFirstname().trim(), form.getLastname().trim(), form.getGender(),
                    form.getUsername(), form.getEmail().trim().toLowerCase(Locale.ROOT), form.getPassword());
        } catch (IllegalArgumentException exception) {
            result.reject("registration.invalid", exception.getMessage());
            return "auth/register";
        } catch (DataIntegrityViolationException exception) {
            result.reject("registration.duplicate", "Die Registrierung konnte nicht gespeichert werden. Prüfe Benutzername und E-Mail-Adresse.");
            return "auth/register";
        }
        return "redirect:/login?registered";
    }
}
