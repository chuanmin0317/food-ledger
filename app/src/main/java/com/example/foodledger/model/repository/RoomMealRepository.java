package com.example.foodledger.model.repository;

import androidx.annotation.Nullable;

import com.example.foodledger.model.MealType;
import com.example.foodledger.model.NutritionSource;
import com.example.foodledger.model.database.AppDatabase;
import com.example.foodledger.model.database.FoodItemEntity;
import com.example.foodledger.model.database.MealDao;
import com.example.foodledger.model.database.MealEntity;
import com.example.foodledger.model.entity.FoodItem;
import com.example.foodledger.model.entity.Meal;
import com.example.foodledger.model.entity.Nutrition;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 在正式餐點模型與 Room 資料列之間轉換。 */
public final class RoomMealRepository implements MealRepository {
    private final AppDatabase database;
    private final MealDao dao;

    public RoomMealRepository(AppDatabase database) {
        this.database = database;
        dao = database.mealDao();
    }

    @Override
    public void save(Meal meal) {
        MealEntity row = new MealEntity();
        row.id = meal.getId();
        row.eatenDay = meal.getEatenAt().toLocalDate().toEpochDay();
        row.eatenAt = meal.getEatenAt().toString();
        row.type = meal.getType().name();
        row.totalCostMinor = meal.getTotalCostMinor();

        List<FoodItemEntity> items = new ArrayList<>(meal.getItems().size());
        for (FoodItem item : meal.getItems()) {
            FoodItemEntity itemRow = new FoodItemEntity();
            itemRow.mealId = row.id;
            itemRow.id = item.getId();
            itemRow.position = items.size();
            itemRow.name = item.getName();
            itemRow.unitDescription = item.getUnitDescription();
            itemRow.consumedUnits = item.getConsumedUnits();
            Nutrition perUnit = item.getPerUnit();
            itemRow.caloriesKcal = perUnit.getCaloriesKcal();
            itemRow.proteinG = perUnit.getProteinG();
            itemRow.carbsG = perUnit.getCarbsG();
            itemRow.fatG = perUnit.getFatG();
            itemRow.source = item.getSource().name();
            items.add(itemRow);
        }
        dao.save(row, items);
    }

    @Override
    @Nullable
    public Meal findById(String id) {
        // 在同一筆交易讀取餐點和品項，避免讀到不同版本。
        return database.runInTransaction(() -> {
            MealEntity meal = dao.findById(id);
            return meal == null ? null : toMeal(meal, dao.findItems(id));
        });
    }

    @Override
    public List<Meal> findByDate(LocalDate date) {
        long day = date.toEpochDay();
        return database.runInTransaction(() -> {
            List<MealEntity> rows = dao.findByDate(day);
            // 一次查回當日品項，再按餐點 ID 分組。
            Map<String, List<FoodItemEntity>> itemsByMeal = new HashMap<>();
            for (FoodItemEntity item : dao.findItemsByDate(day)) {
                itemsByMeal.computeIfAbsent(item.mealId, id -> new ArrayList<>()).add(item);
            }

            List<Meal> meals = new ArrayList<>(rows.size());
            for (MealEntity row : rows) {
                meals.add(toMeal(row, itemsByMeal.getOrDefault(row.id, Collections.emptyList())));
            }
            return meals;
        });
    }

    @Override
    public void delete(String id) {
        dao.delete(id);
    }

    private static Meal toMeal(MealEntity row, List<FoodItemEntity> itemRows) {
        List<FoodItem> items = new ArrayList<>(itemRows.size());
        for (FoodItemEntity item : itemRows) {
            Nutrition perUnit = new Nutrition(item.caloriesKcal, item.proteinG, item.carbsG, item.fatG);
            items.add(new FoodItem(item.id, item.name, item.unitDescription, item.consumedUnits,
                    perUnit, NutritionSource.valueOf(item.source)));
        }
        return new Meal(row.id, LocalDateTime.parse(row.eatenAt), MealType.valueOf(row.type),
                row.totalCostMinor, items);
    }
}
