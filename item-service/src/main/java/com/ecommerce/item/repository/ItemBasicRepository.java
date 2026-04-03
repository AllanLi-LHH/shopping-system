package com.ecommerce.item.repository;

import com.ecommerce.item.entity.ItemBasic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * MySQL Repository - 商品基本信息
 */
@Repository
public interface ItemBasicRepository extends JpaRepository<ItemBasic, Long> {
    
    Optional<ItemBasic> findByUpc(String upc);
    
    List<ItemBasic> findByCategory(String category);
    
    @Query("SELECT i FROM ItemBasic i WHERE LOWER(i.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<ItemBasic> searchByName(@Param("name") String name);
    
    List<ItemBasic> findByAvailableQuantityGreaterThan(Integer quantity);
}
