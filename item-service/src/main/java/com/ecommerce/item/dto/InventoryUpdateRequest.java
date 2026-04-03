package com.ecommerce.item.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryUpdateRequest {
    private Integer quantity;
    private String operation; // RESERVE, RELEASE, UPDATE
    private Long orderId;
}
