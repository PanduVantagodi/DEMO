package com.example.productmanagement.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.example.productmanagement.entity.Product;
import com.example.productmanagement.service.ProductService;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // USER: ADD PRODUCT

    @PostMapping
    public ResponseEntity<Product> addProduct(
            @Valid @RequestBody Product product) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.addProduct(product));
    }

    // ADMIN: VIEW ALL PRODUCTS

    @GetMapping
    public List<Product> getAllProducts() {

        return service.getAllProducts();
    }

    // ADMIN: VIEW PRODUCT BY ID

    @GetMapping("/{id}")
    public Product getProduct(
            @PathVariable Integer id) {

        return service.getProduct(id);
    }

    // ADMIN: UPDATE PRODUCT

    @PutMapping("/{id}")
    public Product updateProduct(
            @PathVariable Integer id,
            @Valid @RequestBody Product product) {

        return service.updateProduct(id, product);
    }

    // ADMIN: DELETE PRODUCT

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Integer id) {

        service.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }

    // ADMIN: SEARCH

    @GetMapping("/search")
    public List<Product> searchProduct(
            @RequestParam String name) {

        return service.searchProduct(name);
    }

    // ADMIN: CATEGORY FILTER

    @GetMapping("/reports/category")
    public List<Product> categoryFilter(
            @RequestParam String category) {

        return service.filterCategory(category);
    }

    // ADMIN: PRICE FILTER

    @GetMapping("/reports/price")
    public List<Product> priceFilter(
            @RequestParam BigDecimal minPrice) {

        return service.filterPrice(minPrice);
    }

    // ADMIN: TOP STOCK

    @GetMapping("/reports/top-stock")
    public List<Product> topStock(
            @RequestParam(defaultValue = "5") int limit) {

        return service.topStock(limit);
    }

    // ADMIN: DASHBOARD STATISTICS

    @GetMapping("/reports/summary")
    public Map<String, Long> summary() {

        return Map.of(
                "totalProducts", service.totalProducts(),
                "lowStock", service.lowStock()
        );
    }
}