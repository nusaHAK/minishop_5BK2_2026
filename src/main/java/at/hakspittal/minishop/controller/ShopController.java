package at.hakspittal.minishop.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import at.hakspittal.minishop.repository.CatalogProductRepository;
import at.hakspittal.minishop.service.CartService;
import at.hakspittal.minishop.service.CsrfTokenService;
import at.hakspittal.minishop.entity.ShoppingCart;
import at.hakspittal.minishop.view.CartItemView;
import jakarta.servlet.http.HttpSession;

@Controller
public class ShopController {

    private final CatalogProductRepository productRepository;
    private final CartService cartService;
    private final CsrfTokenService csrfTokenService;

    // Erstellt den Shop-Controller mit Produkt-, Warenkorb- und CSRF-Service.
    public ShopController(CatalogProductRepository productRepository, CartService cartService,
            CsrfTokenService csrfTokenService) {
        this.productRepository = productRepository;
        this.cartService = cartService;
        this.csrfTokenService = csrfTokenService;
    }

    // Lädt alle Produkte und zeigt sie zusammen mit einem CSRF-Token im Shop an.
    @GetMapping("/shop")
    public String showProducts(Model model, HttpSession session) {
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("csrfToken", csrfTokenService.getToken(session));
        return "shop/shop_list";
    }

    // Prüft das CSRF-Token, legt das Produkt in den Warenkorb und öffnet anschließend den Warenkorb.
    @PostMapping("/cart/add/{productId}")
    public String addProduct(@PathVariable Integer productId, @RequestParam String csrfToken,
            HttpSession session) {
        requireValidToken(session, csrfToken);
        cartService.addProduct(session, productId);
        return "redirect:/cart";
    }

    // Lädt die Positionen und Summe des Sitzungskorbs für die Warenkorbseite.
    @GetMapping("/cart")
    public String showCart(Model model, HttpSession session) {
        ShoppingCart cart = cartService.getCart(session);
        List<CartItemView> items = cartService.getItems(cart);
        model.addAttribute("cartItems", items);
        model.addAttribute("cartTotal", cartService.getTotal(items));
        model.addAttribute("csrfToken", csrfTokenService.getToken(session));
        return "shop/cart";
    }

    // Prüft das CSRF-Token und entfernt das Produkt aus dem Warenkorb.
    @PostMapping("/cart/remove/{productId}")
    public String removeProduct(@PathVariable Integer productId, @RequestParam String csrfToken,
            HttpSession session) {
        requireValidToken(session, csrfToken);
        cartService.removeProduct(session, productId);
        return "redirect:/cart";
    }

    // Bricht die Anfrage ab, wenn das übermittelte CSRF-Token ungültig ist.
    private void requireValidToken(HttpSession session, String csrfToken) {
        if (!csrfTokenService.isValid(session, csrfToken)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Das Formular ist abgelaufen. Bitte erneut laden.");
        }
    }
}
