package com.hassan.jawla;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import java.util.ArrayList;
import java.util.Calendar;

/**
 * The daily local reminder: how many findings are open and how many are past their due date.
 * Off until he turns it on, one notification a day, nothing leaves the phone.
 */
public final class Reminders {

    public static final String CH = "jawla_reminders";
    public static final int ID = 4107;
    private static final int REQ = 4108;

    private Reminders() { }

    static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences("jawla", Context.MODE_PRIVATE);
    }

    public static boolean on(Context c) {
        return sp(c).getBoolean("rem_on", false);
    }

    public static int hour(Context c) {
        return sp(c).getInt("rem_hour", 8);
    }

    public static void set(Context c, boolean on) {
        sp(c).edit().putBoolean("rem_on", on).apply();
        if (on) schedule(c);
        else cancel(c);
    }

    public static void setHour(Context c, int hour) {
        sp(c).edit().putInt("rem_hour", hour).apply();
        if (on(c)) schedule(c);
    }

    /** 8:00 by default, and the same minute every day after that. */
    private static long next(Context c) {
        Calendar cal = Calendar.getInstance();
        Calendar at = Calendar.getInstance();
        at.set(Calendar.HOUR_OF_DAY, hour(c));
        at.set(Calendar.MINUTE, 0);
        at.set(Calendar.SECOND, 0);
        at.set(Calendar.MILLISECOND, 0);
        if (!at.after(cal)) at.add(Calendar.DAY_OF_YEAR, 1);
        return at.getTimeInMillis();
    }

    public static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        try {
            am.setInexactRepeating(AlarmManager.RTC_WAKEUP, next(c), AlarmManager.INTERVAL_DAY, pending(c));
        } catch (Throwable ignored) {
        }
    }

    public static void cancel(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        try {
            am.cancel(pending(c));
        } catch (Throwable ignored) {
        }
    }

    private static PendingIntent pending(Context c) {
        Intent i = new Intent(c, ReminderReceiver.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(c, REQ, i, flags);
    }

    /** {open, overdue}: the numbers the notification and the widget both print. */
    public static int[] counts(Context c) {
        State s = new State(c);
        return Model.openAndOverdue(Site.apply(Content.areas(c), s), s, Command.today());
    }

    public static boolean allowed(Context c) {
        if (Build.VERSION.SDK_INT < 33) return true;
        try {
            return c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                    == android.content.pm.PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void notifyNow(Context c) {
        if (!on(c) || !allowed(c)) return;
        int[] n = counts(c);
        if (n[0] == 0) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CH, Strings.t("rem.channel"),
                    NotificationManager.IMPORTANCE_DEFAULT);
            ch.setDescription(Strings.t("rem.channelNote"));
            nm.createNotificationChannel(ch);
        }
        Intent open = new Intent(c, FindingsActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent tap = PendingIntent.getActivity(c, REQ + 1, open, flags);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, CH) : new Notification.Builder(c);
        b.setSmallIcon(android.R.drawable.stat_notify_error)
                .setContentTitle(Strings.f("rem.title", Ui.number(n[0])))
                .setContentText(n[1] > 0 ? Strings.f("rem.bodyLate", Ui.number(n[1])) : Strings.t("rem.body"))
                .setContentIntent(tap)
                .setAutoCancel(true);
        try {
            nm.notify(ID, b.build());
        } catch (Throwable ignored) {
        }
    }
}
