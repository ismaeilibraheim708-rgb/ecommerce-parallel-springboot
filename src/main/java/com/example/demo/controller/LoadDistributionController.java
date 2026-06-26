package com.example.demo.controller;

import com.example.demo.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.*;

@RestController
@RequestMapping("/api/load-balance")
public class LoadDistributionController {

    private final ProductService service;

    public LoadDistributionController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    public String distribute(@RequestParam Long productId) throws InterruptedException {

        int totalUsers = 100;

        //simulate 3 servers
        ExecutorService server1 = Executors.newFixedThreadPool(20);
        ExecutorService server2 = Executors.newFixedThreadPool(20);
        ExecutorService server3 = Executors.newFixedThreadPool(20);

        CountDownLatch latch = new CountDownLatch(totalUsers);

        for (int i = 0; i < totalUsers; i++) {

            int user = i;

            Runnable task = () -> {
                try {
                    service.buy(productId);
                    System.out.println("User " + user + " served");
                } catch (Exception e) {
                    System.out.println("User " + user + " failed");
                } finally {
                    latch.countDown();
                }
            };

            if (user % 3 == 0) server1.submit(task);
            else if (user % 3 == 1) server2.submit(task);
            else server3.submit(task);
        }

        latch.await();

        return "Load distributed across 3 servers";
    }
}