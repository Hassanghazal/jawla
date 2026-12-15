package com.hassan.jawla;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * The four visuals on «التحليلات», drawn from the numbers the report already computes.
 *
 * Rules they all keep: every mark carries its number in text, so nothing depends on colour alone;
 * the labels stay real TextViews, so Arabic shapes properly at any font size; and each one says what
 * it is counting in words above itself. A chart with no data draws nothing at all, never a flat line
 * that would read as a measurement.
 */
public final class Chart {

    /** Findings per closed session, oldest first. The only drawing that needs a canvas. */
    public static View trend(Context c, ArrayList<Analytics.TrendPoint> pts, int color) {
        ArrayList<String> labels = new ArrayList<String>();
        ArrayList<Integer> values = new ArrayList<Integer>();
        int n = 1;
        for (Analytics.TrendPoint p : pts) {
            // the session number, not the date: three sessions closed the same day must still be
            // three distinguishable points on the axis, or the axis is unreadable
            labels.add(Strings.t("l10n.chart.57af4f179") + Ui.number(n++));
            values.add(p.crit + p.maj + p.min + p.obs);
        }
        return trendOf(c, labels, values, color, "finding");
    }

    public static View trendOf(Context c, ArrayList<String> labels, ArrayList<Integer> values,
                               int color, String unit) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(Theme.layoutDir());
        if (values.isEmpty()) return box;

        int max = 0;
        for (int v : values) if (v > max) max = v;

        Line line = new Line(c, values, max, color);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 96));
        box.addView(line, llp);

        // the scale, said in words so the line means something without counting pixels
        TextView scale = Ui.text(c, Strings.t("l10n.chart.75c0771c2") + Ui.number(max) + " " + unit + " · " + Ui.number(values.size()) + Strings.t("l10n.chart.acc15e4ea"),
                10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams slp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(c, 3);
        box.addView(scale, slp);

        LinearLayout xl = new LinearLayout(c);
        xl.setOrientation(LinearLayout.HORIZONTAL);
        xl.setLayoutDirection(Theme.layoutDir());
        for (int i = 0; i < labels.size(); i++) {
            TextView t = Ui.text(c, labels.get(i) + "\n" + Ui.number(values.get(i)), 9.5f, Theme.FAINT, false);
            t.setGravity(Gravity.CENTER);
            xl.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        LinearLayout.LayoutParams xlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        xlp.topMargin = Ui.dp(c, 4);
        box.addView(xl, xlp);
        return box;
    }

    /** The polyline itself: dots and a light grid, no text drawn on the canvas. */
    private static class Line extends View {
        private final ArrayList<Integer> vals;
        private final int max;
        private final int color;

        Line(Context c, ArrayList<Integer> vals, int max, int color) {
            super(c);
            this.vals = vals;
            this.max = Math.max(1, max);
            this.color = color;
        }

        @Override
        protected void onDraw(Canvas cv) {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0 || vals.isEmpty()) return;
            float pad = Ui.dp(getContext(), 8);
            Paint grid = new Paint();
            grid.setColor(Theme.TRACK);
            grid.setStrokeWidth(1f);
            cv.drawLine(pad, h - pad, w - pad, h - pad, grid);
            cv.drawLine(pad, pad, w - pad, pad, grid);

            float step = vals.size() <= 1 ? 0 : (w - 2 * pad) / (vals.size() - 1);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(color);
            p.setStrokeWidth(Ui.dp(getContext(), 2));
            p.setStyle(Paint.Style.STROKE);
            Path path = new Path();
            for (int i = 0; i < vals.size(); i++) {
                float x = w - pad - step * i;   // newest on the left, as the list reads in Arabic
                float y = (h - pad) - (h - 2 * pad) * (vals.get(i) / (float) max);
                if (i == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }
            cv.drawPath(path, p);
            Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
            dot.setColor(color);
            dot.setStyle(Paint.Style.FILL);
            for (int i = 0; i < vals.size(); i++) {
                float x = w - pad - step * i;
                float y = (h - pad) - (h - 2 * pad) * (vals.get(i) / (float) max);
                cv.drawCircle(x, y, Ui.dp(getContext(), 2.5f), dot);
            }
        }
    }

    /** Severity split as one bar plus a line per severity: mark, name, count, share. */
    public static View severity(Context c, int crit, int maj, int min, int obs) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(Theme.layoutDir());
        int total = crit + maj + min + obs;
        if (total == 0) return box;

        LinearLayout bar = new LinearLayout(c);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setLayoutDirection(Theme.layoutDir());
        int[] vals = {crit, maj, min, obs};
        int[] cols = {Theme.CRIT, Theme.MAJ, Theme.MIN, Theme.OBS};
        for (int i = 0; i < 4; i++) {
            if (vals[i] == 0) continue;
            View seg = new View(c);
            seg.setBackgroundColor(cols[i]);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(c, 10));
            lp.weight = (float) vals[i];
            lp.leftMargin = Ui.dp(c, 1);
            lp.rightMargin = Ui.dp(c, 1);
            bar.addView(seg, lp);
        }
        box.addView(bar, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        String[] names = {Strings.t("l10n.chart.578fc664c"), Strings.t("l10n.chart.ee77c6c70"), Strings.t("l10n.chart.c78e43427"), Strings.t("l10n.chart.8fca520bb")};
        String[] keys = {"Critical", "Major", "Minor", "Observation"};
        for (int i = 0; i < 4; i++) {
            if (vals[i] == 0) continue;
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(Theme.layoutDir());
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, Ui.dp(c, 4), 0, 0);
            TextView name = Ui.text(c, Ui.sevGlyph(keys[i]) + " " + names[i], 11.5f, cols[i], true);
            row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            int pct = Math.round(vals[i] * 100f / total);
            row.addView(Ui.text(c, Ui.number(vals[i]) + " · " + Ui.percent(pct), 11.5f, Theme.INK, false));
            box.addView(row);
        }
        return box;
    }

    /** Top repeated items: bars sorted worst first, with the running share printed on each row. */
    public static View pareto(Context c, ArrayList<Analytics.Repeated> items, int color) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(Theme.layoutDir());
        if (items.isEmpty()) return box;
        int max = 1;
        int sum = 0;
        for (Analytics.Repeated r : items) {
            if (r.sessions > max) max = r.sessions;
            sum += r.sessions;
        }
        int run = 0;
        for (int i = 0; i < items.size(); i++) {
            Analytics.Repeated r = items.get(i);
            run += r.sessions;
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setLayoutDirection(Theme.layoutDir());
            row.setPadding(0, Ui.dp(c, 5), 0, 0);
            LinearLayout top = new LinearLayout(c);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setLayoutDirection(Theme.layoutDir());
            top.addView(Ui.text(c, r.id + " · " + (r.areaName.length() > 22 ? r.areaName.substring(0, 22) + "…" : r.areaName),
                    11, Theme.INK, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            int cum = Math.round(run * 100f / sum);
            top.addView(Ui.text(c, Ui.number(r.sessions) + Strings.t("l10n.chart.7be36b7e9") + Ui.percent(cum), 10.5f, Theme.MUTED, false));
            row.addView(top);
            LinearLayout track = new LinearLayout(c);
            track.setOrientation(LinearLayout.HORIZONTAL);
            track.setLayoutDirection(Theme.layoutDir());
            track.setBackground(Ui.round(c, Theme.TRACK, 3, 0, 0));
            View fill = new View(c);
            fill.setBackground(Ui.round(c, color, 3, 0, 0));
            track.addView(fill, new LinearLayout.LayoutParams(0, Ui.dp(c, 6), (float) r.sessions / max));
            if (r.sessions < max) track.addView(new View(c), new LinearLayout.LayoutParams(0, Ui.dp(c, 6), 1f - (float) r.sessions / max));
            LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 6));
            tlp.topMargin = Ui.dp(c, 4);
            row.addView(track, tlp);
            box.addView(row);
        }
        return box;
    }

    /**
     * Areas against closed sessions, one cell per pair, with the number inside it. A cell with no
     * findings is drawn empty rather than pale, so an untouched area is not mistaken for a calm one.
     */
    public static View heat(Context c, ArrayList<String> areaNames, ArrayList<String> sessionNames,
                            int[][] cells, int color) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(Theme.layoutDir());
        if (areaNames.isEmpty() || sessionNames.isEmpty()) return box;

        int max = 1;
        for (int[] row : cells) for (int v : row) if (v > max) max = v;

        LinearLayout head = new LinearLayout(c);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(Theme.layoutDir());
        head.addView(new View(c), new LinearLayout.LayoutParams(0, Ui.dp(c, 1), 1.6f));
        for (String sn : sessionNames) {
            TextView t = Ui.text(c, sn, 9f, Theme.FAINT, false);
            t.setGravity(Gravity.CENTER);
            head.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        box.addView(head);

        for (int a = 0; a < areaNames.size(); a++) {
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(Theme.layoutDir());
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView name = Ui.text(c, areaNames.get(a), 10f, Theme.INK, false);
            row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.6f));
            for (int s2 = 0; s2 < sessionNames.size(); s2++) {
                int v = cells[a][s2];
                TextView cell = Ui.text(c, v == 0 ? "—" : Ui.number(v), 10f,
                        v == 0 ? Theme.FAINT : 0xFFFFFFFF, v > 0);
                cell.setGravity(Gravity.CENTER);
                cell.setPadding(0, Ui.dp(c, 5), 0, Ui.dp(c, 5));
                int alpha = v == 0 ? 0 : Math.min(255, 90 + 165 * v / max);
                cell.setBackground(Ui.round(c, v == 0 ? Theme.CARD : (color & 0x00FFFFFF) | (alpha << 24),
                        Theme.R_BADGE, v == 0 ? Theme.LINE : 0, v == 0 ? 1 : 0));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.leftMargin = Ui.dp(c, 2);
                lp.rightMargin = Ui.dp(c, 2);
                row.addView(cell, lp);
            }
            LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = Ui.dp(c, 2);
            box.addView(row, rlp);
        }
        TextView note = Ui.text(c, Strings.t("l10n.chart.d9a130157"),
                9.5f, Theme.FAINT, false);
        LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(c, 5);
        box.addView(note, nlp);
        return box;
    }
}
