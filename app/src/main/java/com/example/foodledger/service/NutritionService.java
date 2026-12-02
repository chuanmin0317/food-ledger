
package com.example.foodledger.service;

import com.example.foodledger.model.FoodItemDraft;
import com.example.foodledger.model.MealDraft;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

public class NutritionService {

    // 計算單項食物熱量
    public double calculateItemCalories(FoodItemDraft item) {
        validateItemReference(item);
        return safeMultiply(
                item.getCaloriesKcal(),
                item.getConsumedUnits());
    }

    // 計算單項食物蛋白質
    public double calculateItemProtein(FoodItemDraft item) {
        validateItemReference(item);
        return safeMultiply(
                item.getProteinG(),
                item.getConsumedUnits());
    }

    // 計算單項食物脂肪
    public double calculateItemFat(FoodItemDraft item) {
        validateItemReference(item);
        return safeMultiply(
                item.getFatG(),
                item.getConsumedUnits());
    }

    // 計算單項食物碳水化合物
    public double calculateItemCarbs(FoodItemDraft item) {
        validateItemReference(item);
        return safeMultiply(
                item.getCarbsG(),
                item.getConsumedUnits());
    }

    // 計算整餐總熱量
    public double calculateMealCalories(MealDraft meal) {
        return calculateMealTotal(
                meal, this::calculateItemCalories);
    }

    // 計算整餐總蛋白質
    public double calculateMealProtein(MealDraft meal) {
        return calculateMealTotal(
                meal, this::calculateItemProtein);
    }

    // 計算整餐總脂肪
    public double calculateMealFat(MealDraft meal) {
        return calculateMealTotal(
                meal, this::calculateItemFat);
    }

    // 計算整餐總碳水化合物
    public double calculateMealCarbs(MealDraft meal) {
        return calculateMealTotal(
                meal, this::calculateItemCarbs);
    }

    // 共用餐點加總方法
    private double calculateMealTotal(
            MealDraft meal,
            ToDoubleFunction<FoodItemDraft> calculator) {

        if (meal == null) {
            throw new IllegalArgumentException(
                    "Meal must not be null");
        }

        double total = 0.0;

        for (FoodItemDraft item : meal.getItems()) {
            total = safeAdd(
                    total,
                    calculator.applyAsDouble(item));
        }

        return total;
    }

    // 確認食物物件存在
    private void validateItemReference(FoodItemDraft item) {
        if (item == null) {
            throw new IllegalArgumentException(
                    "Food item must not be null");
        }
    }

    // 未輸入的數值以零計算，拒絕非法數值
    private double safeValue(Double value) {

        if (value == null) {
            return 0.0;
        }

        if (!isValidNumber(value)) {
            throw new IllegalArgumentException(
                    "Invalid nutrition value");
        }

        return value;
    }

    // 安全乘法
    private double safeMultiply(Double value, Double units) {

        double result = safeValue(value) * safeValue(units);

        if (!Double.isFinite(result)) {
            throw new ArithmeticException(
                    "Nutrition multiplication overflow");
        }

        return result;
    }

    // 安全加法
    private double safeAdd(double first, double second) {

        double result = first + second;

        if (!Double.isFinite(result)) {
            throw new ArithmeticException(
                    "Nutrition addition overflow");
        }

        return result;
    }

    // 驗證數值是否合法
    private boolean isValidNumber(Double value) {
        return value != null
                && Double.isFinite(value)
                && value >= 0;
    }

    // 驗證單項食物資料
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

        if (!isValidNumber(item.getConsumedUnits())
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

        // 基本資料合法後，確認營養計算不會溢位
        if (errors.isEmpty()) {
            try {
                calculateItemCalories(item);
                calculateItemProtein(item);
                calculateItemFat(item);
                calculateItemCarbs(item);
            } catch (ArithmeticException e) {
                errors.add("食物營養數值超出計算範圍");
            }
        }

        return errors;
    }

    // 驗證整筆餐點資料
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

        // 所有資料合法後，確認整餐加總不會溢位
        if (errors.isEmpty()) {
            try {
                calculateMealCalories(meal);
                calculateMealProtein(meal);
                calculateMealFat(meal);
                calculateMealCarbs(meal);
            } catch (ArithmeticException e) {
                errors.add("餐點營養總量超出計算範圍");
            }
        }

        return errors;
    }
}
