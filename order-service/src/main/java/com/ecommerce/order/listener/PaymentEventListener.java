package com.ecommerce.order.listener;

import com.ecommerce.common.event.PaymentEvent;
import com.ecommerce.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventListener {

    private final OrderService orderService;

    @KafkaListener(topics = "payment-events", groupId = "order-service-group")
    public void handlePaymentEvent(PaymentEvent event) {
        log.info("Received payment event: {}", event);

        try {
            switch (event.getEventType()) {
                case "PAYMENT_COMPLETED":
                    orderService.updateOrderStatus(event.getOrderId(), "ORDER_PAID");
                    log.info("Order {} marked as paid", event.getOrderId());
                    break;

                case "PAYMENT_FAILED":
                    orderService.updateOrderStatus(event.getOrderId(), "ORDER_PAYMENT_FAILED");
                    log.warn("Payment failed for order {}", event.getOrderId());
                    break;

                case "PAYMENT_REFUNDED":
                    orderService.updateOrderStatus(event.getOrderId(), "ORDER_REFUNDED");
                    log.info("Order {} refunded", event.getOrderId());
                    break;

                default:
                    log.warn("Unknown payment event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Error processing payment event: {}", e.getMessage(), e);
        }
    }
}
