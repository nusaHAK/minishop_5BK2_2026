package at.hakspittal.minishop.service;

import java.math.BigDecimal;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.StripeClient;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import at.hakspittal.minishop.entity.Order;
import at.hakspittal.minishop.entity.StripeCheckout;
import at.hakspittal.minishop.repository.OrderRepository;
import at.hakspittal.minishop.repository.StripeCheckoutRepository;

@Service
public class PaymentService {

    private final OrderRepository orders;
    private final OrderService orderService;
    private final StripeCheckoutRepository checkouts;
    private final StripeClient stripe;
    private final String webhookSecret;
    private final String baseUrl;
    private final ObjectMapper json;

    public PaymentService(OrderRepository orders, OrderService orderService, StripeCheckoutRepository checkouts,
            @Value("${minishop.stripe.key}") String key,
            @Value("${minishop.stripe.webhook-secret}") String webhookSecret,
            @Value("${minishop.base-url}") String baseUrl, ObjectMapper json) {
        this.orders = orders;
        this.orderService = orderService;
        this.checkouts = checkouts;
        // Der Schlüssel kommt aus der lokalen Konfiguration. Der MiniShop akzeptiert Testschlüssel.
        if (!key.isBlank() && !key.startsWith("sk_test_") && !key.startsWith("rk_test_")) {
            throw new IllegalArgumentException("MiniShop benötigt einen Stripe-Testschlüssel.");
        }
        stripe = key.isBlank() ? null : new StripeClient(key);
        this.webhookSecret = webhookSecret;
        this.baseUrl = baseUrl;
        this.json = json;
    }

    public boolean isStripeEnabled() {
        return stripe != null && webhookSecret.startsWith("whsec_");
    }

    // JPA speichert die Statusänderung beim Abschluss der Transaktion.
    @Transactional
    public void payDummy(Integer orderId, Integer customerId) {
        Order order = findCustomerOrder(orderId, customerId);
        // Nur eine offene Bestellung wird als simuliert bezahlt markiert. Ein zweiter Klick ändert sie nicht.
        if ("pending".equals(order.getPayment())) {
            order.setPayment("dummy_paid");
        }
    }

    @Transactional(rollbackFor = StripeException.class)
    public String startStripe(Integer orderId, Integer customerId) throws StripeException {
        Order order = findCustomerOrder(orderId, customerId);
        if (!isStripeEnabled()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Stripe-Sandbox ist nicht eingerichtet.");
        }
        if ("stripe_paid".equals(order.getPayment()) || "dummy_paid".equals(order.getPayment())) {
            return null;
        }

        // Einen bereits geöffneten Checkout können wir mit seiner gespeicherten Session-ID fortsetzen.
        String previousId = "first";
        StripeCheckout previous = checkouts.findById(orderId).orElse(null);
        if (previous != null) {
            previousId = previous.getSessionId();
            Session existing = stripe.v1().checkout().sessions().retrieve(previousId);
            if ("open".equals(existing.getStatus())) {
                return existing.getUrl();
            }
            if ("paid".equals(existing.getPaymentStatus())
                    || (!"expired".equals(existing.getStatus()) && !"stripe_failed".equals(order.getPayment()))) {
                return null;
            }
        }

        long amount = amountInCents(orderId, customerId);
        // Stripes Mindestbetrag für EUR und Höchstbetrag für Kartenzahlungen.
        if (amount < 50 || amount > 99_999_999) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Für diese Bestellsumme ist im Shop nur die Simulation verfügbar.");
        }
        String confirmation = baseUrl + "/order/confirmation?orderId=" + orderId;
        // Mit diesen Daten erstellt das Stripe-SDK die Checkout-Seite für genau diese Bestellung.
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setClientReferenceId(orderId.toString())
                .setIntegrationIdentifier("minishop-team6-qzmvrxht")
                .setAdaptivePricing(SessionCreateParams.AdaptivePricing.builder().setEnabled(false).build())
                .setSuccessUrl(confirmation + "&stripe=returned")
                .setCancelUrl(confirmation + "&stripe=cancelled")
                .addLineItem(SessionCreateParams.LineItem.builder().setQuantity(1L)
                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency("eur").setUnitAmount(amount)
                                .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                        .setName("MiniShop-Bestellung #" + orderId).build())
                                .build())
                        .build())
                .build();
        // Wiederholte Anfragen für denselben Versuch verwenden denselben Stripe-Schlüssel.
        RequestOptions options = RequestOptions.builder().setIdempotencyKey(
                "minishop-" + orderId + "-" + order.getOrderDate() + "-" + previousId).build();
        Session checkout = stripe.v1().checkout().sessions().create(params, options);
        // Die Session-ID brauchen wir später, um die Stripe-Nachricht der Bestellung zuzuordnen.
        checkouts.save(new StripeCheckout(orderId, checkout.getId()));
        order.setPayment("stripe_pending");
        return checkout.getUrl();
    }

    @Transactional(rollbackFor = StripeException.class)
    public void processStripeEvent(String body, String signature)
            throws StripeException {
        if (!isStripeEnabled()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        Event event;
        JsonNode payload;
        try {
            payload = json.readTree(body);
            if (payload == null || !payload.isObject()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ungültiges Stripe-Ereignis.");
            }
            // Das Stripe-SDK prüft mit dem Signing Secret, ob die Nachricht von Stripe stammt.
            event = Webhook.constructEvent(body, signature, webhookSecret);
        } catch (SignatureVerificationException | JsonProcessingException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ungültiger Stripe-Webhook.");
        }
        if (!Boolean.FALSE.equals(event.getLivemode())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        String type = event.getType();
        if (!"checkout.session.completed".equals(type)
                && !"checkout.session.async_payment_succeeded".equals(type)
                && !"checkout.session.async_payment_failed".equals(type)) {
            return;
        }

        // Nur die ID aus dem signierten Ereignis lesen, dann den aktuellen Status bei Stripe abrufen.
        String sessionId = payload.path("data").path("object").path("id").asText();
        if (!sessionId.startsWith("cs_test_")) {
            return;
        }
        Session checkout = stripe.v1().checkout().sessions().retrieve(sessionId);
        String reference = checkout.getClientReferenceId();
        if (reference == null || !reference.matches("[1-9][0-9]{0,9}")) {
            return;
        }
        Integer orderId;
        try {
            orderId = Integer.valueOf(reference);
        } catch (NumberFormatException exception) {
            return;
        }
        Order order = orders.findForPayment(orderId).orElse(null);
        // Die Bestellnummer und die gespeicherte Checkout-Session müssen zusammenpassen.
        StripeCheckout saved = checkouts.findById(orderId).orElse(null);
        if (order == null || saved == null || !sessionId.equals(saved.getSessionId())
                || !("stripe_pending".equals(order.getPayment()) || "stripe_failed".equals(order.getPayment()))) {
            return;
        }
        // Wir vergleichen Testmodus, Währung und Betrag mit den Daten des Shops.
        if (!Boolean.FALSE.equals(checkout.getLivemode()) || !"payment".equals(checkout.getMode())
                || !"eur".equals(checkout.getCurrency()) || !"complete".equals(checkout.getStatus())
                || !Long.valueOf(amountInCents(orderId, order.getCustomer().getId())).equals(checkout.getAmountTotal())) {
            return;
        }
        // Die Bestätigungsseite liest danach diesen Status aus der Datenbank.
        if ("paid".equals(checkout.getPaymentStatus())) {
            order.setPayment("stripe_paid");
        } else if ("checkout.session.async_payment_failed".equals(type)) {
            order.setPayment("stripe_failed");
        }
    }

    // Die Bestellnummer allein reicht nicht. Die Bestellung muss zum angemeldeten Kunden gehören.
    private Order findCustomerOrder(Integer orderId, Integer customerId) {
        Order order = orders.findForPayment(orderId).orElse(null);
        if (order == null || !customerId.equals(order.getCustomer().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bestellung nicht gefunden.");
        }
        return order;
    }

    private long amountInCents(Integer orderId, Integer customerId) {
        String total = orderService.getConfirmation(orderId, customerId).getTotal();
        // Stripe erwartet Cent. Aus der gespeicherten Summe 15,00 EUR wird damit 1500.
        return new BigDecimal(total).movePointRight(2).longValueExact();
    }
}
