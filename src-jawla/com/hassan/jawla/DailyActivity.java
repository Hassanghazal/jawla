package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;

/** A page per day: everything recorded that day across all areas. A view over the data, not a move. */
public class DailyActivity extends Activity {

    private State state;
    private int offset = 0;
    private LinearLayout body;
    private TextView titleView, metaView, dateView;
    private String dayKey;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        state = new State(this);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setLayoutDirection(Theme.layoutDir());
        header.setBackgroundColor(Theme.HEAD);
        int hp = Ui.dp(this, 14);
        header.setPadding(hp, Ui.dp(this, 12), hp, Ui.dp(this, 12));

        TextView back = Ui.text(this, Strings.t("l10n.dailyactivity.69c86923c"), 10.5f, Theme.HEAD_SUB, false);
        back.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        header.addView(back);

        LinearLayout trow = new LinearLayout(this);
        trow.setOrientation(LinearLayout.HORIZONTAL);
        trow.setLayoutDirection(Theme.layoutDir());
        trow.setGravity(Gravity.CENTER_VERTICAL);
        titleView = Ui.text(this, "", 17, Theme.HEAD_INK, true);
        trow.addView(titleView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView rename = Ui.text(this, Strings.t("l10n.dailyactivity.060ba0b0b"), 10.5f, Theme.HEAD_INK, false);
        rename.setPadding(Ui.dp(this, 9), Ui.dp(this, 6), Ui.dp(this, 9), Ui.dp(this, 6));
        rename.setBackground(Ui.round(this, 0, 6, Theme.HEAD_LINE, 1));
        rename.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { renameDay(); }
        });
        trow.addView(rename);
        LinearLayout.LayoutParams trlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trlp.topMargin = Ui.dp(this, 5);
        header.addView(trow, trlp);

        metaView = Ui.text(this, "", 11, Theme.HEAD_SUB, false);
        LinearLayout.LayoutParams mlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = Ui.dp(this, 3);
        header.addView(metaView, mlp);
        page.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setLayoutDirection(Theme.layoutDir());
        nav.setGravity(Gravity.CENTER_VERTICAL);
        nav.setBackgroundColor(Theme.CARD);
        nav.setPadding(Ui.dp(this, 8), Ui.dp(this, 4), Ui.dp(this, 8), Ui.dp(this, 4));

        TextView next = Ui.text(this, "‹", 18, Theme.MUTED, true);
        next.setGravity(Gravity.CENTER);
        next.setWidth(Ui.dp(this, 44));
        next.setHeight(Ui.dp(this, 40));
        next.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { if (offset < 0) { offset++; build(); } }
        });
        nav.addView(next);

        dateView = Ui.text(this, "", 12, Theme.INK, true);
        dateView.setGravity(Gravity.CENTER);
        nav.addView(dateView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView prev = Ui.text(this, "›", 18, Theme.MUTED, true);
        prev.setGravity(Gravity.CENTER);
        prev.setWidth(Ui.dp(this, 44));
        prev.setHeight(Ui.dp(this, 40));
        prev.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { offset--; build(); }
        });
        nav.addView(prev);
        page.addView(nav, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(Theme.BG);
        sc.setLayoutDirection(Theme.layoutDir());
        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setLayoutDirection(Theme.layoutDir());
        int p = Ui.dp(this, 12);
        body.setPadding(p, Ui.dp(this, 12), p, Ui.dp(this, 24));
        sc.addView(body, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(sc, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(Ui.constrain(this, page));
        build();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (body != null) build();
    }

    private void build() {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, offset);

        Model.Day d = Model.day(Site.apply(Content.areas(this), state), state, c);
        dayKey = d.key;
        titleView.setText(d.title);
        dateView.setText(d.def);
        dateView.setVisibility(d.custom.length() > 0 ? View.VISIBLE : View.GONE);
        metaView.setText(Ui.number(d.oks) + Strings.t("l10n.dailyactivity.331a03816") + Ui.number(d.finds) + " findings"
                + (d.nas > 0 ? " · " + Ui.number(d.nas) + Strings.t("l10n.dailyactivity.1078b886e") : ""));

        body.removeAllViews();
        if (d.rows.isEmpty()) {
            TextView e = Ui.text(this, Strings.t("l10n.dailyactivity.fb9679ab7"), 13, Theme.MUTED, false);
            e.setPadding(0, Ui.dp(this, 24), 0, Ui.dp(this, 8));
            body.addView(e);
            return;
        }

        String last = null;
        for (Model.Row e : d.rows) {
            if (!e.areaCode.equals(last)) {
                last = e.areaCode;
                TextView g = Ui.text(this, Ui.areaName(e.areaCode, e.areaName), 10.5f, Theme.FAINT, true);
                LinearLayout.LayoutParams glp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                glp.topMargin = Ui.dp(this, 12);
                glp.bottomMargin = Ui.dp(this, 5);
                body.addView(g, glp);
            }

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutDirection(Theme.layoutDir());
            card.setPadding(Ui.dp(this, 11), Ui.dp(this, 10), Ui.dp(this, 11), Ui.dp(this, 10));
            card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));

            LinearLayout hr = new LinearLayout(this);
            hr.setOrientation(LinearLayout.HORIZONTAL);
            hr.setLayoutDirection(Theme.layoutDir());
            hr.setGravity(Gravity.CENTER_VERTICAL);

            String label = e.na ? Strings.t("l10n.dailyactivity.7ad7133b5") : (e.sev != null ? Ui.sevAr(e.sev) : Strings.t("l10n.dailyactivity.c6820967d"));
            int col = e.na ? Theme.OBS : (e.sev != null ? Ui.sevColor(e.sev) : Theme.OK);
            TextView chip = Ui.text(this, label, 9.5f, 0xFFFFFFFF, true);
            chip.setPadding(Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 2));
            chip.setBackground(Ui.round(this, col, Theme.R_BADGE, 0, 0));
            hr.addView(chip);

            TextView idv = Ui.text(this, e.id, 9.5f, Theme.FAINT, true);
            idv.setPadding(Ui.dp(this, 8), 0, 0, 0);
            hr.addView(idv);

            TextView when = Ui.text(this, Ui.clock(e.at), 9.5f, Theme.FAINT, false);
            when.setGravity(Gravity.END);
            hr.addView(when, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(hr);

            TextView t = Ui.text(this, e.text, 13, Theme.INK, e.sev != null);
            if (e.sev != null) t.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = Ui.dp(this, 6);
            card.addView(t, tlp);

            String note = e.na ? e.naReason : e.note;
            if (note != null && note.length() > 0) {
                TextView n = Ui.text(this, note, 12.5f, Theme.MUTED, false);
                n.setLineSpacing(Ui.dp(this, 3), 1f);
                LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                nlp.topMargin = Ui.dp(this, 5);
                card.addView(n, nlp);
            }

            final String code = e.areaCode;
            final String iid = e.id;
            card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i = new Intent(DailyActivity.this, FindingActivity.class);
                    i.putExtra("code", code);
                    i.putExtra("id", iid);
                    startActivity(i);
                }
            });

            LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = Ui.dp(this, 7);
            body.addView(card, clp);
        }
    }

    private void renameDay() {
        final EditText in = new EditText(this);
        in.setText(state.dayTitle(dayKey));
        in.setHint(Strings.t("l10n.dailyactivity.b47c9cf65"));
        in.setTextSize(15);
        in.setGravity(Gravity.RIGHT);
        in.setLayoutDirection(Theme.layoutDir());
        in.setTextDirection(Theme.textDir());
        in.setInputType(InputType.TYPE_CLASS_TEXT);
        int p = Ui.dp(this, 16);
        in.setPadding(p, Ui.dp(this, 10), p, Ui.dp(this, 10));

        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.dailyactivity.edddfaeb0"))
                .setView(in)
                .setPositiveButton(Strings.t("l10n.dailyactivity.56ee6e0d2"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        state.setDayTitle(dayKey, in.getText().toString());
                        build();
                    }
                })
                .setNegativeButton(Strings.t("l10n.dailyactivity.e776b0209"), null)
                .setNeutralButton(Strings.t("l10n.dailyactivity.fe56b735b"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        state.setDayTitle(dayKey, "");
                        build();
                    }
                })
                .show();
    }
}
