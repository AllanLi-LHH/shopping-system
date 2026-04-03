package com.ecommerce.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryEvent {
    private Long itemId;
    private String eventType; // INVENTORY_RESERVED, INVENTORY_RELEASED, INVENTORY_UPDATED
    private Integer quantity;
    private Long orderId;
    private LocalDateTime timestamp;
}
