package com.example.foodledger.reminder;

import org.junit.Test;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;

public class ReminderSchedulerTest {

    private final ReminderScheduler scheduler =
            new ReminderScheduler();

    private final ZoneId zone =
            ZoneId.of("Asia/Taipei");

    // 建立固定的測試時間
    private ZonedDateTime createTime(
            int hour, int minute, int second) {

        return ZonedDateTime.of(
                2026, 12, 1,
                hour, minute, second, 0,
                zone
        );
    }

    // 測試今天尚未到提醒時間
    @Test
    public void testBeforeReminderTime() {

        ZonedDateTime now = createTime(15, 0, 0);
        LocalTime target = LocalTime.of(20, 0);

        long result =
                scheduler.calculateInitialDelay(now, target);

        assertEquals(
                TimeUnit.HOURS.toMillis(5),
                result
        );
    }

    // 測試今天已經超過提醒時間
    @Test
    public void testAfterReminderTime() {

        ZonedDateTime now = createTime(22, 0, 0);
        LocalTime target = LocalTime.of(20, 0);

        long result =
                scheduler.calculateInitialDelay(now, target);

        assertEquals(
                TimeUnit.HOURS.toMillis(22),
                result
        );
    }

    // 測試剛好等於提醒時間
    @Test
    public void testExactlyReminderTime() {

        ZonedDateTime now = createTime(20, 0, 0);
        LocalTime target = LocalTime.of(20, 0);

        long result =
                scheduler.calculateInitialDelay(now, target);

        assertEquals(
                TimeUnit.HOURS.toMillis(24),
                result
        );
    }

    // 測試距離提醒時間只剩一分鐘
    @Test
    public void testOneMinuteBeforeReminder() {

        ZonedDateTime now = createTime(19, 59, 0);
        LocalTime target = LocalTime.of(20, 0);

        long result =
                scheduler.calculateInitialDelay(now, target);

        assertEquals(
                TimeUnit.MINUTES.toMillis(1),
                result
        );
    }

    // 測試跨日提醒
    @Test
    public void testMidnightReminder() {

        ZonedDateTime now = createTime(23, 30, 0);
        LocalTime target = LocalTime.of(0, 0);

        long result =
                scheduler.calculateInitialDelay(now, target);

        assertEquals(
                TimeUnit.MINUTES.toMillis(30),
                result
        );
    }

    // 測試從凌晨開始計算
    @Test
    public void testStartOfDay() {

        ZonedDateTime now = createTime(0, 0, 0);
        LocalTime target = LocalTime.of(20, 0);

        long result =
                scheduler.calculateInitialDelay(now, target);

        assertEquals(
                TimeUnit.HOURS.toMillis(20),
                result
        );
    }

    // 測試包含小時及分鐘的時間差
    @Test
    public void testHoursAndMinutes() {

        ZonedDateTime now = createTime(12, 30, 0);
        LocalTime target = LocalTime.of(20, 15);

        long result =
                scheduler.calculateInitialDelay(now, target);

        long expected =
                TimeUnit.HOURS.toMillis(7)
                        + TimeUnit.MINUTES.toMillis(45);

        assertEquals(expected, result);
    }

    // 測試距離提醒時間只剩一秒
    @Test
    public void testOneSecondBeforeReminder() {

        ZonedDateTime now = createTime(19, 59, 59);
        LocalTime target = LocalTime.of(20, 0);

        long result =
                scheduler.calculateInitialDelay(now, target);

        assertEquals(
                TimeUnit.SECONDS.toMillis(1),
                result
        );
    }
}