package com.example.foodledger.service;

import com.example.foodledger.model.UserSettings;

import java.util.ArrayList;
import java.util.List;

public class GoalService {

    // 驗證單一營養目標是否合法
    public boolean isValidGoal(Double goal) {

        if (goal == null) {
            return true;
        }

        return !Double.isNaN(goal)
                && !Double.isInfinite(goal)
                && goal > 0;
    }

    // 判斷使用者是否有設定此項目標
    public boolean isGoalSet(Double goal) {

        return goal != null && isValidGoal(goal);
    }

    // 判斷是否至少設定一項有效目標
    public boolean hasAnyGoal(UserSettings settings) {

        if (settings == null) {
            return false;
        }

        return isGoalSet(settings.getCaloriesKcal())
                || isGoalSet(settings.getProteinG())
                || isGoalSet(settings.getCarbsG())
                || isGoalSet(settings.getFatG());
    }

    // 驗證完整使用者設定
    public List<String> validateSettings(
            UserSettings settings) {

        List<String> errors = new ArrayList<>();

        if (settings == null) {

            errors.add("使用者設定不存在");

            return errors;
        }

        if (!isValidGoal(settings.getCaloriesKcal())) {

            errors.add("熱量目標必須大於零");
        }

        if (!isValidGoal(settings.getProteinG())) {

            errors.add("蛋白質目標必須大於零");
        }

        if (!isValidGoal(settings.getCarbsG())) {

            errors.add("碳水化合物目標必須大於零");
        }

        if (!isValidGoal(settings.getFatG())) {

            errors.add("脂肪目標必須大於零");
        }

        if (settings.isReminderEnabled()
                && settings.getReminderTime() == null) {

            errors.add("請設定每日提醒時間");
        }

        return errors;
    }

    // 驗證目前攝取量是否合法
    public boolean isValidIntake(double current) {

        return !Double.isNaN(current)
                && !Double.isInfinite(current)
                && current >= 0;
    }

    // 計算營養目標達成率（百分比）
    public Double calculateProgress(
            double current,
            Double goal) {

        validateCalculationInput(current, goal);

        if (goal == null) {
            return null;
        }

        double progress = (current / goal) * 100.0;

        if (!Double.isFinite(progress)) {

            throw new ArithmeticException(
                    "Goal progress overflow"
            );
        }

        return progress;
    }

    // 計算剩餘營養攝取量
    public Double calculateRemaining(
            double current,
            Double goal) {

        validateCalculationInput(current, goal);

        if (goal == null) {
            return null;
        }

        return Math.max(goal - current, 0.0);
    }

    // 判斷單一營養目標是否達成
    public boolean isGoalMet(
            double current,
            Double goal) {

        validateCalculationInput(current, goal);

        if (goal == null) {
            return false;
        }

        return current >= goal;
    }

    // 判斷所有已設定的營養目標是否達成
    public boolean areAllGoalsMet(
            UserSettings settings,
            double calories,
            double protein,
            double fat,
            double carbs) {

        if (!validateSettings(settings).isEmpty()) {
            return false;
        }

        if (!hasAnyGoal(settings)) {
            return false;
        }

        if (!isValidIntake(calories)
                || !isValidIntake(protein)
                || !isValidIntake(fat)
                || !isValidIntake(carbs)) {

            return false;
        }

        return isOptionalGoalMet(
                calories,
                settings.getCaloriesKcal()
        )
                && isOptionalGoalMet(
                protein,
                settings.getProteinG()
        )
                && isOptionalGoalMet(
                fat,
                settings.getFatG()
        )
                && isOptionalGoalMet(
                carbs,
                settings.getCarbsG()
        );
    }

    // 未設定的目標不影響整體達成判斷
    private boolean isOptionalGoalMet(
            double current,
            Double goal) {

        return goal == null
                || isGoalMet(current, goal);
    }

    // 統一驗證計算所需的輸入資料
    private void validateCalculationInput(
            double current,
            Double goal) {

        if (!isValidIntake(current)) {

            throw new IllegalArgumentException(
                    "Invalid nutrition intake"
            );
        }

        if (!isValidGoal(goal)) {

            throw new IllegalArgumentException(
                    "Invalid nutrition goal"
            );
        }
    }
}