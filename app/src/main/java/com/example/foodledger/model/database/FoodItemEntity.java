package com.example.foodledger.model.database;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;

/** 食物品項資料列，依餐點 ID 關聯，刪除餐點時一併刪除。 */
@Entity(tableName = "food_items", primaryKeys = {"mealId", "id"},
        foreignKeys = @ForeignKey(entity = MealEntity.class, parentColumns = "id",
                childColumns = "mealId", onDelete = ForeignKey.CASCADE))
public class FoodItemEntity {
    @NonNull public String mealId = "";
    @NonNull public String id = "";
    public int position;
    @NonNull public String name = "";
    @NonNull public String unitDescription = "";
    public double consumedUnits;
    public double caloriesKcal;
    public double proteinG;
    public double carbsG;
    public double fatG;
    @NonNull public String source = "";
}
