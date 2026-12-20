package at.hakspittal.minishop.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import at.hakspittal.minishop.entity.Product;
import at.hakspittal.minishop.entity.ShoppingCart;
import at.hakspittal.minishop.repository.ProductRepository;
import at.hakspittal.minishop.view.CartItemView;
import jakarta.servlet.http.HttpSession;

@Service
public class CartService {

    private static final String CART_SESSION_KEY = "shoppingCart";
    private final ProductRepository productRepository;

    // Erstellt den Warenkorb-Service und speichert das Produkt-Repository.
    public CartService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Liefert den Sitzungskorb oder erstellt ihn, falls noch keiner vorhanden ist.
    public ShoppingCart getCart(HttpSession session) {
        Object storedCart = session.getAttribute(CART_SESSION_KEY);
        if (storedCart instanceof ShoppingCart) {
            return (ShoppingCart) storedCart;
        }

        ShoppingCart cart = new ShoppingCart();
        session.setAttribute(CART_SESSION_KEY, cart);
        return cart;
    }

    // Prüft, ob das Produkt existiert, und erhöht dann seine Warenkorbmenge.
    public void addProduct(HttpSession session, Integer productId) {
        if (!productRepository.existsById(productId)) {
            throw new IllegalArgumentException("Das ausgewählte Produkt existiert nicht.");
        }
        getCart(session).addOne(productId);
    }

    // Entfernt das Produkt vollständig aus dem Sitzungskorb.
    public void removeProduct(HttpSession session, Integer productId) {
        getCart(session).remove(productId);
    }

    // Lädt Warenkorbprodukte aus der Datenbank und berechnet die Zeilensummen.
    public List<CartItemView> getItems(ShoppingCart cart) {
        List<CartItemView> items = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : new LinkedHashMap<>(cart.getQuantities()).entrySet()) {
            Product product = productRepository.findById(entry.getKey()).orElse(null);
            if (product == null) {
                cart.remove(entry.getKey());
                continue;
            }
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(entry.getValue()));
            items.add(new CartItemView(product.getId(), product.getName(), product.getBrand(),
                    entry.getValue(), product.getPrice(), lineTotal));
        }
        return items;
    }

    // Addiert die Zeilensummen aller Warenkorbpositionen.
    public BigDecimal getTotal(List<CartItemView> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItemView item : items) {
            total = total.add(item.getLineTotal());
        }
        return total;
    }

    // Leert den Warenkorb der aktuellen Sitzung.
    public void clear(HttpSession session) {
        getCart(session).clear();
    }
}
