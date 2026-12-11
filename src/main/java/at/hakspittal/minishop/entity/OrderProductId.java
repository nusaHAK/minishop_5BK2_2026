package at.hakspittal.minishop.entity;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class OrderProductId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "orderId")
    private Integer orderId;

    @Column(name = "productId")
    private Integer productId;

    // Stellt den parameterlosen Konstruktor für JPA bereit.
    public OrderProductId() {
    }

    // Erstellt den zusammengesetzten Schlüssel aus Bestell- und Produkt-ID.
    public OrderProductId(Integer orderId, Integer productId) {
        this.orderId = orderId;
        this.productId = productId;
    }

    // Liefert die Bestell-ID des zusammengesetzten Schlüssels zurück.
    public Integer getOrderId() {
        return orderId;
    }

    // Liefert die Produkt-ID des zusammengesetzten Schlüssels zurück.
    public Integer getProductId() {
        return productId;
    }

    // Vergleicht beide IDs, um Schlüssel mit gleichem Inhalt als gleich zu erkennen.
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof OrderProductId)) {
            return false;
        }
        OrderProductId that = (OrderProductId) other;
        return Objects.equals(orderId, that.orderId)
                && Objects.equals(productId, that.productId);
    }

    // Erzeugt einen Hashwert aus beiden IDs für Hash-basierte Sammlungen.
    @Override
    public int hashCode() {
        return Objects.hash(orderId, productId);
    }
}
