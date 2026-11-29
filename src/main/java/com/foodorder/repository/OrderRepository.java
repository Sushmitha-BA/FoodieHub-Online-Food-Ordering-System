package com.foodorder.repository;

import com.foodorder.model.Order;
import com.foodorder.model.OrderStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserIdOrderByOrderDateDesc(Long userId);

    Optional<Order> findByOrderCode(String orderCode);

    List<Order> findAllByOrderByOrderDateDesc();

    long countByStatus(OrderStatus status);
}