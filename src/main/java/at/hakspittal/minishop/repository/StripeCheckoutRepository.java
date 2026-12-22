package at.hakspittal.minishop.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import at.hakspittal.minishop.entity.StripeCheckout;

public interface StripeCheckoutRepository extends JpaRepository<StripeCheckout, Integer> {
}
