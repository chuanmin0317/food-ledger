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
import com.example.foodledger.presenter.MealPresenter;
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

    /** Parse a decimal value or return null for an empty field. */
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

    /** Parse a whole-number amount or return null for an empty field. */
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

    /** Read the current food and nutrient fields into a draft. */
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
    /** Update the meal draft with the selected type, date, and price. */
    private void collectMealDraft(MealDraft draft) {
        int position = mealType.getSelectedItemPosition();
        draft.setType(position <= 0 ? null : mealTypes[position - 1]);
        draft.setEatenAt(
                selectedDate.atTime(draft.getEatenAt().toLocalTime())
        );
        draft.setTotalCost(readOptionalLong(price));
    }

    /** Reset the food fields for the next item. */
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

    /** Rebuild the item list and update the nutrition totals. */
    private void renderItems() {
        itemsContainer.removeAllViews();
        if (currentDraft.getItems().isEmpty()) {
            total.setText("已加入 0 個品項");
        } else {
            try {
                total.setText(String.format(java.util.Locale.TAIWAN,
                        "已加入 %.1f kcal · 蛋白質 %.1f g · 碳水 %.1f g · 脂肪 %.1f g",
                        presenter.calculateMealCalories(currentDraft),
                        presenter.calculateMealProtein(currentDraft),
                        presenter.calculateMealCarbs(currentDraft),
                        presenter.calculateMealFat(currentDraft)));
            } catch (IllegalArgumentException invalid) {
                total.setText("請確認品項數值");
            }
        }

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

            itemRow.setEnabled(!isloading);
            itemRow.setOnClickListener(v -> {
                EditText quantity = new EditText(this);
                quantity.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                        | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
                quantity.setText(String.valueOf(item.getConsumedUnits()));
                new android.app.AlertDialog.Builder(this)
                        .setTitle("修改份量 · " + item.getName())
                        .setView(quantity).setNegativeButton("取消", null)
                        .setPositiveButton("套用", (dialog, which) -> {
                            try {
                                Double value = readOptionalDouble(quantity);
                                if (value == null || !Double.isFinite(value) || value <= 0) {
                                    showError("份量必須大於零");
                                    return;
                                }
                                item.setConsumedUnits(value);
                                renderItems();
                            } catch (NumberFormatException error) {
                                showError("請輸入有效份量");
                            }
                        }).show();
            });
            itemsContainer.addView(itemRow);
        }
    }

    /** Connect the meal editor controls to the layout. */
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

    /** Populate the meal type dropdown. */
    private void setupMealTypeSpinner() {
        String[] labels = {"請選擇餐別", "早餐", "午餐", "晚餐", "點心"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, labels
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        mealType.setAdapter(adapter);
    }

    /** Handle date selection, item entry, and meal saving. */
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
                if (!presenter.validateItem(item)) return;
                currentDraft.getItems().add(item);
                renderItems();
                clearFoodInputs();
            } catch (NumberFormatException e) {
                return;
            }
        });

        saveButton.setOnClickListener(v -> saveCurrentMeal());
    }


    private final MealPresenter presenter = new MealPresenter(this);
    static final String EXTRA_ID = "meal_id";
    static final String EXTRA_COPY = "copy";

    /** Validate and save a snapshot that includes any unfinished item entry. */
    private void saveCurrentMeal() {
        if (isloading) return;
        MealDraft snapshot = new MealDraft(currentDraft.getExistingMealId());
        snapshot.setEatenAt(currentDraft.getEatenAt());
        snapshot.getItems().addAll(currentDraft.getItems());
        try {
            collectMealDraft(snapshot);
            for (EditText input : new EditText[]{nameInput, mealUnit, mealServings, kcal, protein, carbs, fat}) {
                if (!input.getText().toString().trim().isEmpty()) {
                    snapshot.getItems().add(collectFoodItemDraft());
                    break;
                }
            }
        } catch (NumberFormatException error) {
            return;
        }
        if (!presenter.validateMeal(snapshot)) return;
        runTask(repository -> {
            presenter.save(repository, snapshot, newMealId);
            return this::showSaved;
        });
    }

    private interface MealTask {
        /** Perform a repository operation and return its UI callback. */
        Runnable execute(MealRepository repository);
    }

    /** Run a meal operation in the background while the editor is locked. */
    private void runTask(MealTask task) {
        setLoading(true);
        saveExecutor.execute(() -> {
            try {
                Runnable result = task.execute(new RoomMealRepository(
                        AppDatabase.getInstance(getApplicationContext())));
                complete(result);
            } catch (RuntimeException error) {
                android.util.Log.e("MealActivity", "Meal operation failed", error);
                complete(() -> showError("餐點操作失敗，請重試"));
            }
        });
    }

    /** Restore the editor and apply the result on the UI thread. */
    private void complete(Runnable result) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            setLoading(false);
            result.run();
        });
    }

    /** Load an existing meal for editing or copying when an ID is supplied. */
    private void openMeal() {
        String id = getIntent().getStringExtra(EXTRA_ID);
        if (id == null) return;
        boolean copy = getIntent().getBooleanExtra(EXTRA_COPY, false);
        runTask(repository -> {
            MealDraft draft = presenter.load(repository, id, copy);
            return () -> showDraft(draft);
        });
    }

    /** Ask for confirmation before deleting the saved meal. */
    private void confirmDelete() {
        String id = currentDraft.getExistingMealId();
        if (id == null || isloading) return;
        new android.app.AlertDialog.Builder(this)
                .setMessage("確定刪除這筆餐點？")
                .setNegativeButton("取消", null)
                .setPositiveButton("刪除", (dialog, which) -> runTask(repository -> {
                    presenter.delete(repository, id);
                    return this::showSaved;
                })).show();
    }

    /** Shut down the meal executor. */
    @Override
    protected void onDestroy() {
        saveExecutor.shutdown();
        super.onDestroy();
    }

    /** Set up the editor and load the requested meal if present. */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal);

        bindViews();
        setupMealTypeSpinner();
        setupListeners();

        showDraft(new MealDraft());
        deleteButton.setOnClickListener(v -> confirmDelete());
        setLoading(false);
        openMeal();
    }

    /** Disable editing during a database operation and update the save label. */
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

    /** Display a meal editor error. */
    public void showError(String message) {
        new AlertDialog.Builder(this)
                .setTitle("無法完成操作")
                .setMessage(message)
                .setPositiveButton("確定", null)
                .show();
    }

    /** Fill the editor from a draft and show delete only for saved meals. */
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

    /** Report success and close the meal editor. */
    public void showSaved() {
        setResult(RESULT_OK);
        finish();
    }
}
