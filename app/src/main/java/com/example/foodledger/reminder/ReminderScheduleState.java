package com.example.foodledger.reminder;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.UUID;

public class ReminderScheduleState {

    private static final String PREF_NAME =
            "reminder_schedule_state";

    private static final String KEY_ACTIVE_TOKEN =
            "active_schedule_token";

    private final SharedPreferences preferences;

    public ReminderScheduleState(Context context) {

        preferences = context.getApplicationContext()
                .getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );
    }

    // 建立新的排程識別碼
    public String createNewToken() {

        String token = UUID.randomUUID().toString();

        boolean saved = preferences.edit()
                .putString(KEY_ACTIVE_TOKEN, token)
                .commit();

        if (!saved) {

            throw new IllegalStateException(
                    "Failed to save schedule token"
            );
        }

        return token;
    }

    // 取得目前有效的排程識別碼
    public String getActiveToken() {

        return preferences.getString(
                KEY_ACTIVE_TOKEN,
                null
        );
    }

    // 判斷指定識別碼是否仍然有效
    public boolean isTokenActive(String token) {

        if (token == null) {
            return false;
        }

        return token.equals(getActiveToken());
    }

    // 取消目前有效的排程識別碼
    public boolean invalidateToken() {

        return preferences.edit()
                .remove(KEY_ACTIVE_TOKEN)
                .commit();
    }
}