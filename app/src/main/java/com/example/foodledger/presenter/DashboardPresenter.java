package com.example.foodledger.presenter;

import com.example.foodledger.model.NutritionSource;
import com.example.foodledger.model.UserSettings;
import com.example.foodledger.model.entity.DailySummary;
import com.example.foodledger.model.entity.FoodItem;
import com.example.foodledger.model.entity.GoalProgress;
import com.example.foodledger.model.entity.Meal;
import com.example.foodledger.model.entity.Nutrition;
import com.example.foodledger.service.GoalService;

import java.time.LocalDate;
import java.util.List;

public final class DashboardPresenter {
    private final GoalService goals = new GoalService();

    public DailySummary summarize(LocalDate day, List<Meal> meals, UserSettings settings) {
        Nutrition total = new Nutrition(0, 0, 0, 0);
        boolean estimated = false;
        boolean recorded = false;
        long cost = 0;
        for (Meal meal : meals) {
            if (!day.equals(meal.getEatenAt().toLocalDate())) continue;
            recorded = true;
            cost = Math.addExact(cost, meal.getTotalCostMinor());
            for (FoodItem food : meal.getItems()) {
                total = total.add(food.getPerUnit().scale(food.getConsumedUnits()));
                estimated |= food.getSource() == NutritionSource.PHOTO_ESTIMATION;
            }
        }
        return new DailySummary(day, cost, estimated, recorded, total,
                progress(total.getCaloriesKcal(), settings.getCaloriesKcal()),
                progress(total.getProteinG(), settings.getProteinG()),
                progress(total.getCarbsG(), settings.getCarbsG()),
                progress(total.getFatG(), settings.getFatG()));
    }

    private GoalProgress progress(double value, Double target) {
        if (target == null) return new GoalProgress(null, value, null, null);
        return new GoalProgress(target, value, goals.calculateRemaining(value, target),
                Math.max(0, value - target));
    }

    public Double percentage(GoalProgress value) {
        return goals.calculateProgress(value.getConsumed(), value.getTarget());
    }
}
