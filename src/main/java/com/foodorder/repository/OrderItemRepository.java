package com.foodorder.repository;

import com.foodorder.model.OrderItem;
import com.foodorder.dto.FoodStat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderId(Long orderId);

    @Query("""
            SELECT new com.foodorder.dto.FoodStat(
                oi.foodItem.name,
                SUM(oi.quantity)
            )
            FROM OrderItem oi
            GROUP BY oi.foodItem.name
            ORDER BY SUM(oi.quantity) DESC
            """)
    List<FoodStat> findTopSellingFoods();
}
