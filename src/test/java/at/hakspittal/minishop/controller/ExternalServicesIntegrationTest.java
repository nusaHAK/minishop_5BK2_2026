package at.hakspittal.minishop.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.stripe.StripeClient;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.util.UriComponentsBuilder;

import at.hakspittal.minishop.entity.Product;
import at.hakspittal.minishop.entity.User;
import at.hakspittal.minishop.form.CheckoutForm;
import at.hakspittal.minishop.repository.ProductRepository;
import at.hakspittal.minishop.service.OrderService;
import at.hakspittal.minishop.service.PaymentService;
import at.hakspittal.minishop.service.UserService;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:externalservices",
        "GITHUB_CLIENT_ID=local-test",
        "GITHUB_CLIENT_SECRET=local-test",
        "minishop.stripe.key=sk_test_local",
        "minishop.stripe.webhook-secret=whsec_local"
})
@AutoConfigureMockMvc
@ActiveProfiles({"checkout", "github"})
class ExternalServicesIntegrationTest {

    private static final String CHECKOUT_URL = "https://checkout.stripe.com/c/pay/cs_test_school";
    private static final HttpServer PROVIDERS = startProviders();
    private static volatile String stripeRequest;
    private static volatile String reference;
    private static volatile boolean paid;
    private static volatile long amount = 1500;
    private static volatile String githubLogin = "test-student";

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private UserService users;
    @Autowired private OrderService orders;
    @Autowired private ProductRepository products;
    @Autowired private PaymentService payments;

    @DynamicPropertySource
    static void providers(DynamicPropertyRegistry registry) {
        String github = "spring.security.oauth2.client.provider.github.";
        registry.add(github + "authorization-uri", () -> baseUrl() + "/authorize");
        registry.add(github + "token-uri", () -> baseUrl() + "/token");
        registry.add(github + "user-info-uri", () -> baseUrl() + "/user");
        registry.add(github + "user-name-attribute", () -> "id");
    }

    @AfterAll
    static void stopProviders() {
        PROVIDERS.stop(0);
    }

    @Test
    void githubCallbackCreatesOneCustomerAndRecognizesTheSameIdAfterRename() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(content().string(containsString("href=\"/oauth2/authorization/github\"")));
        mvc.perform(get("/register"))
                .andExpect(content().string(containsString("href=\"/oauth2/authorization/github\"")))
                .andExpect(content().string(containsString("Mit GitHub registrieren")));
        mvc.perform(post("/register").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Mit GitHub registrieren")));
        MockHttpSession first = githubSignIn();
        mvc.perform(get("/order/history").session(first)).andExpect(status().isOk());
        mvc.perform(get("/admin/orders").session(first)).andExpect(status().isForbidden());

        githubLogin = "renamed-student";
        githubSignIn();
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM github_accounts WHERE githubId=8472", Integer.class));
        assertEquals("CUSTOMER", jdbc.queryForObject("""
                SELECT users.role FROM users JOIN github_accounts ON users.id = github_accounts.userId
                WHERE githubId=8472
                """, String.class));
    }

    @Test
    void stripeConfirmsOnlyTheSavedSessionWithTheExpectedPaidAmount() throws Exception {
        // Das echte Stripe-SDK spricht im Test mit einem lokalen HTTP-Testdienst.
        ReflectionTestUtils.setField(payments, "stripe",
                StripeClient.builder().setApiKey("sk_test_local").setApiBase(baseUrl()).build());
        User customer = users.registerUser("stripe-customer", "stripe-customer@example.test", "local-test-password");
        Product product = products.save(new Product(null, "Notizbuch", "MiniShop", new BigDecimal("7.50"), "AT"));
        CheckoutForm form = new CheckoutForm();
        form.setRecipientName("Mia Test");
        form.setStreet("Teststraße");
        form.setHouseNumber("5");
        form.setZipCode("9800");
        form.setCity("Spittal");
        form.setCountry("Österreich");
        Integer orderId = orders.placeOrder(customer.getId(), form, Map.of(product.getId(), 2));
        String endpoint = "/order/" + orderId + "/payment/stripe";
        reference = orderId.toString();

        mvc.perform(get("/order/confirmation?orderId=" + orderId)
                        .with(user(customer.getUsername()).roles("CUSTOMER")))
                .andExpect(content().string(containsString("action=\"" + endpoint + "\"")));

        for (int attempt = 0; attempt < 2; attempt++) {
            mvc.perform(post(endpoint).with(user(customer.getUsername()).roles("CUSTOMER")).with(csrf()))
                    .andExpect(redirectedUrl(CHECKOUT_URL));
        }
        assertTrue(java.net.URLDecoder.decode(stripeRequest, StandardCharsets.UTF_8)
                .contains("[unit_amount]=1500"));
        assertEquals("stripe_pending", orders.getConfirmation(orderId, customer.getId()).getPayment());

        String event = """
                {"id":"evt_local","object":"event","type":"checkout.session.completed",
                "livemode":false,"data":{"object":{"id":"cs_test_school","object":"checkout.session"}}}
                """;
        mvc.perform(post("/stripe/webhook").content(event).header("Stripe-Signature", "ungültig"))
                .andExpect(status().isBadRequest());
        sendStripeEvent(event);
        assertEquals("stripe_pending", orders.getConfirmation(orderId, customer.getId()).getPayment());

        paid = true;
        amount = 1499;
        sendStripeEvent(event);
        assertEquals("stripe_pending", orders.getConfirmation(orderId, customer.getId()).getPayment());

        amount = 1500;
        sendStripeEvent(event);
        sendStripeEvent(event);
        assertEquals("stripe_paid", orders.getConfirmation(orderId, customer.getId()).getPayment());
        mvc.perform(get("/order/confirmation?orderId=" + orderId)
                        .with(user(customer.getUsername()).roles("CUSTOMER")))
                .andExpect(content().string(containsString("Zahlung erfolgreich")))
                .andExpect(content().string(containsString("(Stripe-Sandbox)")));
    }

    private MockHttpSession githubSignIn() throws Exception {
        var request = mvc.perform(get("/oauth2/authorization/github")).andExpect(status().is3xxRedirection())
                .andReturn();
        var parameters = UriComponentsBuilder.fromUriString(request.getResponse().getRedirectedUrl())
                .build().getQueryParams();
        assertEquals("select_account", parameters.getFirst("prompt"));
        String state = parameters.getFirst("state");
        MockHttpSession session = (MockHttpSession) request.getRequest().getSession(false);
        var callback = mvc.perform(get("/login/oauth2/code/github").session(session)
                        .param("code", "test-code").param("state", java.net.URLDecoder.decode(state, StandardCharsets.UTF_8)))
                .andExpect(redirectedUrl("/")).andReturn();
        return (MockHttpSession) callback.getRequest().getSession(false);
    }

    private void sendStripeEvent(String body) throws Exception {
        long time = Instant.now().getEpochSecond();
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec("whsec_local".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String signature = HexFormat.of().formatHex(mac.doFinal((time + "." + body).getBytes(StandardCharsets.UTF_8)));
        mvc.perform(post("/stripe/webhook").content(body).header("Stripe-Signature", "t=" + time + ",v1=" + signature))
                .andExpect(status().isOk());
    }

    private static HttpServer startProviders() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/token", request -> respond(request,
                    "{\"access_token\":\"local-test-token\",\"token_type\":\"bearer\",\"scope\":\"read:user\"}"));
            server.createContext("/user", request -> respond(request,
                    "{\"id\":8472,\"login\":\"" + githubLogin + "\"}"));
            server.createContext("/v1/checkout/sessions", request -> {
                if ("POST".equals(request.getRequestMethod())) {
                    stripeRequest = new String(request.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                }
                respond(request, """
                        {"id":"cs_test_school","object":"checkout.session","url":"%s",
                         "client_reference_id":"%s","livemode":false,"mode":"payment","currency":"eur",
                         "status":"%s","payment_status":"%s","amount_total":%d}
                        """.formatted(CHECKOUT_URL, reference, paid ? "complete" : "open",
                                paid ? "paid" : "unpaid", amount));
            });
            server.start();
            return server;
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static void respond(HttpExchange request, String payload) throws IOException {
        byte[] body = payload.getBytes(StandardCharsets.UTF_8);
        request.getResponseHeaders().set("Content-Type", "application/json");
        request.sendResponseHeaders(200, body.length);
        try (var response = request.getResponseBody()) {
            response.write(body);
        }
    }

    private static String baseUrl() {
        return "http://127.0.0.1:" + PROVIDERS.getAddress().getPort();
    }
}
