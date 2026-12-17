
package com.example.foodledger.presenter;

import com.example.foodledger.contract.GoalView;
import com.example.foodledger.model.UserSettings;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalTime;

import static org.junit.Assert.*;

public class GoalPresenterTest {

    private FakeGoalView view;
    private GoalPresenter presenter;

    @Before
    public void setUp() {
        view = new FakeGoalView();
        presenter = new GoalPresenter(view);
    }

    private static class FakeGoalView implements GoalView {

        UserSettings displayedSettings;
        String errorMessage;
        int errorCount;
        boolean saved;

        @Override
        public void showSettings(UserSettings settings) {
            displayedSettings = settings;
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

    @Test
    public void validateSettings_validSettings_returnsTrue() {

        UserSettings settings = new UserSettings(
                2000.0,
                100.0,
                250.0,
                60.0,
                true,
                LocalTime.of(20, 0)
        );

        assertTrue(presenter.validateSettings(settings));
        assertNull(view.errorMessage);
        assertEquals(0, view.errorCount);
    }

    @Test
    public void validateSettings_noGoals_returnsTrue() {

        UserSettings settings = new UserSettings(
                null,
                null,
                null,
                null,
                false,
                LocalTime.of(20, 0)
        );

        assertTrue(presenter.validateSettings(settings));
        assertNull(view.errorMessage);
    }

    @Test
    public void validateSettings_negativeGoal_showsError() {

        UserSettings settings = new UserSettings(
                -2000.0,
                null,
                null,
                null,
                false,
                LocalTime.of(20, 0)
        );

        assertFalse(presenter.validateSettings(settings));
        assertEquals("熱量目標必須大於零", view.errorMessage);
        assertEquals(1, view.errorCount);
    }

    @Test
    public void validateSettings_zeroGoal_showsError() {

        UserSettings settings = new UserSettings(
                null,
                0.0,
                null,
                null,
                false,
                LocalTime.of(20, 0)
        );

        assertFalse(presenter.validateSettings(settings));
        assertEquals("蛋白質目標必須大於零", view.errorMessage);
        assertEquals(1, view.errorCount);
    }

    @Test
    public void validateSettings_multipleErrors_showsCombinedMessage() {

        UserSettings settings = new UserSettings(
                -100.0,
                0.0,
                -50.0,
                -20.0,
                true,
                null
        );

        assertFalse(presenter.validateSettings(settings));

        String expectedMessage =
                "熱量目標必須大於零\n"
                        + "蛋白質目標必須大於零\n"
                        + "碳水化合物目標必須大於零\n"
                        + "脂肪目標必須大於零\n"
                        + "請設定每日提醒時間";

        assertEquals(expectedMessage, view.errorMessage);
        assertEquals(1, view.errorCount);
    }

    @Test
    public void validateSettings_nullSettings_showsError() {

        assertFalse(presenter.validateSettings(null));
        assertEquals("使用者設定不存在", view.errorMessage);
        assertEquals(1, view.errorCount);
    }

    @Test
    public void validateSettings_reminderEnabledWithoutTime_showsError() {

        UserSettings settings = new UserSettings(
                2000.0,
                null,
                null,
                null,
                true,
                null
        );

        assertFalse(presenter.validateSettings(settings));
        assertEquals("請設定每日提醒時間", view.errorMessage);
    }

    @Test
    public void validateSettings_reminderDisabledWithoutTime_returnsTrue() {

        UserSettings settings = new UserSettings(
                2000.0,
                null,
                null,
                null,
                false,
                null
        );

        assertTrue(presenter.validateSettings(settings));
        assertNull(view.errorMessage);
    }

    @Test
    public void validateSettings_success_doesNotCallShowSaved() {

        UserSettings settings = new UserSettings(
                2000.0,
                100.0,
                250.0,
                60.0,
                true,
                LocalTime.of(20, 0)
        );

        assertTrue(presenter.validateSettings(settings));
        assertFalse(view.saved);
    }

    @Test
    public void validateSettings_failure_doesNotCallShowSaved() {

        assertFalse(presenter.validateSettings(null));
        assertFalse(view.saved);
    }
}
