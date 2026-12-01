package com.example.foodledger.reminder;

import android.content.Context;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import java.time.Duration;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.concurrent.TimeUnit;

public class ReminderScheduler {

    private static final String WORK_NAME =
            "daily_nutrition_reminder";

    public static final String KEY_REMINDER_TIME =
            "reminder_time";

    public static final String KEY_SCHEDULE_TOKEN =
            "schedule_token";

    // 所有 Scheduler 物件共用的同步鎖
    private static final Object SCHEDULE_LOCK =
            new Object();

    // 使用者開啟提醒或修改提醒時間
    public void scheduleDailyReminder(
            Context context,
            LocalTime reminderTime) {

        synchronized (SCHEDULE_LOCK) {

            ReminderScheduleState state =
                    new ReminderScheduleState(context);

            String token = state.createNewToken();

            OneTimeWorkRequest request =
                    createReminderRequest(
                            reminderTime,
                            token
                    );

            WorkManager.getInstance(context)
                    .enqueueUniqueWork(
                            WORK_NAME,
                            ExistingWorkPolicy.REPLACE,
                            request
                    );
        }
    }

    // Worker 安排下一次提醒
    public boolean scheduleNextReminder(
            Context context,
            LocalTime reminderTime,
            String token) throws Exception {

        synchronized (SCHEDULE_LOCK) {

            ReminderScheduleState state =
                    new ReminderScheduleState(context);

            // 舊版本 Worker 不得重新排程
            if (!state.isTokenActive(token)) {
                return false;
            }

            OneTimeWorkRequest request =
                    createReminderRequest(
                            reminderTime,
                            token
                    );

            WorkManager.getInstance(context)
                    .enqueueUniqueWork(
                            WORK_NAME,
                            ExistingWorkPolicy.APPEND,
                            request
                    )
                    .getResult()
                    .get(10, TimeUnit.SECONDS);

            return true;
        }
    }

    // 建立提醒任務
    private OneTimeWorkRequest createReminderRequest(
            LocalTime reminderTime,
            String token) {

        long delay =
                calculateInitialDelay(reminderTime);

        Data inputData = new Data.Builder()
                .putString(
                        KEY_REMINDER_TIME,
                        reminderTime.toString()
                )
                .putString(
                        KEY_SCHEDULE_TOKEN,
                        token
                )
                .build();

        return new OneTimeWorkRequest.Builder(
                ReminderWorker.class)
                .setInputData(inputData)
                .setInitialDelay(
                        delay,
                        TimeUnit.MILLISECONDS
                )
                .build();
    }

    // 使用者關閉提醒
    public void cancelReminder(Context context) {

        synchronized (SCHEDULE_LOCK) {

            ReminderScheduleState state =
                    new ReminderScheduleState(context);

            if (!state.invalidateToken()) {

                throw new IllegalStateException(
                        "Failed to invalidate schedule token"
                );
            }

            WorkManager.getInstance(context)
                    .cancelUniqueWork(WORK_NAME);
        }
    }

    // 計算距離下一次提醒的時間
    public long calculateInitialDelay(
            LocalTime reminderTime) {

        return calculateInitialDelay(
                ZonedDateTime.now(),
                reminderTime
        );
    }

    // 指定目前時間，方便單元測試
    public long calculateInitialDelay(
            ZonedDateTime now,
            LocalTime reminderTime) {

        ZonedDateTime nextReminder =
                now.toLocalDate()
                        .atTime(reminderTime)
                        .atZone(now.getZone());

        if (!nextReminder.isAfter(now)) {

            nextReminder = now.toLocalDate()
                    .plusDays(1)
                    .atTime(reminderTime)
                    .atZone(now.getZone());
        }

        return Duration.between(
                now,
                nextReminder
        ).toMillis();
    }
}