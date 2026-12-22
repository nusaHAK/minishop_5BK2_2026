package at.hakspittal.minishop.controller;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import at.hakspittal.minishop.service.OrderService;
import at.hakspittal.minishop.service.PdfService;

@Controller
public class AdminOrderController {
    private final OrderService orderService;
    private final PdfService pdfService;

    public AdminOrderController(OrderService orderService, PdfService pdfService) {
        this.orderService = orderService;
        this.pdfService = pdfService;
    }

    @GetMapping({"/admin/orders", "/admin/orders/"})
    public String showOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "admin/admin_orders";
    }

    @GetMapping("/admin/orders/{id}")
    public String showOrderDetails(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("order", orderService.getAdminOrder(id));
        return "admin/admin_order_details";
    }

    @GetMapping("/admin/orders/{id}/invoice")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Integer id) throws IOException {
        return pdfService.downloadInvoice(orderService.getAdminOrder(id));
    }
}
