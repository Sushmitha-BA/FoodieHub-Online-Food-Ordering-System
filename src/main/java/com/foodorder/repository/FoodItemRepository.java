
package com.foodorder.repository;

import com.foodorder.model.FoodItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {

    @Query("SELECT f FROM FoodItem f JOIN FETCH f.category WHERE f.category.id = :categoryId")
    List<FoodItem> findByCategoryId(@Param("categoryId") Long categoryId);

    @Query("SELECT f FROM FoodItem f JOIN FETCH f.category WHERE LOWER(f.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<FoodItem> findByNameContainingIgnoreCase(@Param("keyword") String keyword);

    @Query("SELECT f FROM FoodItem f JOIN FETCH f.category")
    List<FoodItem> findAllWithCategory();
}

