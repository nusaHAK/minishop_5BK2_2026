package at.hakspittal.minishop.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import at.hakspittal.minishop.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    Optional<Order> findByOrderIdAndCustomer_Id(Integer orderId, Integer customerId);

    // Nur ein Zahlungsvorgang darf den Status dieser Bestellung gleichzeitig ändern.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.orderId = :id")
    Optional<Order> findForPayment(@Param("id") Integer id);

    List<Order> findAllByCustomer_IdOrderByOrderDateDescOrderIdDesc(Integer customerId);

    @EntityGraph(attributePaths = "customer")
    List<Order> findAllByOrderByOrderDateDescOrderIdDesc();
}
