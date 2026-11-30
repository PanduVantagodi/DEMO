package com.example.productmanagement.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.productmanagement.entity.Admin;

public interface AdminRepository
        extends JpaRepository<Admin, Integer> {

    Optional<Admin> findByUsername(String username);

}