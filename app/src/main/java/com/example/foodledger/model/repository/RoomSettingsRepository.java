package com.example.foodledger.model.repository;

import com.example.foodledger.model.database.AppDatabase;
import com.example.foodledger.model.database.SettingsDao;
import com.example.foodledger.model.database.SettingsEntity;
import com.example.foodledger.model.entity.NutritionGoal;
import com.example.foodledger.model.entity.ReminderSettings;
import com.example.foodledger.model.entity.UserSettings;

import java.time.LocalTime;

/** 透過 Room 讀寫設定，首次使用時提供預設值。 */
public final class RoomSettingsRepository implements SettingsRepository {
    private final SettingsDao dao;

    public RoomSettingsRepository(AppDatabase database) {
        dao = database.settingsDao();
    }

    @Override
    public UserSettings getSettings() {
        SettingsEntity row = dao.get();
        if (row == null) {
            return UserSettings.defaults();
        }
        NutritionGoal goal = new NutritionGoal(row.caloriesKcal, row.proteinG, row.carbsG, row.fatG);
        ReminderSettings reminder = new ReminderSettings(row.reminderEnabled, LocalTime.parse(row.reminderTime));
        return new UserSettings(goal, reminder, row.currencyCode);
    }

    @Override
    public void saveSettings(UserSettings settings) {
        NutritionGoal goal = settings.getGoal();
        SettingsEntity row = new SettingsEntity();
        row.caloriesKcal = goal.getCaloriesKcal();
        row.proteinG = goal.getProteinG();
        row.carbsG = goal.getCarbsG();
        row.fatG = goal.getFatG();
        row.reminderEnabled = settings.getReminder().isEnabled();
        row.reminderTime = settings.getReminder().getTime().toString();
        row.currencyCode = settings.getCurrencyCode();
        dao.save(row);
    }
}
