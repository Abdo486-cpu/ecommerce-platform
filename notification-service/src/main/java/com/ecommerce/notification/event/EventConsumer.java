package com.ecommerce.notification.event;

import com.ecommerce.notification.service.NotificationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EventConsumer {

    private static final Logger log = LoggerFactory.getLogger(EventConsumer.class);
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public EventConsumer(NotificationService notificationService, ObjectMapper objectMapper) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "order-created", groupId = "notification-service")
    public void handleOrderCreated(String message) {
        try {
            JsonNode json = objectMapper.readTree(message);
            Long userId = json.get("userId").asLong();
            Long orderId = json.get("orderId").asLong();
            notificationService.createNotification(userId,
                    "Your order #" + orderId + " has been placed successfully.",
                    "ORDER_CREATED");
            log.info("Notification sent for order created: orderId={}", orderId);
        } catch (Exception e) {
            log.error("Failed to process order-created event", e);
        }
    }

    @KafkaListener(topics = "payment-completed", groupId = "notification-service")
    public void handlePaymentCompleted(String message) {
        try {
            JsonNode json = objectMapper.readTree(message);
            Long userId = json.get("userId").asLong();
            Long orderId = json.get("orderId").asLong();
            notificationService.createNotification(userId,
                    "Payment for order #" + orderId + " completed successfully. Your order is confirmed!",
                    "PAYMENT_COMPLETED");
            log.info("Notification sent for payment completed: orderId={}", orderId);
        } catch (Exception e) {
            log.error("Failed to process payment-completed event", e);
        }
    }

    @KafkaListener(topics = "payment-failed", groupId = "notification-service")
    public void handlePaymentFailed(String message) {
        try {
            JsonNode json = objectMapper.readTree(message);
            Long userId = json.get("userId").asLong();
            Long orderId = json.get("orderId").asLong();
            notificationService.createNotification(userId,
                    "Payment for order #" + orderId + " has failed. Please try again.",
                    "PAYMENT_FAILED");
            log.info("Notification sent for payment failed: orderId={}", orderId);
        } catch (Exception e) {
            log.error("Failed to process payment-failed event", e);
        }
    }
}
