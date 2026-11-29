package com.foodorder.controller;

import com.foodorder.model.CartItem;
import com.foodorder.model.Order;
import com.foodorder.model.OrderItem;
import com.foodorder.model.OrderStatus;
import com.foodorder.repository.CartItemRepository;
import com.foodorder.repository.OrderRepository;
import com.foodorder.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Controller
public class CheckoutController {

    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public CheckoutController(
            CartItemRepository cartItemRepository,
            OrderRepository orderRepository,
            UserRepository userRepository) {

        this.cartItemRepository = cartItemRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/checkout")
    public String showCheckout(Model model) {

        Long userId = 1L;

        List<CartItem> cartItems =
                cartItemRepository.findByUserId(userId);

        if (cartItems.isEmpty()) {
            return "redirect:/cart";
        }

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cartItems) {
            BigDecimal subtotal = item.getFoodItem().getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            total = total.add(subtotal);
        }

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("total", total);

        return "checkout";
    }

    @PostMapping("/checkout/place-order")
    @Transactional
    public String placeOrder(
            @RequestParam String deliveryAddress,
            @RequestParam String phone,
            @RequestParam(defaultValue = "COD") String paymentMethod,
            Model model) {

        Long userId = 1L;

        List<CartItem> cartItems =
                cartItemRepository.findByUserId(userId);

        if (cartItems.isEmpty()) {
            return "redirect:/cart";
        }

        Order order = new Order();

        order.setUser(userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")));

        order.setOrderCode("FO-" +
                LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-" + UUID.randomUUID().toString().substring(0, 4));

        order.setDeliveryAddress(deliveryAddress);
        order.setPhone(phone);
        order.setPaymentMethod(paymentMethod);
        order.setStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(order);
            orderItem.setFoodItem(cartItem.getFoodItem());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getFoodItem().getPrice());

            order.getItems().add(orderItem);

            BigDecimal subtotal = orderItem.getUnitPrice()
                    .multiply(BigDecimal.valueOf(orderItem.getQuantity()));

            total = total.add(subtotal);
        }

        order.setTotalAmount(total);

        Order savedOrder = orderRepository.save(order);

        cartItemRepository.deleteByUserId(userId);

        return "redirect:/order-success/" + savedOrder.getId();
    }
}