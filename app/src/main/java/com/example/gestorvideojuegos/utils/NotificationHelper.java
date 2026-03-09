package com.example.gestorvideojuegos.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.gestorvideojuegos.R;
import com.example.gestorvideojuegos.activities.MainActivity;

public class NotificationHelper {

    public static final String CHANNEL_ID = "gamevault_channel";
    public static final String CHANNEL_NAME = "GameHub Notifications";
    private static int notificationId = 1;

    public static void createNotificationChannel(Context context) {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription(context.getString(R.string.notification_channel_desc));
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    public static void sendGameAddedNotification(Context context, String gameTitle, String status) {
        String message;
        if (Game_STATUS_COLLECTION.equals(status)) {
            message = context.getString(R.string.notification_added_collection, gameTitle);
        } else {
            message = context.getString(R.string.notification_added_backlog, gameTitle);
        }
        sendNotification(context, context.getString(R.string.notification_title_added), message);
    }

    public static void sendGameCompletedNotification(Context context, String gameTitle) {
        String message = context.getString(R.string.notification_completed, gameTitle);
        sendNotification(context, context.getString(R.string.notification_title_completed), message);
    }

    public static void sendExportNotification(Context context, int count) {
        String message = context.getString(R.string.notification_exported, count);
        sendNotification(context, context.getString(R.string.notification_title_export), message);
    }

    private static void sendNotification(Context context, String title, String message) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        try {
            notificationManager.notify(notificationId++, builder.build());
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    private static final String Game_STATUS_COLLECTION = "COLLECTION";
}
