package com.example.foodledger.reminder;

import android.Manifest;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.os.SystemClock;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ReminderBackgroundTest {

    @Test
    public void testScheduleBackgroundReminder()
            throws Exception {

        Context context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        // 自動授予測試用通知權限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            InstrumentationRegistry
                    .getInstrumentation()
                    .getUiAutomation()
                    .grantRuntimePermission(
                            context.getPackageName(),
                            Manifest.permission.POST_NOTIFICATIONS
                    );
        }

        NotificationHelper helper =
                new NotificationHelper();

        // 建立通知頻道
        helper.createNotificationChannel(context);

        // 確認通知權限
        assertTrue(
                "尚未取得通知權限",
                helper.hasNotificationPermission(context)
        );

        NotificationManager manager =
                context.getSystemService(
                        NotificationManager.class
                );

        assertNotNull(manager);

        // 清除之前的測試通知
        manager.cancel(1001);

        // 建立 30 秒後執行的背景任務
        OneTimeWorkRequest request =
                new OneTimeWorkRequest.Builder(
                        TestReminderWorker.class
                )
                        .setInitialDelay(
                                30,
                                TimeUnit.SECONDS
                        )
                        .build();

        WorkManager workManager =
                WorkManager.getInstance(context);

        try {

            // 提交背景排程
            workManager.enqueueUniqueWork(
                    "test_background_reminder",
                    ExistingWorkPolicy.REPLACE,
                    request
            ).getResult().get(10, TimeUnit.SECONDS);

            Log.d(
                    "ReminderBackgroundTest",
                    "Background reminder scheduled"
            );

            // 回到 Android 桌面
            InstrumentationRegistry
                    .getInstrumentation()
                    .getUiAutomation()
                    .performGlobalAction(
                            android.accessibilityservice
                                    .AccessibilityService
                                    .GLOBAL_ACTION_HOME
                    );

            // 最多等待 120 秒
            long deadline =
                    SystemClock.elapsedRealtime() + 120000;

            WorkInfo workInfo = null;

            while (SystemClock.elapsedRealtime() < deadline) {

                workInfo = workManager
                        .getWorkInfoById(request.getId())
                        .get(5, TimeUnit.SECONDS);

                if (workInfo != null &&
                        workInfo.getState().isFinished()) {

                    break;
                }

                SystemClock.sleep(1000);
            }

            // 確認 Worker 執行成功
            assertNotNull(workInfo);

            assertEquals(
                    "背景任務未成功執行",
                    WorkInfo.State.SUCCEEDED,
                    workInfo.getState()
            );

            // 確認通知確實出現在系統中
            boolean notificationFound = false;

            for (int attempt = 0;
                 attempt < 20 && !notificationFound;
                 attempt++) {

                StatusBarNotification[] notifications =
                        manager.getActiveNotifications();

                for (StatusBarNotification notification
                        : notifications) {

                    if (notification.getId() == 1001) {
                        notificationFound = true;
                        break;
                    }
                }

                if (!notificationFound) {
                    SystemClock.sleep(100);
                }
            }

            assertTrue(
                    "背景任務完成，但找不到通知",
                    notificationFound
            );

            Log.d(
                    "ReminderBackgroundTest",
                    "Background reminder test passed"
            );

        } finally {

            // 清理測試任務及通知
            workManager.cancelWorkById(request.getId())
                    .getResult().get(10, TimeUnit.SECONDS);

            manager.cancel(1001);
        }
    }
}