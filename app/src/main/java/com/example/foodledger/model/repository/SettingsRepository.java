package com.example.foodledger.model.repository;

import com.example.foodledger.model.entity.UserSettings;

/** 同步資料存取介面。請在背景執行緒呼叫並處理儲存錯誤。 */
public interface SettingsRepository {
    /** 尚未儲存任何設定時回傳預設值。 */
    UserSettings getSettings();

    void saveSettings(UserSettings settings);
}
