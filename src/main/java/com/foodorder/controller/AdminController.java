
package com.foodorder.controller;

import com.foodorder.dto.FoodStat;
import com.foodorder.model.*;
import com.foodorder.repository.*;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final FoodItemRepository foodItemRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;

    public AdminController(
            FoodItemRepository foodItemRepository,
            CategoryRepository categoryRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            UserRepository userRepository) {

        this.foodItemRepository = foodItemRepository;
        this.categoryRepository = categoryRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.userRepository = userRepository;
    }

    // Admin dashboard
    @GetMapping
    public String dashboard(Model model) {

        List<Order> orders =
                orderRepository.findAllByOrderByOrderDateDesc();

        BigDecimal revenue = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        LocalDate today = LocalDate.now();

        long todayOrders = orders.stream()
                .filter(o -> o.getOrderDate() != null
                        && o.getOrderDate().toLocalDate().equals(today))
                .count();

        model.addAttribute("revenue", revenue);
        model.addAttribute("todayOrders", todayOrders);
        model.addAttribute("totalOrders", orders.size());

        model.addAttribute("pendingOrders",
                orderRepository.countByStatus(OrderStatus.PENDING));

        model.addAttribute("confirmedOrders",
                orderRepository.countByStatus(OrderStatus.CONFIRMED));

        model.addAttribute("preparingOrders",
                orderRepository.countByStatus(OrderStatus.PREPARING));

        model.addAttribute("deliveredOrders",
                orderRepository.countByStatus(OrderStatus.DELIVERED));

        model.addAttribute("topFoods",
                orderItemRepository.findTopSellingFoods());

        model.addAttribute("recentOrders",
                orders.stream().limit(5).toList());

        return "admin/dashboard";
    }

    // Display all food items
    @GetMapping("/foods")
    public String foods(Model model) {

        model.addAttribute("foods", foodItemRepository.findAll());

        return "admin/foods";
    }

    // Show add food form
    @GetMapping("/foods/add")
    public String addFoodForm(Model model) {

        model.addAttribute("foodItem", new FoodItem());
        model.addAttribute("categories", categoryRepository.findAll());

        return "admin/food-form";
    }

    // Save new or edited food item
    @PostMapping("/foods/save")
    public String saveFood(
            @ModelAttribute("foodItem") FoodItem foodItem,
            @RequestParam Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));

        foodItem.setCategory(category);

        foodItemRepository.save(foodItem);

        return "redirect:/admin/foods";
    }

    // Show edit food form
    @GetMapping("/foods/edit/{id}")
    public String editFoodForm(
            @PathVariable Long id,
            Model model) {

        FoodItem foodItem = foodItemRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Food item not found"));

        model.addAttribute("foodItem", foodItem);
        model.addAttribute("categories", categoryRepository.findAll());

        return "admin/food-form";
    }

    // Delete food item
    @GetMapping("/foods/delete/{id}")
    public String deleteFood(@PathVariable Long id) {

        foodItemRepository.deleteById(id);

        return "redirect:/admin/foods";
    }

    // Display all orders
    @GetMapping("/orders")
    public String orders(Model model) {

        model.addAttribute(
                "orders",
                orderRepository.findAllByOrderByOrderDateDesc()
        );

        model.addAttribute("statuses", OrderStatus.values());

        return "admin/orders";
    }

    // Update order status
    @PostMapping("/orders/update-status/{id}")
    public String updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found"));

        order.setStatus(status);
        orderRepository.save(order);

        return "redirect:/admin/orders";
    }

    // Display registered customers
    @GetMapping("/customers")
    public String customers(Model model) {

        model.addAttribute("customers", userRepository.findAll());

        return "admin/customers";
    }
}
