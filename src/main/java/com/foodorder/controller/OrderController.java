
package com.foodorder.controller;

import com.foodorder.model.Order;
import com.foodorder.repository.OrderRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class OrderController {

    private final OrderRepository orderRepository;

    public OrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping("/order-success/{id}")
    public String showOrderSuccess(
            @PathVariable Long id,
            Model model) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found"));

        model.addAttribute("order", order);

        return "order-success";
    }

    @GetMapping("/orders")
    public String showOrderHistory(Model model) {

        Long userId = 1L;

        List<Order> orders =
                orderRepository.findByUserIdOrderByOrderDateDesc(userId);

        model.addAttribute("orders", orders);

        return "orders";
    }
}
