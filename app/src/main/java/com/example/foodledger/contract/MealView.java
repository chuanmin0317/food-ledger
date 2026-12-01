package com.example.foodledger.contract;

import com.example.foodledger.model.MealDraft;

public interface MealView {
    void setLoading(boolean loading);
    void showDraft(MealDraft draft);
    void showError(String message);
    void showSaved();
}
