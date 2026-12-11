package at.hakspittal.minishop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import at.hakspittal.minishop.entity.Order;
import at.hakspittal.minishop.entity.OrderProduct;
import at.hakspittal.minishop.entity.User;
import at.hakspittal.minishop.form.CheckoutForm;
import at.hakspittal.minishop.repository.OrderProductRepository;
import at.hakspittal.minishop.repository.OrderRepository;
import at.hakspittal.minishop.repository.UserRepository;

@SpringBootTest
@ActiveProfiles("checkout")
@Transactional
class OrderServiceIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderProductRepository orderProductRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    // Prüft, dass Bestellung, Lieferadresse und Preis-Momentaufnahme korrekt gespeichert werden.
    void savesOrderAddressAndProductForTheAuthenticatedCustomer() {
        User customer = new User();
        customer.setFirstname("Test");
        customer.setLastname("Customer");
        customer.setEmail("checkout-" + UUID.randomUUID() + "@example.test");
        customer.setRole("ROLE_USER");
        customer.setPasswordHash("test-hash");
        customer = userRepository.save(customer);

        KeyHolder productKey = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO products (name, brand, price) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, "Integration product");
            statement.setString(2, "Test brand");
            statement.setBigDecimal(3, new BigDecimal("24.50"));
            return statement;
        }, productKey);
        assertNotNull(productKey.getKey());
        Integer productId = productKey.getKey().intValue();

        CheckoutForm form = new CheckoutForm();
        form.setRecipientName("Test Customer");
        form.setStreet("Test Street");
        form.setHouseNumber("7");
        form.setZipCode("12345");
        form.setCity("Test City");
        form.setCountry("Austria");

        Integer orderId = orderService.placeOrder(customer.getId(), form, Map.of(productId, 2));
        Order savedOrder = orderRepository.findById(orderId).orElseThrow();
        OrderProduct savedProduct = orderProductRepository.findAllByOrderOrderId(orderId).get(0);

        assertEquals(customer.getId(), savedOrder.getCustomer().getId());
        assertEquals("Test Customer", savedOrder.getShippingAddress().getRecipientName());
        assertEquals("Test Street", savedOrder.getShippingAddress().getStreet());
        assertEquals(2, savedProduct.getQuantity());
        assertEquals(new BigDecimal("24.50"), savedProduct.getHistoricalPrice());
        assertEquals(productId, savedProduct.getProduct().getId());
    }
}
