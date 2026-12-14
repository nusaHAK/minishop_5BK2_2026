package at.hakspittal.minishop.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "orderId")
    private Integer orderId;

    @Column(name = "orderDate", nullable = false)
    private LocalDateTime orderDate;

    @Column(name = "payment", nullable = false, length = 50)
    private String payment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userId", nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "addressId", nullable = false)
    private ShippingAddress shippingAddress;

    // Stellt den parameterlosen Konstruktor für JPA bereit.
    public Order() {
    }

    // Liefert die Bestell-ID zurück.
    public Integer getOrderId() {
        return orderId;
    }

    // Liefert Datum und Uhrzeit der Bestellung zurück.
    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    // Speichert Datum und Uhrzeit der Bestellung.
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    // Liefert den Zahlungsstatus der Bestellung zurück.
    public String getPayment() {
        return payment;
    }

    // Speichert den Zahlungsstatus der Bestellung.
    public void setPayment(String payment) {
        this.payment = payment;
    }

    // Liefert den Kunden zurück, dem die Bestellung gehört.
    public User getCustomer() {
        return customer;
    }

    // Verknüpft die Bestellung mit ihrem Kunden.
    public void setCustomer(User customer) {
        this.customer = customer;
    }

    // Liefert die zugehörige Lieferadresse zurück.
    public ShippingAddress getShippingAddress() {
        return shippingAddress;
    }

    // Verknüpft die Bestellung mit ihrer Lieferadresse.
    public void setShippingAddress(ShippingAddress shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
}
