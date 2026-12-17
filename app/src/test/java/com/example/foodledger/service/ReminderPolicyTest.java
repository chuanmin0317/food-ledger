
package com.example.foodledger.service;

import com.example.foodledger.model.UserSettings;

import org.junit.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertEquals;

public class ReminderPolicyTest {

    private final ReminderPolicy policy =
            new ReminderPolicy();

    // 建立共用的使用者設定
    private UserSettings createSettings() {

        return new UserSettings(
                2000.0,
                100.0,
                250.0,
                65.0,
                true,
                LocalTime.of(20, 0)
        );
    }

    // 測試關閉提醒
    @Test
    public void testReminderDisabled() {

        UserSettings settings = createSettings();
        settings.setReminderEnabled(false);

        assertFalse(policy.shouldRemind(
                settings, false, 3,
                1500, 75, 40, 200
        ));
    }

    // 測試今天已經提醒過
    @Test
    public void testAlreadyReminded() {

        UserSettings settings = createSettings();

        assertFalse(policy.shouldRemind(
                settings, true, 3,
                1500, 75, 40, 200
        ));
    }

    // 測試沒有設定營養目標
    @Test
    public void testNoGoals() {

        UserSettings settings = new UserSettings(
                null, null, null, null,
                true, LocalTime.of(20, 0)
        );

        assertFalse(policy.shouldRemind(
                settings, false, 0,
                0, 0, 0, 0
        ));
    }

    // 測試今天沒有記錄餐點
    @Test
    public void testNoMeals() {

        UserSettings settings = createSettings();

        assertTrue(policy.shouldRemind(
                settings, false, 0,
                0, 0, 0, 0
        ));
    }

    // 測試熱量未達標
    @Test
    public void testCaloriesBelowGoal() {

        UserSettings settings = createSettings();

        assertTrue(policy.shouldRemind(
                settings, false, 3,
                1500, 100, 65, 250
        ));
    }

    // 測試蛋白質未達標
    @Test
    public void testProteinBelowGoal() {

        UserSettings settings = createSettings();

        assertTrue(policy.shouldRemind(
                settings, false, 3,
                2000, 75, 65, 250
        ));
    }

    // 測試所有營養目標剛好達標
    @Test
    public void testAllGoalsMet() {

        UserSettings settings = createSettings();

        assertFalse(policy.shouldRemind(
                settings, false, 3,
                2000, 100, 65, 250
        ));
    }

    // 測試所有營養目標皆超過
    @Test
    public void testAllGoalsExceeded() {

        UserSettings settings = createSettings();

        assertFalse(policy.shouldRemind(
                settings, false, 3,
                2200, 120, 70, 280
        ));
    }

    // 測試只設定蛋白質目標
    @Test
    public void testPartialGoals() {

        UserSettings settings = new UserSettings(
                null, 100.0, null, null,
                true, LocalTime.of(20, 0)
        );

        assertFalse(policy.shouldRemind(
                settings, false, 3,
                1500, 100, 40, 150
        ));
    }

    // 測試未達標的營養項目
    @Test
    public void testGetUnmetGoals() {

        UserSettings settings = createSettings();

        List<String> unmetGoals =
                policy.getUnmetGoals(
                        settings,
                        1500, 75, 65, 250
                );

        assertEquals(2, unmetGoals.size());

        assertTrue(unmetGoals.contains("熱量"));
        assertTrue(unmetGoals.contains("蛋白質"));

        assertFalse(unmetGoals.contains("脂肪"));
        assertFalse(unmetGoals.contains("碳水化合物"));
    }

    // 測試使用者設定不存在
    @Test
    public void testNullSettings() {

        assertFalse(policy.shouldRemind(
                null, false, 1,
                1500, 80, 50, 200
        ));

        assertFalse(policy.hasAnyGoal(null));

        assertTrue(policy.getUnmetGoals(
                null,
                1500, 80, 50, 200
        ).isEmpty());
    }

    // 測試所有目標數值皆不合法
    @Test
    public void testAllInvalidGoals() {

        UserSettings settings = new UserSettings(
                -2000.0,
                0.0,
                Double.NaN,
                Double.POSITIVE_INFINITY,
                true,
                LocalTime.of(20, 0)
        );

        assertFalse(policy.hasAnyGoal(settings));

        assertFalse(policy.shouldRemind(
                settings, false, 0,
                0, 0, 0, 0
        ));
    }

    // 測試合法與不合法目標同時存在
    @Test
    public void testMixedValidAndInvalidGoals() {

        UserSettings settings = new UserSettings(
                2000.0,
                -100.0,
                null,
                0.0,
                true,
                LocalTime.of(20, 0)
        );

        List<String> unmetGoals =
                policy.getUnmetGoals(
                        settings,
                        1500, 0, 0, 0
                );

        assertEquals(1, unmetGoals.size());
        assertTrue(unmetGoals.contains("熱量"));
    }

    // 測試負數攝取量
    @Test
    public void testNegativeIntake() {

        UserSettings settings = createSettings();

        List<String> unmetGoals =
                policy.getUnmetGoals(
                        settings,
                        -100, 100, 65, 250
                );

        assertTrue(unmetGoals.isEmpty());
    }

    // 測試 NaN 攝取量
    @Test
    public void testNaNIntake() {

        UserSettings settings = createSettings();

        List<String> unmetGoals =
                policy.getUnmetGoals(
                        settings,
                        Double.NaN, 100, 65, 250
                );

        assertTrue(unmetGoals.isEmpty());
    }

    // 測試無限大攝取量
    @Test
    public void testInfiniteIntake() {

        UserSettings settings = createSettings();

        List<String> unmetGoals =
                policy.getUnmetGoals(
                        settings,
                        Double.POSITIVE_INFINITY,
                        100, 65, 250
                );

        assertTrue(unmetGoals.isEmpty());
    }

    // 測試異常攝取量不影響其他合法項目
    @Test
    public void testInvalidIntakeWithUnmetGoal() {

        UserSettings settings = createSettings();

        List<String> unmetGoals =
                policy.getUnmetGoals(
                        settings,
                        Double.NaN, 80, 65, 250
                );

        assertEquals(1, unmetGoals.size());
        assertTrue(unmetGoals.contains("蛋白質"));

        assertTrue(policy.shouldRemind(
                settings, false, 1,
                Double.NaN, 80, 65, 250
        ));
    }

    // 測試剛好達到所有目標
    @Test
    public void testExactGoalBoundary() {

        UserSettings settings = createSettings();

        assertFalse(policy.shouldRemind(
                settings, false, 3,
                2000, 100, 65, 250
        ));
    }

    // 測試略低於營養目標
    @Test
    public void testJustBelowGoalBoundary() {

        UserSettings settings = createSettings();

        assertTrue(policy.shouldRemind(
                settings, false, 3,
                1999.99, 100, 65, 250
        ));
    }
}
