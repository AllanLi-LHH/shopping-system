package com.ecommerce.item.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.item.dto.InventoryUpdateRequest;
import com.ecommerce.item.dto.ItemRequest;
import com.ecommerce.item.dto.ItemResponse;
import com.ecommerce.item.service.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
@Tag(name = "Item", description = "Item and inventory management endpoints")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping
    @Operation(summary = "Create a new item")
    public ResponseEntity<ApiResponse<ItemResponse>> createItem(@RequestBody ItemRequest request) {
        try {
            ItemResponse response = itemService.createItem(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Item created successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get item by ID")
    public ResponseEntity<ApiResponse<ItemResponse>> getItem(@PathVariable Long id) {
        try {
            ItemResponse response = itemService.getItemById(id);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    @Operation(summary = "Get all items")
    public ResponseEntity<ApiResponse<List<ItemResponse>>> getAllItems() {
        List<ItemResponse> items = itemService.getAllItems();
        return ResponseEntity.ok(ApiResponse.success(items));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Get items by category")
    public ResponseEntity<ApiResponse<List<ItemResponse>>> getItemsByCategory(@PathVariable String category) {
        List<ItemResponse> items = itemService.getItemsByCategory(category);
        return ResponseEntity.ok(ApiResponse.success(items));
    }

    @GetMapping("/search")
    @Operation(summary = "Search items by name")
    public ResponseEntity<ApiResponse<List<ItemResponse>>> searchItems(@RequestParam String query) {
        List<ItemResponse> items = itemService.searchItems(query);
        return ResponseEntity.ok(ApiResponse.success(items));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update item")
    public ResponseEntity<ApiResponse<ItemResponse>> updateItem(
            @PathVariable Long id,
            @RequestBody ItemRequest request) {
        try {
            ItemResponse response = itemService.updateItem(id, request);
            return ResponseEntity.ok(ApiResponse.success("Item updated successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete item")
    public ResponseEntity<ApiResponse<Void>> deleteItem(@PathVariable Long id) {
        try {
            itemService.deleteItem(id);
            return ResponseEntity.ok(ApiResponse.success("Item deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("/{id}/inventory")
    @Operation(summary = "Update inventory")
    public ResponseEntity<ApiResponse<ItemResponse>> updateInventory(
            @PathVariable Long id,
            @RequestBody InventoryUpdateRequest request) {
        try {
            ItemResponse response = itemService.updateInventory(id, request);
            return ResponseEntity.ok(ApiResponse.success("Inventory updated successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
