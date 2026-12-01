package com.sparkflow.quickmart.customer.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.local.AppDatabase;
import com.sparkflow.quickmart.customer.data.local.dao.NotificationDao;
import com.sparkflow.quickmart.customer.data.local.entity.NotificationEntity;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.ui.main.MainActivity;
import com.sparkflow.quickmart.customer.util.Constants;
import com.sparkflow.quickmart.customer.util.FcmTokenManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Executors;

public class FCMService extends FirebaseMessagingService {

    private static final String TAG = "FCMService";
    private static final String CHANNEL_ID = "quickmart_notifications";

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "New FCM Token: " + token);

        PreferenceManager prefs = PreferenceManager.getInstance();
        prefs.setFcmToken(token);

        // Send to server if user is logged in
        long userId = prefs.getUserId();
        if (userId != -1 && prefs.isLoggedIn()) {
            FcmTokenManager.sendTokenToServer(userId, token);
        }
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        Log.d(TAG, "Message received from: " + remoteMessage.getFrom());

        String title = "QuickMart";
        String body = "";
        String type = "GENERAL";

        if (remoteMessage.getNotification() != null) {
            title = remoteMessage.getNotification().getTitle();
            body = remoteMessage.getNotification().getBody();
        }

        if (remoteMessage.getData().size() > 0) {
            type = remoteMessage.getData().getOrDefault("type", "GENERAL");
        }

        // Save notification to local SQLite database
        saveNotificationToDb(title, body, type);

        String channelId = getChannelId(type);
        createNotificationChannel(channelId, type);
        showNotification(title, body, channelId);
    }

    /**
     * Persists the incoming push notification in the local SQLite database
     * so it appears in the notifications list even when loaded offline.
     */
    private void saveNotificationToDb(String title, String body, String type) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                NotificationDao notificationDao = AppDatabase.getInstance(this).notificationDao();
                NotificationEntity entity = new NotificationEntity();
                entity.title = title;
                entity.message = body;
                entity.type = type;
                entity.isRead = false;
                entity.createdAt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                        .format(new Date());
                notificationDao.insert(entity);
                Log.d(TAG, "Notification saved to local DB");
            } catch (Exception e) {
                Log.e(TAG, "Failed to save notification to DB", e);
            }
        });
    }

    private String getChannelId(String type) {
        return switch (type) {
            case "ORDER", "PAYMENT" -> Constants.CHANNEL_ORDERS;
            case "DELIVERY" -> Constants.CHANNEL_DELIVERY;
            case "PROMOTION" -> Constants.CHANNEL_PROMOTIONS;
            default -> Constants.CHANNEL_ORDERS;
        };
    }

    private void createNotificationChannel(String channelId, String type) {
        String channelName = switch (type) {
            case "ORDER", "PAYMENT" -> "Order Updates";
            case "DELIVERY" -> "Delivery Updates";
            case "PROMOTION" -> "Promotions";
            default -> "General";
        };

        NotificationChannel channel = new NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription("QuickMart " + channelName);

        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    private void showNotification(String title, String body, String channelId) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent);

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }
}