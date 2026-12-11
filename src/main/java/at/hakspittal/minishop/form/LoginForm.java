package at.hakspittal.minishop.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LoginForm {

    @NotBlank
    @Email
    @Size(max = 191)
    private String email;

    @NotBlank
    @Size(max = 128)
    private String password;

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

    // Übernimmt das eingegebene Passwort für die Anmeldung.
    public void setPassword(String password) {
        this.password = password;
    }
}
