package com.example.demo.controller;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import com.example.demo.service.ProductService;
import com.example.demo.service.UnsafePurchaseService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/race-test")
public class RaceTestController {

    private final ProductRepository productRepository;
    private final ProductService productService;
    private final UnsafePurchaseService unsafePurchaseService;

    public RaceTestController(ProductRepository productRepository,
                              ProductService productService,
                              UnsafePurchaseService unsafePurchaseService) {
        this.productRepository = productRepository;
        this.productService = productService;
        this.unsafePurchaseService = unsafePurchaseService;
    }

    @PostMapping("/unsafe/{productId}")
    public Map<String, Object> unsafeRaceTest(@PathVariable Long productId,
                                              @RequestParam(defaultValue = "1") int stock,
                                              @RequestParam(defaultValue = "10") int users) throws InterruptedException {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setStock(stock);
        productRepository.save(product);

        AtomicInteger success = new AtomicInteger();
        AtomicInteger failed = new AtomicInteger();
        runConcurrent(users, () -> {
            try {
                unsafePurchaseService.unsafeBuy(productId);
                System.out.println("[UNSAFE SUCCESS] Race condition may happen here");
                success.incrementAndGet();
            } catch (Exception e) {
                failed.incrementAndGet();
            }
        });

        Product after = productRepository.findById(productId).orElseThrow();
        return Map.of(
                "test", "BEFORE SOLUTION - Unsafe concurrent access",
                "initialStock", stock,
                "concurrentUsers", users,
                "successPurchases", success.get(),
                "failedPurchases", failed.get(),
                "finalStock", after.getStock(),
                "expectedProblem", "If successPurchases > initialStock or finalStock < 0, Race Condition is proven."
        );
    }

    @PostMapping("/safe/{productId}")
    public Map<String, Object> safeRaceTest(@PathVariable Long productId,
                                            @RequestParam(defaultValue = "1") int stock,
                                            @RequestParam(defaultValue = "10") int users) throws InterruptedException {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setStock(stock);
        productRepository.save(product);

        AtomicInteger success = new AtomicInteger();
        AtomicInteger failed = new AtomicInteger();
        runConcurrent(users, () -> {
            try {
                productService.safeBuy(productId);
                System.out.println("[SAFE SUCCESS] Purchase allowed");
                success.incrementAndGet();
            } catch (Exception e) {
                System.out.println("[SAFE FAILED] " + e.getMessage());
                failed.incrementAndGet();
            }
        });

        Product after = productRepository.findById(productId).orElseThrow();
        return Map.of(
                "test", "AFTER SOLUTION - Optimistic Locking + Data Integrity",
                "initialStock", stock,
                "concurrentUsers", users,
                "successPurchases", success.get(),
                "failedPurchases", failed.get(),
                "finalStock", after.getStock(),
                "result", "Only valid purchases are completed. Stock does not become negative."
        );
    }

    private void runConcurrent(int users, Runnable task) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(users);
        CountDownLatch ready = new CountDownLatch(users);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(users);

        for (int i = 0; i < users; i++) {
            executor.submit(() -> {
                try {
                    ready.countDown();
                    start.await();
                    task.run();
                } catch (Exception ignored) {
                } finally {
                    done.countDown();
                }
            });
        }

        ready.await();
        start.countDown();
        done.await(30, TimeUnit.SECONDS);
        executor.shutdown();
    }
}
