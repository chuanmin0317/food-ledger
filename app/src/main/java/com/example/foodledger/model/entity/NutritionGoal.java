package com.example.foodledger.model.entity;

/** 各項營養目標可獨立設定。null 表示未啟用該項。 */
public final class NutritionGoal {
    private final Double caloriesKcal;
    private final Double proteinG;
    private final Double carbsG;
    private final Double fatG;

    public NutritionGoal(Double caloriesKcal, Double proteinG, Double carbsG, Double fatG) {
        for (Double target : new Double[]{caloriesKcal, proteinG, carbsG, fatG}) {
            if (target != null && (!Double.isFinite(target) || target <= 0)) {
                throw new IllegalArgumentException("Enabled nutrition goals must be finite and positive");
            }
        }
        this.caloriesKcal = caloriesKcal;
        this.proteinG = proteinG;
        this.carbsG = carbsG;
        this.fatG = fatG;
    }

    public Double getCaloriesKcal() {
        return caloriesKcal;
    }

    public Double getProteinG() {
        return proteinG;
    }

    public Double getCarbsG() {
        return carbsG;
    }

    public Double getFatG() {
        return fatG;
    }
}
