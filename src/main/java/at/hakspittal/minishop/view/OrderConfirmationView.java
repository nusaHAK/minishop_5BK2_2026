package at.hakspittal.minishop.view;

import java.time.LocalDateTime;
import java.util.List;

public class OrderConfirmationView {

    private final Integer orderId;
    private final LocalDateTime orderDate;
    private final String recipientName;
    private final String address;
    private final List<OrderItemView> items;
    private final String total;
    private final String payment;

    // Erstellt die unveränderlichen Daten für die Bestellbestätigungsseite.
    public OrderConfirmationView(Integer orderId, LocalDateTime orderDate, String recipientName,
            String address, List<OrderItemView> items, String total) {
        this(orderId, orderDate, recipientName, address, items, total, "pending");
    }

    public OrderConfirmationView(Integer orderId, LocalDateTime orderDate, String recipientName,
            String address, List<OrderItemView> items, String total, String payment) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.recipientName = recipientName;
        this.address = address;
        this.items = items;
        this.total = total;
        this.payment = payment;
    }

    // Liefert die Bestell-ID zurück.
    public Integer getOrderId() {
        return orderId;
    }

    // Liefert Datum und Uhrzeit der Bestellung zurück.
    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    // Liefert den Empfängernamen der Bestellung zurück.
    public String getRecipientName() {
        return recipientName;
    }

    // Liefert die formatierte Lieferadresse zurück.
    public String getAddress() {
        return address;
    }

    // Liefert alle Bestellpositionen der Bestätigung zurück.
    public List<OrderItemView> getItems() {
        return items;
    }

    // Liefert den formatierten Gesamtbetrag der Bestellung zurück.
    public String getPayment() {
        return payment;
    }

    public String getTotal() {
        return total;
    }
}
