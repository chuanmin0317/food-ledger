package com.example.foodledger.ui;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.foodledger.R;
import com.example.foodledger.model.database.AppDatabase;
import com.example.foodledger.model.entity.FoodItem;
import com.example.foodledger.model.entity.Meal;
import com.example.foodledger.repository.RoomMealRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HistoryFragment extends Fragment {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private LocalDate day = LocalDate.now();
    private int request;

    /** Use the meal history layout. */
    public HistoryFragment() {
        super(R.layout.history);
    }

    /** Restore the selected date and connect the date picker. */
    @Override
    public void onViewCreated(@NonNull View view, Bundle state) {
        if (state != null && state.containsKey("day"))
            day = LocalDate.parse(state.getString("day"));

        view.findViewById(R.id.fl_date).setOnClickListener(v ->
                new DatePickerDialog(requireContext(), (picker, year, month, date) -> {
                    day = LocalDate.of(year, month + 1, date);

                    if (getView() == view)
                        refresh();
                }, day.getYear(), day.getMonthValue() - 1, day.getDayOfMonth()).show());
    }

    /** Preserve the selected day when the fragment is recreated. */
    @Override
    public void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("day", day.toString());
    }

    /** Update the page title and reload the selected day's meals. */
    @Override
    public void onResume() {
        super.onResume();

        ((TextView) requireActivity().findViewById(R.id.fl_title))
                .setText("歷史紀錄");
        refresh();
    }

    /** Load meals and spending for the selected date, ignoring stale results. */
    private void refresh() {
        View root = requireView();
        LocalDate date = day;
        int ticket = ++request;

        TextView dateButton = root.findViewById(R.id.fl_date);
        dateButton.setText(
                date.format(
                        DateTimeFormatter.ofPattern("yyyy年M月d日  EEE", Locale.TAIWAN)) + " ▾"
        );

        root.findViewById(R.id.history_prev).setOnClickListener(v -> changeDay(-1));
        root.findViewById(R.id.history_next).setOnClickListener(v -> changeDay(1));

        TextView sum = root.findViewById(R.id.history_sum);
        TextView count = root.findViewById(R.id.history_count);
        sum.setText("—");
        count.setText("");

        LinearLayout rows = root.findViewById(R.id.fl_meals);
        rows.removeAllViews();

        TextView status = new TextView(requireContext());

        status.setText("讀取中…");
        rows.addView(status);

        android.content.Context context = requireContext().getApplicationContext();

        io.execute(() -> {
            try {
                List<Meal> meals = new RoomMealRepository(
                        AppDatabase.getInstance(context)
                ).findByDate(date);

                root.post(() -> {
                    if (ticket != request || getView() != root)
                        return;

                    long total = 0;

                    for (Meal meal : meals)
                        total += meal.getTotalCostMinor();

                    sum.setText(money(total));
                    count.setText(meals.size() + " 筆餐點");

                    if (meals.isEmpty()) {
                        status.setText("這天尚無餐點紀錄");
                        return;
                    }

                    rows.removeAllViews();

                    for (Meal meal : meals)
                        addMeal(rows, meal);
                });
            } catch (RuntimeException error) {
                android.util.Log.e("History", "Query failed", error);

                root.post(() -> {
                    if (ticket == request && getView() == root)
                        status.setText("讀取失敗，請重新選擇日期");
                });
            }
        });
    }

    /** Move the selected date by the given number of days and reload it. */
    private void changeDay(int offset) {
        day = day.plusDays(offset);
        refresh();
    }

    /** Format a meal cost in Taiwan dollars. */
    private String money(long amount) {
        return String.format(Locale.TAIWAN, "NT$ %,d", amount);
    }

    /** Add a meal card with its items, price, and actions. */
    private void addMeal(LinearLayout rows, Meal meal) {
        String[] labels = {"早餐", "午餐", "晚餐", "點心"};

        View card = getLayoutInflater().inflate(R.layout.history_entry, rows, false);
        ((TextView) card.findViewById(R.id.history_kind))
                .setText(labels[meal.getType().ordinal()]);
        ((TextView) card.findViewById(R.id.history_time)).setText(
                meal.getEatenAt().format(DateTimeFormatter.ofPattern("HH:mm")));
        ((TextView) card.findViewById(R.id.history_cost))
                .setText(money(meal.getTotalCostMinor()));

        LinearLayout foods = card.findViewById(R.id.history_foods);

        for (FoodItem item : meal.getItems()) {
            View row = getLayoutInflater().inflate(R.layout.history_food, foods, false);
            ((TextView) row.findViewById(R.id.history_name))
                    .setText(item.getName());

            String units = java.math.BigDecimal.valueOf(item.getConsumedUnits())
                    .stripTrailingZeros()
                    .toPlainString();
            ((TextView) row.findViewById(R.id.history_quantity))
                    .setText(units + " 份");
            foods.addView(row);
        }

        card.setOnClickListener(v -> open(meal, false));
        card.findViewById(R.id.history_edit).setOnClickListener(v -> open(meal, false));
        card.findViewById(R.id.history_copy).setOnClickListener(v -> open(meal, true));

        rows.addView(card);
    }

    /** Open the meal for editing or copy it into a new draft. */
    private void open(Meal meal, boolean copy) {
        startActivity(new Intent(requireContext(), MealActivity.class)
                .putExtra(MealActivity.EXTRA_ID, meal.getId())
                .putExtra(MealActivity.EXTRA_COPY, copy));
    }

    /** Shut down the history executor. */
    @Override
    public void onDestroy() {
        io.shutdown();
        super.onDestroy();
    }
}
