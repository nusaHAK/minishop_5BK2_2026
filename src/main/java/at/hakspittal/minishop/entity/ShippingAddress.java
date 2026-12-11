package at.hakspittal.minishop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "shipping_addresses")
public class ShippingAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "addressId")
    private Integer addressId;

    @Column(name = "recipientName", nullable = false, length = 201)
    private String recipientName;

    @Column(name = "street", nullable = false, length = 150)
    private String street;

    @Column(name = "houseNumber", nullable = false, length = 20)
    private String houseNumber;

    @Column(name = "zipCode", nullable = false, length = 20)
    private String zipCode;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "country", nullable = false, length = 100)
    private String country;

    // Stellt den parameterlosen Konstruktor für JPA bereit.
    public ShippingAddress() {
    }

    // Liefert die Datenbank-ID der Lieferadresse zurück.
    public Integer getAddressId() {
        return addressId;
    }

    // Liefert den gespeicherten Empfängernamen zurück.
    public String getRecipientName() {
        return recipientName;
    }

    // Speichert den Empfängernamen der Lieferadresse.
    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    // Liefert den Straßennamen zurück.
    public String getStreet() {
        return street;
    }

    // Speichert den Straßennamen.
    public void setStreet(String street) {
        this.street = street;
    }

    // Liefert die Hausnummer zurück.
    public String getHouseNumber() {
        return houseNumber;
    }

    // Speichert die Hausnummer.
    public void setHouseNumber(String houseNumber) {
        this.houseNumber = houseNumber;
    }

    // Liefert die Postleitzahl zurück.
    public String getZipCode() {
        return zipCode;
    }

    // Speichert die Postleitzahl.
    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    // Liefert den Ort zurück.
    public String getCity() {
        return city;
    }

    // Speichert den Ort.
    public void setCity(String city) {
        this.city = city;
    }

    // Liefert das Land zurück.
    public String getCountry() {
        return country;
    }

    // Speichert das Land.
    public void setCountry(String country) {
        this.country = country;
    }
}
