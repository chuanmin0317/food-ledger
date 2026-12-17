package com.example.foodledger.model.database;

import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Upsert;

/** 讀寫唯一一筆使用者設定。 */
@Dao
public interface SettingsDao {
    @Query("SELECT * FROM user_settings WHERE id = 1")
    SettingsEntity get();

    @Upsert
    void save(SettingsEntity settings);
}
