package com.example.foodledger.service;

import com.example.foodledger.model.UserSettings;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.Assert.*;

public class GoalServiceTest {

    private GoalService goalService;

    private static final double DELTA = 0.0001;

    @Before
    public void setUp() {
        goalService = new GoalService();
    }

    // ========================================
    // 第一部分：營養目標合法性驗證
    // ========================================

    @Test
    public void testNullGoal() {
        assertTrue(goalService.isValidGoal(null));
        assertFalse(goalService.isGoalSet(null));
    }

    @Test
    public void testPositiveGoal() {
        assertTrue(goalService.isValidGoal(2000.0));
        assertTrue(goalService.isGoalSet(2000.0));
    }

    @Test
    public void testDecimalGoal() {
        assertTrue(goalService.isValidGoal(65.5));
    }

    @Test
    public void testZeroGoal() {
        assertFalse(goalService.isValidGoal(0.0));
        assertFalse(goalService.isGoalSet(0.0));
    }

    @Test
    public void testNegativeGoal() {
        assertFalse(goalService.isValidGoal(-100.0));
    }

    @Test
    public void testNaNGoal() {
        assertFalse(
                goalService.isValidGoal(Double.NaN)
        );
    }

    @Test
    public void testInfiniteGoal() {
        assertFalse(goalService.isValidGoal(
                Double.POSITIVE_INFINITY
        ));

        assertFalse(goalService.isValidGoal(
                Double.NEGATIVE_INFINITY
        ));
    }

    @Test
    public void testNoGoals() {

        UserSettings settings = new UserSettings(
                null, null, null, null,
                false, LocalTime.of(20, 0)
        );

        assertFalse(goalService.hasAnyGoal(settings));

        assertTrue(
                goalService.validateSettings(settings)
                        .isEmpty()
        );
    }

    @Test
    public void testPartialGoals() {

        UserSettings settings = new UserSettings(
                2000.0, 100.0, null, null,
                true, LocalTime.of(20, 0)
        );

        assertTrue(goalService.hasAnyGoal(settings));

        assertTrue(
                goalService.validateSettings(settings)
                        .isEmpty()
        );
    }

    @Test
    public void testValidSettings() {

        UserSettings settings = createValidSettings();

        assertTrue(goalService.hasAnyGoal(settings));

        assertTrue(
                goalService.validateSettings(settings)
                        .isEmpty()
        );
    }

    @Test
    public void testInvalidCaloriesGoal() {

        UserSettings settings = new UserSettings(
                -2000.0, 100.0, 250.0, 65.0,
                true, LocalTime.of(20, 0)
        );

        List<String> errors =
                goalService.validateSettings(settings);

        assertEquals(1, errors.size());

        assertTrue(
                errors.contains("熱量目標必須大於零")
        );
    }

    @Test
    public void testMultipleInvalidGoals() {

        UserSettings settings = new UserSettings(
                -2000.0,
                0.0,
                Double.NaN,
                Double.POSITIVE_INFINITY,
                false,
                LocalTime.of(20, 0)
        );

        List<String> errors =
                goalService.validateSettings(settings);

        assertEquals(4, errors.size());

        assertTrue(errors.contains("熱量目標必須大於零"));
        assertTrue(errors.contains("蛋白質目標必須大於零"));
        assertTrue(errors.contains("碳水化合物目標必須大於零"));
        assertTrue(errors.contains("脂肪目標必須大於零"));

        assertFalse(goalService.hasAnyGoal(settings));
    }

    @Test
    public void testMissingReminderTime() {

        UserSettings settings = new UserSettings(
                2000.0, 100.0, 250.0, 65.0,
                true, null
        );

        List<String> errors =
                goalService.validateSettings(settings);

        assertEquals(1, errors.size());

        assertTrue(
                errors.contains("請設定每日提醒時間")
        );
    }

    @Test
    public void testDisabledReminderWithoutTime() {

        UserSettings settings = new UserSettings(
                2000.0, 100.0, 250.0, 65.0,
                false, null
        );

        assertTrue(
                goalService.validateSettings(settings)
                        .isEmpty()
        );
    }

    @Test
    public void testEnabledReminderWithoutGoals() {

        UserSettings settings = new UserSettings(
                null, null, null, null,
                true, LocalTime.of(20, 0)
        );

        assertTrue(
                goalService.validateSettings(settings)
                        .isEmpty()
        );

        assertFalse(goalService.hasAnyGoal(settings));
    }

    @Test
    public void testNullSettings() {

        List<String> errors =
                goalService.validateSettings(null);

        assertEquals(1, errors.size());

        assertTrue(
                errors.contains("使用者設定不存在")
        );

        assertFalse(goalService.hasAnyGoal(null));
    }

    // ========================================
    // 第二部分：攝取量合法性驗證
    // ========================================

    @Test
    public void testValidIntake() {

        assertTrue(goalService.isValidIntake(0.0));
        assertTrue(goalService.isValidIntake(1500.0));
        assertTrue(goalService.isValidIntake(65.5));
    }

    @Test
    public void testInvalidIntake() {

        assertFalse(goalService.isValidIntake(-100.0));
        assertFalse(goalService.isValidIntake(Double.NaN));

        assertFalse(goalService.isValidIntake(
                Double.POSITIVE_INFINITY
        ));

        assertFalse(goalService.isValidIntake(
                Double.NEGATIVE_INFINITY
        ));
    }

    // ========================================
    // 第三部分：營養目標達成率
    // ========================================

    @Test
    public void testZeroProgress() {

        assertEquals(
                0.0,
                goalService.calculateProgress(0.0, 2000.0),
                DELTA
        );
    }

    @Test
    public void testPartialProgress() {

        assertEquals(
                75.0,
                goalService.calculateProgress(1500.0, 2000.0),
                DELTA
        );
    }

    @Test
    public void testFullProgress() {

        assertEquals(
                100.0,
                goalService.calculateProgress(2000.0, 2000.0),
                DELTA
        );
    }

    @Test
    public void testExceededProgress() {

        assertEquals(
                125.0,
                goalService.calculateProgress(2500.0, 2000.0),
                DELTA
        );
    }

    @Test
    public void testProgressWithoutGoal() {

        assertNull(
                goalService.calculateProgress(1500.0, null)
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void testProgressWithInvalidGoal() {

        goalService.calculateProgress(1500.0, 0.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testProgressWithInvalidIntake() {

        goalService.calculateProgress(-100.0, 2000.0);
    }

    @Test(expected = ArithmeticException.class)
    public void testProgressOverflow() {

        goalService.calculateProgress(
                Double.MAX_VALUE,
                Double.MIN_VALUE
        );
    }

    // ========================================
    // 第四部分：剩餘營養攝取量
    // ========================================

    @Test
    public void testRemainingIntake() {

        assertEquals(
                500.0,
                goalService.calculateRemaining(1500.0, 2000.0),
                DELTA
        );
    }

    @Test
    public void testRemainingWhenGoalMet() {

        assertEquals(
                0.0,
                goalService.calculateRemaining(2000.0, 2000.0),
                DELTA
        );
    }

    @Test
    public void testRemainingWhenGoalExceeded() {

        assertEquals(
                0.0,
                goalService.calculateRemaining(2500.0, 2000.0),
                DELTA
        );
    }

    @Test
    public void testRemainingWithoutGoal() {

        assertNull(
                goalService.calculateRemaining(1500.0, null)
        );
    }

    // ========================================
    // 第五部分：單項營養目標達成判斷
    // ========================================

    @Test
    public void testGoalMet() {

        assertTrue(
                goalService.isGoalMet(2000.0, 2000.0)
        );

        assertTrue(
                goalService.isGoalMet(2500.0, 2000.0)
        );
    }

    @Test
    public void testGoalNotMet() {

        assertFalse(
                goalService.isGoalMet(1500.0, 2000.0)
        );

        assertFalse(
                goalService.isGoalMet(1500.0, null)
        );
    }

    // ========================================
    // 第六部分：整體營養目標達成判斷
    // ========================================

    @Test
    public void testAllGoalsMet() {

        UserSettings settings = createValidSettings();

        assertTrue(
                goalService.areAllGoalsMet(
                        settings,
                        2000.0,
                        100.0,
                        65.0,
                        250.0
                )
        );
    }

    @Test
    public void testOneGoalNotMet() {

        UserSettings settings = createValidSettings();

        assertFalse(
                goalService.areAllGoalsMet(
                        settings,
                        2000.0,
                        80.0,
                        65.0,
                        250.0
                )
        );
    }

    @Test
    public void testPartialGoalsMet() {

        UserSettings settings = new UserSettings(
                2000.0, 100.0, null, null,
                true, LocalTime.of(20, 0)
        );

        assertTrue(
                goalService.areAllGoalsMet(
                        settings,
                        2100.0,
                        110.0,
                        0.0,
                        0.0
                )
        );
    }

    @Test
    public void testAllGoalsMetWithInvalidData() {

        UserSettings settings = createValidSettings();

        assertFalse(
                goalService.areAllGoalsMet(
                        settings,
                        Double.NaN,
                        100.0,
                        65.0,
                        250.0
                )
        );

        UserSettings noGoals = new UserSettings(
                null, null, null, null,
                false, null
        );

        assertFalse(
                goalService.areAllGoalsMet(
                        noGoals,
                        2000.0,
                        100.0,
                        65.0,
                        250.0
                )
        );

        assertFalse(
                goalService.areAllGoalsMet(
                        null,
                        2000.0,
                        100.0,
                        65.0,
                        250.0
                )
        );
    }

    // ========================================
    // 共用測試資料
    // ========================================

    private UserSettings createValidSettings() {

        return new UserSettings(
                2000.0,
                100.0,
                250.0,
                65.0,
                true,
                LocalTime.of(20, 0)
        );
    }
}