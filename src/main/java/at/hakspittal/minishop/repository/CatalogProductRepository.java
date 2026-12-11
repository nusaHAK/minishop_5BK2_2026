package at.hakspittal.minishop.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import at.hakspittal.minishop.entity.CatalogProduct;

public interface CatalogProductRepository extends JpaRepository<CatalogProduct, Integer> {
}
