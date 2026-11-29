
package com.foodorder.service;

import com.foodorder.model.CartItem;
import com.foodorder.model.FoodItem;
import com.foodorder.model.User;
import com.foodorder.repository.CartItemRepository;
import com.foodorder.repository.FoodItemRepository;
import com.foodorder.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final FoodItemRepository foodItemRepository;
    private final UserRepository userRepository;

    public CartService(
            CartItemRepository cartItemRepository,
            FoodItemRepository foodItemRepository,
            UserRepository userRepository) {

        this.cartItemRepository = cartItemRepository;
        this.foodItemRepository = foodItemRepository;
        this.userRepository = userRepository;
    }

    public List<CartItem> getCartItems(Long userId) {
        return cartItemRepository.findByUserId(userId);
    }

    @Transactional
    public CartItem addToCart(Long userId, Long foodItemId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        FoodItem foodItem = foodItemRepository.findById(foodItemId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Food item not found"));

        CartItem cartItem;

        var existing = cartItemRepository
                .findByUserIdAndFoodItemId(userId, foodItemId);

        if (existing.isPresent()) {
            cartItem = existing.get();
            cartItem.setQuantity(cartItem.getQuantity() + 1);
        } else {
            cartItem = new CartItem();
            cartItem.setQuantity(1);
        }

        cartItem.setUser(user);
        cartItem.setFoodItem(foodItem);

        return cartItemRepository.save(cartItem);
    }

    public void removeFromCart(Long cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }

    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}