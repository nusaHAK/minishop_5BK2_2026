package at.hakspittal.minishop.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import at.hakspittal.minishop.entity.Product;
import at.hakspittal.minishop.entity.Order;
import at.hakspittal.minishop.entity.OrderProduct;
import at.hakspittal.minishop.entity.OrderProductId;
import at.hakspittal.minishop.entity.ShippingAddress;
import at.hakspittal.minishop.entity.User;
import at.hakspittal.minishop.form.CheckoutForm;
import at.hakspittal.minishop.repository.ProductRepository;
import at.hakspittal.minishop.repository.OrderProductRepository;
import at.hakspittal.minishop.repository.OrderRepository;
import at.hakspittal.minishop.repository.ShippingAddressRepository;
import at.hakspittal.minishop.repository.UserRepository;
import at.hakspittal.minishop.view.OrderConfirmationView;
import at.hakspittal.minishop.view.OrderItemView;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ShippingAddressRepository addressRepository;
    private final OrderProductRepository orderProductRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // Erstellt den Bestell-Service mit den benötigten Repositories.
    public OrderService(OrderRepository orderRepository, ShippingAddressRepository addressRepository,
            OrderProductRepository orderProductRepository, ProductRepository productRepository,
            UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.addressRepository = addressRepository;
        this.orderProductRepository = orderProductRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // Prüft Warenkorb und Kunde und speichert Bestellung, Lieferadresse und Preis-Momentaufnahmen.
    @Transactional
    public Integer placeOrder(Integer customerId, CheckoutForm form, Map<Integer, Integer> quantities) {
        if (quantities.isEmpty()) {
            throw new IllegalArgumentException("Der Warenkorb ist leer.");
        }

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new IllegalStateException("Der angemeldete Kunde existiert nicht."));

        ShippingAddress address = new ShippingAddress();
        address.setRecipientName(form.getRecipientName().trim());
        address.setStreet(form.getStreet().trim());
        address.setHouseNumber(form.getHouseNumber().trim());
        address.setZipCode(form.getZipCode().trim());
        address.setCity(form.getCity().trim());
        address.setCountry(form.getCountry().trim());
        address = addressRepository.save(address);

        Order order = new Order();
        order.setOrderDate(LocalDateTime.now());
        order.setPayment("pending");
        order.setCustomer(customer);
        order.setShippingAddress(address);
        order = orderRepository.save(order);

        List<OrderProduct> orderProducts = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : quantities.entrySet()) {
            if (entry.getValue() == null || entry.getValue() < 1 || entry.getValue() > 99) {
                throw new IllegalArgumentException("Die Produktanzahl muss zwischen 1 und 99 liegen.");
            }

            Product product = productRepository.findById(entry.getKey())
                    .orElseThrow(() -> new IllegalStateException(
                            "Ein Produkt im Warenkorb ist nicht mehr verfügbar."));

            OrderProduct orderProduct = new OrderProduct();
            orderProduct.setId(new OrderProductId(order.getOrderId(), product.getId()));
            orderProduct.setOrder(order);
            orderProduct.setProduct(product);
            orderProduct.setQuantity(entry.getValue());
            orderProduct.setHistoricalPrice(product.getPrice());
            orderProducts.add(orderProduct);
        }
        orderProductRepository.saveAll(orderProducts);
        return order.getOrderId();
    }

    // Lädt eine Bestellung nur für ihren Kunden und erstellt die Daten für die Bestätigungsseite.
    @Transactional(readOnly = true)
    public OrderConfirmationView getConfirmation(Integer orderId, Integer customerId) {
        Order order = orderRepository.findByOrderIdAndCustomer_Id(orderId, customerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bestellung nicht gefunden."));

        return createOrderView(order);
    }

    @Transactional(readOnly = true)
    public List<Order> getCustomerOrders(Integer customerId) {
        return orderRepository.findAllByCustomer_IdOrderByOrderDateDescOrderIdDesc(customerId);
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByOrderDateDescOrderIdDesc();
    }

    @Transactional(readOnly = true)
    public OrderConfirmationView getAdminOrder(Integer orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bestellung nicht gefunden."));
        return createOrderView(order);
    }

    private OrderConfirmationView createOrderView(Order order) {
        List<OrderProduct> savedProducts = orderProductRepository.findAllByOrderOrderId(order.getOrderId());
        List<OrderItemView> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (OrderProduct savedProduct : savedProducts) {
            BigDecimal lineTotal = savedProduct.getHistoricalPrice()
                    .multiply(BigDecimal.valueOf(savedProduct.getQuantity()));
            items.add(new OrderItemView(savedProduct.getProduct().getName(),
                    savedProduct.getQuantity(), savedProduct.getHistoricalPrice(), lineTotal));
            total = total.add(lineTotal);
        }

        ShippingAddress address = order.getShippingAddress();
        String formattedAddress = address.getStreet() + " " + address.getHouseNumber()
                + ", " + address.getZipCode() + " " + address.getCity()
                + ", " + address.getCountry();
        return new OrderConfirmationView(order.getOrderId(), order.getOrderDate(),
                address.getRecipientName(), formattedAddress, items, total.toPlainString(), order.getPayment());
    }
}
