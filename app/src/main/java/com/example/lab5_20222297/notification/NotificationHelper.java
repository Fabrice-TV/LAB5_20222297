package com.example.lab5_20222297.notification;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.example.lab5_20222297.model.Event;

import java.util.Calendar;

public class NotificationHelper {

    public static final String CHANNEL_ANNUAL_ID = "channel_annual";
    public static final String CHANNEL_ONCE_ID   = "channel_once";

    public static void createChannels(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = (NotificationManager)
                    context.getSystemService(Context.NOTIFICATION_SERVICE);

            NotificationChannel annualChannel = new NotificationChannel(
                    CHANNEL_ANNUAL_ID,
                    "Eventos Anuales",
                    NotificationManager.IMPORTANCE_HIGH
            );
            annualChannel.setDescription("Recordatorios para eventos anuales");

            NotificationChannel onceChannel = new NotificationChannel(
                    CHANNEL_ONCE_ID,
                    "Eventos Únicos",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            onceChannel.setDescription("Recordatorios para eventos únicos");

            nm.createNotificationChannel(annualChannel);
            nm.createNotificationChannel(onceChannel);
        }
    }

    public static void scheduleNotification(Context context, Event event) {
        cancelNotification(context, event);

        Calendar eventCal = getNextOccurrence(event);

        Calendar triggerCal = (Calendar) eventCal.clone();
        triggerCal.add(Calendar.DAY_OF_YEAR, -event.getNotificationDaysBefore());

        if (!event.hasTime() || event.getNotificationDaysBefore() > 0) {
            triggerCal.set(Calendar.HOUR_OF_DAY, 9);
            triggerCal.set(Calendar.MINUTE, 0);
            triggerCal.set(Calendar.SECOND, 0);
            triggerCal.set(Calendar.MILLISECOND, 0);
        }

        long triggerTime = triggerCal.getTimeInMillis();
        if (triggerTime <= System.currentTimeMillis()) {
            return;
        }

        String channelId = Event.PERIODICITY_ANNUAL.equals(event.getPeriodicity())
                ? CHANNEL_ANNUAL_ID : CHANNEL_ONCE_ID;

        String dateStr = String.format("%02d/%02d/%d",
                event.getDay(), event.getMonth(), event.getYear());

        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra(NotificationReceiver.EXTRA_EVENT_ID,   event.getId());
        intent.putExtra(NotificationReceiver.EXTRA_EVENT_NAME, event.getName());
        intent.putExtra(NotificationReceiver.EXTRA_EVENT_DATE, dateStr);
        intent.putExtra(NotificationReceiver.EXTRA_CHANNEL_ID, channelId);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                event.getId().hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager)
                context.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        } else {
            alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        }
    }

    public static void cancelNotification(Context context, Event event) {
        Intent intent = new Intent(context, NotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                event.getId().hashCode(),
                intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );
        if (pendingIntent != null) {
            AlarmManager alarmManager = (AlarmManager)
                    context.getSystemService(Context.ALARM_SERVICE);
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }

    // Devuelve la próxima ocurrencia del evento (para anuales: este año o el siguiente)
    public static Calendar getNextOccurrence(Event event) {
        Calendar cal = Calendar.getInstance();

        if (Event.PERIODICITY_ANNUAL.equals(event.getPeriodicity())) {
            int currentYear = Calendar.getInstance().get(Calendar.YEAR);
            cal.set(currentYear, event.getMonth() - 1, event.getDay());
            if (event.hasTime()) {
                cal.set(Calendar.HOUR_OF_DAY, event.getHour());
                cal.set(Calendar.MINUTE, event.getMinute());
            } else {
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
            }
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);

            if (cal.getTimeInMillis() < System.currentTimeMillis()) {
                cal.add(Calendar.YEAR, 1);
            }
        } else {
            cal.set(event.getYear(), event.getMonth() - 1, event.getDay());
            if (event.hasTime()) {
                cal.set(Calendar.HOUR_OF_DAY, event.getHour());
                cal.set(Calendar.MINUTE, event.getMinute());
            } else {
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
            }
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
        }
        return cal;
    }
}
