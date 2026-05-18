package com.example.demo.service;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DataSeederService {

    private final ProductRepository productRepository;

    public DataSeederService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> seedProducts() {
        productRepository.deleteAll();
        return productRepository.saveAll(List.of(
                new Product("Laptop", 1, 900),
                new Product("Phone", 20, 500),
                new Product("Keyboard", 30, 40),
                new Product("Mouse", 40, 20),
                new Product("Screen", 50, 180),
                new Product("Tablet", 60, 300),
                new Product("Printer", 15, 220),
                new Product("Camera", 10, 450),
                new Product("Headset", 35, 70),
                new Product("Router", 25, 90),
                new Product("SSD", 45, 100),
                new Product("RAM", 55, 80)
        ));
    }
}
