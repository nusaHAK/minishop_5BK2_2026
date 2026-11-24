package at.hakspittal.minishop.controller;

import java.util.regex.Pattern;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import at.hakspittal.minishop.service.UserService;

@Controller
// Diese Klasse verarbeitet HTTP-Anfragen für Login und Registrierung.
// Sie ist ein Controller: Methoden werden über ihre URL-Mappings aufgerufen
// und liefern entweder eine HTML-Vorlage oder eine Weiterleitungsadresse zurück.
public class AuthController {

    // Wird per Konstruktor von Spring automatisch bereitgestellt.
    // Der Controller delegiert Datenbankoperationen an diesen Service.
    private final UserService userService;

    // Enthält einen regulären Ausdruck zur Prüfung der einfachen E-Mail-Struktur.
    // Er prüft insbesondere, ob @ und der Punkt in der Domain vorhanden sind.
    private final Pattern emailPattern =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    // Spring erzeugt den Controller und übergibt automatisch die passende
    // UserService-Instanz. Das nennt man Dependency Injection.
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // Bei einem GET-Aufruf von /login wird nur die Login-Vorlage geladen.
    // Spring sucht dafür unter templates nach auth/login.html.
    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    // Bei einem GET-Aufruf von /register wird das leere Registrierungsformular
    // aus der Vorlage auth/register.html angezeigt.
    @GetMapping("/register")
    public String registerForm() {
        return "auth/register";
    }

    // Diese Methode behandelt das Absenden des Formulars mit HTTP POST.
    // @RequestParam verbindet die Formularfelder mit den Java-Methodenparametern.
    // Das Model erlaubt es, Fehlernachrichten an die HTML-Vorlage zu übergeben.
    @PostMapping("/register")
    public String registerUser(@RequestParam String firstname,
                           @RequestParam String lastname,
                           @RequestParam(required = false) String gender,
                           @RequestParam String username,
                           @RequestParam String email,
                           @RequestParam String password,
                           @RequestParam("passwordRepeat") String passwordRepeat,
                           Model model) {
        // Zuerst werden alle Pflichtfelder und Bedingungen lokal geprüft.
        // Bei jedem Fehler wird die Registration-Seite erneut mit einer Nachricht angezeigt.
        if (username == null || username.isBlank()) {
            model.addAttribute("error", "Bitte einen Benutzernamen eingeben.");
            return "auth/register";
        }

        // isBlank() erkennt zusätzlich leere Zeichenketten mit nur Leerzeichen.
        // isEmpty() würde dagegen nur eine Zeichenkette der Länge null erkennen.
        if (username.length() < 3) {
            model.addAttribute("error", "Der Benutzername muss mindestens 3 Zeichen lang sein.");
            return "auth/register";
        }

        // Ein Aufruf von matcher(email).matches() prüft die komplette Zeichenkette
        // gegen das oben definierte E-Mail-Muster.
        if (email == null || !emailPattern.matcher(email).matches()) {
            model.addAttribute("error", "Bitte eine gültige E-Mail-Adresse eingeben.");
            return "auth/register";
        }

        // Das Passwort muss aus mindestens acht Zeichen bestehen.
        if (password == null || password.length() < 8) {
            model.addAttribute("error", "Das Passwort muss mindestens 8 Zeichen lang sein.");
            return "auth/register";
        }

        // Beide eingegebenen Passwortwerte müssen exakt übereinstimmen.
        if (!password.equals(passwordRepeat)) {
            model.addAttribute("error", "Die beiden Passwörter stimmen nicht überein.");
            return "auth/register";
        }

        try {
            // trim() entfernt Leerzeichen am Anfang und Ende.
            // Die E-Mail wird zusätzlich kleingeschrieben, damit sie einheitlich gespeichert wird.
            // gender ist optional: Bei einem leeren Feld wird null statt eines Leertexts gespeichert.
            userService.registerUser(
                    firstname.trim(),
                    lastname.trim(),
                    gender == null || gender.isBlank() ? null : gender.trim(),
                    username.trim(),
                    email.trim().toLowerCase(),
                    password);

            // "redirect:" weist den Browser an, eine neue URL aufzurufen.
            // registered ist ein URL-Parameter, den die Login-Seite auswerten kann.
            return "redirect:/login?registered";
        } catch (IllegalArgumentException exception) {
            // Der Service meldet Probleme wie einen bereits verwendeten Benutzernamen
            // oder eine bereits verwendete E-Mail-Adresse als IllegalArgumentException.
            // Deren Nachricht wird auf der Formularseite angezeigt.
            model.addAttribute("error", exception.getMessage());
            return "auth/register";
        }
    }
}
