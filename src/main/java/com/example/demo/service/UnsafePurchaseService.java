package com.example.demo.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class UnsafePurchaseService {

    private final JdbcTemplate jdbcTemplate;

    public UnsafePurchaseService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // This method intentionally does NOT use optimistic locking.
    // It is used only to demonstrate Race Condition before applying the solution.
    public void unsafeBuy(Long productId) {
        Integer currentStock = jdbcTemplate.queryForObject(
                "SELECT stock FROM product WHERE id = ?",
                Integer.class,
                productId
        );

        if (currentStock == null || currentStock <= 0) {
            throw new RuntimeException("Out of stock");
        }

        try {
            // Increase the probability of simultaneous updates.
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Wrong update: no version check and no protection against concurrent users.
        jdbcTemplate.update("UPDATE product SET stock = stock - 1 WHERE id = ?", productId);
    }
}
