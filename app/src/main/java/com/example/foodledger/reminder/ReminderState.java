package com.example.foodledger.reminder;

import android.content.Context;
import android.content.SharedPreferences;

import java.time.LocalDate;

public class ReminderState {

    private static final String PREF_NAME =
            "reminder_state";

    private static final String KEY_LAST_REMINDER_DATE =
            "last_reminder_date";

    private final SharedPreferences preferences;

    public ReminderState(Context context) {

        preferences = context.getApplicationContext()
                .getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );
    }

    // 判斷今天是否已經提醒過
    public boolean hasRemindedToday() {

        return hasRemindedOn(LocalDate.now());
    }

    // 判斷指定日期是否已經提醒過
    public boolean hasRemindedOn(LocalDate date) {

        String lastReminderDate =
                preferences.getString(
                        KEY_LAST_REMINDER_DATE,
                        null
                );

        return date.toString().equals(lastReminderDate);
    }

    // 記錄今天已經發送提醒
    public boolean markRemindedToday() {

        return markRemindedOn(LocalDate.now());
    }

    // 記錄指定日期已經發送提醒
    public boolean markRemindedOn(LocalDate date) {

        return preferences.edit()
                .putString(
                        KEY_LAST_REMINDER_DATE,
                        date.toString()
                )
                .commit();
    }

    // 取得上一次提醒日期
    public String getLastReminderDate() {

        return preferences.getString(
                KEY_LAST_REMINDER_DATE,
                null
        );
    }

    // 清除提醒紀錄
    public boolean clearReminderState() {

        return preferences.edit()
                .remove(KEY_LAST_REMINDER_DATE)
                .commit();
    }
}