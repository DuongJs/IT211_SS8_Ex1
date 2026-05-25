package com.example.b1.model.dto;

import lombok.Data;

@Data
public class StockRequest {
    private String sku;
    private int quantity;
}

