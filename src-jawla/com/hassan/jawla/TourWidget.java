package com.hassan.jawla;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

/** Home-screen widget: how many findings are open, and a way straight into the tour. */
public class TourWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context c, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, view(c));
    }

    /** Refreshes every placed widget now, so the count follows the work instead of the clock. */
    public static void refresh(Context c) {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(c);
            int[] ids = mgr.getAppWidgetIds(new android.content.ComponentName(c, TourWidget.class));
            if (ids == null || ids.length == 0) return;
            for (int id : ids) mgr.updateAppWidget(id, view(c));
        } catch (Throwable ignored) {
        }
    }

    static RemoteViews view(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_tour);
        int[] n = Reminders.counts(c);
        v.setTextViewText(R.id.widget_count, Ui.number(n[0]));
        v.setTextViewText(R.id.widget_label, Strings.t("widget.open"));
        v.setTextViewText(R.id.widget_late, n[1] > 0 ? Strings.f("widget.late", Ui.number(n[1])) : "");
        v.setTextViewText(R.id.widget_start, Strings.t("widget.start"));
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (android.os.Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        Intent tour = new Intent(c, MainActivity.class);
        tour.putExtra("start_tour", true);
        tour.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        v.setOnClickPendingIntent(R.id.widget_start, PendingIntent.getActivity(c, 4201, tour, flags));
        Intent findings = new Intent(c, FindingsActivity.class);
        findings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        v.setOnClickPendingIntent(R.id.widget_count, PendingIntent.getActivity(c, 4202, findings, flags));
        return v;
    }
}
