package com.example.foodledger.service;

import com.example.foodledger.model.UserSettings;

import java.util.ArrayList;
import java.util.List;

public class ReminderPolicy {

    private final GoalService goalService;

    public ReminderPolicy() {

        this.goalService = new GoalService();
    }

    // 判斷是否需要發送提醒
    public boolean shouldRemind(
            UserSettings settings,
            boolean alreadyRemindedToday,
            int mealCount,
            double calories,
            double protein,
            double fat,
            double carbs) {

        // 使用者未開啟提醒
        if (settings == null
                || !settings.isReminderEnabled()) {

            return false;
        }

        // 今天已經提醒過
        if (alreadyRemindedToday) {

            return false;
        }

        // 沒有設定任何營養目標
        if (!hasAnyGoal(settings)) {

            return false;
        }

        // 今天尚未記錄任何餐點
        if (mealCount == 0) {

            return true;
        }

        // 判斷是否存在尚未達成的目標
        return !getUnmetGoals(
                settings,
                calories,
                protein,
                fat,
                carbs
        ).isEmpty();
    }

    // 判斷是否至少設定一項營養目標
    public boolean hasAnyGoal(UserSettings settings) {

        return goalService.hasAnyGoal(settings);
    }

    // 取得所有尚未達成的營養目標
    public List<String> getUnmetGoals(
            UserSettings settings,
            double calories,
            double protein,
            double fat,
            double carbs) {

        List<String> unmetGoals = new ArrayList<>();

        if (settings == null) {

            return unmetGoals;
        }

        if (isBelowGoal(
                calories,
                settings.getCaloriesKcal())) {

            unmetGoals.add("熱量");
        }

        if (isBelowGoal(
                protein,
                settings.getProteinG())) {

            unmetGoals.add("蛋白質");
        }

        if (isBelowGoal(
                fat,
                settings.getFatG())) {

            unmetGoals.add("脂肪");
        }

        if (isBelowGoal(
                carbs,
                settings.getCarbsG())) {

            unmetGoals.add("碳水化合物");
        }

        return unmetGoals;
    }

    // 判斷單一營養項目是否低於目標
    private boolean isBelowGoal(
            double current,
            Double goal) {

        if (!goalService.isGoalSet(goal)) {

            return false;
        }

        if (!goalService.isValidIntake(current)) {

            return false;
        }

        return !goalService.isGoalMet(
                current,
                goal
        );
    }
}