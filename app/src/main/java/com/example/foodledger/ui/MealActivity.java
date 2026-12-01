package com.example.foodledger.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.view.View;
import android.app.DatePickerDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.foodledger.R;
import com.example.foodledger.contract.MealView;
import com.example.foodledger.model.FoodItemDraft;
import com.example.foodledger.model.MealDraft;
import com.example.foodledger.model.MealType;
import com.example.foodledger.model.database.AppDatabase;
import com.example.foodledger.model.entity.FoodItem;
import com.example.foodledger.model.entity.Meal;
import com.example.foodledger.model.entity.Nutrition;
import com.example.foodledger.repository.MealRepository;
import com.example.foodledger.repository.RoomMealRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MealActivity extends AppCompatActivity implements MealView {
    private EditText nameInput, mealUnit, mealServings;
    private Button mealDateButton;
    private LocalDate selectedDate;
    private EditText kcal, protein, fat, carbs, price;
    private TextView total;
    private Spinner mealType;
    private Button saveButton, deleteButton, addItemButton;
    private LinearLayout itemsContainer;
    private MealDraft currentDraft;
    private final ExecutorService saveExecutor = Executors.newSingleThreadExecutor();
    private final String newMealId = UUID.randomUUID().toString();
    private final MealType[] mealTypes = {
            MealType.BREAKFAST,
            MealType.LUNCH,
            MealType.DINNER,
            MealType.SNACK
    };

    private boolean isloading = false;

    private Double readOptionalDouble(EditText input) {
        input.setError(null);
        String text = input.getText().toString().trim();

        try {
            return text.isEmpty() ? null : Double.valueOf(text);
        } catch (NumberFormatException e) {
            input.setError("請輸入有效數字");
            throw e;
        }
    }

    private Long readOptionalLong(EditText input) {
        input.setError(null);
        String text = input.getText().toString().trim();

        try {
            return text.isEmpty() ? null : Long.valueOf(text);
        } catch (NumberFormatException e) {
            input.setError("請輸入整數金額");
            throw e;
        }
    }

    private FoodItemDraft collectFoodItemDraft() {
        FoodItemDraft item = new FoodItemDraft();
        item.setName(nameInput.getText().toString().trim());
        item.setUnitDescription(mealUnit.getText().toString().trim());
        item.setConsumedUnits(readOptionalDouble(mealServings));
        item.setCaloriesKcal(readOptionalDouble(kcal));
        item.setProteinG(readOptionalDouble(protein));
        item.setFatG(readOptionalDouble(fat));
        item.setCarbsG(readOptionalDouble(carbs));

        return item;
    }
    private void collectMealDraft(MealDraft draft) {
        int position = mealType.getSelectedItemPosition();
        draft.setType(position <= 0 ? null : mealTypes[position - 1]);
        draft.setEatenAt(
                selectedDate.atTime(draft.getEatenAt().toLocalTime())
        );
        draft.setTotalCost(readOptionalLong(price));
    }

    private void clearFoodInputs() {
        EditText[] inputs = {
                nameInput, mealUnit, mealServings,
                kcal, protein, fat, carbs
        };

        for (EditText input : inputs) {
            input.setText("");
            input.setError(null);
        }
        nameInput.requestFocus();
    }

    private void renderItems() {
        itemsContainer.removeAllViews();

        for (FoodItemDraft item : currentDraft.getItems()) {
            View itemRow = getLayoutInflater().inflate(
                    R.layout.food_item_row, itemsContainer, false
            );

            TextView nameText = itemRow.findViewById(R.id.fl_item_name);
            TextView unitsText = itemRow.findViewById(R.id.fl_item_units);
            Button removeButton = itemRow.findViewById(R.id.fl_remove_item);
            removeButton.setEnabled(!isloading);

            nameText.setText(item.getName());

            String units = item.getConsumedUnits() == null
                    ? "份數未填"
                    : item.getConsumedUnits() + "份";
            unitsText.setText(units);

            removeButton.setOnClickListener(v -> {
                currentDraft.getItems().remove(item);
                renderItems();
            });

            itemsContainer.addView(itemRow);
        }
    }

    private void bindViews() {
        nameInput = findViewById(R.id.fl_name);
        mealUnit = findViewById(R.id.fl_unit);
        mealServings = findViewById(R.id.fl_servings);

        kcal = findViewById(R.id.fl_kcal);
        protein =findViewById(R.id.fl_p);
        fat = findViewById(R.id.fl_f);
        carbs = findViewById(R.id.fl_c);

        price = findViewById(R.id.fl_price);
        total = findViewById(R.id.fl_editor_total);

        itemsContainer = findViewById(R.id.fl_items);
        mealType = findViewById(R.id.fl_type);
        mealDateButton = findViewById(R.id.fl_meal_date);

        saveButton = findViewById(R.id.fl_save);
        deleteButton = findViewById(R.id.fl_delete);
        addItemButton = findViewById(R.id.fl_add_item);
    }

    private void setupMealTypeSpinner() {
        String[] labels = {"請選擇餐別", "早餐", "午餐", "晚餐", "點心"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, labels
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        mealType.setAdapter(adapter);
    }

    private void setupListeners() {
        mealDateButton.setOnClickListener(v -> {
            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, year, month, day) -> {
                        selectedDate = LocalDate.of(year, month + 1, day);
                        mealDateButton.setText(selectedDate.toString());
                    },
                    selectedDate.getYear(),
                    selectedDate.getMonthValue() - 1,
                    selectedDate.getDayOfMonth()
            );
            dialog.show();
        });

        addItemButton.setOnClickListener(v -> {
            try {
                FoodItemDraft item = collectFoodItemDraft();
                currentDraft.getItems().add(item);
                renderItems();
                clearFoodInputs();
            } catch (NumberFormatException e) {
                return;
            }
        });

        saveButton.setOnClickListener(v -> saveCurrentMeal());
    }

    private void saveCurrentMeal() {
        if (isloading) {
            return;
        }

        Meal meal;
        try {
            collectMealDraft(currentDraft);
            meal = buildMealForSave();
        } catch (NumberFormatException e) {
            return; // 讀取欄位時已顯示格式錯誤。
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
            return;
        }

        setLoading(true);
        saveExecutor.execute(() -> {
            try {
                MealRepository repository = new RoomMealRepository(
                        AppDatabase.getInstance(getApplicationContext()));
                repository.save(meal);
            } catch (RuntimeException e) {
                Log.e("MealActivity", "Failed to save meal", e);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        setLoading(false);
                        showError("餐點儲存失敗，請重試。");
                    }
                });
                return;
            }

            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(this, "餐點已儲存", Toast.LENGTH_SHORT).show();
                    showSaved();
                }
            });
        });
    }

    // 暫時由畫面轉換草稿，供正式 Presenter 接手前測試 Room。
    private Meal buildMealForSave() {
        if (currentDraft.getType() == null) {
            throw new IllegalArgumentException("請選擇餐別。");
        }
        Long cost = currentDraft.getTotalCost();
        if (cost == null || cost < 0) {
            throw new IllegalArgumentException("請輸入大於或等於 0 的整餐金額。");
        }

        List<FoodItemDraft> drafts = new ArrayList<>(currentDraft.getItems());
        // 使用者也可以直接儲存最後一個尚未加入清單的品項。
        for (EditText input : new EditText[]{nameInput, mealUnit, mealServings, kcal, protein, carbs, fat}) {
            if (!input.getText().toString().trim().isEmpty()) {
                drafts.add(collectFoodItemDraft());
                break;
            }
        }
        if (drafts.isEmpty()) {
            throw new IllegalArgumentException("請至少填寫一個品項。");
        }

        List<FoodItem> items = new ArrayList<>();
        for (FoodItemDraft draft : drafts) {
            try {
                Nutrition perUnit = new Nutrition(requiredNumber(draft.getCaloriesKcal()),
                        requiredNumber(draft.getProteinG()), requiredNumber(draft.getCarbsG()),
                        requiredNumber(draft.getFatG()));
                items.add(new FoodItem(UUID.randomUUID().toString(), draft.getName(),
                        draft.getUnitDescription(), requiredNumber(draft.getConsumedUnits()),
                        perUnit, draft.getSource()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("請確認第 " + (items.size() + 1)
                        + " 個品項的品名、基準單位、正數份量及四項非負營養數值。", e);
            }
        }

        String existingId = currentDraft.getExistingMealId();
        return new Meal(existingId == null ? newMealId : existingId, currentDraft.getEatenAt(),
                currentDraft.getType(), cost, items);
    }

    private static double requiredNumber(Double value) {
        if (value == null) {
            throw new IllegalArgumentException("缺少數值");
        }
        return value;
    }

    @Override
    protected void onDestroy() {
        saveExecutor.shutdown();
        super.onDestroy();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal);

        bindViews();
        setupMealTypeSpinner();
        setupListeners();

        showDraft(new MealDraft());
        setLoading(false);
    }

    public void setLoading(boolean loading) {
        isloading = loading;
        EditText[] inputs = {
                nameInput, mealUnit, mealServings,
                kcal, protein, fat, carbs, price
        };

        for (EditText input : inputs) {
            input.setEnabled(!loading);
        }

        mealType.setEnabled(!loading);
        mealDateButton.setEnabled(!loading);
        saveButton.setEnabled(!loading);
        addItemButton.setEnabled(!loading);
        deleteButton.setEnabled(!loading);

        saveButton.setText(loading
                ? R.string.text_72
                : R.string.text_66);

        renderItems();
    }

    public void showError(String message) {
        new AlertDialog.Builder(this)
                .setTitle("無法完成操作")
                .setMessage(message)
                .setPositiveButton("確定", null)
                .show();
    }

    public void showDraft(MealDraft draft) {
        currentDraft = draft;

        selectedDate = draft.getEatenAt().toLocalDate();
        mealDateButton.setText(selectedDate.toString());

        price.setText(draft.getTotalCost() == null
                ? ""
                : String.valueOf(draft.getTotalCost()));

        mealType.setSelection(0);

        for (int i = 0; i < mealTypes.length; i++) {
            if (mealTypes[i] == draft.getType()) {
                mealType.setSelection(i + 1);
                break;
            }
        }

        if (draft.getExistingMealId() == null) {
            deleteButton.setVisibility(View.GONE);
        } else {
            deleteButton.setVisibility(View.VISIBLE);
        }

        renderItems();
    }

    public void showSaved() {
        setResult(RESULT_OK);
        finish();
    }
}