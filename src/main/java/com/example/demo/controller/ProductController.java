package com.example.demo.controller;

import com.example.demo.entity.Product;
import com.example.demo.service.DataSeederService;
import com.example.demo.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final DataSeederService dataSeederService;

    public ProductController(ProductService productService,
                             DataSeederService dataSeederService) {
        this.productService = productService;
        this.dataSeederService = dataSeederService;
    }

    @PostMapping("/seed")
    public List<Product> seed() {
        return dataSeederService.seedProducts();
    }

    @GetMapping
    public List<Product> all() {
        return productService.findAll();
    }

    @PostMapping
    public Product create(@RequestBody Map<String, Object> body) {
        String name = body.getOrDefault("name", "Product").toString();
        int stock = Integer.parseInt(body.getOrDefault("stock", "1").toString());
        double price = Double.parseDouble(body.getOrDefault("price", "0").toString());
        return productService.createProduct(name, stock, price);
    }

    @PostMapping("/{id}/reset")
    public Product reset(@PathVariable Long id, @RequestParam int stock) {
        return productService.resetProduct(id, stock);
    }

    @PostMapping("/{id}/buy")
    public Map<String, Object> buy(@PathVariable Long id) {
        long start = System.currentTimeMillis();
        productService.safeBuy(id);
        long end = System.currentTimeMillis();

        return Map.of(
                "message", "Purchase completed. Notification is running asynchronously in background.",
                "responseTimeMs", end - start
        );
    }
}
