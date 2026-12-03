package com.example.foodledger.repository;

import com.example.foodledger.model.database.AppDatabase;
import com.example.foodledger.model.database.SettingsDao;
import com.example.foodledger.model.database.SettingsEntity;
import com.example.foodledger.model.UserSettings;
import com.example.foodledger.service.GoalService;

import java.time.LocalTime;
import java.util.List;

/** 透過 Room 讀寫設定，首次使用時提供預設值。 */
public final class RoomSettingsRepository implements SettingsRepository {

    private final SettingsDao dao;
    private final GoalService goalService = new GoalService();

    public RoomSettingsRepository(AppDatabase database) {
        dao = database.settingsDao();
    }

    @Override
    public UserSettings getSettings() {
        SettingsEntity row = dao.get();

        if (row == null) {
            return new UserSettings(
                    null,
                    null,
                    null,
                    null,
                    false,
                    LocalTime.of(20, 0)
            );
        }

        UserSettings settings = new UserSettings(
                row.caloriesKcal,
                row.proteinG,
                row.carbsG,
                row.fatG,
                row.reminderEnabled,
                LocalTime.parse(row.reminderTime)
        );

        validateSettings(settings);

        return settings;
    }

    @Override
    public void saveSettings(UserSettings settings) {
        validateSettings(settings);

        SettingsEntity row = new SettingsEntity();

        row.caloriesKcal = settings.getCaloriesKcal();
        row.proteinG = settings.getProteinG();
        row.carbsG = settings.getCarbsG();
        row.fatG = settings.getFatG();

        row.reminderEnabled = settings.isReminderEnabled();

        LocalTime reminderTime = settings.getReminderTime();

        row.reminderTime = reminderTime == null
                ? LocalTime.of(20, 0).toString()
                : reminderTime.toString();

        dao.save(row);
    }

    private void validateSettings(UserSettings settings) {
        List<String> errors = goalService.validateSettings(settings);

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(
                    String.join("\n", errors)
            );
        }
    }
}