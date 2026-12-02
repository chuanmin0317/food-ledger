package com.example.foodledger.service;

import com.example.foodledger.model.FoodItemDraft;
import com.example.foodledger.model.MealDraft;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

import com.example.foodledger.model.MealType;
import java.util.List;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

public class NutritionServiceTest {

    private final NutritionService service =
            new NutritionService();

    @Test
    public void testCalculateItemCalories() {

        FoodItemDraft item = new FoodItemDraft();

        item.setCaloriesKcal(120.0);
        item.setConsumedUnits(2.0);

        double result = service.calculateItemCalories(item);

        assertEquals(240.0, result, 0.001);
    }

    @Test
    public void testCalculateMealCalories() {

        FoodItemDraft chicken = new FoodItemDraft();
        chicken.setCaloriesKcal(120.0);
        chicken.setConsumedUnits(2.0);

        FoodItemDraft rice = new FoodItemDraft();
        rice.setCaloriesKcal(200.0);
        rice.setConsumedUnits(1.5);

        MealDraft meal = new MealDraft();

        meal.getItems().add(chicken);
        meal.getItems().add(rice);

        double result = service.calculateMealCalories(meal);

        assertEquals(540.0, result, 0.001);
    }
    @Test
    public void testCalculateItemNutrition() {

        FoodItemDraft item = new FoodItemDraft();

        item.setConsumedUnits(2.0);
        item.setProteinG(25.0);
        item.setFatG(2.0);
        item.setCarbsG(10.0);

        assertEquals(50.0,
                service.calculateItemProtein(item), 0.001);

        assertEquals(4.0,
                service.calculateItemFat(item), 0.001);

        assertEquals(20.0,
                service.calculateItemCarbs(item), 0.001);
    }

    @Test
    public void testCalculateMealNutrition() {

        FoodItemDraft chicken = new FoodItemDraft();
        chicken.setConsumedUnits(2.0);
        chicken.setProteinG(25.0);
        chicken.setFatG(2.0);
        chicken.setCarbsG(0.0);

        FoodItemDraft rice = new FoodItemDraft();
        rice.setConsumedUnits(1.5);
        rice.setProteinG(4.0);
        rice.setFatG(1.0);
        rice.setCarbsG(45.0);

        MealDraft meal = new MealDraft();

        meal.getItems().add(chicken);
        meal.getItems().add(rice);

        assertEquals(56.0,
                service.calculateMealProtein(meal), 0.001);

        assertEquals(5.5,
                service.calculateMealFat(meal), 0.001);

        assertEquals(67.5,
                service.calculateMealCarbs(meal), 0.001);
    }

    @Test
    public void testEmptyMeal() {

        MealDraft meal = new MealDraft();

        assertEquals(0.0,
                service.calculateMealCalories(meal), 0.001);

        assertEquals(0.0,
                service.calculateMealProtein(meal), 0.001);

        assertEquals(0.0,
                service.calculateMealFat(meal), 0.001);

        assertEquals(0.0,
                service.calculateMealCarbs(meal), 0.001);
    }

    @Test
    public void testNullNutritionValues() {

        FoodItemDraft item = new FoodItemDraft();

        item.setConsumedUnits(2.0);

        assertEquals(0.0,
                service.calculateItemCalories(item), 0.001);

        assertEquals(0.0,
                service.calculateItemProtein(item), 0.001);

        assertEquals(0.0,
                service.calculateItemFat(item), 0.001);

        assertEquals(0.0,
                service.calculateItemCarbs(item), 0.001);
    }

    @Test
    public void testNullConsumedUnits() {

        FoodItemDraft item = new FoodItemDraft();

        item.setCaloriesKcal(120.0);

        assertEquals(0.0,
                service.calculateItemCalories(item), 0.001);
    }

    private FoodItemDraft createValidFoodItem() {

        FoodItemDraft item = new FoodItemDraft();

        item.setName("雞胸肉");
        item.setUnitDescription("每份");
        item.setConsumedUnits(2.0);
        item.setCaloriesKcal(120.0);
        item.setProteinG(25.0);
        item.setFatG(2.0);
        item.setCarbsG(0.0);

        return item;
    }

    private MealDraft createValidMeal() {

        MealDraft meal = new MealDraft();

        meal.setType(MealType.values()[0]);
        meal.setTotalCost(100L);
        meal.getItems().add(createValidFoodItem());

        return meal;
    }
    @Test
    public void testValidFoodItem() {

        FoodItemDraft item = createValidFoodItem();

        List<String> errors = service.validateFoodItem(item);

        assertTrue(errors.isEmpty());
    }

    @Test
    public void testEmptyFoodName() {

        FoodItemDraft item = createValidFoodItem();

        item.setName("   ");

        List<String> errors = service.validateFoodItem(item);

        assertTrue(errors.contains("請輸入食物名稱"));
    }

    @Test
    public void testZeroConsumedUnits() {

        FoodItemDraft item = createValidFoodItem();

        item.setConsumedUnits(0.0);

        List<String> errors = service.validateFoodItem(item);

        assertTrue(errors.contains("食用份數必須大於零"));
    }

    @Test
    public void testNegativeCalories() {

        FoodItemDraft item = createValidFoodItem();

        item.setCaloriesKcal(-120.0);

        List<String> errors = service.validateFoodItem(item);

        assertTrue(errors.contains("熱量資料不合法"));
    }

    @Test
    public void testMissingProtein() {

        FoodItemDraft item = createValidFoodItem();

        item.setProteinG(null);

        List<String> errors = service.validateFoodItem(item);

        assertTrue(errors.contains("蛋白質資料不合法"));
    }
    @Test
    public void testValidMeal() {

        MealDraft meal = createValidMeal();

        List<String> errors = service.validateMeal(meal);

        assertTrue(errors.isEmpty());
    }

    @Test
    public void testNegativeMealCost() {

        MealDraft meal = createValidMeal();

        meal.setTotalCost(-100L);

        List<String> errors = service.validateMeal(meal);

        assertTrue(errors.contains("餐費資料不合法"));
    }

    @Test
    public void testMealWithoutFood() {

        MealDraft meal = createValidMeal();

        meal.getItems().clear();

        List<String> errors = service.validateMeal(meal);

        assertFalse(errors.isEmpty());

        assertTrue(errors.contains("至少需要新增一項食物"));
    }

    // 建立加總時會發生溢位的餐點
    private MealDraft createOverflowMeal() {

        MealDraft meal = createValidMeal();
        meal.getItems().clear();

        FoodItemDraft first = createValidFoodItem();
        first.setConsumedUnits(1.0);
        first.setCaloriesKcal(Double.MAX_VALUE);

        FoodItemDraft second = createValidFoodItem();
        second.setConsumedUnits(1.0);
        second.setCaloriesKcal(Double.MAX_VALUE);

        meal.getItems().add(first);
        meal.getItems().add(second);

        return meal;
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullFoodItem() {
        service.calculateItemCalories(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullMeal() {
        service.calculateMealCalories(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMealContainsNullItem() {

        MealDraft meal = createValidMeal();
        meal.getItems().add(null);

        service.calculateMealCalories(meal);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeCaloriesCalculation() {

        FoodItemDraft item = createValidFoodItem();
        item.setCaloriesKcal(-120.0);

        service.calculateItemCalories(item);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeConsumedUnits() {

        FoodItemDraft item = createValidFoodItem();
        item.setConsumedUnits(-2.0);

        service.calculateItemCalories(item);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNaNNutritionValue() {

        FoodItemDraft item = createValidFoodItem();
        item.setProteinG(Double.NaN);

        service.calculateItemProtein(item);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPositiveInfinity() {

        FoodItemDraft item = createValidFoodItem();
        item.setFatG(Double.POSITIVE_INFINITY);

        service.calculateItemFat(item);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeInfinity() {

        FoodItemDraft item = createValidFoodItem();
        item.setConsumedUnits(Double.NEGATIVE_INFINITY);

        service.calculateItemCarbs(item);
    }

    @Test
    public void testZeroUnitsCalculation() {

        FoodItemDraft item = createValidFoodItem();
        item.setConsumedUnits(0.0);

        assertEquals(0.0,
                service.calculateItemCalories(item), 0.001);

        assertEquals(0.0,
                service.calculateItemProtein(item), 0.001);

        assertEquals(0.0,
                service.calculateItemFat(item), 0.001);

        assertEquals(0.0,
                service.calculateItemCarbs(item), 0.001);
    }

    @Test(expected = ArithmeticException.class)
    public void testMultiplicationOverflow() {

        FoodItemDraft item = createValidFoodItem();
        item.setCaloriesKcal(Double.MAX_VALUE);
        item.setConsumedUnits(2.0);

        service.calculateItemCalories(item);
    }

    @Test(expected = ArithmeticException.class)
    public void testAdditionOverflow() {

        MealDraft meal = createOverflowMeal();

        service.calculateMealCalories(meal);
    }

    @Test
    public void testValidateNaN() {

        FoodItemDraft item = createValidFoodItem();
        item.setProteinG(Double.NaN);

        List<String> errors =
                service.validateFoodItem(item);

        assertTrue(errors.contains("蛋白質資料不合法"));
    }

    @Test
    public void testValidateInfinity() {

        FoodItemDraft item = createValidFoodItem();
        item.setFatG(Double.POSITIVE_INFINITY);

        List<String> errors =
                service.validateFoodItem(item);

        assertTrue(errors.contains("脂肪資料不合法"));
    }

    @Test
    public void testValidateMultiplicationOverflow() {

        FoodItemDraft item = createValidFoodItem();
        item.setCaloriesKcal(Double.MAX_VALUE);
        item.setConsumedUnits(2.0);

        List<String> errors =
                service.validateFoodItem(item);

        assertTrue(errors.contains(
                "食物營養數值超出計算範圍"));
    }

    @Test
    public void testValidateAdditionOverflow() {

        MealDraft meal = createOverflowMeal();

        for (FoodItemDraft item : meal.getItems()) {
            assertTrue(
                    service.validateFoodItem(item).isEmpty());
        }

        List<String> errors =
                service.validateMeal(meal);

        assertTrue(errors.contains(
                "餐點營養總量超出計算範圍"));
    }

    @Test
    public void testMaximumFiniteValue() {

        FoodItemDraft item = createValidFoodItem();
        item.setCaloriesKcal(Double.MAX_VALUE);
        item.setConsumedUnits(1.0);

        double result =
                service.calculateItemCalories(item);

        assertTrue(Double.isFinite(result));
        assertEquals(Double.MAX_VALUE, result, 0.0);

        assertTrue(
                service.validateFoodItem(item).isEmpty());
    }

}