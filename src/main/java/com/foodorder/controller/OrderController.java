
package com.foodorder.controller;

import com.foodorder.model.Order;
import com.foodorder.model.OrderItem;
import com.foodorder.model.User;
import com.foodorder.repository.OrderRepository;
import com.foodorder.repository.UserRepository;

import org.hibernate.Hibernate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class OrderController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderController(OrderRepository orderRepository,
                           UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/order-success/{id}")
    @Transactional(readOnly = true)
    public String showOrderSuccess(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !order.getUser().getId().equals(user.getId())) {
            return "redirect:/orders";
        }

        Hibernate.initialize(order.getItems());

        for (OrderItem item : order.getItems()) {
            Hibernate.initialize(item.getFoodItem());
        }

        model.addAttribute("order", order);
        return "order-success";
    }

    @GetMapping("/orders")
    @Transactional(readOnly = true)
    public String showOrderHistory(
            Authentication authentication,
            Model model) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> orders =
                orderRepository.findByUserIdOrderByOrderDateDesc(user.getId());

        for (Order order : orders) {
            Hibernate.initialize(order.getItems());

            for (OrderItem item : order.getItems()) {
                Hibernate.initialize(item.getFoodItem());
            }
        }

        model.addAttribute("orders", orders);
        return "orders";
    }
}
