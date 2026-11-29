package com.foodorder.dto;

public class FoodStat {

    private String foodName;
    private Long totalSold;

    public FoodStat(String foodName, Long totalSold) {
        this.foodName = foodName;
        this.totalSold = totalSold;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public Long getTotalSold() {
        return totalSold;
    }

    public void setTotalSold(Long totalSold) {
        this.totalSold = totalSold;
    }
}