package com.example.foodledger.model.database;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** 使用者設定資料列，可保留未設定的營養目標。 */
@Entity(tableName = "user_settings")
public class SettingsEntity {
    @PrimaryKey public int id = 1;
    public Double caloriesKcal;
    public Double proteinG;
    public Double carbsG;
    public Double fatG;
    public boolean reminderEnabled;
    @NonNull public String reminderTime = "";
    @NonNull public String currencyCode = "";
}
