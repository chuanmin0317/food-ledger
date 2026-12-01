package com.example.foodledger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.foodledger.model.MealType;
import com.example.foodledger.model.NutritionSource;
import com.example.foodledger.model.database.AppDatabase;
import com.example.foodledger.model.entity.FoodItem;
import com.example.foodledger.model.entity.Meal;
import com.example.foodledger.model.entity.Nutrition;
import com.example.foodledger.model.entity.NutritionGoal;
import com.example.foodledger.model.entity.ReminderSettings;
import com.example.foodledger.model.entity.UserSettings;
import com.example.foodledger.repository.RoomMealRepository;
import com.example.foodledger.repository.RoomSettingsRepository;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

/** 用記憶體與檔案資料庫驗證 Repository 的讀寫。 */
@RunWith(AndroidJUnit4.class)
public class RoomRepositoryTest {
    private AppDatabase database;

    @Before
    public void openDatabase() {
        database = Room.inMemoryDatabaseBuilder(
                InstrumentationRegistry.getInstrumentation().getTargetContext(),
                AppDatabase.class).build();
    }

    @After
    public void closeDatabase() {
        database.close();
    }

    @Test
    public void savingSameIdReplacesItemsAndMovingDateUpdatesQueries() {
        RoomMealRepository meals = new RoomMealRepository(database);
        LocalDateTime lunch = LocalDateTime.of(2026, 11, 25, 12, 30);
        FoodItem rice = new FoodItem("rice", "白飯", "每碗", 0.5,
                new Nutrition(300, 6, 65, 1), NutritionSource.MANUAL);
        FoodItem chicken = new FoodItem("chicken", "雞腿", "每份 100 g", 1,
                new Nutrition(200, 24, 0, 10), NutritionSource.MANUAL);
        meals.save(new Meal("lunch", lunch, MealType.LUNCH, 110, Arrays.asList(rice, chicken)));

        Meal saved = meals.findByDate(lunch.toLocalDate()).get(0);
        assertEquals("rice", saved.getItems().get(0).getId());
        assertEquals(0.5, saved.getItems().get(0).getConsumedUnits(), 0);
        assertEquals(65, saved.getItems().get(0).getPerUnit().getCarbsG(), 0);
        assertEquals("chicken", saved.getItems().get(1).getId());

        LocalDateTime nextDay = lunch.plusDays(1);
        Meal edited = new Meal("lunch", nextDay, MealType.LUNCH, 120, Collections.singletonList(chicken));
        meals.save(edited);
        meals.save(edited);
        assertTrue(meals.findByDate(lunch.toLocalDate()).isEmpty());
        assertEquals(1, meals.findByDate(nextDay.toLocalDate()).size());
        Meal updated = java.util.Objects.requireNonNull(meals.findById("lunch"));
        assertEquals(120, updated.getTotalCostMinor());
        assertEquals(1, updated.getItems().size());

        meals.delete("lunch");
        assertNull(meals.findById("lunch"));
        assertTrue(database.mealDao().findItems("lunch").isEmpty());
    }

    @Test
    public void mealAndItemsSurviveDatabaseCloseAndReopen() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        // 使用獨立的測試檔案，避免影響 App 的正式紀錄。
        String databaseName = "food-ledger-test-" + UUID.randomUUID() + ".db";
        LocalDateTime lunch = LocalDateTime.of(2026, 11, 25, 12, 30);
        FoodItem rice = new FoodItem("rice", "白飯", "每碗", 0.5,
                new Nutrition(300, 6, 65, 1), NutritionSource.MANUAL);
        FoodItem chicken = new FoodItem("chicken", "雞腿", "每份", 1,
                new Nutrition(200, 24, 0, 10), NutritionSource.MANUAL);

        try {
            AppDatabase diskDatabase = Room.databaseBuilder(
                    context, AppDatabase.class, databaseName).build();
            try {
                RoomMealRepository meals = new RoomMealRepository(diskDatabase);
                meals.save(new Meal("lunch", lunch, MealType.LUNCH, 110,
                        Arrays.asList(rice, chicken)));
            } finally {
                diskDatabase.close();
            }

            assertTrue(context.getDatabasePath(databaseName).isFile());
            AppDatabase reopened = Room.databaseBuilder(
                    context, AppDatabase.class, databaseName).build();
            try {
                RoomMealRepository meals = new RoomMealRepository(reopened);
                Meal saved = java.util.Objects.requireNonNull(meals.findById("lunch"));
                assertEquals(lunch, saved.getEatenAt());
                assertEquals(110, saved.getTotalCostMinor());
                assertEquals(2, saved.getItems().size());
                assertEquals("rice", saved.getItems().get(0).getId());
                assertEquals(0.5, saved.getItems().get(0).getConsumedUnits(), 0);
                assertEquals("chicken", saved.getItems().get(1).getId());
            } finally {
                reopened.close();
            }
        } finally {
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void settingsPreserveUnsetGoalsAndCanBeReplaced() {
        RoomSettingsRepository settings = new RoomSettingsRepository(database);
        assertFalse(settings.getSettings().getReminder().isEnabled());
        assertNull(settings.getSettings().getGoal().getProteinG());

        LocalTime reminderTime = LocalTime.of(21, 15);
        settings.saveSettings(new UserSettings(new NutritionGoal(null, 70.0, null, null),
                new ReminderSettings(true, reminderTime), "TWD"));
        UserSettings saved = new RoomSettingsRepository(database).getSettings();
        assertNull(saved.getGoal().getCaloriesKcal());
        assertEquals(70.0, saved.getGoal().getProteinG(), 0);
        assertTrue(saved.getReminder().isEnabled());
        assertEquals(reminderTime, saved.getReminder().getTime());
        assertEquals("TWD", saved.getCurrencyCode());

        settings.saveSettings(UserSettings.defaults());
        assertNull(settings.getSettings().getGoal().getProteinG());
        assertFalse(settings.getSettings().getReminder().isEnabled());
    }
}
