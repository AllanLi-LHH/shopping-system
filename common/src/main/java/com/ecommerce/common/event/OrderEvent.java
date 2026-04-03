package com.ecommerce.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent {
    private Long orderId;
    private Long userId;
    private String eventType; // ORDER_CREATED, ORDER_CANCELLED, ORDER_UPDATED, ORDER_PAID, ORDER_COMPLETED
    private BigDecimal totalAmount;
    private List<OrderItem> items;
    private LocalDateTime timestamp;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItem {
        private Long itemId;
        private Integer quantity;
        private BigDecimal price;
    }
}
