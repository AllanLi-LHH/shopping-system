package com.ecommerce.item.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemRequest {
    private String name;
    private String description;
    private BigDecimal unitPrice;
    private String upc;
    private List<String> imageUrls;
    private String category;
    private Integer availableQuantity;
    private Map<String, Object> metadata;
}
