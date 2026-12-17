package com.example.foodledger.model.entity;

import com.example.foodledger.model.NutritionSource;

import java.util.Objects;

/** 單一食物品項。perUnit 是基準營養，consumedUnits 是實際食用量（可為半份）。 */
public final class FoodItem {
    private final String id;
    private final String name;
    private final String unitDescription;
    private final double consumedUnits;
    private final Nutrition perUnit;
    private final NutritionSource source;

    public FoodItem(String id, String name, String unitDescription, double consumedUnits, Nutrition perUnit, NutritionSource source) {
        if (id == null || id.trim().isEmpty() || name == null || name.trim().isEmpty()
                || unitDescription == null || unitDescription.trim().isEmpty()
                || !Double.isFinite(consumedUnits) || consumedUnits <= 0) {
            throw new IllegalArgumentException("Food item requires an ID, name, unit and positive quantity");
        }
        this.id = id;
        this.name = name;
        this.unitDescription = unitDescription;
        this.consumedUnits = consumedUnits;
        this.perUnit = Objects.requireNonNull(perUnit);
        this.source = Objects.requireNonNull(source);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUnitDescription() {
        return unitDescription;
    }

    public double getConsumedUnits() {
        return consumedUnits;
    }

    public Nutrition getPerUnit() {
        return perUnit;
    }

    public NutritionSource getSource() {
        return source;
    }
}
