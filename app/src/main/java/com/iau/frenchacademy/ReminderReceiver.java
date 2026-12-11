package com.iau.frenchacademy;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import java.util.Calendar;

/** Receives the daily alarm and starts {@link ReminderService}. */
public class ReminderReceiver extends BroadcastReceiver {

    private static final int REQUEST_CODE = 100;

    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            context.startService(new Intent(context, ReminderService.class));
        } catch (IllegalStateException e) {
            // Background service start not allowed on this Android version → notify directly.
            ReminderService.showReminder(context);
        }
    }

    private static PendingIntent pendingIntent(Context context) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Schedules a reminder every day at 6:00 PM. */
    public static void scheduleDaily(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Calendar time = Calendar.getInstance();
        time.set(Calendar.HOUR_OF_DAY, 18);
        time.set(Calendar.MINUTE, 0);
        time.set(Calendar.SECOND, 0);
        if (time.getTimeInMillis() <= System.currentTimeMillis()) {
            time.add(Calendar.DAY_OF_YEAR, 1);
        }
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, time.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY, pendingIntent(context));
    }

    public static void cancel(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(pendingIntent(context));
    }
}
