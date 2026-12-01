package com.example.foodledger.model.database;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** 餐點資料列，以本地日期索引加速每日查詢。 */
@Entity(tableName = "meals", indices = @Index(value = {"eatenDay", "eatenAt"}))
public class MealEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public long eatenDay;
    @NonNull public String eatenAt = "";
    @NonNull public String type = "";
    public long totalCostMinor;
}
