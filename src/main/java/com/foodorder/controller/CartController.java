
package com.foodorder.controller;

import com.foodorder.model.CartItem;
import com.foodorder.service.CartService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/cart")
    public String viewCart(Model model) {
        Long userId = 1L;
        List<CartItem> cartItems = cartService.getCartItems(userId);
        model.addAttribute("cartItems", cartItems);
        return "cart";
    }

    @GetMapping("/cart/add/{foodItemId}")
    public String addToCart(@PathVariable Long foodItemId) {
        Long userId = 1L;
        cartService.addToCart(userId, foodItemId);
        return "redirect:/cart";
    }

    @GetMapping("/cart/remove/{cartItemId}")
    public String removeFromCart(@PathVariable Long cartItemId) {
        cartService.removeFromCart(cartItemId);
        return "redirect:/cart";
    }

    @GetMapping("/cart/clear")
    public String clearCart() {
        Long userId = 1L;
        cartService.clearCart(userId);
        return "redirect:/cart";
    }
}
