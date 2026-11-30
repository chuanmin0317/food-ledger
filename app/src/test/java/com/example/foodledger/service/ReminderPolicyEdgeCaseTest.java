package com.example.foodledger.service;

import com.example.foodledger.model.UserSettings;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.Assert.*;

public class ReminderPolicyEdgeCaseTest {

    private ReminderPolicy reminderPolicy;

    @Before
    public void setUp() {
        reminderPolicy = new ReminderPolicy();
    }

    // 測試使用者設定不存在
    @Test
    public void testNullSettings() {

        assertFalse(
                reminderPolicy.shouldRemind(
                        null,
                        false,
                        1,
                        1500.0,
                        80.0,
                        50.0,
                        200.0
                )
        );

        assertFalse(
                reminderPolicy.hasAnyGoal(null)
        );

        assertTrue(
                reminderPolicy.getUnmetGoals(
                        null,
                        1500.0,
                        80.0,
                        50.0,
                        200.0
                ).isEmpty()
        );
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

        assertFalse(
                reminderPolicy.hasAnyGoal(settings)
        );

        assertFalse(
                reminderPolicy.shouldRemind(
                        settings,
                        false,
                        0,
                        0.0,
                        0.0,
                        0.0,
                        0.0
                )
        );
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
                reminderPolicy.getUnmetGoals(
                        settings,
                        1500.0,
                        0.0,
                        0.0,
                        0.0
                );

        assertEquals(1, unmetGoals.size());

        assertTrue(unmetGoals.contains("熱量"));
    }

    // 測試負數攝取量不列入未達成清單
    @Test
    public void testNegativeIntake() {

        UserSettings settings = createValidSettings();

        List<String> unmetGoals =
                reminderPolicy.getUnmetGoals(
                        settings,
                        -100.0,
                        100.0,
                        65.0,
                        250.0
                );

        assertTrue(unmetGoals.isEmpty());
    }

    // 測試 NaN 攝取量
    @Test
    public void testNaNIntake() {

        UserSettings settings = createValidSettings();

        List<String> unmetGoals =
                reminderPolicy.getUnmetGoals(
                        settings,
                        Double.NaN,
                        100.0,
                        65.0,
                        250.0
                );

        assertTrue(unmetGoals.isEmpty());
    }

    // 測試無限大攝取量
    @Test
    public void testInfiniteIntake() {

        UserSettings settings = createValidSettings();

        List<String> unmetGoals =
                reminderPolicy.getUnmetGoals(
                        settings,
                        Double.POSITIVE_INFINITY,
                        100.0,
                        65.0,
                        250.0
                );

        assertTrue(unmetGoals.isEmpty());
    }

    // 測試異常攝取量不影響其他合法項目
    @Test
    public void testInvalidIntakeWithUnmetGoal() {

        UserSettings settings = createValidSettings();

        List<String> unmetGoals =
                reminderPolicy.getUnmetGoals(
                        settings,
                        Double.NaN,
                        80.0,
                        65.0,
                        250.0
                );

        assertEquals(1, unmetGoals.size());

        assertTrue(unmetGoals.contains("蛋白質"));

        assertTrue(
                reminderPolicy.shouldRemind(
                        settings,
                        false,
                        1,
                        Double.NaN,
                        80.0,
                        65.0,
                        250.0
                )
        );
    }

    // 測試剛好達到所有目標
    @Test
    public void testExactGoalBoundary() {

        UserSettings settings = createValidSettings();

        assertFalse(
                reminderPolicy.shouldRemind(
                        settings,
                        false,
                        3,
                        2000.0,
                        100.0,
                        65.0,
                        250.0
                )
        );
    }

    // 測試略低於營養目標
    @Test
    public void testJustBelowGoalBoundary() {

        UserSettings settings = createValidSettings();

        assertTrue(
                reminderPolicy.shouldRemind(
                        settings,
                        false,
                        3,
                        1999.99,
                        100.0,
                        65.0,
                        250.0
                )
        );
    }

    // 共用測試資料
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