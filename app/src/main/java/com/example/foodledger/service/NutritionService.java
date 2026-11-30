
package com.example.foodledger.service;

import com.example.foodledger.model.FoodItemDraft;
import com.example.foodledger.model.MealDraft;

public class NutritionService {

    // 計算單一食物的總熱量
    public double calculateItemCalories(FoodItemDraft item) {
        return safeValue(item.getCaloriesKcal())
                * safeValue(item.getConsumedUnits());
    }

    // 計算單一食物的總蛋白質
    public double calculateItemProtein(FoodItemDraft item) {
        return safeValue(item.getProteinG())
                * safeValue(item.getConsumedUnits());
    }

    // 計算單一食物的總脂肪
    public double calculateItemFat(FoodItemDraft item) {
        return safeValue(item.getFatG())
                * safeValue(item.getConsumedUnits());
    }

    // 計算單一食物的總碳水化合物
    public double calculateItemCarbs(FoodItemDraft item) {
        return safeValue(item.getCarbsG())
                * safeValue(item.getConsumedUnits());
    }

    // 計算整餐總熱量
    public double calculateMealCalories(MealDraft meal) {
        double total = 0;

        for (FoodItemDraft item : meal.getItems()) {
            total += calculateItemCalories(item);
        }

        return total;
    }

    // 計算整餐總蛋白質
    public double calculateMealProtein(MealDraft meal) {
        double total = 0;

        for (FoodItemDraft item : meal.getItems()) {
            total += calculateItemProtein(item);
        }

        return total;
    }

    // 計算整餐總脂肪
    public double calculateMealFat(MealDraft meal) {
        double total = 0;

        for (FoodItemDraft item : meal.getItems()) {
            total += calculateItemFat(item);
        }

        return total;
    }

    // 計算整餐總碳水化合物
    public double calculateMealCarbs(MealDraft meal) {
        double total = 0;

        for (FoodItemDraft item : meal.getItems()) {
            total += calculateItemCarbs(item);
        }

        return total;
    }

    // 避免數值為 null 時發生錯誤
    private double safeValue(Double value) {
        return value == null ? 0.0 : value;
    }
}
