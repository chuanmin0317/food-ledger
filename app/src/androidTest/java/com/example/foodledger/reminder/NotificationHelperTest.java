package com.example.foodledger.reminder;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.service.notification.StatusBarNotification;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class NotificationHelperTest {

    private Context context;
    private NotificationHelper helper;
    private NotificationManager manager;

    @Before
    public void setUp() {

        context = InstrumentationRegistry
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

        helper = new NotificationHelper();

        manager = context.getSystemService(
                NotificationManager.class
        );

        assertNotNull(manager);
    }

    @After
    public void tearDown() {

        // 清除測試通知，避免影響其他測試
        if (manager != null) {
            manager.cancel(1001);
        }
    }

    // 測試通知頻道是否成功建立
    @Test
    public void testCreateNotificationChannel() {

        helper.createNotificationChannel(context);

        NotificationChannel channel =
                manager.getNotificationChannel(
                        "nutrition_reminder"
                );

        assertNotNull(channel);
    }

    // 測試通知頻道名稱
    @Test
    public void testNotificationChannelName() {

        helper.createNotificationChannel(context);

        NotificationChannel channel =
                manager.getNotificationChannel(
                        "nutrition_reminder"
                );

        assertNotNull(channel);

        assertEquals(
                "營養目標提醒",
                channel.getName().toString()
        );
    }

    // 測試是否具有通知權限
    @Test
    public void testNotificationPermission() {

        assertTrue(
                "尚未取得通知權限",
                helper.hasNotificationPermission(context)
        );
    }

    // 測試實際發送通知
    @Test
    public void testShowReminder() {

        manager.cancel(1001);

        boolean result = helper.showReminder(
                context,
                "Food Ledger 測試通知",
                "NotificationHelper 功能測試"
        );

        assertTrue(
                "通知發送失敗",
                result
        );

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
                android.os.SystemClock.sleep(100);
            }
        }

        assertTrue(
                "找不到已發送的通知",
                notificationFound
        );
    }
}