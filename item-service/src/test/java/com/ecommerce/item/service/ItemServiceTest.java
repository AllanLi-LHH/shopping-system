package com.ecommerce.item.service;

import com.ecommerce.common.event.InventoryEvent;
import com.ecommerce.item.dto.InventoryUpdateRequest;
import com.ecommerce.item.dto.ItemRequest;
import com.ecommerce.item.dto.ItemResponse;
import com.ecommerce.item.entity.ItemBasic;
import com.ecommerce.item.entity.ItemDetail;
import com.ecommerce.item.repository.ItemBasicRepository;
import com.ecommerce.item.repository.ItemDetailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemBasicRepository itemBasicRepository;

    @Mock
    private ItemDetailRepository itemDetailRepository;

    @Mock
    private KafkaTemplate<String, InventoryEvent> kafkaTemplate;

    @InjectMocks
    private ItemService itemService;

    private ItemBasic testItemBasic;
    private ItemDetail testItemDetail;
    private ItemRequest testItemRequest;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("brand", "Apple");
        metadata.put("model", "iPhone 15 Pro");
        metadata.put("color", "Natural Titanium");

        testItemRequest = ItemRequest.builder()
                .name("iPhone 15 Pro")
                .unitPrice(new BigDecimal("999.99"))
                .upc("UPC-001-IPHONE15PRO")
                .category("Electronics")
                .availableQuantity(100)
                .description("Latest iPhone with A17 Pro chip")
                .imageUrls(Arrays.asList("https://example.com/img1.jpg", "https://example.com/img2.jpg"))
                .metadata(metadata)
                .build();

        testItemBasic = ItemBasic.builder()
                .id(1L)
                .name("iPhone 15 Pro")
                .unitPrice(new BigDecimal("999.99"))
                .upc("UPC-001-IPHONE15PRO")
                .category("Electronics")
                .availableQuantity(100)
                .reservedQuantity(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testItemDetail = ItemDetail.builder()
                .id(1L)
                .description("Latest iPhone with A17 Pro chip")
                .imageUrls(Arrays.asList("https://example.com/img1.jpg", "https://example.com/img2.jpg"))
                .metadata(metadata)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createItem_Success() {
        // Given
        when(itemBasicRepository.save(any(ItemBasic.class))).thenReturn(testItemBasic);
        when(itemDetailRepository.save(any(ItemDetail.class))).thenReturn(testItemDetail);

        // When
        ItemResponse response = itemService.createItem(testItemRequest);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("iPhone 15 Pro", response.getName());
        assertEquals(new BigDecimal("999.99"), response.getUnitPrice());
        assertEquals("Electronics", response.getCategory());
        assertEquals(100, response.getAvailableQuantity());
        assertEquals(0, response.getReservedQuantity());
        assertEquals("Latest iPhone with A17 Pro chip", response.getDescription());
        assertNotNull(response.getImageUrls());
        assertEquals(2, response.getImageUrls().size());
        assertNotNull(response.getMetadata());
        assertEquals("Apple", response.getMetadata().get("brand"));

        verify(itemBasicRepository, times(1)).save(any(ItemBasic.class));
        verify(itemDetailRepository, times(1)).save(any(ItemDetail.class));
    }

    @Test
    void createItem_WithoutDetails_Success() {
        // Given
        ItemRequest requestWithoutDetails = ItemRequest.builder()
                .name("Simple Item")
                .unitPrice(new BigDecimal("49.99"))
                .upc("UPC-SIMPLE")
                .category("Others")
                .availableQuantity(50)
                .build();

        ItemBasic simpleItem = ItemBasic.builder()
                .id(2L)
                .name("Simple Item")
                .unitPrice(new BigDecimal("49.99"))
                .upc("UPC-SIMPLE")
                .category("Others")
                .availableQuantity(50)
                .reservedQuantity(0)
                .build();

        ItemDetail emptyDetail = ItemDetail.builder()
                .id(2L)
                .build();

        when(itemBasicRepository.save(any(ItemBasic.class))).thenReturn(simpleItem);
        when(itemDetailRepository.save(any(ItemDetail.class))).thenReturn(emptyDetail);

        // When
        ItemResponse response = itemService.createItem(requestWithoutDetails);

        // Then
        assertNotNull(response);
        assertEquals(2L, response.getId());
        assertEquals("Simple Item", response.getName());
        assertNull(response.getDescription());
        assertNull(response.getImageUrls());
        assertNull(response.getMetadata());

        verify(itemBasicRepository, times(1)).save(any(ItemBasic.class));
        verify(itemDetailRepository, times(1)).save(any(ItemDetail.class));
    }

    @Test
    void getItemById_Success() {
        // Given
        when(itemBasicRepository.findById(1L)).thenReturn(Optional.of(testItemBasic));
        when(itemDetailRepository.findById(1L)).thenReturn(Optional.of(testItemDetail));

        // When
        ItemResponse response = itemService.getItemById(1L);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("iPhone 15 Pro", response.getName());
        assertEquals("Latest iPhone with A17 Pro chip", response.getDescription());
        assertNotNull(response.getImageUrls());
        assertNotNull(response.getMetadata());

        verify(itemBasicRepository, times(1)).findById(1L);
        verify(itemDetailRepository, times(1)).findById(1L);
    }

    @Test
    void getItemById_OnlyBasicData_Success() {
        // Given
        when(itemBasicRepository.findById(1L)).thenReturn(Optional.of(testItemBasic));
        when(itemDetailRepository.findById(1L)).thenReturn(Optional.empty());

        // When
        ItemResponse response = itemService.getItemById(1L);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("iPhone 15 Pro", response.getName());
        assertNull(response.getDescription());

        verify(itemBasicRepository, times(1)).findById(1L);
        verify(itemDetailRepository, times(1)).findById(1L);
    }

    @Test
    void getItemById_NotFound_ThrowsException() {
        // Given
        when(itemBasicRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            itemService.getItemById(999L);
        });

        assertEquals("Item not found", exception.getMessage());
        verify(itemBasicRepository, times(1)).findById(999L);
        verify(itemDetailRepository, never()).findById(anyLong());
    }

    @Test
    void getAllItems_Success() {
        // Given
        List<ItemBasic> items = Arrays.asList(testItemBasic);
        when(itemBasicRepository.findAll()).thenReturn(items);
        when(itemDetailRepository.findById(1L)).thenReturn(Optional.of(testItemDetail));

        // When
        List<ItemResponse> responses = itemService.getAllItems();

        // Then
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("iPhone 15 Pro", responses.get(0).getName());

        verify(itemBasicRepository, times(1)).findAll();
    }

    @Test
    void getItemsByCategory_Success() {
        // Given
        List<ItemBasic> items = Arrays.asList(testItemBasic);
        when(itemBasicRepository.findByCategory("Electronics")).thenReturn(items);
        when(itemDetailRepository.findById(1L)).thenReturn(Optional.of(testItemDetail));

        // When
        List<ItemResponse> responses = itemService.getItemsByCategory("Electronics");

        // Then
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("Electronics", responses.get(0).getCategory());

        verify(itemBasicRepository, times(1)).findByCategory("Electronics");
    }

    @Test
    void searchItems_Success() {
        // Given
        List<ItemBasic> items = Arrays.asList(testItemBasic);
        when(itemBasicRepository.searchByName("iPhone")).thenReturn(items);
        when(itemDetailRepository.findById(1L)).thenReturn(Optional.of(testItemDetail));

        // When
        List<ItemResponse> responses = itemService.searchItems("iPhone");

        // Then
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertTrue(responses.get(0).getName().contains("iPhone"));

        verify(itemBasicRepository, times(1)).searchByName("iPhone");
    }

    @Test
    void updateItem_Success() {
        // Given
        ItemRequest updateRequest = ItemRequest.builder()
                .name("iPhone 15 Pro Max")
                .unitPrice(new BigDecimal("1199.99"))
                .category("Electronics")
                .description("Updated description")
                .build();

        ItemBasic updatedBasic = ItemBasic.builder()
                .id(1L)
                .name("iPhone 15 Pro Max")
                .unitPrice(new BigDecimal("1199.99"))
                .upc("UPC-001-IPHONE15PRO")
                .category("Electronics")
                .availableQuantity(100)
                .reservedQuantity(0)
                .build();

        ItemDetail updatedDetail = ItemDetail.builder()
                .id(1L)
                .description("Updated description")
                .build();

        when(itemBasicRepository.findById(1L)).thenReturn(Optional.of(testItemBasic));
        when(itemDetailRepository.findById(1L)).thenReturn(Optional.of(testItemDetail));
        when(itemBasicRepository.save(any(ItemBasic.class))).thenReturn(updatedBasic);
        when(itemDetailRepository.save(any(ItemDetail.class))).thenReturn(updatedDetail);

        // When
        ItemResponse response = itemService.updateItem(1L, updateRequest);

        // Then
        assertNotNull(response);
        assertEquals("iPhone 15 Pro Max", response.getName());
        assertEquals(new BigDecimal("1199.99"), response.getUnitPrice());
        assertEquals("Updated description", response.getDescription());

        verify(itemBasicRepository, times(1)).save(any(ItemBasic.class));
        verify(itemDetailRepository, times(1)).save(any(ItemDetail.class));
    }

    @Test
    void updateItem_NotFound_ThrowsException() {
        // Given
        when(itemBasicRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            itemService.updateItem(999L, testItemRequest);
        });

        assertEquals("Item not found", exception.getMessage());
        verify(itemBasicRepository, never()).save(any(ItemBasic.class));
    }

    @Test
    void deleteItem_Success() {
        // Given
        doNothing().when(itemBasicRepository).deleteById(1L);
        doNothing().when(itemDetailRepository).deleteById(1L);

        // When
        itemService.deleteItem(1L);

        // Then
        verify(itemBasicRepository, times(1)).deleteById(1L);
        verify(itemDetailRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteItem_CallsRepositories() {
        // Given
        doNothing().when(itemBasicRepository).deleteById(999L);
        doNothing().when(itemDetailRepository).deleteById(999L);

        // When
        itemService.deleteItem(999L);

        // Then
        verify(itemBasicRepository, times(1)).deleteById(999L);
        verify(itemDetailRepository, times(1)).deleteById(999L);
    }

    @Test
    void updateInventory_Reserve_Success() {
        // Given
        InventoryUpdateRequest request = InventoryUpdateRequest.builder()
                .operation("RESERVE")
                .quantity(10)
                .orderId(1L)
                .build();

        ItemBasic updatedItem = ItemBasic.builder()
                .id(1L)
                .name("iPhone 15 Pro")
                .unitPrice(new BigDecimal("999.99"))
                .upc("UPC-001-IPHONE15PRO")
                .category("Electronics")
                .availableQuantity(90)
                .reservedQuantity(10)
                .build();

        when(itemBasicRepository.findById(1L)).thenReturn(Optional.of(testItemBasic));
        when(itemBasicRepository.save(any(ItemBasic.class))).thenReturn(updatedItem);
        when(itemDetailRepository.findById(1L)).thenReturn(Optional.of(testItemDetail));

        // When
        ItemResponse response = itemService.updateInventory(1L, request);

        // Then
        assertNotNull(response);
        assertEquals(90, response.getAvailableQuantity());
        assertEquals(10, response.getReservedQuantity());

        verify(itemBasicRepository, times(1)).save(any(ItemBasic.class));
        verify(kafkaTemplate, times(1)).send(eq("inventory-events"), any(InventoryEvent.class));
    }

    @Test
    void updateInventory_Reserve_InsufficientInventory_ThrowsException() {
        // Given
        InventoryUpdateRequest request = InventoryUpdateRequest.builder()
                .operation("RESERVE")
                .quantity(150)
                .orderId(1L)
                .build();

        when(itemBasicRepository.findById(1L)).thenReturn(Optional.of(testItemBasic));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            itemService.updateInventory(1L, request);
        });

        assertEquals("Insufficient inventory", exception.getMessage());
        verify(itemBasicRepository, never()).save(any(ItemBasic.class));
        verify(kafkaTemplate, never()).send(anyString(), any(InventoryEvent.class));
    }

    @Test
    void updateInventory_Release_Success() {
        // Given
        testItemBasic.setAvailableQuantity(90);
        testItemBasic.setReservedQuantity(10);

        InventoryUpdateRequest request = InventoryUpdateRequest.builder()
                .operation("RELEASE")
                .quantity(5)
                .orderId(1L)
                .build();

        ItemBasic updatedItem = ItemBasic.builder()
                .id(1L)
                .availableQuantity(95)
                .reservedQuantity(5)
                .build();

        when(itemBasicRepository.findById(1L)).thenReturn(Optional.of(testItemBasic));
        when(itemBasicRepository.save(any(ItemBasic.class))).thenReturn(updatedItem);
        when(itemDetailRepository.findById(1L)).thenReturn(Optional.of(testItemDetail));

        // When
        ItemResponse response = itemService.updateInventory(1L, request);

        // Then
        assertNotNull(response);
        assertEquals(95, response.getAvailableQuantity());
        assertEquals(5, response.getReservedQuantity());

        verify(kafkaTemplate, times(1)).send(eq("inventory-events"), any(InventoryEvent.class));
    }

    @Test
    void updateInventory_Update_Success() {
        // Given
        InventoryUpdateRequest request = InventoryUpdateRequest.builder()
                .operation("UPDATE")
                .quantity(200)
                .build();

        ItemBasic updatedItem = ItemBasic.builder()
                .id(1L)
                .availableQuantity(200)
                .reservedQuantity(0)
                .build();

        when(itemBasicRepository.findById(1L)).thenReturn(Optional.of(testItemBasic));
        when(itemBasicRepository.save(any(ItemBasic.class))).thenReturn(updatedItem);
        when(itemDetailRepository.findById(1L)).thenReturn(Optional.of(testItemDetail));

        // When
        ItemResponse response = itemService.updateInventory(1L, request);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getAvailableQuantity());

        verify(kafkaTemplate, times(1)).send(eq("inventory-events"), any(InventoryEvent.class));
    }

    @Test
    void updateInventory_ItemNotFound_ThrowsException() {
        // Given
        InventoryUpdateRequest request = InventoryUpdateRequest.builder()
                .operation("UPDATE")
                .quantity(100)
                .build();

        when(itemBasicRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            itemService.updateInventory(999L, request);
        });

        assertEquals("Item not found", exception.getMessage());
        verify(kafkaTemplate, never()).send(anyString(), any(InventoryEvent.class));
    }

    @Test
    void createItem_WithMetadata_PreservesAllFields() {
        // Given
        Map<String, Object> complexMetadata = new HashMap<>();
        complexMetadata.put("brand", "Samsung");
        complexMetadata.put("specs", Map.of("ram", "8GB", "storage", "256GB"));
        complexMetadata.put("features", Arrays.asList("5G", "Waterproof"));

        ItemRequest complexRequest = ItemRequest.builder()
                .name("Galaxy S24")
                .unitPrice(new BigDecimal("899.99"))
                .upc("UPC-GALAXY")
                .category("Electronics")
                .availableQuantity(50)
                .metadata(complexMetadata)
                .build();

        ItemBasic savedBasic = ItemBasic.builder()
                .id(3L)
                .name("Galaxy S24")
                .build();

        ItemDetail savedDetail = ItemDetail.builder()
                .id(3L)
                .metadata(complexMetadata)
                .build();

        when(itemBasicRepository.save(any(ItemBasic.class))).thenReturn(savedBasic);
        when(itemDetailRepository.save(any(ItemDetail.class))).thenReturn(savedDetail);

        // When
        ItemResponse response = itemService.createItem(complexRequest);

        // Then
        assertNotNull(response.getMetadata());
        assertEquals("Samsung", response.getMetadata().get("brand"));
        assertTrue(response.getMetadata().containsKey("specs"));
        assertTrue(response.getMetadata().containsKey("features"));
    }
}
