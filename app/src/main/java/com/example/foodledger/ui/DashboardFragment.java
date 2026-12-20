package com.example.foodledger.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.foodledger.R;
import com.example.foodledger.model.UserSettings;
import com.example.foodledger.model.database.AppDatabase;
import com.example.foodledger.model.entity.DailySummary;
import com.example.foodledger.model.entity.FoodItem;
import com.example.foodledger.model.entity.GoalProgress;
import com.example.foodledger.model.entity.Meal;
import com.example.foodledger.presenter.DashboardPresenter;
import com.example.foodledger.repository.RoomMealRepository;
import com.example.foodledger.repository.RoomSettingsRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DashboardFragment extends Fragment {
    private final DashboardPresenter presenter = new DashboardPresenter();
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private int request;
    private LocalDate day;

    private final Runnable checkDate = new Runnable() {
        /** Check for a new day while the dashboard is visible. */
        @Override
        public void run() {
            if (!isResumed())
                return;
            if (!LocalDate.now().equals(day))
                refresh();
            requireView().postDelayed(this, 15000);
        }
    };

    /** Use the daily overview layout. */
    public DashboardFragment() {
        super(R.layout.today);
    }

    /** Set the page title and connect the dashboard actions. */
    @Override
    public void onViewCreated(@NonNull View view, Bundle state) {
        ((TextView) requireActivity().findViewById(R.id.fl_title))
                .setText(R.string.text_0);

        view.findViewById(R.id.fl_new_meal).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), MealActivity.class)));

        view.findViewById(R.id.dash_goals).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), GoalActivity.class)));

        view.findViewById(R.id.dash_status).setOnClickListener(v -> refresh());
    }

    /** Reload today's data and start checking for date changes. */
    @Override
    public void onResume() {
        super.onResume();
        refresh();
        requireView().postDelayed(checkDate, 15000);
    }

    /** Stop date checks and ignore pending results. */
    @Override
    public void onPause() {
        requireView().removeCallbacks(checkDate);
        request++;
        super.onPause();
    }

    /** Shut down the dashboard executor. */
    @Override
    public void onDestroy() {
        io.shutdown();
        super.onDestroy();
    }

    /** Load today's meals and goals in the background and display the latest result. */
    private void refresh() {
        View root = requireView();
        Context context = requireContext().getApplicationContext();
        int ticket = ++request;
        LocalDate date = LocalDate.now();

        day = date;

        text(root,
                R.id.fl_date,
                date.format(DateTimeFormatter.ofPattern("M月d日  EEEE", Locale.TAIWAN)));

        TextView status = root.findViewById(R.id.dash_status);
        View content = root.findViewById(R.id.dash_data);

        status.setText("讀取中…");
        status.setEnabled(false);
        status.setVisibility(View.VISIBLE);
        content.setVisibility(View.GONE);

        io.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(context);
                List<Meal> meals = new RoomMealRepository(
                        db).findByDate(date);
                UserSettings settings = new RoomSettingsRepository(db).getSettings();
                DailySummary summary = presenter.summarize(date, meals, settings);

                root.post(() -> {
                    if (ticket != request || root != getView())
                        return;
                    render(root, summary, meals, settings.getCurrencyCode());
                    content.setVisibility(View.VISIBLE);
                    status.setVisibility(View.GONE);
                });
            } catch (RuntimeException error) {
                android.util.Log.e("Dashboard", "Load failed", error);

                root.post(() -> {
                    if (ticket != request || root != getView())
                        return;
                    status.setEnabled(true);
                    status.setText("無法讀取今日紀錄，點此重試");
                });
            }
        });
    }

    /** Set the text of a child view by ID. */
    private static void text(View view, int id, String value) {
        ((TextView) view.findViewById(id)).setText(value);
    }

    /** Format a value with up to one decimal place. */
    private static String number(double value) {
        return new java.text.DecimalFormat("0.#").format(value);
    }

    /** Show intake and display progress only when a target exists. */
    private void metric(
            View root, GoalProgress progress,
            int valueId, int barId, int hintId,
            String unit, String prefix) {
        ProgressBar bar = root.findViewById(barId);
        TextView hint = root.findViewById(hintId);
        String value = prefix + number(progress.getConsumed());

        if (!progress.isEnabled()) {
            text(root, valueId, value + unit);
            bar.setVisibility(View.GONE);
            hint.setText("尚未設定目標");
            return;
        }

        text(root, valueId, value + " / " + number(progress.getTarget()) + unit);
        bar.setVisibility(View.VISIBLE);
        double ratio = presenter.percentage(progress);
        bar.setProgress((int) Math.round(Math.min(100, ratio) * 10));

        String difference = "已達標";
        if (progress.getExceeded() > 0.000001) {
            difference = "超出 " + number(progress.getExceeded()) + unit;
        } else if (progress.getRemaining() > 0.000001) {
            difference = "還差 " + number(progress.getRemaining()) + unit;
        }

        hint.setText(number(ratio) + "%   ·   " + difference);
    }

    /** Display daily nutrition, spending, and meal cards. */
    private void render(
            View root, DailySummary summary,
            List<Meal> meals, String currency) {
        String prefix = summary.containsEstimates() ? "約 " : "";

        metric(root, summary.getCaloriesProgress(), R.id.fl_calories, R.id.fl_calories_bar,
                R.id.fl_calories_hint, " kcal", prefix);

        metric(root, summary.getProteinProgress(), R.id.fl_protein, R.id.fl_protein_bar,
                R.id.dash_protein, " g", prefix);

        metric(root, summary.getCarbsProgress(), R.id.fl_carbs, R.id.fl_carbs_bar,
                R.id.dash_carbs, " g", prefix);

        metric(root, summary.getFatProgress(), R.id.fl_fat, R.id.fl_fat_bar,
                R.id.dash_fat, " g", prefix);

        String symbol = "TWD".equals(currency) ? "NT$ " : currency + " ";
        text(root,
                R.id.fl_cost,
                symbol + String.format(Locale.TAIWAN, "%,d", summary.getTotalCostMinor()));
        text(root, R.id.dash_meal_count, "今日餐點  ·  " + meals.size());

        LinearLayout rows = root.findViewById(R.id.fl_meals);
        rows.removeAllViews();

        if (meals.isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText("今天還沒有餐點，記下第一餐吧！");
            rows.addView(empty);
        }

        String[] labels = {"早餐", "午餐", "晚餐", "點心"};

        for (Meal meal : meals) {
            View card = getLayoutInflater().inflate(R.layout.history_entry, rows, false);
            text(card, R.id.history_kind, labels[meal.getType().ordinal()]);
            text(card,
                    R.id.history_time,
                    meal.getEatenAt().format(DateTimeFormatter.ofPattern("HH:mm")));
            text(card,
                    R.id.history_cost,
                    symbol + String.format(Locale.TAIWAN, "%,d", meal.getTotalCostMinor()));

            LinearLayout items = card.findViewById(R.id.history_foods);

            for (FoodItem item : meal.getItems()) {
                View row = getLayoutInflater().inflate(R.layout.history_food, items, false);
                text(row, R.id.history_name, item.getName());
                text(row, R.id.history_quantity, number(item.getConsumedUnits()) + " 份");
                items.addView(row);
            }

            View.OnClickListener edit = v ->
                startActivity(new Intent(requireContext(), MealActivity.class)
                    .putExtra(MealActivity.EXTRA_ID, meal.getId()));
            card.setOnClickListener(edit);
            card.findViewById(R.id.history_edit).setOnClickListener(edit);

            text(card, R.id.history_copy, "再記一餐");
            card.findViewById(R.id.history_copy).setOnClickListener(v ->
                    startActivity(new Intent(requireContext(), MealActivity.class)
                            .putExtra(MealActivity.EXTRA_ID, meal.getId())
                            .putExtra(MealActivity.EXTRA_COPY, true)));

            rows.addView(card);
        }
    }
}
