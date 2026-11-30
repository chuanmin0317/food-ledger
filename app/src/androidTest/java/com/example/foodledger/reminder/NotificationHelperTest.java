package com.example.foodledger.reminder;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.service.notification.StatusBarNotification;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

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

        helper = new NotificationHelper();

        manager = context.getSystemService(
                NotificationManager.class
        );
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

        assertTrue(result);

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