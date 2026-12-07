
package com.foodorder.repository;

import com.foodorder.model.Order;
import com.foodorder.model.OrderStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
        SELECT DISTINCT o
        FROM Order o
        LEFT JOIN FETCH o.items i
        LEFT JOIN FETCH i.foodItem
        WHERE o.user.id = :userId
        ORDER BY o.orderDate DESC
        """)
    List<Order> findByUserIdOrderByOrderDateDesc(
            @Param("userId") Long userId);

    Optional<Order> findByOrderCode(String orderCode);

    List<Order> findAllByOrderByOrderDateDesc();

    long countByStatus(OrderStatus status);
}
