
package com.foodorder.repository;

import com.foodorder.model.Order;
import com.foodorder.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Get orders belonging to a particular customer
    List<Order> findByUserIdOrderByOrderDateDesc(Long userId);

    // Find an order using its order code
    Optional<Order> findByOrderCode(String orderCode);

    // Get all orders, newest first
    List<Order> findAllByOrderByOrderDateDesc();

    // Count orders by status
    long countByStatus(OrderStatus status);
}
