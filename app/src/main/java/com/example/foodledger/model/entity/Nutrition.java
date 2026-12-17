package com.example.foodledger.model.entity;

/** 熱量以 kcal 計，蛋白質、碳水與脂肪以克計。 */
public final class Nutrition {
    private final double caloriesKcal;
    private final double proteinG;
    private final double carbsG;
    private final double fatG;

    public Nutrition(double caloriesKcal, double proteinG, double carbsG, double fatG) {
        if (!Double.isFinite(caloriesKcal) || caloriesKcal < 0
                || !Double.isFinite(proteinG) || proteinG < 0
                || !Double.isFinite(carbsG) || carbsG < 0
                || !Double.isFinite(fatG) || fatG < 0) {
            throw new IllegalArgumentException("Nutrition values must be finite and non-negative");
        }
        this.caloriesKcal = caloriesKcal;
        this.proteinG = proteinG;
        this.carbsG = carbsG;
        this.fatG = fatG;
    }

    public double getCaloriesKcal() {
        return caloriesKcal;
    }

    public double getProteinG() {
        return proteinG;
    }

    public double getCarbsG() {
        return carbsG;
    }

    public double getFatG() {
        return fatG;
    }

    /** 按食用量換算，回傳新的營養數值。 */
    public Nutrition scale(double factor) {
        if (!Double.isFinite(factor) || factor < 0) {
            throw new IllegalArgumentException("Factor must be finite and non-negative");
        }
        return new Nutrition(caloriesKcal * factor, proteinG * factor, carbsG * factor, fatG * factor);
    }

    public Nutrition add(Nutrition other) {
        return new Nutrition(caloriesKcal + other.caloriesKcal, proteinG + other.proteinG, carbsG + other.carbsG, fatG + other.fatG);
    }
}
