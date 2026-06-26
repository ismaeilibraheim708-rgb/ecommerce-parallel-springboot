package com.example.demo.service;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repo;
    private final NotificationService notify;

    public ProductService(ProductRepository repo,
                          NotificationService notify) {
        this.repo = repo;
        this.notify = notify;
    }


    @Cacheable("products")
    public List<Product> getAll() {
        System.out.println("DB CALL: getAll");
        return repo.findAll();
    }

    
    @Cacheable(value = "product", key = "#id")
    public Product getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    
    @CacheEvict(value = {"products", "product"}, allEntries = true)
    public Product create(Product p) {
        return repo.save(p);
    }


    @Transactional
    @CacheEvict(value = {"products", "product"}, allEntries = true)
    public void buy(Long id) {

        Product p = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (p.getStock() <= 0) {
            throw new RuntimeException("Out of stock");
        }

        p.setStock(p.getStock() - 1);

        repo.save(p);

        notify.send(id);

        System.out.println("SUCCESS");
    }
}
