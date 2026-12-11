package at.hakspittal.minishop.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import at.hakspittal.minishop.entity.ShippingAddress;

public interface ShippingAddressRepository extends JpaRepository<ShippingAddress, Integer> {
}
