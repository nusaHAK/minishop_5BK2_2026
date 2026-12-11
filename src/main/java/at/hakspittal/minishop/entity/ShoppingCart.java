package at.hakspittal.minishop.entity;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ShoppingCart {

    private final Map<Integer, Integer> quantities = new LinkedHashMap<>();

    // Liefert eine nicht veränderbare Sicht auf alle Produktmengen zurück.
    public Map<Integer, Integer> getQuantities() {
        return Collections.unmodifiableMap(quantities);
    }

    // Liefert die Menge eines Produkts oder 0, wenn es nicht im Warenkorb liegt.
    public int getQuantity(Integer productId) {
        return quantities.getOrDefault(productId, 0);
    }

    // Erhöht die Produktmenge um eins und begrenzt sie auf höchstens 99 Stück.
    public void addOne(Integer productId) {
        int currentQuantity = getQuantity(productId);
        if (currentQuantity >= 99) {
            throw new IllegalArgumentException("Pro Produkt sind höchstens 99 Stück möglich.");
        }
        quantities.put(productId, currentQuantity + 1);
    }

    // Entfernt die Produkt-ID samt Menge aus dem Warenkorb.
    public void remove(Integer productId) {
        quantities.remove(productId);
    }

    // Entfernt alle Produkte und Mengen aus dem Warenkorb.
    public void clear() {
        quantities.clear();
    }
}
