package com.foodorder.config;

import com.foodorder.model.Category;
import com.foodorder.model.FoodItem;
import com.foodorder.repository.CategoryRepository;
import com.foodorder.repository.FoodItemRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final FoodItemRepository foodItemRepository;

    public DataLoader(
            CategoryRepository categoryRepository,
            FoodItemRepository foodItemRepository) {

        this.categoryRepository = categoryRepository;
        this.foodItemRepository = foodItemRepository;
    }

    @Override
    public void run(String... args) {

        System.out.println(">>> DATALOADER STARTED");

        // Insert categories if they do not exist
        if (categoryRepository.count() == 0) {

            addCategory("Burgers", "Juicy burgers with fresh toppings");
            addCategory("Pizza", "Hot, cheesy and freshly baked");
            addCategory("Biryani", "Aromatic rice dishes, slow cooked");
            addCategory("Desserts", "Sweet treats to end your meal");
            addCategory("Beverages", "Cool drinks and fresh juices");
        }

        // Insert food items if the table is empty
        if (foodItemRepository.count() == 0) {

            List<Category> categories = categoryRepository.findAll();

            addFoodItem(categories, "Burgers", "Veg Burger",
                    "Fresh vegetable burger", "99");

            addFoodItem(categories, "Burgers", "Cheese Burger",
                    "Burger with extra cheese", "149");

            addFoodItem(categories, "Pizza", "Margherita Pizza",
                    "Classic cheese pizza", "199");

            addFoodItem(categories, "Pizza", "Farmhouse Pizza",
                    "Pizza with fresh vegetables", "249");

            addFoodItem(categories, "Biryani", "Veg Biryani",
                    "Aromatic vegetable biryani", "180");

            addFoodItem(categories, "Biryani", "Chicken Biryani",
                    "Traditional chicken biryani", "250");

            addFoodItem(categories, "Desserts", "Chocolate Cake",
                    "Rich chocolate cake", "100");

            addFoodItem(categories, "Beverages", "Fresh Lime Juice",
                    "Refreshing lime drink", "50");

            System.out.println(">>> 8 SAMPLE FOOD ITEMS INSERTED");
        }

        System.out.println(">>> TOTAL FOOD ITEMS: "
                + foodItemRepository.count());
    }

    private void addCategory(String name, String description) {

        Category category = new Category();
        category.setName(name);
        category.setDescription(description);

        categoryRepository.save(category);
    }

    private void addFoodItem(
            List<Category> categories,
            String categoryName,
            String name,
            String description,
            String price) {

        Category category = categories.stream()
                .filter(c -> c.getName().equals(categoryName))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Category not found: " + categoryName));

        FoodItem item = new FoodItem();

        item.setName(name);
        item.setDescription(description);
        item.setPrice(new BigDecimal(price));
        item.setAvailable(true);
        item.setCategory(category);

        foodItemRepository.save(item);
    }
}

