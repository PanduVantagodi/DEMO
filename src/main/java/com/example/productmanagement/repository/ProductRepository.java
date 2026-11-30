package com.example.productmanagement.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.productmanagement.entity.Product;

@Repository
public interface ProductRepository
        extends JpaRepository<Product, Integer> {

    List<Product> findByProductNameContainingIgnoreCase(String name);

    List<Product> findByCategoryIgnoreCase(String category);

    List<Product> findByPriceGreaterThanEqual(Double price);

    Page<Product> findAllByOrderByQuantityDesc(Pageable pageable);

    long countByQuantityLessThan(Integer quantity);
}