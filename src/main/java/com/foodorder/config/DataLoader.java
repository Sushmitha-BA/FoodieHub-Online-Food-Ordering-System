
package com.foodorder.config;

import com.foodorder.model.Category;
import com.foodorder.model.FoodItem;
import com.foodorder.model.User;

import com.foodorder.repository.CategoryRepository;
import com.foodorder.repository.FoodItemRepository;
import com.foodorder.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final FoodItemRepository foodItemRepository;
    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public DataLoader(
            CategoryRepository categoryRepository,
            FoodItemRepository foodItemRepository,
            UserRepository userRepository) {

        this.categoryRepository = categoryRepository;
        this.foodItemRepository = foodItemRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {

        System.out.println(">>> DATALOADER STARTED");

        if (categoryRepository.count() == 0) {
            addCategory("Burgers", "Juicy burgers with fresh toppings");
            addCategory("Pizza", "Hot, cheesy and freshly baked");
            addCategory("Biryani", "Aromatic rice dishes, slow cooked");
            addCategory("Desserts", "Sweet treats to end your meal");
            addCategory("Beverages", "Cool drinks and fresh juices");
        }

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
        }

        // Create default admin account
        if (!userRepository.existsByEmail("admin@foodiehub.com")) {

            User admin = new User();
            admin.setFullName("Administrator");
            admin.setEmail("admin@foodiehub.com");
            admin.setPhone("9999999999");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRole("ROLE_ADMIN");

            userRepository.save(admin);

            System.out.println(">>> DEFAULT ADMIN ACCOUNT CREATED");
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
