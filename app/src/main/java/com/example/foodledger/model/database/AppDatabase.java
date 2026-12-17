package com.example.foodledger.model.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/** 正式 App 共用的 Room 資料庫，使用 App 的 Context 建立。 */
@Database(entities = {MealEntity.class, FoodItemEntity.class, SettingsEntity.class},
        version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract MealDao mealDao();
    public abstract SettingsDao settingsDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "food-ledger.db").build();
        }
        return instance;
    }
}
