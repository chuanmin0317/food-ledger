package com.example.foodledger.ui;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Switch;
import com.example.foodledger.model.database.AppDatabase;
import com.example.foodledger.repository.RoomSettingsRepository;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodledger.R;
import com.example.foodledger.contract.GoalView;
import com.example.foodledger.model.UserSettings;
import com.example.foodledger.presenter.GoalPresenter;

import java.time.LocalTime;

public class GoalActivity extends AppCompatActivity implements GoalView {

    private EditText kcalInput, proteinInput, fatInput, carbInput;
    private CheckBox kcalEnabled, proteinEnabled, fatEnabled, carbEnable;
    private Button saveGoals, timeButton;
    private Switch reminderSwitch;

    private LocalTime reminderTime = LocalTime.of(20, 0);

    private GoalPresenter presenter;

    /** Connect the goal and reminder fields to the layout. */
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

    /** Handle goal selection, reminder changes, and save requests. */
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

                boolean reminderEnabled = reminderSwitch.isChecked();

                UserSettings settings = new UserSettings(
                        kcalGoal,
                        proteinGoal,
                        carbGoal,
                        fatGoal,
                        reminderEnabled,
                        reminderTime
                );

                if (!presenter.validateSettings(settings)) {
                    return;
                }

                runSettingsTask(settings);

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

    /** Enable input only for selected goals. */
    private void setGoalInputEnabled() {
        kcalInput.setEnabled(kcalEnabled.isChecked());
        proteinInput.setEnabled(proteinEnabled.isChecked());
        carbInput.setEnabled(carbEnable.isChecked());
        fatInput.setEnabled(fatEnabled.isChecked());
    }

    /** Read a selected goal or return null if it is disabled. */
    private Double readGoalInput(CheckBox enable, EditText input) {

        input.setError(null);

         if (!enable.isChecked()) {
            return null;
        }

        String text = input.getText().toString().trim();

        // Enabled goals must not be empty.
        if (text.isEmpty()) {
            input.setError("請輸入營養目標");
            input.requestFocus();

            throw new NumberFormatException("Empty goal input");
        }

        try {
            return Double.valueOf(text);

        } catch (NumberFormatException e) {
            input.setError("請輸入有效數字");
            input.requestFocus();

            throw e;
        }
    }

    /** Update a goal's checkbox and input field from its saved value. */
    private void showGoalInput(
            CheckBox enable,
            EditText input,
            Double value
    ) {
        if (value != null) {
            enable.setChecked(true);
            input.setText(String.valueOf(value));
        } else {
            enable.setChecked(false);
            input.setText("");
        }
    }

    /** Set up the goal form and load saved settings. */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.goals);

        bindView();

        presenter = new GoalPresenter(this);

        setupListener();

        setGoalInputEnabled();

        timeButton.setEnabled(reminderSwitch.isChecked());
        timeButton.setText(reminderTime.toString());
        runSettingsTask(null);
    }

    /** Fill in the saved goals and reminder time. */
    @Override
    public void showSettings(UserSettings settings) {

        showGoalInput(
                kcalEnabled,
                kcalInput,
                settings.getCaloriesKcal()
        );

        showGoalInput(
                proteinEnabled,
                proteinInput,
                settings.getProteinG()
        );

        showGoalInput(
                carbEnable,
                carbInput,
                settings.getCarbsG()
        );

        showGoalInput(
                fatEnabled,
                fatInput,
                settings.getFatG()
        );

        reminderSwitch.setChecked(settings.isReminderEnabled());

        reminderTime = settings.getReminderTime();

        // Use the default time if no reminder time is available.
        if (reminderTime == null) {
            reminderTime = LocalTime.of(20, 0);
        }

        timeButton.setText(reminderTime.toString());
        timeButton.setEnabled(reminderSwitch.isChecked());

        setGoalInputEnabled();
    }

    /** Show an error dialog for the current operation. */
    @Override
    public void showError(String message) {
        new AlertDialog.Builder(this)
                .setTitle("無法完成操作")
                .setMessage(message)
                .setPositiveButton("確定", null)
                .show();
    }

    /** Report success and close the settings screen. */
    @Override
    public void showSaved() {
        setResult(RESULT_OK);
        finish();
    }

    private final java.util.concurrent.ExecutorService io =
            java.util.concurrent.Executors.newSingleThreadExecutor();

    /** Load settings when the argument is null, or save the supplied settings. */
    private void runSettingsTask(@Nullable UserSettings toSave) {
        saveGoals.setEnabled(false);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        io.execute(() -> {
            try {
                RoomSettingsRepository repository = new RoomSettingsRepository(
                        AppDatabase.getInstance(getApplicationContext()));
                if (toSave == null) {
                    UserSettings loaded = presenter.load(repository);
                    complete(() -> showSettings(loaded));
                } else {
                    presenter.save(repository, toSave);
                    complete(this::showSaved);
                }
            } catch (RuntimeException error) {
                android.util.Log.e("GoalActivity", "Settings operation failed", error);
                complete(() -> showError(toSave == null ? "無法讀取設定" : "設定儲存失敗，請重試"));
            }
        });
    }

    /** Unlock the form and run the callback on the UI thread if the activity is active. */
    private void complete(Runnable callback) {
        runOnUiThread(() -> {
            if (isDestroyed() || isFinishing()) return;
            getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
            saveGoals.setEnabled(true);
            callback.run();
        });
    }

    /** Shut down the settings executor. */
    @Override
    protected void onDestroy() {
        io.shutdown();
        super.onDestroy();
    }
}
