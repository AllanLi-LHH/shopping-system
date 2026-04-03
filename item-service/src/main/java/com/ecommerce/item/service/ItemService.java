package com.ecommerce.item.service;

import com.ecommerce.common.event.InventoryEvent;
import com.ecommerce.item.dto.InventoryUpdateRequest;
import com.ecommerce.item.dto.ItemRequest;
import com.ecommerce.item.dto.ItemResponse;
import com.ecommerce.item.entity.ItemBasic;
import com.ecommerce.item.entity.ItemDetail;
import com.ecommerce.item.repository.ItemBasicRepository;
import com.ecommerce.item.repository.ItemDetailRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ItemService {

    private final ItemBasicRepository itemBasicRepository;
    private final ItemDetailRepository itemDetailRepository;
    private final KafkaTemplate<String, InventoryEvent> kafkaTemplate;

    @Transactional
    public ItemResponse createItem(ItemRequest request) {
        // 1. 保存基本信息到MySQL
        ItemBasic itemBasic = ItemBasic.builder()
                .name(request.getName())
                .unitPrice(request.getUnitPrice())
                .upc(request.getUpc())
                .category(request.getCategory())
                .availableQuantity(request.getAvailableQuantity() != null ? request.getAvailableQuantity() : 0)
                .reservedQuantity(0)
                .build();
        
        ItemBasic savedBasic = itemBasicRepository.save(itemBasic);
        log.info("Saved item basic info to MySQL with id: {}", savedBasic.getId());
        
        // 2. 保存详细信息到MongoDB（使用相同ID）
        ItemDetail itemDetail = ItemDetail.builder()
                .id(savedBasic.getId())  // 使用相同的ID
                .description(request.getDescription())
                .imageUrls(request.getImageUrls())
                .metadata(request.getMetadata())
                .build();
        
        ItemDetail savedDetail = itemDetailRepository.save(itemDetail);
        log.info("Saved item detail info to MongoDB with id: {}", savedDetail.getId());
        
        return mapToResponse(savedBasic, savedDetail);
    }

    public ItemResponse getItemById(Long id) {
        // 从MySQL读取基本信息
        ItemBasic itemBasic = itemBasicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found"));
        
        // 从MongoDB读取详细信息
        ItemDetail itemDetail = itemDetailRepository.findById(id)
                .orElse(null);
        
        return mapToResponse(itemBasic, itemDetail);
    }

    public List<ItemResponse> getAllItems() {
        return itemBasicRepository.findAll().stream()
                .map(basic -> {
                    ItemDetail detail = itemDetailRepository.findById(basic.getId()).orElse(null);
                    return mapToResponse(basic, detail);
                })
                .collect(Collectors.toList());
    }

    public List<ItemResponse> getItemsByCategory(String category) {
        return itemBasicRepository.findByCategory(category).stream()
                .map(basic -> {
                    ItemDetail detail = itemDetailRepository.findById(basic.getId()).orElse(null);
                    return mapToResponse(basic, detail);
                })
                .collect(Collectors.toList());
    }

    public List<ItemResponse> searchItems(String query) {
        return itemBasicRepository.searchByName(query).stream()
                .map(basic -> {
                    ItemDetail detail = itemDetailRepository.findById(basic.getId()).orElse(null);
                    return mapToResponse(basic, detail);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public ItemResponse updateItem(Long id, ItemRequest request) {
        // 更新MySQL基本信息
        ItemBasic itemBasic = itemBasicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found"));
        
        if (request.getName() != null) itemBasic.setName(request.getName());
        if (request.getUnitPrice() != null) itemBasic.setUnitPrice(request.getUnitPrice());
        if (request.getCategory() != null) itemBasic.setCategory(request.getCategory());
        
        ItemBasic updatedBasic = itemBasicRepository.save(itemBasic);
        
        // 更新MongoDB详细信息
        ItemDetail itemDetail = itemDetailRepository.findById(id).orElse(null);
        if (itemDetail == null) {
            itemDetail = ItemDetail.builder().id(id).build();
        }
        
        if (request.getDescription() != null) itemDetail.setDescription(request.getDescription());
        if (request.getImageUrls() != null) itemDetail.setImageUrls(request.getImageUrls());
        if (request.getMetadata() != null) itemDetail.setMetadata(request.getMetadata());
        
        ItemDetail updatedDetail = itemDetailRepository.save(itemDetail);
        
        return mapToResponse(updatedBasic, updatedDetail);
    }

    @Transactional
    public void deleteItem(Long id) {
        // 同时删除MySQL和MongoDB中的数据
        itemBasicRepository.deleteById(id);
        itemDetailRepository.deleteById(id);
        log.info("Deleted item with id: {} from both MySQL and MongoDB", id);
    }

    @Transactional
    public ItemResponse updateInventory(Long itemId, InventoryUpdateRequest request) {
        // 库存信息只在MySQL中更新
        ItemBasic item = itemBasicRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        switch (request.getOperation().toUpperCase()) {
            case "RESERVE":
                if (item.getAvailableQuantity() < request.getQuantity()) {
                    throw new RuntimeException("Insufficient inventory");
                }
                item.setAvailableQuantity(item.getAvailableQuantity() - request.getQuantity());
                item.setReservedQuantity(item.getReservedQuantity() + request.getQuantity());
                publishInventoryEvent(itemId, "INVENTORY_RESERVED", request.getQuantity(), request.getOrderId());
                break;

            case "RELEASE":
                item.setAvailableQuantity(item.getAvailableQuantity() + request.getQuantity());
                item.setReservedQuantity(Math.max(0, item.getReservedQuantity() - request.getQuantity()));
                publishInventoryEvent(itemId, "INVENTORY_RELEASED", request.getQuantity(), request.getOrderId());
                break;

            case "UPDATE":
                item.setAvailableQuantity(request.getQuantity());
                publishInventoryEvent(itemId, "INVENTORY_UPDATED", request.getQuantity(), null);
                break;

            default:
                throw new RuntimeException("Invalid operation");
        }

        ItemBasic updatedItem = itemBasicRepository.save(item);
        log.info("Inventory updated for item {}: available={}, reserved={}", 
                itemId, updatedItem.getAvailableQuantity(), updatedItem.getReservedQuantity());
        
        ItemDetail detail = itemDetailRepository.findById(itemId).orElse(null);
        return mapToResponse(updatedItem, detail);
    }

    private void publishInventoryEvent(Long itemId, String eventType, Integer quantity, Long orderId) {
        InventoryEvent event = InventoryEvent.builder()
                .itemId(itemId)
                .eventType(eventType)
                .quantity(quantity)
                .orderId(orderId)
                .timestamp(LocalDateTime.now())
                .build();

        kafkaTemplate.send("inventory-events", event);
        log.info("Published inventory event: {}", event);
    }

    /**
     * 合并MySQL和MongoDB的数据到Response
     */
    private ItemResponse mapToResponse(ItemBasic basic, ItemDetail detail) {
        ItemResponse.ItemResponseBuilder builder = ItemResponse.builder()
                .id(basic.getId())
                .name(basic.getName())
                .unitPrice(basic.getUnitPrice())
                .upc(basic.getUpc())
                .category(basic.getCategory())
                .availableQuantity(basic.getAvailableQuantity())
                .reservedQuantity(basic.getReservedQuantity())
                .createdAt(basic.getCreatedAt())
                .updatedAt(basic.getUpdatedAt());
        
        // 如果MongoDB有详细信息，添加到响应中
        if (detail != null) {
            builder.description(detail.getDescription())
                   .imageUrls(detail.getImageUrls())
                   .metadata(detail.getMetadata());
        }
        
        return builder.build();
    }
}
