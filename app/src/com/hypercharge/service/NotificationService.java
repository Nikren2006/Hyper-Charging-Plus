package com.hypercharge.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.widget.RemoteViews;

public class NotificationService extends Service {
    public static final String CHANNEL = "hyper_charge_channel";
    public static final int NOTIF_ID = 101;
    private static boolean active;

    @Override
    public void onCreate() {
        super.onCreate();
        createChannel();
        startForeground(NOTIF_ID, buildNotification("Active"));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    private void createChannel() {
        NotificationChannel c = new NotificationChannel(CHANNEL, "Hyper Charging", NotificationManager.IMPORTANCE_LOW);
        c.setDescription("Charging status");
        getSystemService(NotificationManager.class).createNotificationChannel(c);
    }

    private Notification buildNotification(String text) {
        RemoteViews rv = new RemoteViews(getPackageName(), android.R.layout.simple_list_item_1);
        rv.setTextViewText(android.R.id.text1, text);
        Notification.Builder b = new Notification.Builder(this, CHANNEL)
                .setContent(rv)
                .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
                .setOngoing(true);
        return b.build();
    }
}
