package com.example.foodledger.model.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Upsert;

import java.util.List;

/** Room 的餐點與品項查詢和寫入操作。 */
@Dao
public abstract class MealDao {
    @Upsert
    abstract void upsertMeal(MealEntity meal);

    @Insert
    abstract void insertItems(List<FoodItemEntity> items);

    @Query("DELETE FROM food_items WHERE mealId = :id")
    abstract void deleteItems(String id);

    // 更新餐點後替換所有品項，任一步失敗就回復整筆交易。
    @Transaction
    public void save(MealEntity meal, List<FoodItemEntity> items) {
        upsertMeal(meal);
        deleteItems(meal.id);
        insertItems(items);
    }

    @Query("SELECT * FROM meals WHERE id = :id")
    public abstract MealEntity findById(String id);

    @Query("SELECT * FROM meals WHERE eatenDay = :day ORDER BY eatenAt DESC, id")
    public abstract List<MealEntity> findByDate(long day);

    @Query("SELECT * FROM food_items WHERE mealId = :mealId ORDER BY position")
    public abstract List<FoodItemEntity> findItems(String mealId);

    @Query("SELECT food_items.* FROM food_items JOIN meals ON meals.id = food_items.mealId "
            + "WHERE meals.eatenDay = :day ORDER BY food_items.position")
    public abstract List<FoodItemEntity> findItemsByDate(long day);

    @Query("DELETE FROM meals WHERE id = :id")
    public abstract void delete(String id);
}
