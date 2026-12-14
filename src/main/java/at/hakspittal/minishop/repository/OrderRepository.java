package at.hakspittal.minishop.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import at.hakspittal.minishop.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    Optional<Order> findByOrderIdAndCustomer_Id(Integer orderId, Integer customerId);

    @EntityGraph(attributePaths = "customer")
    List<Order> findAllByOrderByOrderDateDescOrderIdDesc();
}
