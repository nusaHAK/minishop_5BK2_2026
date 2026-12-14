package at.hakspittal.minishop.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_items")
public class OrderProduct {

    @EmbeddedId
    private OrderProductId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("orderId")
    @JoinColumn(name = "orderId", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("productId")
    @JoinColumn(name = "productId", nullable = false)
    private CatalogProduct product;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "historicalPrice", nullable = false, precision = 10, scale = 2)
    private BigDecimal historicalPrice;

    // Stellt den parameterlosen Konstruktor für JPA bereit.
    public OrderProduct() {
    }

    // Liefert den zusammengesetzten Schlüssel der Bestellposition zurück.
    public OrderProductId getId() {
        return id;
    }

    // Speichert den zusammengesetzten Schlüssel der Bestellposition.
    public void setId(OrderProductId id) {
        this.id = id;
    }

    // Liefert die Bestellung dieser Position zurück.
    public Order getOrder() {
        return order;
    }

    // Verknüpft die Position mit ihrer Bestellung.
    public void setOrder(Order order) {
        this.order = order;
    }

    // Liefert das bestellte Produkt zurück.
    public CatalogProduct getProduct() {
        return product;
    }

    // Verknüpft die Position mit dem bestellten Produkt.
    public void setProduct(CatalogProduct product) {
        this.product = product;
    }

    // Liefert die bestellte Menge zurück.
    public int getQuantity() {
        return quantity;
    }

    // Speichert die bestellte Menge.
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // Liefert den zum Bestellzeitpunkt gespeicherten Stückpreis zurück.
    public BigDecimal getHistoricalPrice() {
        return historicalPrice;
    }

    // Speichert den Stückpreis als unveränderliche Preis-Momentaufnahme.
    public void setHistoricalPrice(BigDecimal historicalPrice) {
        this.historicalPrice = historicalPrice;
    }
}
