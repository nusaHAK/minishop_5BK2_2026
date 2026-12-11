package at.hakspittal.minishop.controller;

import static org.hamcrest.Matchers.containsString;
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

import at.hakspittal.minishop.service.AuthService;
import at.hakspittal.minishop.service.CsrfTokenService;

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
    private CsrfTokenService csrfTokenService;

    @Test
    // Prüft den Ablauf von Registrierung und Produktauswahl bis zur Bestellbestätigung.
    void customerCanRegisterSelectProductsAndConfirmAnOrder() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String registrationToken = csrfTokenService.getToken(session);

        mockMvc.perform(post("/register")
                        .session(session)
                        .param("csrfToken", registrationToken)
                        .param("firstname", "Test")
                        .param("lastname", "Customer")
                        .param("email", "flow-" + UUID.randomUUID() + "@example.test")
                        .param("password", "test-password-123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/order/new"));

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

        String cartToken = csrfTokenService.getToken(session);
        mockMvc.perform(post("/cart/add/{productId}", productId)
                        .session(session)
                        .param("csrfToken", cartToken))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));

        MvcResult orderForm = mockMvc.perform(get("/order/new").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("order/order_form"))
                .andExpect(content().string(containsString("Checkout test product")))
                .andReturn();
        String checkoutToken = (String) orderForm.getModelAndView().getModel().get("csrfToken");

        MvcResult orderResult = mockMvc.perform(post("/order/new")
                        .session(session)
                        .param("csrfToken", checkoutToken)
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
                .andExpect(content().string(containsString("Test Customer")))
                .andExpect(content().string(containsString("Test Street")));
    }
}
