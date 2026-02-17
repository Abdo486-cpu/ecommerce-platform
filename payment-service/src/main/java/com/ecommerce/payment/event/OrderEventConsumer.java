package com.ecommerce.payment.event;

import com.ecommerce.payment.model.Payment;
import com.ecommerce.payment.model.PaymentStatus;
import com.ecommerce.payment.repository.PaymentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Random;

@Component
public class OrderEventConsumer {

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer paymentEventProducer;
    private final ObjectMapper objectMapper;
    private final Random random = new Random();

    public OrderEventConsumer(PaymentRepository paymentRepository,
                              PaymentEventProducer paymentEventProducer,
                              ObjectMapper objectMapper) {
        this.paymentRepository = paymentRepository;
        this.paymentEventProducer = paymentEventProducer;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "order-created", groupId = "payment-service")
    public void handleOrderCreated(String message) {
        try {
            JsonNode json = objectMapper.readTree(message);
            Long orderId = json.get("orderId").asLong();
            Long userId = json.get("userId").asLong();
            BigDecimal totalAmount = new BigDecimal(json.get("totalAmount").asText());

            // Simulate payment processing - 80% success rate
            boolean success = random.nextInt(100) < 80;

            Payment payment = new Payment();
            payment.setOrderId(orderId);
            payment.setAmount(totalAmount);
            payment.setStatus(success ? PaymentStatus.COMPLETED : PaymentStatus.FAILED);
            paymentRepository.save(payment);

            if (success) {
                paymentEventProducer.sendPaymentCompleted(orderId, userId);
            } else {
                paymentEventProducer.sendPaymentFailed(orderId, userId);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to process order-created event", e);
        }
    }
}
