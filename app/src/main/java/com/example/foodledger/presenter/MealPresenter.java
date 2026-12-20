
package com.example.foodledger.presenter;

import com.example.foodledger.model.FoodItemDraft;
import com.example.foodledger.model.entity.FoodItem;
import com.example.foodledger.model.entity.Meal;
import com.example.foodledger.model.entity.Nutrition;
import com.example.foodledger.repository.MealRepository;
import java.util.ArrayList;
import java.util.UUID;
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

    public boolean validateItem(FoodItemDraft item) {
        List<String> errors = nutritionService.validateFoodItem(item);
        if (errors.isEmpty()) return true;
        view.showError(String.join("\n", errors));
        return false;
    }

    public MealDraft load(MealRepository repository, String id, boolean copy) {
        Meal meal = repository.findById(id);
        if (meal == null) throw new IllegalArgumentException("餐點已不存在");
        MealDraft draft = new MealDraft(copy ? null : id);
        if (!copy) draft.setEatenAt(meal.getEatenAt());
        draft.setType(meal.getType());
        draft.setTotalCost(meal.getTotalCostMinor());
        for (FoodItem item : meal.getItems()) {
            FoodItemDraft food = new FoodItemDraft();
            food.setName(item.getName());
            food.setUnitDescription(item.getUnitDescription());
            food.setConsumedUnits(item.getConsumedUnits());
            food.setSource(item.getSource());
            Nutrition per = item.getPerUnit();
            food.setCaloriesKcal(per.getCaloriesKcal());
            food.setProteinG(per.getProteinG());
            food.setCarbsG(per.getCarbsG());
            food.setFatG(per.getFatG());
            draft.getItems().add(food);
        }
        return draft;
    }

    public void delete(MealRepository repository, String id) {
        repository.delete(id);
    }

    public void save(MealRepository repository, MealDraft currentDraft, String newMealId) {
        long cost = currentDraft.getTotalCost();
        List<FoodItemDraft> drafts = currentDraft.getItems();
        List<FoodItem> items = new ArrayList<>();
        for (FoodItemDraft draft : drafts) {
            try {
                Nutrition perUnit = new Nutrition(requiredNumber(draft.getCaloriesKcal()),
                        requiredNumber(draft.getProteinG()), requiredNumber(draft.getCarbsG()),
                        requiredNumber(draft.getFatG()));
                items.add(new FoodItem(UUID.randomUUID().toString(), draft.getName(),
                        draft.getUnitDescription(), requiredNumber(draft.getConsumedUnits()),
                        perUnit, draft.getSource()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("請確認第 " + (items.size() + 1)
                        + " 個品項的品名、基準單位、正數份量及四項非負營養數值。", e);
            }
        }

        String existingId = currentDraft.getExistingMealId();
        repository.save(new Meal(existingId == null ? newMealId : existingId, currentDraft.getEatenAt(),
                currentDraft.getType(), cost, items));
    }

    private static double requiredNumber(Double value) {
        if (value == null) {
            throw new IllegalArgumentException("缺少數值");
        }
        return value;
    }

}
