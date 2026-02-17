package com.ecommerce.payment.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PaymentEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public PaymentEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendPaymentCompleted(Long orderId, Long userId) {
        sendEvent("payment-completed", orderId, userId);
    }

    public void sendPaymentFailed(Long orderId, Long userId) {
        sendEvent("payment-failed", orderId, userId);
    }

    private void sendEvent(String topic, Long orderId, Long userId) {
        try {
            Map<String, Object> event = Map.of(
                    "orderId", orderId,
                    "userId", userId
            );
            String message = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send payment event", e);
        }
    }
}
