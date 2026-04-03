package com.ecommerce.payment.listener;

import com.ecommerce.common.event.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventListener {

    @KafkaListener(topics = "order-events", groupId = "payment-service-group")
    public void handleOrderEvent(OrderEvent event) {
        log.info("Received order event: {}", event);

        try {
            switch (event.getEventType()) {
                case "ORDER_CREATED":
                    log.info("New order created: {} - Amount: {}", event.getOrderId(), event.getTotalAmount());
                    // Could trigger automatic payment processing here
                    break;

                case "ORDER_CANCELLED":
                    log.info("Order cancelled: {}", event.getOrderId());
                    // Could trigger automatic refund if payment was made
                    break;

                default:
                    log.debug("Order event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Error processing order event: {}", e.getMessage(), e);
        }
    }
}
