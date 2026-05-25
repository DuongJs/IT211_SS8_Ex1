package com.example.b1.service.impl;

import com.example.b1.model.entity.products;
import com.example.b1.repository.ProductRepository;
import com.example.b1.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    @Transactional
    public void stockIn(String sku, int quantity) {
        products product = productRepository.findBySku(sku)
                .orElse(products.builder().sku(sku).quantity(0).build());
        product.setQuantity((product.getQuantity() != null ? product.getQuantity() : 0) + quantity);
        productRepository.save(product);
    }

    @Override
    @Transactional
    public void stockOut(String sku, int quantity) {
        products product = productRepository.findBySku(sku)
                .orElseThrow(() -> new RuntimeException("Product not found with SKU: " + sku));
        int currentQuantity = product.getQuantity() != null ? product.getQuantity() : 0;
        if (currentQuantity < quantity) {
            throw new RuntimeException("Stock out exceeds current quantity");
        }
        product.setQuantity(currentQuantity - quantity);
        productRepository.save(product);
    }

    @Override
    public String inspectInventory() {
        long totalQuantity = productRepository.findAll().stream()
                .mapToLong(p -> p.getQuantity() != null ? p.getQuantity() : 0)
                .sum();
        double totalValue = productRepository.findAll().stream()
                .mapToDouble(p -> (p.getQuantity() != null ? p.getQuantity() : 0) * (p.getPrice() != null ? p.getPrice() : 0))
                .sum();
        return "Total Quantity: " + totalQuantity + ", Total Value: " + totalValue;
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}
