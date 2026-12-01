package com.example.foodledger.model.entity;

import com.example.foodledger.model.MealType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** 已確認的正式餐點。金額以全餐為單位，品項清單建立後不可修改。 */
public final class Meal {
    private final String id;
    private final LocalDateTime eatenAt;
    private final MealType type;
    // 初版以新臺幣整元記錄，儲存值 1 代表 NT$1。
    private final long totalCostMinor;
    private final List<FoodItem> items;

    public Meal(String id, LocalDateTime eatenAt, MealType type, long totalCostMinor, List<FoodItem> items) {
        List<FoodItem> itemCopy = new ArrayList<>(items);
        if (id == null || id.trim().isEmpty() || totalCostMinor < 0 || itemCopy.isEmpty()) {
            throw new IllegalArgumentException("Meal requires an ID, a non-negative cost and food items");
        }
        Set<String> itemIds = new HashSet<>();
        for (FoodItem item : itemCopy) {
            if (!itemIds.add(item.getId())) {
                throw new IllegalArgumentException("Food item IDs must be unique within a meal");
            }
        }
        this.id = id;
        this.eatenAt = Objects.requireNonNull(eatenAt);
        this.type = Objects.requireNonNull(type);
        this.totalCostMinor = totalCostMinor;
        this.items = Collections.unmodifiableList(itemCopy);
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getEatenAt() {
        return eatenAt;
    }

    public MealType getType() {
        return type;
    }

    public long getTotalCostMinor() {
        return totalCostMinor;
    }

    public List<FoodItem> getItems() {
        return items;
    }
}
