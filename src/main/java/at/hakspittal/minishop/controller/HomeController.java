package at.hakspittal.minishop.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;

@Controller
// Liefert die öffentliche Startseite.
public class HomeController {

    @GetMapping("/")
    public String showHomePage(Model model, Principal principal, HttpServletRequest request) {
        model.addAttribute("signedIn", principal != null);
        model.addAttribute("admin", request.isUserInRole("ADMIN"));
        return "home/index";
    }
}
