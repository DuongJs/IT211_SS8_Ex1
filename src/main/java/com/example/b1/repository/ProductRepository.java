package com.example.b1.repository;

import com.example.b1.model.entity.products;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<products, Long> {
    Optional<products> findBySku(String sku);
}

