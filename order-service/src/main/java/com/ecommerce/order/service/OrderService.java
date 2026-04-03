package com.ecommerce.order.service;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.event.OrderEvent;
import com.ecommerce.order.client.ItemDTO;
import com.ecommerce.order.client.ItemServiceClient;
import com.ecommerce.order.dto.OrderItemDTO;
import com.ecommerce.order.dto.OrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderItem;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final ItemServiceClient itemServiceClient;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public OrderResponse createOrder(Long userId, OrderRequest request) {
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemDTO itemDTO : request.getItems()) {
            ApiResponse<ItemDTO> itemResponse = itemServiceClient.getItem(itemDTO.getItemId());
            
            if (itemResponse.getData() == null) {
                throw new RuntimeException("Item not found: " + itemDTO.getItemId());
            }

            ItemDTO item = itemResponse.getData();
            
            if (item.getAvailableQuantity() < itemDTO.getQuantity()) {
                throw new RuntimeException("Insufficient inventory for item: " + item.getName());
            }

            BigDecimal subtotal = item.getUnitPrice().multiply(new BigDecimal(itemDTO.getQuantity()));
            
            OrderItem orderItem = OrderItem.builder()
                    .itemId(item.getId())
                    .itemName(item.getName())
                    .quantity(itemDTO.getQuantity())
                    .price(item.getUnitPrice())
                    .subtotal(subtotal)
                    .build();
            
            orderItems.add(orderItem);
            totalAmount = totalAmount.add(subtotal);
        }

        Long orderId = System.currentTimeMillis();
        
        Order order = Order.builder()
                .id(orderId)
                .userId(userId)
                .status("ORDER_CREATED")
                .totalAmount(totalAmount)
                .items(orderItems)
                .shippingAddress(request.getShippingAddress())
                .billingAddress(request.getBillingAddress())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Order savedOrder = orderRepository.save(order);
        
        publishOrderEvent(savedOrder, "ORDER_CREATED");
        
        log.info("Order created: {}", orderId);
        
        return mapToResponse(savedOrder);
    }

    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return mapToResponse(order);
    }

    public List<OrderResponse> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public OrderResponse updateOrder(Long orderId, OrderRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if ("ORDER_PAID".equals(order.getStatus()) || "ORDER_COMPLETED".equals(order.getStatus())) {
            throw new RuntimeException("Cannot update order in current status: " + order.getStatus());
        }

        // Recalculate order items and total
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemDTO itemDTO : request.getItems()) {
            ApiResponse<ItemDTO> itemResponse = itemServiceClient.getItem(itemDTO.getItemId());
            ItemDTO item = itemResponse.getData();

            BigDecimal subtotal = item.getUnitPrice().multiply(new BigDecimal(itemDTO.getQuantity()));
            
            OrderItem orderItem = OrderItem.builder()
                    .itemId(item.getId())
                    .itemName(item.getName())
                    .quantity(itemDTO.getQuantity())
                    .price(item.getUnitPrice())
                    .subtotal(subtotal)
                    .build();
            
            orderItems.add(orderItem);
            totalAmount = totalAmount.add(subtotal);
        }

        order.setItems(orderItems);
        order.setTotalAmount(totalAmount);
        order.setShippingAddress(request.getShippingAddress());
        order.setBillingAddress(request.getBillingAddress());
        order.setUpdatedAt(LocalDateTime.now());

        Order updatedOrder = orderRepository.save(order);
        
        publishOrderEvent(updatedOrder, "ORDER_UPDATED");
        
        log.info("Order updated: {}", orderId);
        
        return mapToResponse(updatedOrder);
    }

    public void cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if ("ORDER_COMPLETED".equals(order.getStatus())) {
            throw new RuntimeException("Cannot cancel completed order");
        }

        order.setStatus("ORDER_CANCELLED");
        order.setUpdatedAt(LocalDateTime.now());
        
        orderRepository.save(order);
        
        publishOrderEvent(order, "ORDER_CANCELLED");
        
        log.info("Order cancelled: {}", orderId);
    }

    public void updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        
        orderRepository.save(order);
        
        publishOrderEvent(order, status);
        
        log.info("Order status updated: {} -> {}", orderId, status);
    }

    private void publishOrderEvent(Order order, String eventType) {
        List<OrderEvent.OrderItem> eventItems = order.getItems().stream()
                .map(item -> OrderEvent.OrderItem.builder()
                        .itemId(item.getItemId())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .build())
                .collect(Collectors.toList());

        OrderEvent event = OrderEvent.builder()
                .orderId(order.getId())
                .userId(order.getUserId())
                .eventType(eventType)
                .totalAmount(order.getTotalAmount())
                .items(eventItems)
                .timestamp(LocalDateTime.now())
                .build();

        kafkaTemplate.send("order-events", event);
        log.info("Published order event: {}", event);
    }

    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .items(order.getItems())
                .shippingAddress(order.getShippingAddress())
                .billingAddress(order.getBillingAddress())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
