package com.example.foodledger.presenter;

import com.example.foodledger.model.MealType;
import com.example.foodledger.model.NutritionSource;
import com.example.foodledger.model.UserSettings;
import com.example.foodledger.model.entity.DailySummary;
import com.example.foodledger.model.entity.FoodItem;
import com.example.foodledger.model.entity.Meal;
import com.example.foodledger.model.entity.Nutrition;

import org.junit.Test;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class DashboardPresenterTest {
    private final DashboardPresenter presenter = new DashboardPresenter();
    private final LocalDate today = LocalDate.of(2026, 12, 21);
    private final UserSettings settings = new UserSettings(500d, 20d, 30d, null, false, null);

    private Meal meal(String id, LocalDate date) {
        FoodItem a = new FoodItem("a", "豆漿", "杯", 0.5,
                new Nutrition(100, 10, 2, 4), NutritionSource.MANUAL);
        FoodItem b = new FoodItem("b", "吐司", "片", 2,
                new Nutrition(75, 2.5, 12, 1), NutritionSource.PHOTO_ESTIMATION);
        return new Meal(id, date.atTime(8, 0), MealType.BREAKFAST, 80, Arrays.asList(a, b));
    }

    @Test public void countsEachMealOnceAndScalesEachItem() {
        DailySummary result = presenter.summarize(today, Arrays.asList(meal("1", today),
                meal("2", today), meal("3", today.minusDays(1))), settings);
        assertTrue(result.hasRecords());
        assertTrue(result.containsEstimates());
        assertEquals(160, result.getTotalCostMinor());
        assertEquals(400, result.getConsumed().getCaloriesKcal(), 0);
        assertEquals(20, result.getConsumed().getProteinG(), 0);
        assertEquals(50, result.getConsumed().getCarbsG(), 0);
        assertEquals(8, result.getConsumed().getFatG(), 0);
        assertEquals(80, presenter.percentage(result.getCaloriesProgress()), 0);
        assertEquals(100, result.getCaloriesProgress().getRemaining(), 0);
        assertEquals(0, result.getProteinProgress().getRemaining(), 0);
        assertEquals(20, result.getCarbsProgress().getExceeded(), 0);
        assertTrue(presenter.percentage(result.getCarbsProgress()) > 100);
        assertFalse(result.getFatProgress().isEnabled());
    }

    @Test public void emptyDayKeepsGoalsWithoutCarryingOverMeals() {
        DailySummary result = presenter.summarize(today,
                Collections.singletonList(meal("yesterday", today.minusDays(1))), settings);
        assertFalse(result.hasRecords());
        assertFalse(result.containsEstimates());
        assertEquals(0, result.getTotalCostMinor());
        assertEquals(500, result.getCaloriesProgress().getRemaining(), 0);
        assertNull(presenter.percentage(result.getFatProgress()));
    }
}
