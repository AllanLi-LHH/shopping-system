package com.ecommerce.item.repository;

import com.ecommerce.item.entity.ItemDetail;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * MongoDB Repository - 商品详细信息
 */
@Repository
public interface ItemDetailRepository extends MongoRepository<ItemDetail, Long> {
    // MongoDB主要用于读取详细信息，基本查询方法已由MongoRepository提供
}
