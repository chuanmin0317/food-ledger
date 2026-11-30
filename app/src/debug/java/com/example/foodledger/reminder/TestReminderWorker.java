package com.example.foodledger.reminder;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class TestReminderWorker extends Worker {

    public TestReminderWorker(
            @NonNull Context context,
            @NonNull WorkerParameters workerParams) {

        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {

        Log.d(
                "TestReminderWorker",
                "Background reminder task executed"
        );

        NotificationHelper helper =
                new NotificationHelper();

        boolean success = helper.showReminder(
                getApplicationContext(),
                "背景提醒測試",
                "WorkManager 已成功在背景執行通知任務！"
        );

        if (success) {
            return Result.success();
        }

        return Result.failure();
    }
}