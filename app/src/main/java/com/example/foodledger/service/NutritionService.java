
package com.example.foodledger.service;

import com.example.foodledger.model.FoodItemDraft;
import com.example.foodledger.model.MealDraft;
import java.util.ArrayList;
import java.util.List;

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
    private boolean isValidNumber(Double value) {
        return value != null
                && !Double.isNaN(value)
                && !Double.isInfinite(value)
                && value >= 0;
    }
    public List<String> validateFoodItem(FoodItemDraft item) {

        List<String> errors = new ArrayList<>();

        if (item == null) {
            errors.add("食物資料不存在");
            return errors;
        }

        if (item.getName() == null
                || item.getName().trim().isEmpty()) {
            errors.add("請輸入食物名稱");
        }

        if (item.getConsumedUnits() == null
                || !isValidNumber(item.getConsumedUnits())
                || item.getConsumedUnits() <= 0) {
            errors.add("食用份數必須大於零");
        }

        if (!isValidNumber(item.getCaloriesKcal())) {
            errors.add("熱量資料不合法");
        }

        if (!isValidNumber(item.getProteinG())) {
            errors.add("蛋白質資料不合法");
        }

        if (!isValidNumber(item.getFatG())) {
            errors.add("脂肪資料不合法");
        }

        if (!isValidNumber(item.getCarbsG())) {
            errors.add("碳水化合物資料不合法");
        }

        return errors;
    }
    public List<String> validateMeal(MealDraft meal) {

        List<String> errors = new ArrayList<>();

        if (meal == null) {
            errors.add("餐點資料不存在");
            return errors;
        }

        if (meal.getEatenAt() == null) {
            errors.add("請選擇用餐時間");
        }

        if (meal.getType() == null) {
            errors.add("請選擇餐點類型");
        }

        if (meal.getTotalCost() == null
                || meal.getTotalCost() < 0) {
            errors.add("餐費資料不合法");
        }

        if (meal.getItems().isEmpty()) {
            errors.add("至少需要新增一項食物");
        }

        for (int i = 0; i < meal.getItems().size(); i++) {

            FoodItemDraft item = meal.getItems().get(i);

            List<String> itemErrors = validateFoodItem(item);

            for (String error : itemErrors) {
                errors.add("第 " + (i + 1) + " 項食物：" + error);
            }
        }

        return errors;
    }
}
