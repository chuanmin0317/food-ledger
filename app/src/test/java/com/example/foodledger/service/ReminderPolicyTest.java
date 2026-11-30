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
}