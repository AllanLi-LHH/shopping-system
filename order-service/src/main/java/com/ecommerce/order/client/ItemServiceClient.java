package com.ecommerce.order.client;

import com.ecommerce.common.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "item-service")
public interface ItemServiceClient {
    
    @GetMapping("/api/items/{id}")
    ApiResponse<ItemDTO> getItem(@PathVariable("id") Long id);
}
