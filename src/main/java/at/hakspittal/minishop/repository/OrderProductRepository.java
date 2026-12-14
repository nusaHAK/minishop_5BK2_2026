package at.hakspittal.minishop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import at.hakspittal.minishop.entity.OrderProduct;
import at.hakspittal.minishop.entity.OrderProductId;

public interface OrderProductRepository extends JpaRepository<OrderProduct, OrderProductId> {

    // Lädt alle Bestellpositionen einer Bestellung anhand ihrer Bestell-ID.
    List<OrderProduct> findAllByOrderOrderId(Integer orderId);
}
