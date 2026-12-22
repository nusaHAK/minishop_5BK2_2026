package at.hakspittal.minishop.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Verwendet die vorhandene Tabelle mit DECIMAL(10,2)-Preisen.
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "{NotBlank.product.name}")
    @Size(min = 2, max = 150, message = "{Size.product.name}")
    @Column(nullable = false, length = 150)
    private String name;

    @Size(max = 100, message = "{Size.product.brand}")
    @Column(length = 100)
    private String brand;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @DecimalMin(value = "0.01", message = "{DecimalMin.product.price}")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Size(max = 100, message = "{Size.product.madeIn}")
    @Column(name = "madeIn", length = 100)
    private String madeIn;

    public Product() {
    }

    public Product(Integer id, String name, String brand, BigDecimal price, String madeIn) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.price = price;
        this.madeIn = madeIn;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getMadeIn() {
        return madeIn;
    }

    public void setMadeIn(String madeIn) {
        this.madeIn = madeIn;
    }
}
