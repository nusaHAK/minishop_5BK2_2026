package at.hakspittal.minishop.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import at.hakspittal.minishop.repository.ProductRepository;
import at.hakspittal.minishop.service.CartService;
import at.hakspittal.minishop.entity.ShoppingCart;
import at.hakspittal.minishop.view.CartItemView;
import jakarta.servlet.http.HttpSession;

@Controller
public class ShopController {

    private final ProductRepository productRepository;
    private final CartService cartService;

    public ShopController(ProductRepository productRepository, CartService cartService) {
        this.productRepository = productRepository;
        this.cartService = cartService;
    }

    // Zeigt die verfügbaren Produkte im Shop an.
    @GetMapping("/shop")
    public String showProducts(Model model) {
        model.addAttribute("products", productRepository.findAll());
        return "shop/shop_list";
    }

    @GetMapping("/shop/{id}")
    public String showProduct(@PathVariable Integer id, Model model) {
        model.addAttribute("product", productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produkt nicht gefunden.")));
        return "shop/shop_detail";
    }

    // Legt das Produkt in den Warenkorb und öffnet anschließend den Warenkorb.
    @PostMapping("/cart/add/{productId}")
    public String addProduct(@PathVariable Integer productId, HttpSession session, RedirectAttributes redirect) {
        try {
            cartService.addProduct(session, productId);
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/cart";
    }

    // Lädt die Positionen und Summe des Sitzungskorbs für die Warenkorbseite.
    @GetMapping("/cart")
    public String showCart(Model model, HttpSession session) {
        ShoppingCart cart = cartService.getCart(session);
        List<CartItemView> items = cartService.getItems(cart);
        model.addAttribute("cartItems", items);
        model.addAttribute("cartTotal", cartService.getTotal(items));
        return "shop/cart";
    }

    // Entfernt das Produkt aus dem Warenkorb.
    @PostMapping("/cart/remove/{productId}")
    public String removeProduct(@PathVariable Integer productId, HttpSession session) {
        cartService.removeProduct(session, productId);
        return "redirect:/cart";
    }
}
