package com.example.foodledger.reminder;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.foodledger.ui.MainActivity;

public class NotificationHelper {

    private static final String CHANNEL_ID =
            "nutrition_reminder";

    private static final String CHANNEL_NAME =
            "營養目標提醒";

    private static final int NOTIFICATION_ID = 1001;

    // 建立通知頻道
    public void createNotificationChannel(Context context) {

        NotificationChannel channel =
                new NotificationChannel(
                        CHANNEL_ID,
                        CHANNEL_NAME,
                        NotificationManager.IMPORTANCE_DEFAULT
                );

        channel.setDescription(
                "每日飲食紀錄與營養目標提醒"
        );

        NotificationManager manager =
                context.getSystemService(
                        NotificationManager.class
                );

        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    // 確認是否具有通知權限
    public boolean hasNotificationPermission(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                return false;
            }
        }

        return NotificationManagerCompat
                .from(context)
                .areNotificationsEnabled();
    }

    // 發送營養提醒通知
    public boolean showReminder(
            Context context,
            String title,
            String message) {

        createNotificationChannel(context);

        if (!hasNotificationPermission(context)) {
            return false;
        }

        NotificationManager manager =
                context.getSystemService(
                        NotificationManager.class
                );

        if (manager == null) {
            return false;
        }

        NotificationChannel channel =
                manager.getNotificationChannel(CHANNEL_ID);

        if (channel == null ||
                channel.getImportance() ==
                        NotificationManager.IMPORTANCE_NONE) {
            return false;
        }

        // 點擊通知後開啟 App
        Intent intent =
                new Intent(context, MainActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        context,
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        // 建立通知
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID
                )
                        .setSmallIcon(
                                android.R.drawable.ic_dialog_info
                        )
                        .setContentTitle(title)
                        .setContentText(message)
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(message)
                        )
                        .setPriority(
                                NotificationCompat.PRIORITY_DEFAULT
                        )
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

        // 發送通知
        try {
            NotificationManagerCompat
                    .from(context)
                    .notify(
                            NOTIFICATION_ID,
                            builder.build()
                    );

            return true;

        } catch (SecurityException e) {
            return false;
        }
    }
}