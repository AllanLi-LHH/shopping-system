package com.ecommerce.order.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Table("orders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    
    @PrimaryKey
    private Long id;
    
    @Column("user_id")
    private Long userId;
    
    @Column("status")
    private String status; // ORDER_CREATED, ORDER_PAID, ORDER_COMPLETED, ORDER_CANCELLED
    
    @Column("total_amount")
    private BigDecimal totalAmount;
    
    @Column("items")
    private List<OrderItem> items;
    
    @Column("shipping_address")
    private String shippingAddress;
    
    @Column("billing_address")
    private String billingAddress;
    
    @Column("created_at")
    private LocalDateTime createdAt;
    
    @Column("updated_at")
    private LocalDateTime updatedAt;
}
