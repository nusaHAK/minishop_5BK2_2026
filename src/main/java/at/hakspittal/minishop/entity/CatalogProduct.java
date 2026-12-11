package at.hakspittal.minishop.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class CatalogProduct {

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "brand", length = 100)
    private String brand;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "madeIn", length = 100)
    private String madeIn;

    // Stellt den parameterlosen Konstruktor für JPA bereit.
    public CatalogProduct() {
    }

    // Liefert die Produkt-ID zurück.
    public Integer getId() {
        return id;
    }

    // Liefert den Produktnamen zurück.
    public String getName() {
        return name;
    }

    // Liefert die Marke des Produkts zurück.
    public String getBrand() {
        return brand;
    }

    // Liefert den Produktpreis zurück.
    public BigDecimal getPrice() {
        return price;
    }
}
