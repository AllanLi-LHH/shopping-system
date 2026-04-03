package com.ecommerce.payment.service;

import com.ecommerce.common.event.PaymentEvent;
import com.ecommerce.payment.dto.PaymentRequest;
import com.ecommerce.payment.dto.PaymentResponse;
import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    @Transactional
    public PaymentResponse submitPayment(Long userId, PaymentRequest request) {
        // Check for idempotency
        Optional<Payment> existingPayment = paymentRepository.findByIdempotencyKey(request.getIdempotencyKey());
        if (existingPayment.isPresent()) {
            log.info("Idempotent request detected for key: {}", request.getIdempotencyKey());
            return mapToResponse(existingPayment.get());
        }

        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .userId(userId)
                .idempotencyKey(request.getIdempotencyKey())
                .amount(request.getAmount())
                .status("PENDING")
                .paymentMethod(request.getPaymentMethod())
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        
        publishPaymentEvent(savedPayment, "PAYMENT_SUBMITTED");
        
        // Simulate payment processing
        boolean paymentSuccess = processPayment(savedPayment);
        
        if (paymentSuccess) {
            savedPayment.setStatus("COMPLETED");
            savedPayment.setTransactionId(UUID.randomUUID().toString());
            publishPaymentEvent(savedPayment, "PAYMENT_COMPLETED");
        } else {
            savedPayment.setStatus("FAILED");
            savedPayment.setFailureReason("Payment processing failed");
            publishPaymentEvent(savedPayment, "PAYMENT_FAILED");
        }
        
        Payment finalPayment = paymentRepository.save(savedPayment);
        
        log.info("Payment processed: {} - Status: {}", finalPayment.getId(), finalPayment.getStatus());
        
        return mapToResponse(finalPayment);
    }

    public PaymentResponse getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return mapToResponse(payment);
    }

    public PaymentResponse getPaymentByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));
        return mapToResponse(payment);
    }

    public List<PaymentResponse> getPaymentsByUserId(Long userId) {
        return paymentRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public PaymentResponse refundPayment(Long paymentId, String idempotencyKey) {
        // Check for idempotency on refund
        Optional<Payment> existingRefund = paymentRepository.findByIdempotencyKey(idempotencyKey);
        if (existingRefund.isPresent() && "REFUNDED".equals(existingRefund.get().getStatus())) {
            log.info("Idempotent refund request detected for key: {}", idempotencyKey);
            return mapToResponse(existingRefund.get());
        }

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (!"COMPLETED".equals(payment.getStatus())) {
            throw new RuntimeException("Cannot refund payment with status: " + payment.getStatus());
        }

        payment.setStatus("REFUNDED");
        payment.setIdempotencyKey(idempotencyKey);
        
        Payment refundedPayment = paymentRepository.save(payment);
        
        publishPaymentEvent(refundedPayment, "PAYMENT_REFUNDED");
        
        log.info("Payment refunded: {}", paymentId);
        
        return mapToResponse(refundedPayment);
    }

    @Transactional
    public PaymentResponse updatePayment(Long paymentId, String status) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setStatus(status);
        Payment updatedPayment = paymentRepository.save(payment);
        
        log.info("Payment updated: {} - Status: {}", paymentId, status);
        
        return mapToResponse(updatedPayment);
    }

    private boolean processPayment(Payment payment) {
        // Simulate payment gateway processing
        // In real implementation, this would call external payment gateway
        try {
            Thread.sleep(100); // Simulate processing delay
            // 90% success rate for demo
            return Math.random() > 0.1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private void publishPaymentEvent(Payment payment, String eventType) {
        PaymentEvent event = PaymentEvent.builder()
                .paymentId(payment.getId())
                .orderId(payment.getOrderId())
                .userId(payment.getUserId())
                .eventType(eventType)
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .idempotencyKey(payment.getIdempotencyKey())
                .timestamp(LocalDateTime.now())
                .build();

        kafkaTemplate.send("payment-events", event);
        log.info("Published payment event: {}", event);
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .orderId(payment.getOrderId())
                .userId(payment.getUserId())
                .idempotencyKey(payment.getIdempotencyKey())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .paymentMethod(payment.getPaymentMethod())
                .transactionId(payment.getTransactionId())
                .failureReason(payment.getFailureReason())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
