package com.example.foodledger.reminder;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class ReminderWorker extends Worker {

    private static final String TAG =
            "ReminderWorker";

    public ReminderWorker(
            @NonNull Context context,
            @NonNull WorkerParameters workerParams) {

        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {

        Log.d(TAG, "Reminder task executed");

        Context context = getApplicationContext();

        // 取得排程識別碼
        String token = getInputData().getString(
                ReminderScheduler.KEY_SCHEDULE_TOKEN
        );

        ReminderScheduleState state =
                new ReminderScheduleState(context);

        // 確認目前 Worker 仍然有效
        if (!state.isTokenActive(token)) {

            Log.d(TAG, "Inactive schedule token");

            return Result.success();
        }

        // 取得提醒時間
        String reminderTimeString =
                getInputData().getString(
                        ReminderScheduler.KEY_REMINDER_TIME
                );

        if (reminderTimeString == null) {

            Log.e(TAG, "Reminder time is missing");

            return Result.failure();
        }

        LocalTime reminderTime;

        try {

            reminderTime =
                    LocalTime.parse(reminderTimeString);

        } catch (DateTimeParseException e) {

            Log.e(TAG, "Invalid reminder time", e);

            return Result.failure();
        }

        // TODO: 從 Repository 取得最新使用者設定

        // TODO: 取得今日營養攝取資料

        // TODO: 檢查 ReminderState

        // TODO: 使用 ReminderPolicy 判斷提醒條件

        // TODO: 使用 NotificationHelper 發送通知

        // TODO: 成功發送後記錄提醒日期

        if (isStopped()) {
            return Result.success();
        }

        // 安排下一次提醒
        try {

            ReminderScheduler scheduler =
                    new ReminderScheduler();

            boolean scheduled =
                    scheduler.scheduleNextReminder(
                            context,
                            reminderTime,
                            token
                    );

            if (scheduled) {

                Log.d(
                        TAG,
                        "Next reminder scheduled: "
                                + reminderTime
                );

            } else {

                Log.d(
                        TAG,
                        "Schedule token is no longer active"
                );
            }

            return Result.success();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            Log.e(TAG, "Scheduling interrupted", e);

            return Result.failure();

        } catch (Exception e) {

            Log.e(TAG, "Failed to schedule reminder", e);

            return Result.failure();
        }
    }
}