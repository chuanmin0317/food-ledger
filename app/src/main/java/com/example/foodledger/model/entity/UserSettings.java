package com.example.foodledger.model.entity;

import java.time.LocalTime;
import java.util.Currency;
import java.util.Objects;

/** 彙整營養目標、提醒設定與幣別。 */
public final class UserSettings {
    private final NutritionGoal goal;
    private final ReminderSettings reminder;
    private final String currencyCode;

    public UserSettings(NutritionGoal goal, ReminderSettings reminder, String currencyCode) {
        this.goal = Objects.requireNonNull(goal);
        this.reminder = Objects.requireNonNull(reminder);
        this.currencyCode = Currency.getInstance(currencyCode).getCurrencyCode();
    }

    public NutritionGoal getGoal() {
        return goal;
    }

    public ReminderSettings getReminder() {
        return reminder;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    /** 首次使用時不設營養目標，提醒預設關閉。 */
    public static UserSettings defaults() {
        return new UserSettings(new NutritionGoal(null, null, null, null),
                new ReminderSettings(false, LocalTime.of(20, 0)), "TWD");
    }
}
