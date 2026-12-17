
package com.example.foodledger.presenter;

import com.example.foodledger.contract.MealView;
import com.example.foodledger.model.MealDraft;
import com.example.foodledger.service.NutritionService;

import java.util.List;

public class MealPresenter {

    private final MealView view;
    private final NutritionService nutritionService;

    public MealPresenter(MealView view) {
        this.view = view;
        this.nutritionService = new NutritionService();
    }

    // 驗證餐點資料
    public boolean validateMeal(MealDraft draft) {

        List<String> errors =
                nutritionService.validateMeal(draft);

        if (!errors.isEmpty()) {
            view.showError(String.join("\n", errors));
            return false;
        }

        return true;
    }

    // 計算餐點總熱量
    public double calculateMealCalories(MealDraft draft) {
        return nutritionService.calculateMealCalories(draft);
    }

    // 計算餐點總蛋白質
    public double calculateMealProtein(MealDraft draft) {
        return nutritionService.calculateMealProtein(draft);
    }

    // 計算餐點總脂肪
    public double calculateMealFat(MealDraft draft) {
        return nutritionService.calculateMealFat(draft);
    }

    // 計算餐點總碳水化合物
    public double calculateMealCarbs(MealDraft draft) {
        return nutritionService.calculateMealCarbs(draft);
    }
}
