package com.ecommerce.item.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * MongoDB Document - 存储商品详细属性
 * 包含：描述、图片、元数据等扩展信息
 * 通过id字段与MySQL中的ItemBasic关联（相同ID）
 */
@Document(collection = "item_details")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemDetail {
    
    @Id
    private Long id;  // 与MySQL中的ItemBasic使用相同的ID
    
    private String description;  // 详细描述
    
    private List<String> imageUrls;  // 商品图片URL列表
    
    // 灵活的元数据存储（不同类别商品可以有不同的属性）
    // 例如：手机 -> {"屏幕尺寸": "6.7英寸", "处理器": "A17"}
    //      衣服 -> {"尺码": "XL", "材质": "棉"}
    private Map<String, Object> metadata;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
