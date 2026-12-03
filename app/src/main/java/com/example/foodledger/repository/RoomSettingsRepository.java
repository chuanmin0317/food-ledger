package com.example.foodledger.repository;

import com.example.foodledger.model.UserSettings;
import com.example.foodledger.model.database.AppDatabase;
import com.example.foodledger.model.database.SettingsDao;
import com.example.foodledger.model.database.SettingsEntity;

import java.time.LocalTime;
import java.util.Objects;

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
        return new UserSettings(row.caloriesKcal, row.proteinG, row.carbsG, row.fatG,
                row.reminderEnabled, LocalTime.parse(row.reminderTime), row.currencyCode);
    }

    @Override
    public void saveSettings(UserSettings settings) {
        SettingsEntity row = new SettingsEntity();
        row.caloriesKcal = validatedGoal(settings.getCaloriesKcal());
        row.proteinG = validatedGoal(settings.getProteinG());
        row.carbsG = validatedGoal(settings.getCarbsG());
        row.fatG = validatedGoal(settings.getFatG());
        row.reminderEnabled = settings.isReminderEnabled();
        row.reminderTime = Objects.requireNonNull(settings.getReminderTime(), "Reminder time is required").toString();
        row.currencyCode = settings.getCurrencyCode();
        dao.save(row);
    }

    private static Double validatedGoal(Double target) {
        if (!UserSettings.isValidGoal(target)) {
            throw new IllegalArgumentException("Enabled nutrition goals must be finite and positive");
        }
        return target;
    }
}
