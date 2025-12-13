package com.example.project162.Helper;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.example.project162.Activity.MainActivity;
import com.example.project162.R;

public class NotificationHelper {

    private static final String CHANNEL_ID = "food_app_channel";
    private static final String CHANNEL_NAME = "Food App Notifications";

    public static void showNotification(Context context, String title, String message) {
        // 1. Check for Permissions (Android 13+)
        // If permission is missing, we log it and stop to prevent crashes or silent failures.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                Log.e("NotificationHelper", "Permission POST_NOTIFICATIONS NOT granted!");
                return;
            }
        }

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // 2. Create Notification Channel (Required for Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH // High importance for pop-up alerts
            );
            notificationManager.createNotificationChannel(channel);
        }

        // 3. Setup Intent (What happens when you click the notification)
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
        );

        // 4. Build the Notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        // 5. Show Notification
        try {
            notificationManager.notify((int) System.currentTimeMillis(), builder.build());
            Log.d("NotificationHelper", "Notification displayed: " + title);
        } catch (Exception e) {
            Log.e("NotificationHelper", "Error showing notification", e);
        }
    }
}