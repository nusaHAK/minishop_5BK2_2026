package at.hakspittal.minishop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import at.hakspittal.minishop.service.OrderService;

// Controller für die Bestellverwaltung im Adminbereich.
@Controller
public class AdminOrderController {

    // Bestell-Service für den Zugriff auf die Bestellungen.
    private final OrderService orderService;

    // Übergibt den bestehenden Bestell-Service an den Controller.
    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Wird beim Aufruf der URL /admin/orders ausgeführt.
    @GetMapping("/admin/orders")
    public String showOrders(Model model) {

        // Lädt alle Bestellungen und übergibt sie an die HTML-Seite.
        model.addAttribute("orders", orderService.getAllOrders());

        // Gibt den Pfad zur HTML-Vorlage der Bestellübersicht zurück.
        return "admin/admin_orders";
    }

    // Wird beim Aufruf der Detailansicht einer Bestellung ausgeführt.
    @GetMapping("/admin/orders/{id}")
    public String showOrderDetails(@PathVariable("id") Integer id, Model model) {

        // Lädt die ausgewählte Bestellung anhand ihrer Bestellnummer
        // und übergibt die Bestelldaten an die HTML-Seite.
        model.addAttribute("order", orderService.getAdminOrder(id));

        // Gibt den Pfad zur HTML-Vorlage der Detailansicht zurück.
        return "admin/admin_order_details";
    }
}