
package com.foodorder.controller;

import com.foodorder.repository.FoodItemRepository;
import com.foodorder.repository.CategoryRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MenuController {

    private final FoodItemRepository foodItemRepository;
    private final CategoryRepository categoryRepository;

    public MenuController(
            FoodItemRepository foodItemRepository,
            CategoryRepository categoryRepository) {

        this.foodItemRepository = foodItemRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/menu")
    public String showMenu(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            Model model) {

        if (categoryId != null) {

            model.addAttribute(
                    "foodItems",
                    foodItemRepository.findByCategoryId(categoryId)
            );

        } else if (keyword != null && !keyword.isBlank()) {

            model.addAttribute(
                    "foodItems",
                    foodItemRepository.findByNameContainingIgnoreCase(keyword)
            );

        } else {

            model.addAttribute(
                    "foodItems",
                    foodItemRepository.findAllWithCategory()
            );
        }

        model.addAttribute(
                "categories",
                categoryRepository.findAll()
        );

        return "menu";
    }
}
