package com.example.foodledger.ui;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Switch;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodledger.R;
import com.example.foodledger.contract.GoalView;
import com.example.foodledger.model.UserSettings;

import java.time.LocalTime;

public class GoalActivity extends AppCompatActivity implements GoalView {
    private EditText kcalInput, proteinInput, fatInput, carbInput;
    private CheckBox kcalEnabled, proteinEnabled, fatEnabled, carbEnable;
    private Button saveGoals, timeButton;
    private Switch reminderSwitch;
    private LocalTime reminderTime = LocalTime.of(20, 0); // Default reminder time is 20:00
    private void bindView() {
        kcalInput = findViewById(R.id.fl_goal_kcal);
        kcalEnabled = findViewById(R.id.fl_goal_kcal_enabled);
        proteinInput = findViewById(R.id.fl_goal_p);
        proteinEnabled = findViewById(R.id.fl_goal_p_enabled);
        carbInput = findViewById(R.id.fl_goal_c);
        carbEnable = findViewById(R.id.fl_goal_c_enabled);
        fatInput = findViewById(R.id.fl_goal_f);
        fatEnabled = findViewById(R.id.fl_goal_f_enabled);
        saveGoals = findViewById(R.id.fl_save_goals);
        timeButton = findViewById(R.id.fl_time);
        reminderSwitch = findViewById(R.id.fl_reminder);
    }

    private void setupListener() {
        kcalEnabled.setOnCheckedChangeListener((buttonView, isChecked) -> {
            setGoalInputEnabled();
        });

        proteinEnabled.setOnCheckedChangeListener((buttonView, isChecked) -> {
            setGoalInputEnabled();
        });

        carbEnable.setOnCheckedChangeListener((buttonView, isChecked) -> {
            setGoalInputEnabled();
        });

        fatEnabled.setOnCheckedChangeListener((buttonView, isChecked) -> {
            setGoalInputEnabled();
        });

        saveGoals.setOnClickListener(v -> {
            try {
                Double kcalGoal = readGoalInput(kcalEnabled, kcalInput);
                Double proteinGoal = readGoalInput(proteinEnabled, proteinInput);
                Double carbGoal = readGoalInput(carbEnable, carbInput);
                Double fatGoal = readGoalInput(fatEnabled, fatInput);

                boolean trackKcal = kcalEnabled.isChecked();
                boolean trackProtein = proteinEnabled.isChecked();
                boolean trackCarb = carbEnable.isChecked();
                boolean trackFat = fatEnabled.isChecked();
                boolean reminderEnabled = reminderSwitch.isChecked();

                UserSettings settings = new UserSettings(
                        trackKcal ? kcalGoal : null,
                        trackProtein ? proteinGoal : null,
                        trackCarb ? carbGoal : null,
                        trackFat ? fatGoal : null,
                        reminderEnabled,
                        reminderTime
                );

            } catch (NumberFormatException e) {
                return;
            }
        });

        reminderSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            timeButton.setEnabled(isChecked);
        });

        timeButton.setOnClickListener(v -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(
                    this,
                    (view, hourOfDay, minute) -> {
                        reminderTime = LocalTime.of(hourOfDay, minute);
                        timeButton.setText(reminderTime.toString());
                    },
                    reminderTime.getHour(),
                    reminderTime.getMinute(),
                    true
            );
            timePickerDialog.show();
        });
    }

    private void setGoalInputEnabled() {
        kcalInput.setEnabled(kcalEnabled.isChecked());
        proteinInput.setEnabled(proteinEnabled.isChecked());
        carbInput.setEnabled(carbEnable.isChecked());
        fatInput.setEnabled(fatEnabled.isChecked());
    }

    private Double readGoalInput(CheckBox enable, EditText input) {
        input.setError(null);
        String text = input.getText().toString().trim();

        try {
            if (enable.isChecked() && text.isEmpty()) return null;
            return enable.isChecked() ? Double.valueOf(text) : null;
        } catch (NumberFormatException e) {
            input.setError("請輸入有效數字");
            throw e;
        }
    }

    private void showGoalInput(CheckBox enable, EditText input, Double value) {
        if (value != null) {
            enable.setChecked(true);
            input.setText(String.valueOf(value));
        } else {
            enable.setChecked(false);
            input.setText("");
        }
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.goals);

        bindView();

        setupListener();

        setGoalInputEnabled();

        timeButton.setEnabled(reminderSwitch.isChecked());
    }

    public void showSettings(UserSettings settings) {
        showGoalInput(kcalEnabled, kcalInput, settings.getCaloriesKcal());
        showGoalInput(proteinEnabled, proteinInput, settings.getProteinG());
        showGoalInput(carbEnable, carbInput, settings.getCarbsG());
        showGoalInput(fatEnabled, fatInput, settings.getFatG());

        reminderSwitch.setChecked(settings.isReminderEnabled());
        reminderTime = settings.getReminderTime();
        timeButton.setText(reminderTime.toString());
    }

    public void showError(String message) {
        new AlertDialog.Builder(this)
                .setTitle("無法完成操作")
                .setMessage(message)
                .setPositiveButton("確定", null)
                .show();
    }

    public void showSaved() {
        setResult(RESULT_OK);
        finish();
    }
}
