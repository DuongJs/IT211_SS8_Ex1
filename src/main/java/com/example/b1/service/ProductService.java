package com.example.b1.service;

public interface ProductService {
    void stockIn(String sku, int quantity);
    void stockOut(String sku, int quantity);
    String inspectInventory();
    void deleteProduct(Long id);
}

