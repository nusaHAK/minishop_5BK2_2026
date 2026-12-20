package at.hakspittal.minishop.controller;

import java.security.Principal;

import com.stripe.exception.StripeException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import at.hakspittal.minishop.service.PaymentService;
import at.hakspittal.minishop.service.UserService;

@Controller
public class PaymentController {

    private final PaymentService payments;
    private final UserService users;

    public PaymentController(PaymentService payments, UserService users) {
        this.payments = payments;
        this.users = users;
    }

    // Der Button schickt die Bestellnummer im Pfad. Principal liefert den angemeldeten Kunden.
    @PostMapping("/order/{id}/payment/dummy")
    public String payDummy(@PathVariable Integer id, Principal principal) {
        payments.payDummy(id, customerId(principal));
        return "redirect:/order/confirmation?orderId=" + id;
    }

    // Der Service liefert die Adresse des Stripe-Checkout-Formulars für diese Bestellung.
    @PostMapping("/order/{id}/payment/stripe")
    public String openStripeCheckout(@PathVariable Integer id, Principal principal,
            RedirectAttributes redirect) {
        try {
            String checkoutUrl = payments.startStripe(id, customerId(principal));
            if (checkoutUrl != null) {
                return "redirect:" + checkoutUrl;
            }
        } catch (StripeException exception) {
            redirect.addFlashAttribute("paymentError", "Stripe konnte den Checkout gerade nicht öffnen.");
        } catch (ResponseStatusException exception) {
            if (exception.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw exception;
            }
            redirect.addFlashAttribute("paymentError", exception.getReason());
        }
        return "redirect:/order/confirmation?orderId=" + id;
    }

    // Stripe sendet die Testbestätigung direkt an den Shop-Server, auch bei geschlossenem Browser.
    @PostMapping("/stripe/webhook")
    public ResponseEntity<Void> receiveStripeWebhook(@RequestBody String body,
            @RequestHeader("Stripe-Signature") String signature) {
        try {
            payments.processStripeEvent(body, signature);
            return ResponseEntity.ok().build();
        } catch (StripeException exception) {
            // Stripe kann die Nachricht bei einem vorübergehenden Fehler erneut zustellen.
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }

    private Integer customerId(Principal principal) {
        return users.findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED)).getId();
    }
}
