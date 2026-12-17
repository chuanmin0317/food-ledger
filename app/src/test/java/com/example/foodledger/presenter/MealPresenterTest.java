
package com.example.foodledger.presenter;

import com.example.foodledger.contract.MealView;
import com.example.foodledger.model.FoodItemDraft;
import com.example.foodledger.model.MealDraft;
import com.example.foodledger.model.MealType;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class MealPresenterTest {

    private FakeMealView view;
    private MealPresenter presenter;

    private static final double DELTA = 0.000001;

    @Before
    public void setUp() {
        view = new FakeMealView();
        presenter = new MealPresenter(view);
    }

    // 模擬 GUI
    private static class FakeMealView implements MealView {

        boolean loading;
        MealDraft displayedDraft;
        String errorMessage;
        int errorCount;
        boolean saved;

        @Override
        public void setLoading(boolean loading) {
            this.loading = loading;
        }

        @Override
        public void showDraft(MealDraft draft) {
            displayedDraft = draft;
        }

        @Override
        public void showError(String message) {
            errorMessage = message;
            errorCount++;
        }

        @Override
        public void showSaved() {
            saved = true;
        }
    }

    // 建立合法的食物資料
    private FoodItemDraft createFoodItem(
            String name,
            double units,
            double calories,
            double protein,
            double fat,
            double carbs) {

        FoodItemDraft item = new FoodItemDraft();

        item.setName(name);
        item.setUnitDescription("份");
        item.setConsumedUnits(units);
        item.setCaloriesKcal(calories);
        item.setProteinG(protein);
        item.setFatG(fat);
        item.setCarbsG(carbs);

        return item;
    }

    // 建立合法的餐點資料
    private MealDraft createValidMeal() {

        MealDraft meal = new MealDraft();

        meal.setType(MealType.values()[0]);
        meal.setTotalCost(150L);

        meal.getItems().add(
                createFoodItem(
                        "雞胸肉", 2,
                        120, 25, 2, 0));

        meal.getItems().add(
                createFoodItem(
                        "白飯", 1.5,
                        200, 4, 0.5, 45));

        return meal;
    }

    // 1. 合法餐點
    @Test
    public void validateMeal_validMeal_returnsTrue() {

        MealDraft meal = createValidMeal();

        assertTrue(presenter.validateMeal(meal));
        assertNull(view.errorMessage);
        assertEquals(0, view.errorCount);
    }

    // 2. 餐點為 null
    @Test
    public void validateMeal_nullMeal_returnsFalse() {

        assertFalse(presenter.validateMeal(null));
        assertNotNull(view.errorMessage);
        assertEquals(1, view.errorCount);
    }

    // 3. 未加入食物
    @Test
    public void validateMeal_emptyItems_returnsFalse() {

        MealDraft meal = createValidMeal();
        meal.getItems().clear();

        assertFalse(presenter.validateMeal(meal));
        assertNotNull(view.errorMessage);
        assertEquals(1, view.errorCount);
    }

    // 4. 未設定餐點類型
    @Test
    public void validateMeal_nullMealType_returnsFalse() {

        MealDraft meal = createValidMeal();
        meal.setType(null);

        assertFalse(presenter.validateMeal(meal));
        assertNotNull(view.errorMessage);
        assertEquals(1, view.errorCount);
    }

    // 5. 餐點金額為負數
    @Test
    public void validateMeal_negativeCost_returnsFalse() {

        MealDraft meal = createValidMeal();
        meal.setTotalCost(-100L);

        assertFalse(presenter.validateMeal(meal));
        assertNotNull(view.errorMessage);
        assertEquals(1, view.errorCount);
    }

    // 6. 食用份數為零
    @Test
    public void validateMeal_zeroUnits_returnsFalse() {

        MealDraft meal = createValidMeal();
        meal.getItems().get(0).setConsumedUnits(0.0);

        assertFalse(presenter.validateMeal(meal));
        assertNotNull(view.errorMessage);
        assertEquals(1, view.errorCount);
    }

    // 7. 同時存在多項錯誤
    @Test
    public void validateMeal_multipleErrors_combinesMessages() {

        MealDraft meal = createValidMeal();

        meal.setType(null);
        meal.setTotalCost(-100L);
        meal.getItems().clear();

        assertFalse(presenter.validateMeal(meal));
        assertNotNull(view.errorMessage);

        assertEquals(3, view.errorMessage.split("\n").length);
        assertEquals(1, view.errorCount);
    }

    // 8. 計算總熱量
    @Test
    public void calculateMealCalories_returnsCorrectTotal() {

        MealDraft meal = createValidMeal();

        assertEquals(
                540.0,
                presenter.calculateMealCalories(meal),
                DELTA);
    }

    // 9. 計算總蛋白質
    @Test
    public void calculateMealProtein_returnsCorrectTotal() {

        MealDraft meal = createValidMeal();

        assertEquals(
                56.0,
                presenter.calculateMealProtein(meal),
                DELTA);
    }

    // 10. 計算總脂肪
    @Test
    public void calculateMealFat_returnsCorrectTotal() {

        MealDraft meal = createValidMeal();

        assertEquals(
                4.75,
                presenter.calculateMealFat(meal),
                DELTA);
    }

    // 11. 計算總碳水化合物
    @Test
    public void calculateMealCarbs_returnsCorrectTotal() {

        MealDraft meal = createValidMeal();

        assertEquals(
                67.5,
                presenter.calculateMealCarbs(meal),
                DELTA);
    }

    // 12. 空餐點的營養加總
    @Test
    public void calculateNutrition_emptyMeal_returnsZero() {

        MealDraft meal = new MealDraft();

        assertEquals(
                0.0,
                presenter.calculateMealCalories(meal),
                DELTA);

        assertEquals(
                0.0,
                presenter.calculateMealProtein(meal),
                DELTA);

        assertEquals(
                0.0,
                presenter.calculateMealFat(meal),
                DELTA);

        assertEquals(
                0.0,
                presenter.calculateMealCarbs(meal),
                DELTA);
    }

    // 13. 驗證成功不代表儲存成功
    @Test
    public void validateMeal_validMeal_doesNotShowSaved() {

        MealDraft meal = createValidMeal();

        assertTrue(presenter.validateMeal(meal));
        assertFalse(view.saved);
    }

    // 14. 驗證失敗不得顯示儲存成功
    @Test
    public void validateMeal_invalidMeal_doesNotShowSaved() {

        assertFalse(presenter.validateMeal(null));
        assertFalse(view.saved);
    }
}
