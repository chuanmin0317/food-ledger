package com.example.foodledger.model.entity;

import java.time.LocalDate;

/** 供首頁使用的單日營養、餐費與目標進度。 */
public final class DailySummary {
    private final LocalDate date;
    private final long totalCostMinor;
    private final boolean containsEstimates;
    private final boolean hasRecords;
    private final Nutrition consumed;
    private final GoalProgress caloriesProgress;
    private final GoalProgress proteinProgress;
    private final GoalProgress carbsProgress;
    private final GoalProgress fatProgress;

    public DailySummary(LocalDate date, long totalCostMinor, boolean containsEstimates, boolean hasRecords, Nutrition consumed, GoalProgress caloriesProgress, GoalProgress proteinProgress, GoalProgress carbsProgress, GoalProgress fatProgress) {
        this.date = date;
        this.totalCostMinor = totalCostMinor;
        this.containsEstimates = containsEstimates;
        this.hasRecords = hasRecords;
        this.consumed = consumed;
        this.caloriesProgress = caloriesProgress;
        this.proteinProgress = proteinProgress;
        this.carbsProgress = carbsProgress;
        this.fatProgress = fatProgress;
    }

    public LocalDate getDate() {
        return date;
    }

    public long getTotalCostMinor() {
        return totalCostMinor;
    }

    public boolean containsEstimates() {
        return containsEstimates;
    }

    public boolean hasRecords() {
        return hasRecords;
    }

    public Nutrition getConsumed() {
        return consumed;
    }

    public GoalProgress getCaloriesProgress() {
        return caloriesProgress;
    }

    public GoalProgress getProteinProgress() {
        return proteinProgress;
    }

    public GoalProgress getCarbsProgress() {
        return carbsProgress;
    }

    public GoalProgress getFatProgress() {
        return fatProgress;
    }
}
