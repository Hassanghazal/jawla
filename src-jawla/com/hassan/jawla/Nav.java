package com.hassan.jawla;

import android.app.Activity;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The seven destinations, in one bar that every top-level screen carries. The shape of the product
 * does not change from sprint to sprint: a destination that is not built yet opens a screen that says
 * so, in words, and names the sprint that brings it. No zeros, no empty panels.
 */
public class Nav {

    /** The screen behind a destination: an existing one, or the "not built yet" screen. */
    static Class<?> screenFor(String key) {
        if ("nav.dashboard".equals(key)) return CommandActivity.class;
        if ("nav.inspections".equals(key)) return MainActivity.class;
        if ("nav.qualitylog".equals(key)) return QualityLogActivity.class;
        if ("nav.capa".equals(key)) return CapaActivity.class;
        if ("nav.analytics".equals(key)) return AnalyticsActivity.class;
        if ("nav.reports".equals(key)) return ReportsActivity.class;
        if ("nav.settings".equals(key)) return SettingsActivity.class;
        return SoonActivity.class;
    }

    /** The icon for a destination. One set, one grid, one weight: see res-jawla/drawable. */
    static int iconFor(String key) {
        if ("nav.dashboard".equals(key)) return R.drawable.ic_nav_dashboard;
        if ("nav.inspections".equals(key)) return R.drawable.ic_nav_inspections;
        if ("nav.qualitylog".equals(key)) return R.drawable.ic_nav_log;
        if ("nav.capa".equals(key)) return R.drawable.ic_nav_capa;
        if ("nav.analytics".equals(key)) return R.drawable.ic_nav_analytics;
        if ("nav.reports".equals(key)) return R.drawable.ic_nav_reports;
        return R.drawable.ic_nav_settings;
    }

    /**
     * Adds the bar to the bottom of a screen. {@code here} is the key of the destination the screen
     * belongs to, so the bar can mark where he is.
     */
    static void attach(final Activity a, LinearLayout root, String here) {
        LinearLayout bar = new LinearLayout(a);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setLayoutDirection(Theme.layoutDir());
        bar.setBackgroundColor(Theme.CARD);
        bar.setPadding(0, Ui.dp(a, 2), 0, Ui.dp(a, 2));

        View top = new View(a);
        top.setBackgroundColor(Theme.LINE);
        root.addView(top, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(a, 1)));

        for (int i = 0; i < Dests.count(); i++) {
            final String key = Dests.keyAt(i);
            final String soon = Dests.soonAt(i);
            boolean on = key.equals(here);
            LinearLayout cell = new LinearLayout(a);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setLayoutDirection(Theme.layoutDir());
            cell.setGravity(Gravity.CENTER);
            cell.setMinimumHeight(Ui.dp(a, 52));
            cell.setPadding(Ui.dp(a, 2), Ui.dp(a, 6), Ui.dp(a, 2), Ui.dp(a, 6));

            int[] palette={3,2,0,1,3,2,3};
            if (on) cell.addView(ModuleIcons.tile(a,iconFor(key),palette[i],31,0));
            else {
                android.widget.ImageView icon = new android.widget.ImageView(a);
                icon.setImageResource(iconFor(key)); icon.setColorFilter(Theme.MUTED);
                icon.setPadding(Ui.dp(a,5),Ui.dp(a,5),Ui.dp(a,5),Ui.dp(a,5));
                icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                cell.addView(icon,new LinearLayout.LayoutParams(Ui.dp(a,31),Ui.dp(a,31)));
            }
            TextView label = Ui.text(a, Strings.t(key), 10, on ? Theme.ACCENT : Theme.MUTED, on);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(2);
            label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            label.setMinHeight(Ui.dp(a,25));
            cell.addView(label);

            cell.setSelected(on);
            cell.setContentDescription(Strings.t(key));
            cell.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Class<?> target = screenFor(key);
                    if (a.getClass() == target && soon == null) return;
                    Intent i = new Intent(a, target);
                    if (soon != null) i.putExtra("soon", soon);
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    a.startActivity(i);
                    a.finish();
                }
            });

            bar.addView(cell, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        root.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }
}
