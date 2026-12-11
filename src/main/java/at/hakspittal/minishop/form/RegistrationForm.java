package at.hakspittal.minishop.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistrationForm {

    @NotBlank
    @Size(max = 100)
    private String firstname;

    @NotBlank
    @Size(max = 100)
    private String lastname;

    @NotBlank
    @Email
    @Size(max = 191)
    private String email;

    @NotBlank
    @Size(min = 12, max = 128)
    private String password;

    // Liefert den eingegebenen Vornamen zurück.
    public String getFirstname() {
        return firstname;
    }

    // Übernimmt den eingegebenen Vornamen.
    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    // Liefert den eingegebenen Nachnamen zurück.
    public String getLastname() {
        return lastname;
    }

    // Übernimmt den eingegebenen Nachnamen.
    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    // Liefert die eingegebene E-Mail-Adresse zurück.
    public String getEmail() {
        return email;
    }

    // Übernimmt die eingegebene E-Mail-Adresse.
    public void setEmail(String email) {
        this.email = email;
    }

    // Liefert das eingegebene Passwort zurück.
    public String getPassword() {
        return password;
    }

    // Übernimmt das eingegebene Passwort für die Registrierung.
    public void setPassword(String password) {
        this.password = password;
    }
}
