package at.hakspittal.minishop.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import at.hakspittal.minishop.entity.ShoppingCart;
import at.hakspittal.minishop.entity.User;
import at.hakspittal.minishop.form.CheckoutForm;
import at.hakspittal.minishop.service.AuthService;
import at.hakspittal.minishop.service.CartService;
import at.hakspittal.minishop.service.CsrfTokenService;
import at.hakspittal.minishop.service.OrderService;
import at.hakspittal.minishop.view.CartItemView;
import at.hakspittal.minishop.view.OrderConfirmationView;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/order")
public class OrderController {

    private final AuthService authService;
    private final CartService cartService;
    private final CsrfTokenService csrfTokenService;
    private final OrderService orderService;

    // Erstellt den Bestell-Controller mit Authentifizierungs-, Warenkorb-, Token- und Bestell-Service.
    public OrderController(AuthService authService, CartService cartService,
            CsrfTokenService csrfTokenService, OrderService orderService) {
        this.authService = authService;
        this.cartService = cartService;
        this.csrfTokenService = csrfTokenService;
        this.orderService = orderService;
    }

    // Erstellt das Bestellformular und trägt den Namen des angemeldeten Kunden vorab ein.
    @GetMapping("/new")
    public String showOrderForm(Model model, HttpSession session) {
        User customer = authService.getAuthenticatedUser(session);
        CheckoutForm form = new CheckoutForm();
        form.setRecipientName(customer.getFirstname() + " " + customer.getLastname());
        addFormData(model, form, session);
        return "order/order_form";
    }

    // Validiert das Bestellformular und speichert Bestellung und Positionen für den angemeldeten Kunden.
    @PostMapping("/new")
    public String submitOrder(@Valid @ModelAttribute("checkoutForm") CheckoutForm form,
            BindingResult result, @RequestParam String csrfToken, Model model, HttpSession session) {
        requireValidToken(session, csrfToken);
        ShoppingCart cart = cartService.getCart(session);
        if (cart.getQuantities().isEmpty()) {
            result.reject("cart.empty", "Der Warenkorb ist leer. Bitte zuerst Produkte auswählen.");
        }
        if (result.hasErrors()) {
            addFormData(model, form, session);
            return "order/order_form";
        }

        User customer = authService.getAuthenticatedUser(session);
        Integer orderId = orderService.placeOrder(customer.getId(), form, cart.getQuantities());
        cartService.clear(session);
        return "redirect:/order/confirmation?orderId=" + orderId;
    }

    // Lädt die Bestellbestätigung und prüft, ob die Bestellung dem angemeldeten Kunden gehört.
    @GetMapping("/confirmation")
    public String showConfirmation(@RequestParam Integer orderId, Model model, HttpSession session) {
        User customer = authService.getAuthenticatedUser(session);
        OrderConfirmationView confirmation = orderService.getConfirmation(orderId, customer.getId());
        model.addAttribute("confirmation", confirmation);
        return "order/order_confirm";
    }

    // Füllt das Formular mit Warenkorbpositionen, Gesamtsumme und CSRF-Token.
    private void addFormData(Model model, CheckoutForm form, HttpSession session) {
        ShoppingCart cart = cartService.getCart(session);
        List<CartItemView> items = cartService.getItems(cart);
        model.addAttribute("checkoutForm", form);
        model.addAttribute("cartItems", items);
        model.addAttribute("cartTotal", cartService.getTotal(items));
        model.addAttribute("csrfToken", csrfTokenService.getToken(session));
    }

    // Bricht die Anfrage ab, wenn das übermittelte CSRF-Token ungültig ist.
    private void requireValidToken(HttpSession session, String csrfToken) {
        if (!csrfTokenService.isValid(session, csrfToken)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Das Formular ist abgelaufen. Bitte erneut laden.");
        }
    }
}
