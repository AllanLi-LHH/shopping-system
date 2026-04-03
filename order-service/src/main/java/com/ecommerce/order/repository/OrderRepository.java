package com.ecommerce.order.repository;

import com.ecommerce.order.entity.Order;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends CassandraRepository<Order, Long> {
    
    @Query("SELECT * FROM orders WHERE user_id = ?0 ALLOW FILTERING")
    List<Order> findByUserId(Long userId);
    
    @Query("SELECT * FROM orders WHERE status = ?0 ALLOW FILTERING")
    List<Order> findByStatus(String status);
}
