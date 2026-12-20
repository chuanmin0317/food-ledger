
package com.example.foodledger.presenter;

import com.example.foodledger.repository.SettingsRepository;
import com.example.foodledger.contract.GoalView;
import com.example.foodledger.model.UserSettings;
import com.example.foodledger.service.GoalService;

import java.util.List;

public class GoalPresenter {

    private final GoalView view;
    private final GoalService goalService;

    public GoalPresenter(GoalView view) {
        this.view = view;
        this.goalService = new GoalService();
    }

    public boolean validateSettings(UserSettings settings) {

        List<String> errors =
                goalService.validateSettings(settings);

        if (!errors.isEmpty()) {
            view.showError(String.join("\n", errors));
            return false;
        }

        return true;
    }

    public UserSettings load(SettingsRepository repository) {
        return repository.getSettings();
    }

    public void save(SettingsRepository repository, UserSettings settings) {
        repository.saveSettings(settings);
    }
}
