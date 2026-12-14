package at.hakspittal.minishop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "firstname", nullable = false, length = 100)
    private String firstname;

    @Column(name = "lastname", nullable = false, length = 100)
    private String lastname;

    @Column(name = "gender", length = 20)
    private String gender;

    @Column(name = "email", nullable = false, unique = true, length = 191)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 50)
    private Role role;

    @Column(name = "passwordHash", nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(nullable = false, unique = true, length = 191)
    private String username;

    // Stellt den parameterlosen Konstruktor für JPA bereit.
    public User() {
    }

    // Liefert die Datenbank-ID des Benutzers zurück.
    public Integer getId() {
        return id;
    }

    // Liefert den Vornamen des Benutzers zurück.
    public String getFirstname() {
        return firstname;
    }

    // Speichert den Vornamen des Benutzers.
    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    // Liefert den Nachnamen des Benutzers zurück.
    public String getLastname() {
        return lastname;
    }

    // Speichert den Nachnamen des Benutzers.
    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    // Liefert das Geschlecht des Benutzers zurück, falls hinterlegt.
    public String getGender() {
        return gender;
    }

    // Speichert das Geschlecht des Benutzers.
    public void setGender(String gender) {
        this.gender = gender;
    }

    // Liefert die E-Mail-Adresse des Benutzers zurück.
    public String getEmail() {
        return email;
    }

    // Speichert die E-Mail-Adresse des Benutzers.
    public void setEmail(String email) {
        this.email = email;
    }

    // Liefert die Benutzerrolle zurück.
    public Role getRole() {
        return role;
    }

    // Speichert die Benutzerrolle.
    public void setRole(Role role) {
        this.role = role;
    }

    // Liefert den gespeicherten Passwort-Hash zurück.
    public String getPasswordHash() {
        return passwordHash;
    }

    // Speichert den gehashten Passwortwert.
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
