package com.hassan.jawla;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Ui {

    static void translationContext(Context c, LinearLayout parent, Content.Item item, boolean withGood) {
        String label = item.translationLabel();
        if (label.isEmpty()) return;
        TextView p = text(c, label, 10.5f, Theme.MUTED, true);
        p.setPadding(0, dp(c, 5), 0, dp(c, 3));
        parent.addView(p);
        if (!item.hasEnglish()) return;
        LinearLayout original = new LinearLayout(c);
        original.setOrientation(LinearLayout.VERTICAL);
        original.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        int inset = dp(c, 8);
        original.setPadding(inset, inset, inset, inset);
        original.setBackground(round(c, Theme.BG, Theme.R_BTN, Theme.LINE, 1));
        TextView header = text(c, Strings.t("content.arOriginal", false), 10.5f, Theme.MUTED, true);
        header.setTextDirection(View.TEXT_DIRECTION_RTL);
        original.addView(header);
        TextView instruction = text(c, item.text, Theme.T_GOOD, Theme.INK, false);
        instruction.setTextDirection(View.TEXT_DIRECTION_RTL);
        original.addView(instruction);
        if (withGood && !item.good.isEmpty()) {
            TextView good = text(c, Strings.t("l10n.areaactivity.d0218396e", false) + item.good, Theme.T_GOOD, Theme.MUTED, false);
            good.setTextDirection(View.TEXT_DIRECTION_RTL);
            original.addView(good);
        }
        parent.addView(original);
    }

    static int dp(Context c, float v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    static GradientDrawable round(Context c, int fill, float radiusDp, int stroke, float sw) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fill);
        d.setCornerRadius(dp(c, radiusDp));
        if (sw > 0) d.setStroke(dp(c, sw), stroke);
        return d;
    }

    static GradientDrawable gradient(Context c, int from, int to, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{from, to});
        d.setCornerRadius(dp(c, radius));
        return d;
    }

    /** The top bar owns the top inset. There is no overlap with the weighted scroll pane below it. */
    static void edgeTop(android.app.Activity activity, View page, View header) {
        if (activity.getResources().getDisplayMetrics().widthPixels > dp(activity,760)
                || activity.getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE) {
            activity.getWindow().setStatusBarColor(Theme.HEAD);
            return;
        }
        page.setFitsSystemWindows(false);
        android.view.Window w = activity.getWindow();
        w.setStatusBarColor(android.graphics.Color.TRANSPARENT);
        View decor = w.getDecorView();
        decor.setSystemUiVisibility((decor.getSystemUiVisibility() & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR)
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        final int top = header.getPaddingTop();
        header.setOnApplyWindowInsetsListener((v, insets) -> {
            int safe = insets.getSystemWindowInsetTop();
            if (android.os.Build.VERSION.SDK_INT >= 28 && insets.getDisplayCutout() != null)
                safe = Math.max(safe, insets.getDisplayCutout().getSafeInsetTop());
            header.setPadding(header.getPaddingLeft(), top + safe, header.getPaddingRight(), header.getPaddingBottom());
            return insets;
        });
        page.requestApplyInsets();
    }

    static LinearLayout topBar(Context c, String title, String backLabel, View.OnClickListener back,
                               String action, View.OnClickListener run) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(c, 14), dp(c, 3), dp(c, 14), dp(c, 3));
        row.setBackgroundColor(Theme.HEAD);
        if (back != null) {
            TextView go = text(c, Theme.rtl() ? "›" : "‹", 26, Theme.HEAD_INK, false);
            go.setTextDirection(View.TEXT_DIRECTION_LTR);
            go.setContentDescription(backLabel);
            go.setGravity(Gravity.CENTER);
            go.setMinHeight(dp(c, Theme.TOUCH));
            go.setMinWidth(dp(c, 40));
            go.setOnClickListener(back);
            row.addView(go);
        }
        TextView label = text(c, title, 19, Theme.HEAD_INK, true);
        label.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        label.setTextAlignment(headerAnchor());
        label.setMinHeight(dp(c, 52));
        row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (run != null) {
            TextView a = text(c, action, 12, Theme.HEAD_INK, true);
            a.setGravity(Gravity.CENTER);
            a.setPadding(dp(c, 8), dp(c, 4), dp(c, 8), dp(c, 4));
            a.setMinHeight(dp(c, Theme.TOUCH));
            a.setMaxWidth(dp(c, 118));
            a.setOnClickListener(run);
            row.addView(a);
        }
        return row;
    }

    /** Card background honouring the current direction (bordered or shadow-free flat). */
    static GradientDrawable card(Context c, int fill) {
        return round(c, fill, Theme.R_CARD, Theme.BORDER ? Theme.LINE : 0, 1);
    }

    /** The comfort setting applies to every label, so one control changes the whole app. */
    static float sp(float sizeSp) {
        return sizeSp * Theme.scale;
    }

    /** One percent format for the whole app: Arabic digits, the sign attached, no decimals when whole. */
    static String pct(int v) {
        return ar(v) + Strings.t("ui.percent", false);
    }

    /** The severity as a mark, so colour never travels alone. */
    static String sevGlyph(String sev) {
        if (sev == null) return "●";
        if (sev.equalsIgnoreCase("Critical")) return "▲";
        if (sev.equalsIgnoreCase("Major")) return "◆";
        if (sev.equalsIgnoreCase("Minor")) return "●";
        if (sev.equalsIgnoreCase("Observation")) return "○";
        return "●";
    }

    /** A severity as a chip: the mark, the Arabic name and the colour together. */
    static TextView sevChip(Context c, String sev, boolean on) {
        TextView t = text(c, sevGlyph(sev) + " " + sevAr(sev), 11.5f, on ? 0xFFFFFFFF : sevColor(sev), true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 9), dp(c, 6), dp(c, 9), dp(c, 6));
        t.setBackground(round(c, on ? sevColor(sev) : Theme.CARD, Theme.R_CHIP, on ? 0 : sevColor(sev), 1));
        return t;
    }

    /** A compact empty-state note next to an untappable, drawn tile. */
    static LinearLayout emptyArt(Context c, int iconRes, String title, String line) {
        LinearLayout box = new LinearLayout(c);
        box.setLayoutDirection(Theme.layoutDir());
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(dp(c,14),dp(c,12),dp(c,14),dp(c,12));
        box.setBackground(round(c,Theme.CARD,Theme.R_CARD,Theme.LINE,1));
        android.widget.ImageView art = new android.widget.ImageView(c);
        art.setImageResource(iconRes); art.setColorFilter(Theme.tileInk(3)); art.setImageAlpha(240);
        art.setPadding(dp(c,8),dp(c,8),dp(c,8),dp(c,8));
        art.setBackground(gradient(c,Theme.tileFill(3),Theme.tileEnd(3),Theme.R_ICON));
        art.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams tile = new LinearLayout.LayoutParams(dp(c,38),dp(c,38));tile.setMarginEnd(dp(c,10));
        box.addView(art,tile);
        LinearLayout copy=new LinearLayout(c);copy.setOrientation(LinearLayout.VERTICAL);
        copy.addView(text(c,title,14,Theme.INK,true));
        if(line!=null&&!line.isEmpty()) copy.addView(text(c,line,12,Theme.MUTED,false));
        box.addView(copy,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        return box;
    }

    static LinearLayout empty(Context c, String title, String line) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(Theme.layoutDir());
        box.setPadding(dp(c, 14), dp(c, 16), dp(c, 14), dp(c, 16));
        box.setBackground(round(c, Theme.CARD, Theme.R_CARD, Theme.LINE, 1));
        box.addView(text(c, title, 13, Theme.INK, true));
        if (line != null && line.length() > 0) {
            TextView l = text(c, line, 11.5f, Theme.MUTED, false);
            LinearLayout.LayoutParams lp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(c, 5);
            box.addView(l, lp);
        }
        return box;
    }

    /** One number and what it counts, the unit of the home dashboard. */
    static LinearLayout statTile(Context c, String value, String label, int color) {
        LinearLayout t = new LinearLayout(c);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setLayoutDirection(Theme.layoutDir());
        TextView v = text(c, value, 19, color, true);
        t.addView(v);
        TextView l = text(c, label, 10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams lp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, 1);
        t.addView(l, lp);
        return t;
    }

    /** A thin progress bar: the track, then the filled part. No text, no legend. */
    static LinearLayout progress(Context c, int done, int total) {
        return progress(c, done, total, Theme.TRACK, done >= total && total > 0 ? Theme.OK : Theme.TEAL);
    }

    static LinearLayout progress(Context c, int done, int total, int track, int color) {
        LinearLayout bar = new LinearLayout(c);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setLayoutDirection(Theme.layoutDir());
        bar.setBackground(round(c, track, 4, 0, 0));
        LinearLayout.LayoutParams lp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 6));
        bar.setLayoutParams(lp);
        float pct = total <= 0 ? 0 : Math.max(0f, Math.min(1f, (float) done / total));
        View fill = new View(c);
        fill.setBackground(round(c, color, 4, 0, 0));
        bar.addView(fill, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, pct));
        if (pct < 1f) bar.addView(new View(c), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f - pct));
        return bar;
    }

    static TextView text(Context c, String s, float sizeSp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setTextDirection(Theme.rtl() ? View.TEXT_DIRECTION_FIRST_STRONG_RTL
                : View.TEXT_DIRECTION_FIRST_STRONG_LTR);
        t.setGravity(Gravity.START);
        t.setText(s);
        t.setTextSize(sp(sizeSp));
        t.setTextColor(color);
        if (bold) t.setTypeface(t.getTypeface(), android.graphics.Typeface.BOLD);
        return t;
    }

    static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    static String ar(int n) {
        String d = Strings.t("ui.digits", false);
        String s = String.valueOf(n);
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            b.append(ch >= '0' && ch <= '9' ? d.charAt(ch - '0') : ch);
        }
        return b.toString();
    }

    static String percent(int n) {
        return number(n) + Strings.t("ui.percent");
    }

    static String areaName(Content.Area a) {
        if (!Strings.en()) return a.name;
        if (a.nameEn != null && !a.nameEn.isEmpty()) return a.nameEn;
        return areaName(a.code, a.name);
    }

    static String areaName(String code, String fallback) {
        return areaName(code, fallback, Strings.en());
    }

    static String areaName(String code, String fallback, boolean english) {
        String key = "area." + code;
        return english && Strings.has(key) ? Strings.t(key, true) : fallback;
    }

    static String number(int n) {
        return Strings.en() ? String.valueOf(n) : ar(n);
    }

    static String clock(long ts) {
        return clock(ts, Strings.en());
    }

    static String clock(long ts, boolean english) {
        if (ts <= 0) return "";
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.setTimeInMillis(ts);
        int h = c.get(java.util.Calendar.HOUR_OF_DAY);
        int m = c.get(java.util.Calendar.MINUTE);
        String suf = h < 12 ? Strings.t("ui.am", english) : Strings.t("ui.pm", english);
        int h12 = h % 12;
        if (h12 == 0) h12 = 12;
        if (english) return String.format(java.util.Locale.US, "%d:%02d %s", h12, m, suf);
        return ar(h12) + ":" + ar(m / 10) + ar(m % 10) + " " + suf;
    }

    /** Clock for today, date and clock for any other day. */
    static String when(long ts) {
        if (ts <= 0) return "";
        java.util.Calendar a = java.util.Calendar.getInstance();
        java.util.Calendar b = java.util.Calendar.getInstance();
        b.setTimeInMillis(ts);
        boolean today = a.get(java.util.Calendar.YEAR) == b.get(java.util.Calendar.YEAR)
                && a.get(java.util.Calendar.DAY_OF_YEAR) == b.get(java.util.Calendar.DAY_OF_YEAR);
        if (today) return clock(ts);
        return dayTime(ts);
    }

    static String dayTime(long ts) {
        return dayTime(ts, Strings.en());
    }

    static String dayTime(long ts, boolean english) {
        if (ts <= 0) return "";
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("d MMM", english ? java.util.Locale.US : new java.util.Locale("ar", "EG"));
        return f.format(new java.util.Date(ts)) + " · " + clock(ts, english);
    }

    static int sevColor(String sev) {
        if (sev == null) return Theme.MUTED;
        String s = sev.toLowerCase();
        if (s.startsWith("crit")) return Theme.CRIT;
        if (s.startsWith("maj")) return Theme.MAJ;
        if (s.startsWith("min")) return Theme.MIN;
        return Theme.OBS;
    }

    /**
     * The four counters, in one row: سليم / ملاحظة / غير منطبق / متبقي.
     * The area screen and the session summary both use this, so the two can never drift apart.
     */
    static LinearLayout counters(Context c, int ok, int finds, int na, int remaining) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        int[] vals = {ok, finds, na, remaining};
        String[] names = {Strings.t("ui.ok"), Strings.t("ui.finding"), Strings.t("ui.na"), Strings.t("ui.remaining")};
        int[] cols = {Theme.OK, Theme.CRIT, Theme.OBS, Theme.MUTED};
        for (int i = 0; i < 4; i++) {
            LinearLayout box = new LinearLayout(c);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER);
            box.setPadding(0, dp(c, 9), 0, dp(c, 9));
            box.setBackground(round(c, Theme.BG, 6, Theme.LINE, Theme.BORDER ? 1 : 0));
            TextView n = text(c, number(vals[i]), 18, vals[i] > 0 ? cols[i] : Theme.FAINT, true);
            n.setGravity(Gravity.CENTER);
            box.addView(n);
            TextView l = text(c, names[i], 9.5f, Theme.MUTED, false);
            l.setGravity(Gravity.CENTER);
            box.addView(l);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            blp.leftMargin = dp(c, 3);
            blp.rightMargin = dp(c, 3);
            row.addView(box, blp);
        }
        return row;
    }

    static String sevAr(String sev) {
        if (sev == null) return Strings.t("ui.observation");
        String s = sev.toLowerCase();
        if (s.startsWith("crit")) return Strings.t("ui.critical");
        if (s.startsWith("maj")) return Strings.t("ui.major");
        if (s.startsWith("min")) return Strings.t("ui.minor");
        if (s.startsWith("obs")) return Strings.t("ui.observation");
        return sev;
    }

    static int headerAnchor() { return View.TEXT_ALIGNMENT_VIEW_START; }

    private static TextView headerLabel(Context c,String value,float size,int color,boolean bold) {
        TextView label=text(c,value,size,color,bold);
        // Position follows the chrome. A Latin record ID keeps its character order in RTL.
        label.setTextAlignment(headerAnchor());
        label.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        return label;
    }

    /** Dark (or quiet) top bar used by every screen. */
    static LinearLayout header(Context c, String kicker, String title, String meta,
                               View.OnClickListener back) {
        LinearLayout h = new LinearLayout(c);
        h.setOrientation(LinearLayout.HORIZONTAL);
        h.setLayoutDirection(Theme.layoutDir());
        h.setGravity(Gravity.CENTER_VERTICAL);
        h.setBackgroundColor(Theme.HEAD);
        int pad=dp(c,14);
        h.setPadding(pad,dp(c,6),pad,dp(c,6));
        if (back != null) {
            TextView icon=text(c,Theme.rtl()?"›":"‹",26,Theme.HEAD_INK,false);
            icon.setTextDirection(View.TEXT_DIRECTION_LTR);
            icon.setContentDescription(kicker == null ? Strings.t("design.back") : kicker);
            icon.setMinWidth(dp(c,40)); icon.setMinHeight(dp(c,Theme.TOUCH)); icon.setGravity(Gravity.CENTER);
            icon.setOnClickListener(back); h.addView(icon);
        }
        LinearLayout labels = new LinearLayout(c);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setLayoutDirection(Theme.layoutDir());
        labels.setGravity(Gravity.CENTER_VERTICAL);
        labels.setMinimumHeight(dp(c,46));
        if (kicker != null && back == null) labels.addView(headerLabel(c,kicker,10.5f,Theme.HEAD_SUB,true));
        labels.addView(headerLabel(c,title,20,Theme.HEAD_INK,true));
        if (meta != null && !meta.isEmpty()) labels.addView(headerLabel(c,meta,11,Theme.HEAD_SUB,false));
        h.addView(labels,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        return h;
    }

    /** Two joined segments (B) or quiet tabs (A). */
    static TextView segment(Context c, String label, boolean on) {
        TextView t = text(c, label, 12.5f, on ? Theme.HEAD_INK : Theme.MUTED, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(c, 12), 0, dp(c, 12));
        if (Theme.dir == Theme.A) {
            t.setTextColor(on ? Theme.INK : Theme.MUTED);
            t.setBackgroundColor(Theme.CARD);
        } else {
            t.setBackgroundColor(on ? Theme.ACCENT : Theme.CARD);
        }
        return t;
    }

    static TextView chip(Context c, String label, boolean on) {
        TextView t = text(c, label, 12.5f, on ? 0xFFFFFFFF : Theme.MUTED, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 10), dp(c, 8), dp(c, 10), dp(c, 8));
        chipOn(t, on);
        return t;
    }

    static void chipOn(TextView t, boolean on) {
        t.setTextColor(on ? Theme.INK : Theme.MUTED);
        t.setSelected(on);
        t.setBackground(on
                ? round(t.getContext(), Theme.ACCENT_SOFT, Theme.R_CHIP, Theme.ACCENT, 1)
                : round(t.getContext(), Theme.CARD, Theme.R_CHIP, Theme.LINE, 1));
    }

    /** Keeps a single-column layout readable on wide screens. */
    static View constrain(Context c, View content) {
        int w = c.getResources().getDisplayMetrics().widthPixels;
        int max = dp(c, 720);
        if (w <= max + dp(c, 40)) return content;
        LinearLayout h = new LinearLayout(c);
        h.setOrientation(LinearLayout.HORIZONTAL);
        h.setLayoutDirection(Theme.layoutDir());
        h.setBackgroundColor(Theme.BG);
        int side = (w - max) / 2;
        h.addView(new View(c), new LinearLayout.LayoutParams(side, LinearLayout.LayoutParams.MATCH_PARENT));
        h.addView(content, new LinearLayout.LayoutParams(max, LinearLayout.LayoutParams.MATCH_PARENT));
        h.addView(new View(c), new LinearLayout.LayoutParams(side, LinearLayout.LayoutParams.MATCH_PARENT));
        return h;
    }
}
