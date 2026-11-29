package com.example.foodledger.contract;

import com.example.foodledger.model.UserSettings;
public interface GoalView {
    void showSettings(UserSettings settings);
    void showError(String message);
    void showSaved();
}
