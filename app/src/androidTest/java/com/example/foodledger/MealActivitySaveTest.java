package com.example.foodledger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.app.Activity;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.foodledger.model.database.AppDatabase;
import com.example.foodledger.model.entity.Meal;
import com.example.foodledger.repository.MealRepository;
import com.example.foodledger.repository.RoomMealRepository;
import com.example.foodledger.ui.MealActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDate;
import java.util.UUID;

/** 驗證畫面的儲存按鈕能把多個品項寫入 Room。 */
@RunWith(AndroidJUnit4.class)
public class MealActivitySaveTest {
    @Test
    public void saveButtonStoresBothItemsAndTheMealCost() {
        String riceName = "測試白飯-" + UUID.randomUUID();
        LocalDate date = LocalDate.now();
        MealRepository repository = new RoomMealRepository(AppDatabase.getInstance(
                InstrumentationRegistry.getInstrumentation().getTargetContext()));

        try (ActivityScenario<MealActivity> scenario =
                     ActivityScenario.launchActivityForResult(MealActivity.class)) {
            scenario.onActivity(activity -> {
                ((Spinner) activity.findViewById(R.id.fl_type)).setSelection(2);
                setText(activity, R.id.fl_price, "110");

                fillItem(activity, riceName, "0.5");
                activity.findViewById(R.id.fl_add_item).performClick();
                fillItem(activity, "測試雞腿", "1");
                activity.findViewById(R.id.fl_save).performClick();
            });

            assertEquals(Activity.RESULT_OK, scenario.getResult().getResultCode());
            Meal saved = findTestMeal(repository, date, riceName);
            assertNotNull(saved);
            assertEquals(110, saved.getTotalCostMinor());
            assertEquals(2, saved.getItems().size());
            assertEquals(0.5, saved.getItems().get(0).getConsumedUnits(), 0);
            assertEquals("測試雞腿", saved.getItems().get(1).getName());
        } finally {
            Meal saved = findTestMeal(repository, date, riceName);
            if (saved != null) {
                repository.delete(saved.getId());
            }
        }
    }

    private static Meal findTestMeal(MealRepository repository, LocalDate date, String name) {
        for (Meal meal : repository.findByDate(date)) {
            if (meal.getItems().get(0).getName().equals(name)) {
                return meal;
            }
        }
        return null;
    }

    private static void fillItem(MealActivity activity, String name, String quantity) {
        setText(activity, R.id.fl_name, name);
        setText(activity, R.id.fl_unit, "每份");
        setText(activity, R.id.fl_servings, quantity);
        setText(activity, R.id.fl_kcal, "200");
        setText(activity, R.id.fl_p, "10");
        setText(activity, R.id.fl_c, "20");
        setText(activity, R.id.fl_f, "4");
    }

    private static void setText(MealActivity activity, int id, String value) {
        ((EditText) activity.findViewById(id)).setText(value);
    }
}
