package at.hakspittal.minishop.view;

import java.math.BigDecimal;

public class CartItemView {

    private final Integer productId;
    private final String name;
    private final String brand;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal lineTotal;

    // Erstellt eine unveränderliche Warenkorbansicht mit Produktdaten und berechneten Beträgen.
    public CartItemView(Integer productId, String name, String brand, int quantity,
            BigDecimal unitPrice, BigDecimal lineTotal) {
        this.productId = productId;
        this.name = name;
        this.brand = brand;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }

    // Liefert die Produkt-ID für die Warenkorbzeile zurück.
    public Integer getProductId() {
        return productId;
    }

    // Liefert den Produktnamen für die Warenkorbzeile zurück.
    public String getName() {
        return name;
    }

    // Liefert die Marke für die Warenkorbzeile zurück.
    public String getBrand() {
        return brand;
    }

    // Liefert die ausgewählte Produktmenge zurück.
    public int getQuantity() {
        return quantity;
    }

    // Liefert den Preis pro Stück zurück.
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    // Liefert den Gesamtpreis dieser Warenkorbzeile zurück.
    public BigDecimal getLineTotal() {
        return lineTotal;
    }
}
