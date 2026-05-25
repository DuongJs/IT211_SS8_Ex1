package com.example.b1.controller;

import com.example.b1.model.dto.StockRequest;
import com.example.b1.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/stock-in")
    public ResponseEntity<String> stockIn(
            @RequestHeader(value = "X-User", required = false) String user,
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestBody StockRequest request) {
        productService.stockIn(request.getSku(), request.getQuantity());
        return ResponseEntity.ok("Stock in successful");
    }

    @PostMapping("/stock-out")
    public ResponseEntity<String> stockOut(
            @RequestHeader(value = "X-User", required = false) String user,
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestBody StockRequest request) {
        productService.stockOut(request.getSku(), request.getQuantity());
        return ResponseEntity.ok("Stock out successful");
    }

    @GetMapping("/inspect")
    public ResponseEntity<String> inspectInventory(
            @RequestHeader(value = "X-User", required = false) String user,
            @RequestHeader(value = "X-Role", required = false) String role) {
        return ResponseEntity.ok(productService.inspectInventory());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(
            @RequestHeader(value = "X-User", required = false) String user,
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok("Product deleted successfully");
    }
}
