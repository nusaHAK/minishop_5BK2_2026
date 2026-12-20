package at.hakspittal.minishop.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import at.hakspittal.minishop.service.UserService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("checkout")
@Transactional
class CheckoutFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserService userService;

    @Test
    // Prüft den Ablauf von Registrierung und Produktauswahl bis zur Bestellbestätigung.
    void customerCanRegisterSelectProductsAndConfirmAnOrder() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(content().string(containsString("disabled aria-describedby=\"github-setup\"")));

        String username = "flow-" + UUID.randomUUID();
        String email = username + "@example.test";
        String password = "test-password-123";

        mockMvc.perform(post("/register").with(csrf())
                        .param("firstname", "Test")
                        .param("lastname", "Customer")
                        .param("username", username)
                        .param("email", email)
                        .param("password", password)
                        .param("passwordRepeat", password))
                .andExpect(redirectedUrl("/login?registered"));

        MvcResult login = mockMvc.perform(post("/login").with(csrf())
                        .param("username", email)
                        .param("password", password))
                .andExpect(redirectedUrl("/"))
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

        KeyHolder productKey = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO products (name, brand, price) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, "Checkout test product");
            statement.setString(2, "Test brand");
            statement.setBigDecimal(3, new BigDecimal("19.95"));
            return statement;
        }, productKey);
        Integer productId = productKey.getKey().intValue();

        mockMvc.perform(post("/cart/add/{productId}", productId).session(session))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/cart/add/{productId}", productId).session(session).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));

        mockMvc.perform(get("/order/new").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("order/order_form"))
                .andExpect(content().string(containsString("Checkout test product")));

        MvcResult orderResult = mockMvc.perform(post("/order/new")
                        .session(session).with(csrf())
                        .param("recipientName", "Test Customer")
                        .param("street", "Test Street")
                        .param("houseNumber", "7")
                        .param("zipCode", "12345")
                        .param("city", "Test City")
                        .param("country", "Austria"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String confirmationUrl = orderResult.getResponse().getRedirectedUrl();
        String orderId = confirmationUrl.substring(confirmationUrl.indexOf('=') + 1);
        mockMvc.perform(get("/order/confirmation")
                        .session(session)
                        .param("orderId", orderId))
                .andExpect(status().isOk())
                .andExpect(view().name("order/order_confirm"))
                .andExpect(content().string(containsString("disabled aria-describedby=\"stripe-setup\"")))
                .andExpect(content().string(containsString("Test Customer")))
                .andExpect(content().string(containsString("Test Street")));

        mockMvc.perform(get("/admin/orders")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/admin/orders").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/orders/").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bestellübersicht")))
                .andExpect(content().string(containsString("/admin/orders/" + orderId)));
        mockMvc.perform(get("/admin/orders/{id}", orderId).with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Test Street")));
        mockMvc.perform(get("/admin/orders/{id}", -1).with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound());

        String otherUsername = "other-" + UUID.randomUUID();
        userService.registerUser(otherUsername, otherUsername + "@example.test", password);
        mockMvc.perform(get("/order/confirmation")
                        .with(user(otherUsername).roles("CUSTOMER"))
                        .param("orderId", orderId))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/order/{id}/payment/dummy", orderId).session(session))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/order/{id}/payment/dummy", orderId)
                        .with(user(otherUsername).roles("CUSTOMER")).with(csrf()))
                .andExpect(status().isNotFound());
        for (int attempt = 0; attempt < 2; attempt++) {
            mockMvc.perform(post("/order/{id}/payment/dummy", orderId).session(session).with(csrf()))
                    .andExpect(redirectedUrl(confirmationUrl));
        }
        mockMvc.perform(get(confirmationUrl).session(session))
                .andExpect(content().string(containsString("Zahlung erfolgreich")))
                .andExpect(content().string(containsString("(Simulation)")));
        mockMvc.perform(get("/order/history").session(session))
                .andExpect(content().string(containsString("Bestellung #" + orderId)));

        String invoice = "/order/" + orderId + "/invoice";
        String adminInvoice = "/admin/orders/" + orderId + "/invoice";
        mockMvc.perform(get(adminInvoice)).andExpect(status().is3xxRedirection());
        mockMvc.perform(get(invoice)).andExpect(status().is3xxRedirection());
        mockMvc.perform(get(invoice).session(session))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andExpect(header().string("Content-Disposition", containsString("attachment")));
        mockMvc.perform(get(invoice).with(user(otherUsername).roles("CUSTOMER")))
                .andExpect(status().isNotFound());
        mockMvc.perform(get(adminInvoice).session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get(adminInvoice).with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"));
        mockMvc.perform(get("/admin/orders/-1/invoice").with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }
}
