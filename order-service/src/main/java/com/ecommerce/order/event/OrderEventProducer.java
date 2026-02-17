package com.ecommerce.order.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class OrderEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OrderEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendOrderCreated(Long orderId, Long userId, BigDecimal totalAmount) {
        try {
            Map<String, Object> event = Map.of(
                    "orderId", orderId,
                    "userId", userId,
                    "totalAmount", totalAmount
            );
            String message = objectMapper.writeValueAsString(event);
            kafkaTemplate.send("order-created", message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send order-created event", e);
        }
    }
}
