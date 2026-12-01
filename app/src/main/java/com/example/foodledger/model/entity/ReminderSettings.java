package com.example.foodledger.model.entity;

import java.time.LocalTime;
import java.util.Objects;

/** 提醒開關與使用者本地時間。 */
public final class ReminderSettings {
    private final boolean enabled;
    private final LocalTime time;

    public ReminderSettings(boolean enabled, LocalTime time) {
        this.enabled = enabled;
        this.time = Objects.requireNonNull(time);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public LocalTime getTime() {
        return time;
    }
}
