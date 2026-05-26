package com.example.lab5_20222297.notification;

import android.Manifest;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.example.lab5_20222297.R;

public class NotificationReceiver extends BroadcastReceiver {

    public static final String EXTRA_EVENT_ID   = "event_id";
    public static final String EXTRA_EVENT_NAME = "event_name";
    public static final String EXTRA_EVENT_DATE = "event_date";
    public static final String EXTRA_CHANNEL_ID = "channel_id";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        String eventId   = intent.getStringExtra(EXTRA_EVENT_ID);
        String eventName = intent.getStringExtra(EXTRA_EVENT_NAME);
        String eventDate = intent.getStringExtra(EXTRA_EVENT_DATE);
        String channelId = intent.getStringExtra(EXTRA_CHANNEL_ID);

        if (channelId == null) channelId = NotificationHelper.CHANNEL_ONCE_ID;

        int priority = NotificationHelper.CHANNEL_ANNUAL_ID.equals(channelId)
                ? NotificationCompat.PRIORITY_HIGH
                : NotificationCompat.PRIORITY_DEFAULT;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Recordatorio: " + eventName)
                .setContentText("El evento ocurrirá el " + eventDate)
                .setPriority(priority)
                .setAutoCancel(true);

        NotificationManager nm = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);

        int notifId = eventId != null ? eventId.hashCode() : (int) System.currentTimeMillis();
        nm.notify(notifId, builder.build());
    }
}
