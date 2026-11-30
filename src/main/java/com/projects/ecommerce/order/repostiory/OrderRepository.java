package com.projects.ecommerce.order.repostiory;

import com.projects.ecommerce.order.model.Order;
import com.projects.ecommerce.order.model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    List<Order> findByUserId(Integer userId);
    
    Page<Order> findByUserId(Integer userId, Pageable pageable);
    
    Page<Order> findByUserIdAndStatus(Integer userId, OrderStatus status, Pageable pageable);
    
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
    
    @Query("SELECT oi.orderVariation.productId AS productId, SUM(oi.quantity) AS totalSold " +
           "FROM OrderItem oi GROUP BY oi.orderVariation.productId ORDER BY totalSold DESC")
    List<Map<String, Object>> findProductsByTotalSold();
}