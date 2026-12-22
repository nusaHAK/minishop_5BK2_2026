package at.hakspittal.minishop.controller;

import java.io.IOException;
import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import at.hakspittal.minishop.entity.ShoppingCart;
import at.hakspittal.minishop.entity.User;
import at.hakspittal.minishop.form.CheckoutForm;
import at.hakspittal.minishop.repository.UserRepository;
import at.hakspittal.minishop.service.CartService;
import at.hakspittal.minishop.service.OrderService;
import at.hakspittal.minishop.service.PdfService;
import at.hakspittal.minishop.service.PaymentService;
import at.hakspittal.minishop.view.CartItemView;
import at.hakspittal.minishop.view.OrderConfirmationView;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/order")
public class OrderController {

    private final UserRepository userRepository;
    private final CartService cartService;
    private final OrderService orderService;
    private final PdfService pdfService;
    private final PaymentService paymentService;

    public OrderController(UserRepository userRepository, CartService cartService, OrderService orderService,
            PdfService pdfService, PaymentService paymentService) {
        this.userRepository = userRepository;
        this.cartService = cartService;
        this.orderService = orderService;
        this.pdfService = pdfService;
        this.paymentService = paymentService;
    }

    // Erstellt das Bestellformular und trägt den Namen des angemeldeten Kunden vorab ein.
    @GetMapping("/new")
    public String showOrderForm(Model model, HttpSession session, Principal principal) {
        User customer = getCustomer(principal);
        CheckoutForm form = new CheckoutForm();
        form.setRecipientName(customer.getFirstname() + " " + customer.getLastname());
        addFormData(model, form, session);
        return "order/order_form";
    }

    // Validiert das Bestellformular und speichert Bestellung und Positionen für den angemeldeten Kunden.
    @PostMapping("/new")
    public String submitOrder(@Valid @ModelAttribute("checkoutForm") CheckoutForm form,
            BindingResult result, Model model, HttpSession session, Principal principal) {
        ShoppingCart cart = cartService.getCart(session);
        if (cartService.getItems(cart).isEmpty()) {
            result.reject("cart.empty", "Der Warenkorb ist leer. Bitte zuerst Produkte auswählen.");
        }
        if (result.hasErrors()) {
            addFormData(model, form, session);
            return "order/order_form";
        }

        User customer = getCustomer(principal);
        Integer orderId;
        try {
            orderId = orderService.placeOrder(customer.getId(), form, cart.getQuantities());
        } catch (IllegalArgumentException | IllegalStateException exception) {
            result.reject("order.invalid", exception.getMessage());
            addFormData(model, form, session);
            return "order/order_form";
        }
        cartService.clear(session);
        return "redirect:/order/confirmation?orderId=" + orderId;
    }

    // Lädt die Bestellbestätigung und prüft, ob die Bestellung dem angemeldeten Kunden gehört.
    @GetMapping("/confirmation")
    public String showConfirmation(@RequestParam Integer orderId, Model model, Principal principal) {
        User customer = getCustomer(principal);
        OrderConfirmationView confirmation = orderService.getConfirmation(orderId, customer.getId());
        model.addAttribute("confirmation", confirmation);
        // Der View zeigt den Stripe-Button nur bei eingerichteter Sandbox.
        model.addAttribute("stripeEnabled", paymentService.isStripeEnabled());
        return "order/order_confirm";
    }

    @GetMapping("/history")
    public String showOrders(Model model, Principal principal) {
        model.addAttribute("orders", orderService.getCustomerOrders(getCustomer(principal).getId()));
        return "order/order_history";
    }

    // Füllt das Formular mit Warenkorbpositionen und Gesamtsumme.
    private void addFormData(Model model, CheckoutForm form, HttpSession session) {
        ShoppingCart cart = cartService.getCart(session);
        List<CartItemView> items = cartService.getItems(cart);
        model.addAttribute("checkoutForm", form);
        model.addAttribute("cartItems", items);
        model.addAttribute("cartTotal", cartService.getTotal(items));
    }

    private User getCustomer(Principal principal) {
        return userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Konto nicht gefunden."));
    }

    @GetMapping("/{id}/invoice")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Integer id, Principal principal) throws IOException {
        return pdfService.downloadInvoice(orderService.getConfirmation(id, getCustomer(principal).getId()));
    }
}
