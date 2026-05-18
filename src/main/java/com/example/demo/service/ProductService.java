package com.example.demo.service;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final NotificationService notificationService;

    public ProductService(ProductRepository productRepository,
                          NotificationService notificationService) {
        this.productRepository = productRepository;
        this.notificationService = notificationService;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product createProduct(String name, int stock, double price) {
        return productRepository.save(new Product(name, stock, price));
    }

    public Product resetProduct(Long productId, int stock) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setStock(stock);
        return productRepository.save(product);
    }

    @Transactional
    public void buyProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStock() <= 0) {
            throw new RuntimeException("Out of stock");
        }

        product.setStock(product.getStock() - 1);
        productRepository.save(product);

        // Async background task: user should not wait for notification/invoice/email.
        notificationService.sendOrderNotification(productId);
    }

    public void safeBuy(Long productId) {
        int retries = 3;

        while (retries > 0) {
            try {
                buyProduct(productId);
                return;
            } catch (ObjectOptimisticLockingFailureException e) {
                retries--;
                System.out.println("Optimistic lock conflict detected. Retrying... remaining retries = " + retries);
            }
        }

        throw new RuntimeException("Purchase failed after retries because of concurrent update conflict");
    }
}
