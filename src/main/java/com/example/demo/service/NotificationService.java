package com.example.demo.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @Async("taskExecutor")
    public void sendOrderNotification(Long productId) {
        try {
            System.out.println("[ASYNC START] " + Thread.currentThread().getName()
                    + " sending notification for product/order id: " + productId);

            // Simulate slow task: email, invoice generation, notification, etc.
            Thread.sleep(5000);

            System.out.println("[ASYNC DONE] " + Thread.currentThread().getName()
                    + " notification sent successfully for product/order id: " + productId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Notification task interrupted: " + e.getMessage());
        }
    }
}
