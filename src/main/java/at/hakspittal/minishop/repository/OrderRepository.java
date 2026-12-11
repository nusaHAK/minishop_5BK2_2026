package at.hakspittal.minishop.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import at.hakspittal.minishop.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {
}
