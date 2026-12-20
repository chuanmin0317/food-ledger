package com.example.foodledger.ui;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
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

    public HistoryFragment() {
        super(R.layout.history);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle state) {
        if (state != null && state.containsKey("day")) day = LocalDate.parse(state.getString("day"));
        view.findViewById(R.id.fl_date).setOnClickListener(v ->
                new DatePickerDialog(requireContext(), (picker, year, month, date) -> {
                    day = LocalDate.of(year, month + 1, date);
                    if (getView() == view) refresh();
                }, day.getYear(), day.getMonthValue() - 1, day.getDayOfMonth()).show());
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("day", day.toString());
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        View root = requireView();
        LocalDate date = day;
        int ticket = ++request;
        ((Button) root.findViewById(R.id.fl_date)).setText(date + "  ·  選擇日期");
        LinearLayout rows = root.findViewById(R.id.fl_meals);
        rows.removeAllViews();
        TextView status = new TextView(requireContext());
        status.setText("讀取中…");
        rows.addView(status);
        android.content.Context context = requireContext().getApplicationContext();
        io.execute(() -> {
            try {
                List<Meal> meals = new RoomMealRepository(AppDatabase.getInstance(context)).findByDate(date);
                root.post(() -> {
                    if (ticket != request || getView() != root) return;
                    if (meals.isEmpty()) {
                        status.setText("這天尚無餐點紀錄");
                        return;
                    }
                    rows.removeAllViews();
                    for (Meal meal : meals) addMeal(rows, meal);
                });
            } catch (RuntimeException error) {
                android.util.Log.e("History", "Query failed", error);
                root.post(() -> {
                    if (ticket == request && getView() == root) status.setText("讀取失敗，請重新選擇日期");
                });
            }
        });
    }

    private void addMeal(LinearLayout rows, Meal meal) {
        String[] labels = {"早餐", "午餐", "晚餐", "點心"};
        StringBuilder text = new StringBuilder(labels[meal.getType().ordinal()])
                .append("  ·  $").append(meal.getTotalCostMinor());
        for (FoodItem item : meal.getItems()) {
            text.append("\n").append(item.getName()).append(" × ").append(item.getConsumedUnits());
        }
        Button edit = new Button(requireContext());
        edit.setAllCaps(false);
        edit.setText(text);
        edit.setOnClickListener(v -> open(meal, false));
        rows.addView(edit);
        Button copy = new Button(requireContext());
        copy.setText("複製到今天");
        copy.setOnClickListener(v -> open(meal, true));
        rows.addView(copy);
    }

    private void open(Meal meal, boolean copy) {
        startActivity(new Intent(requireContext(), MealActivity.class)
                .putExtra(MealActivity.EXTRA_ID, meal.getId())
                .putExtra(MealActivity.EXTRA_COPY, copy));
    }

    @Override
    public void onDestroy() {
        io.shutdown();
        super.onDestroy();
    }
}
