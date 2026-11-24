package at.hakspittal.minishop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
// Liefert die öffentliche Startseite.
public class HomeController {

    // Liefert die Startseitenansicht.
    @GetMapping("/")
    public String showHomePage() {
        return "home/index";
    }
}
