
package com.foodorder.config;

import com.foodorder.model.Category;
import com.foodorder.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    public DataLoader(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            addCategory("Burgers", "Juicy burgers with fresh toppings");
            addCategory("Pizza", "Hot, cheesy and freshly baked");
            addCategory("Biryani", "Aromatic rice dishes, slow cooked");
            addCategory("Desserts", "Sweet treats to end your meal");
            addCategory("Beverages", "Cool drinks and fresh juices");

            System.out.println(">>> Default categories inserted.");
        }
    }

    private void addCategory(String name, String description) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(description);
        categoryRepository.save(c);
    }
}
