package com.example.foodledger.presenter;

import com.example.foodledger.model.FoodItemDraft;
import com.example.foodledger.model.MealDraft;
import com.example.foodledger.model.MealType;
import com.example.foodledger.model.UserSettings;
import com.example.foodledger.model.entity.Meal;
import com.example.foodledger.repository.MealRepository;
import com.example.foodledger.repository.SettingsRepository;
import org.junit.Test;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.*;

public class LedgerFlowTest {
    private final Map<String, Meal> meals = new HashMap<>();
    private final MealRepository repository = new MealRepository() {
        public void save(Meal meal) { meals.put(meal.getId(), meal); }
        public Meal findById(String id) { return meals.get(id); }
        public List<Meal> findByDate(LocalDate date) { throw new UnsupportedOperationException(); }
        public void delete(String id) { meals.remove(id); }
    };

    @Test public void editKeepsIdAndCopyIsIndependent() {
        MealPresenter presenter = new MealPresenter(null);
        MealDraft draft = new MealDraft();
        draft.setType(MealType.LUNCH);
        draft.setEatenAt(LocalDate.of(2025, 1, 1).atTime(12, 0));
        draft.setTotalCost(80L);
        FoodItemDraft food = new FoodItemDraft();
        food.setName("豆漿");
        food.setUnitDescription("200 mL");
        food.setConsumedUnits(2.0);
        food.setCaloriesKcal(100.0);
        food.setProteinG(7.0);
        food.setFatG(4.0);
        food.setCarbsG(9.0);
        draft.getItems().add(food);
        assertTrue(presenter.validateMeal(draft));
        presenter.save(repository, draft, "original");
        MealDraft edit = presenter.load(repository, "original", false);
        assertEquals(draft.getEatenAt(), edit.getEatenAt());
        assertEquals(200, presenter.calculateMealCalories(edit), 0.01);
        edit.setTotalCost(90L);
        presenter.save(repository, edit, "unused");
        assertEquals(1, meals.size());
        assertEquals(90, meals.get("original").getTotalCostMinor());
        MealDraft copy = presenter.load(repository, "original", true);
        assertNull(copy.getExistingMealId());
        assertEquals(LocalDate.now(), copy.getEatenAt().toLocalDate());
        copy.getItems().get(0).setConsumedUnits(1.0);
        presenter.save(repository, copy, "copy");
        assertEquals(2, meals.size());
        assertEquals(2.0, meals.get("original").getItems().get(0).getConsumedUnits(), 0);
        presenter.delete(repository, "original");
        assertNull(repository.findById("original"));
        assertNotNull(repository.findById("copy"));
    }

    @Test public void goalsAndReminderRoundTrip() {
        SettingsRepository settings = new SettingsRepository() {
            private UserSettings value = UserSettings.defaults();
            public UserSettings getSettings() { return value; }
            public void saveSettings(UserSettings next) { value = next; }
        };
        GoalPresenter presenter = new GoalPresenter(null);
        UserSettings goals = UserSettings.defaults();
        goals.setCaloriesKcal(1900.0);
        goals.setFatG(null);
        goals.setReminderEnabled(true);
        goals.setReminderTime(LocalTime.of(19, 15));
        presenter.save(settings, goals);
        UserSettings loaded = presenter.load(settings);
        assertEquals(1900, loaded.getCaloriesKcal(), 0);
        assertNull(loaded.getFatG());
        assertTrue(loaded.isReminderEnabled());
        assertEquals(LocalTime.of(19, 15), loaded.getReminderTime());
    }
}
