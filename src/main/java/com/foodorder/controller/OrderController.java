
package com.foodorder.controller;

import com.foodorder.model.Order;
import com.foodorder.model.User;
import com.foodorder.repository.OrderRepository;
import com.foodorder.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class OrderController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderController(
            OrderRepository orderRepository,
            UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // Display order success page
    @GetMapping("/order-success/{id}")
    public String showOrderSuccess(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found"));

        User user = userRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new IllegalArgumentException("User not found"));

        // Only the owner or an administrator can view the order
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !order.getUser().getId().equals(user.getId())) {
            return "redirect:/orders";
        }

        model.addAttribute("order", order);

        return "order-success";
    }

    // Display logged-in customer's order history
    @GetMapping("/orders")
    public String showOrderHistory(
            Authentication authentication,
            Model model) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new IllegalArgumentException("User not found"));

        List<Order> orders =
                orderRepository.findByUserIdOrderByOrderDateDesc(
                        user.getId());

        model.addAttribute("orders", orders);

        return "orders";
    }
}
