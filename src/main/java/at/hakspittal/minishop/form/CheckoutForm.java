package at.hakspittal.minishop.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CheckoutForm {

    @NotBlank
    @Size(max = 201)
    private String recipientName;

    @NotBlank
    @Size(max = 150)
    private String street;

    @NotBlank
    @Size(max = 20)
    private String houseNumber;

    @NotBlank
    @Size(max = 20)
    private String zipCode;

    @NotBlank
    @Size(max = 100)
    private String city;

    @NotBlank
    @Size(max = 100)
    private String country;

    // Liefert den Namen des Empfängers aus dem Formular zurück.
    public String getRecipientName() {
        return recipientName;
    }

    // Übernimmt den Empfängernamen aus dem Formular.
    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    // Liefert den Straßennamen aus dem Formular zurück.
    public String getStreet() {
        return street;
    }

    // Übernimmt den Straßennamen aus dem Formular.
    public void setStreet(String street) {
        this.street = street;
    }

    // Liefert die Hausnummer aus dem Formular zurück.
    public String getHouseNumber() {
        return houseNumber;
    }

    // Übernimmt die Hausnummer aus dem Formular.
    public void setHouseNumber(String houseNumber) {
        this.houseNumber = houseNumber;
    }

    // Liefert die Postleitzahl aus dem Formular zurück.
    public String getZipCode() {
        return zipCode;
    }

    // Übernimmt die Postleitzahl aus dem Formular.
    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    // Liefert den Ort aus dem Formular zurück.
    public String getCity() {
        return city;
    }

    // Übernimmt den Ort aus dem Formular.
    public void setCity(String city) {
        this.city = city;
    }

    // Liefert das Land aus dem Formular zurück.
    public String getCountry() {
        return country;
    }

    // Übernimmt das Land aus dem Formular.
    public void setCountry(String country) {
        this.country = country;
    }
}
