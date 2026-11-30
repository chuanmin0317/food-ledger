package com.example.foodledger.reminder;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDate;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ReminderStateTest {

    private Context context;
    private ReminderState reminderState;

    @Before
    public void setUp() {

        context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        reminderState = new ReminderState(context);

        // 每次測試前清除提醒紀錄
        assertTrue(reminderState.clearReminderState());
    }

    @After
    public void tearDown() {

        // 測試結束後清除提醒紀錄
        assertTrue(reminderState.clearReminderState());
    }

    // 測試初始狀態
    @Test
    public void testInitialState() {

        assertFalse(reminderState.hasRemindedToday());

        assertNull(reminderState.getLastReminderDate());
    }

    // 測試記錄今天已經提醒
    @Test
    public void testMarkRemindedToday() {

        assertTrue(reminderState.markRemindedToday());

        assertTrue(reminderState.hasRemindedToday());
    }

    // 測試同一天重複查詢
    @Test
    public void testSameDayReminder() {

        LocalDate date = LocalDate.of(2026, 12, 1);

        assertTrue(reminderState.markRemindedOn(date));

        assertTrue(reminderState.hasRemindedOn(date));
    }

    // 測試昨天已提醒，但今天尚未提醒
    @Test
    public void testYesterdayReminder() {

        LocalDate today = LocalDate.now();

        LocalDate yesterday = today.minusDays(1);

        assertTrue(
                reminderState.markRemindedOn(yesterday)
        );

        assertFalse(
                reminderState.hasRemindedOn(today)
        );
    }

    // 測試跨日後可以再次提醒
    @Test
    public void testNextDayReminder() {

        LocalDate today = LocalDate.of(2026, 12, 1);

        LocalDate tomorrow = today.plusDays(1);

        assertTrue(reminderState.markRemindedOn(today));

        assertFalse(
                reminderState.hasRemindedOn(tomorrow)
        );

        assertTrue(
                reminderState.markRemindedOn(tomorrow)
        );

        assertTrue(
                reminderState.hasRemindedOn(tomorrow)
        );
    }

    // 測試取得上一次提醒日期
    @Test
    public void testGetLastReminderDate() {

        LocalDate date = LocalDate.of(2026, 12, 1);

        assertTrue(reminderState.markRemindedOn(date));

        assertEquals(
                "2026-12-01",
                reminderState.getLastReminderDate()
        );
    }

    // 測試重新建立物件後仍能取得紀錄
    @Test
    public void testStatePersistence() {

        LocalDate date = LocalDate.of(2026, 12, 1);

        assertTrue(reminderState.markRemindedOn(date));

        ReminderState newReminderState =
                new ReminderState(context);

        assertTrue(
                newReminderState.hasRemindedOn(date)
        );

        assertEquals(
                date.toString(),
                newReminderState.getLastReminderDate()
        );
    }

    // 測試更新提醒日期
    @Test
    public void testUpdateReminderDate() {

        LocalDate firstDate =
                LocalDate.of(2026, 12, 1);

        LocalDate secondDate =
                LocalDate.of(2026, 12, 2);

        assertTrue(
                reminderState.markRemindedOn(firstDate)
        );

        assertTrue(
                reminderState.markRemindedOn(secondDate)
        );

        assertFalse(
                reminderState.hasRemindedOn(firstDate)
        );

        assertTrue(
                reminderState.hasRemindedOn(secondDate)
        );
    }

    // 測試清除提醒紀錄
    @Test
    public void testClearReminderState() {

        assertTrue(reminderState.markRemindedToday());

        assertTrue(reminderState.clearReminderState());

        assertFalse(reminderState.hasRemindedToday());

        assertNull(reminderState.getLastReminderDate());
    }
}