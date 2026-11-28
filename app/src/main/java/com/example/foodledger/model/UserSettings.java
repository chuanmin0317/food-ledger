package com.example.foodledger.model;

import java.time.LocalTime;

public class UserSettings {
    private Double caloriesKcal;
    private Double proteinG;
    private Double carbsG;
    private Double fatG;

    private boolean reminderEnabled;
    private LocalTime reminderTime = LocalTime.of(20, 0);

    public UserSettings(Double caloriesKcal, Double proteinG, Double carbsG, Double fatG, boolean reminderEnabled, LocalTime reminderTime) {
        this.caloriesKcal = caloriesKcal;
        this.proteinG = proteinG;
        this.carbsG = carbsG;
        this.fatG = fatG;
        this.reminderEnabled = reminderEnabled;
        this.reminderTime = reminderTime;
    }

    public Double getCaloriesKcal() {
        return caloriesKcal;
    }

    public void setCaloriesKcal(Double caloriesKcal) {
        this.caloriesKcal = caloriesKcal;
    }

    public Double getProteinG() {
        return proteinG;
    }

    public void setProteinG(Double proteinG) {
        this.proteinG = proteinG;
    }

    public Double getCarbsG() {
        return carbsG;
    }

    public void setCarbsG(Double carbsG) {
        this.carbsG = carbsG;
    }

    public Double getFatG() {
        return fatG;
    }

    public void setFatG(Double fatG) {
        this.fatG = fatG;
    }

    public boolean isReminderEnabled() {
        return reminderEnabled;
    }

    public void setReminderEnabled(boolean reminderEnabled) {
        this.reminderEnabled = reminderEnabled;
    }

    public LocalTime getReminderTime() {
        return reminderTime;
    }

    public void setReminderTime(LocalTime reminderTime) {
        this.reminderTime = reminderTime;
    }
}
