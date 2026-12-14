package at.hakspittal.minishop.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import at.hakspittal.minishop.service.OrderService;

@Controller
public class AdminOrderController {
    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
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
}
