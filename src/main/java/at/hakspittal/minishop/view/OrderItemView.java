package at.hakspittal.minishop.view;

import java.math.BigDecimal;

public class OrderItemView {

    private final String name;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal lineTotal;

    // Erstellt eine unveränderliche Ansicht einer Bestellposition.
    public OrderItemView(String name, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }

    // Liefert den Produktnamen der Bestellposition zurück.
    public String getName() {
        return name;
    }

    // Liefert die bestellte Menge zurück.
    public int getQuantity() {
        return quantity;
    }

    // Liefert den gespeicherten Stückpreis zurück.
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    // Liefert den Gesamtpreis der Bestellposition zurück.
    public BigDecimal getLineTotal() {
        return lineTotal;
    }
}
