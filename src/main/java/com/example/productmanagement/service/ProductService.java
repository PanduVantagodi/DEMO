package com.example.productmanagement.service;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.example.productmanagement.entity.Product;
import com.example.productmanagement.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    // ADD PRODUCT
    public Product addProduct(Product product) {
        validateProduct(product);
        return repository.save(product);
    }

    // VIEW ALL PRODUCTS
    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    // VIEW PRODUCT BY ID
    public Product getProduct(Integer id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));
    }

    // UPDATE PRODUCT
    public Product updateProduct(Integer id, Product product) {
        validateProduct(product);

        Product existing = getProduct(id);

        existing.setProductName(product.getProductName());
        existing.setCategory(product.getCategory());
        existing.setPrice(product.getPrice());
        existing.setQuantity(product.getQuantity());

        return repository.save(existing);
    }

    // DELETE PRODUCT
    public void deleteProduct(Integer id) {
        Product product = getProduct(id);
        repository.delete(product);
    }

    // SEARCH PRODUCT
    public List<Product> searchProduct(String name) {
        return repository.findByProductNameContainingIgnoreCase(name);
    }

    // FILTER CATEGORY
    public List<Product> filterCategory(String category) {
        return repository.findByCategoryIgnoreCase(category);
    }

    // FILTER PRICE
    public List<Product> filterPrice(Double price) {
        return repository.findByPriceGreaterThanEqual(price);
    }

    // TOP STOCK
    public List<Product> topStock(int limit) {
        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException("Invalid limit");
        }

        return repository.findAllByOrderByQuantityDesc(
                PageRequest.of(0, limit));
    }

    // TOTAL PRODUCTS
    public long totalProducts() {
        return repository.count();
    }

    // LOW STOCK
    public long lowStock() {
        return repository.countByQuantityLessThan(5);
    }

    // VALIDATE PRODUCT
    private void validateProduct(Product product) {

        if (product.getPrice() == null ||
                product.getPrice() <= 0.0) {

            throw new IllegalArgumentException(
                    "Price must be greater than zero");
        }

        if (product.getQuantity() == null ||
                product.getQuantity() < 0) {

            throw new IllegalArgumentException(
                    "Quantity cannot be negative");
        }

        if (product.getProductName() == null ||
                product.getProductName().isBlank()) {

            throw new IllegalArgumentException(
                    "Product name is required");
        }

        if (product.getCategory() == null ||
                product.getCategory().isBlank()) {

            throw new IllegalArgumentException(
                    "Category is required");
        }
    }
}