package com.hassan.jawla;

import android.app.Activity;
import android.content.ClipData;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class SessionActivity extends Activity {

    private State state;
    private android.widget.EditText recBox;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        state = new State(this);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        LinearLayout header = Ui.header(this, Strings.t("l10n.sessionactivity.69c86923c"), Strings.t("l10n.sessionactivity.44d527958"),
                Strings.t("l10n.sessionactivity.70078c505") + Ui.dayTime(state.session()), new View.OnClickListener() {
                    public void onClick(View v) { finish(); }
                });
        page.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(Theme.BG);
        sc.setLayoutDirection(Theme.layoutDir());
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(Theme.layoutDir());
        int p = Ui.dp(this, 12);
        root.setPadding(p, Ui.dp(this, 12), p, Ui.dp(this, 24));
        sc.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(sc, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(Ui.constrain(this, page));

        ArrayList<Content.Area> areas = Site.apply(Content.areas(this), state);
        Model.Totals tt = Model.totals(areas, state);
        int totalItems = tt.totalItems, checked = tt.checked, finds = tt.finds, locked = tt.locked;

        LinearLayout nums = new LinearLayout(this);
        nums.setOrientation(LinearLayout.HORIZONTAL);
        nums.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(this, 16);
        nums.setLayoutParams(nlp);
        nums.addView(numBox(Strings.t("l10n.sessionactivity.b096134ed"), Ui.number(checked) + Strings.t("l10n.sessionactivity.5b41fc65a") + Ui.number(totalItems), Theme.ACCENT), boxLp(this, 0));
        nums.addView(numBox("findings", Ui.number(finds), finds > 0 ? Theme.CRIT : Theme.MUTED), boxLp(this, 1));
        nums.addView(numBox(Strings.t("l10n.sessionactivity.6e83f408c"), Ui.number(locked) + Strings.t("l10n.sessionactivity.5b41fc65a") + Ui.number(areas.size()), Theme.MUTED), boxLp(this, 2));
        root.addView(nums);

        // the same four counters as the area screen: سليم / ملاحظة / غير منطبق / متبقي
        TextView cntHead = Ui.text(this, Strings.t("l10n.sessionactivity.42dc3328f"), 10f, Theme.FAINT, true);
        LinearLayout.LayoutParams chlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chlp.topMargin = Ui.dp(this, 14);
        root.addView(cntHead, chlp);
        LinearLayout four = Ui.counters(this, tt.oks, tt.finds, tt.na, tt.remaining);
        LinearLayout.LayoutParams flp2 = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp2.topMargin = Ui.dp(this, 10);
        root.addView(four, flp2);

        int thrAll = state.naThreshold();
        boolean highAll = tt.na > 0 && thrAll > 0 && (tt.na * 100 / Math.max(totalItems, 1)) > thrAll;
        TextView naAll = Ui.text(this, Strings.t("l10n.sessionactivity.1f266ae4c") + Report.percent(tt.na, totalItems) + " ("
                + Ui.number(tt.na) + Strings.t("l10n.sessionactivity.5b41fc65a") + Ui.number(totalItems) + Strings.t("l10n.sessionactivity.736917f7f")
                + (highAll ? Strings.t("l10n.sessionactivity.cf049a523") + Ui.number(thrAll) + Strings.t("l10n.sessionactivity.f903e4a88") : ""),
                10.5f, highAll ? Theme.CRIT : Theme.MUTED, highAll);
        LinearLayout.LayoutParams naAllLp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        naAllLp.topMargin = Ui.dp(this, 7);
        root.addView(naAll, naAllLp);

        int crit = tt.crit, maj = tt.maj, min = tt.min, obs = tt.obs;

        TextView sh = Ui.text(this, Strings.t("l10n.sessionactivity.2824673c0"), 12, Theme.MUTED, true);
        LinearLayout.LayoutParams shlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        shlp.topMargin = Ui.dp(this, 22);
        root.addView(sh, shlp);

        LinearLayout sevRow = new LinearLayout(this);
        sevRow.setOrientation(LinearLayout.HORIZONTAL);
        sevRow.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams srlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srlp.topMargin = Ui.dp(this, 8);
        sevRow.setLayoutParams(srlp);
        int[] vals = {crit, maj, min, obs};
        String[] names = {Strings.t("l10n.sessionactivity.578fc664c"), Strings.t("l10n.sessionactivity.ee77c6c70"), Strings.t("l10n.sessionactivity.c78e43427"), Strings.t("l10n.sessionactivity.8fca520bb")};
        String[] keys = {"Critical", "Major", "Minor", "Observation"};
        for (int i = 0; i < 4; i++) {
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER);
            box.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));
            box.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
            TextView n = Ui.text(this, Ui.number(vals[i]), 20, vals[i] > 0 ? Ui.sevColor(keys[i]) : Theme.FAINT, true);
            n.setGravity(Gravity.CENTER);
            box.addView(n);
            TextView l = Ui.text(this, names[i], 11, Theme.MUTED, false);
            l.setGravity(Gravity.CENTER);
            box.addView(l);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            blp.leftMargin = Ui.dp(this, 3);
            blp.rightMargin = Ui.dp(this, 3);
            sevRow.addView(box, blp);
        }
        root.addView(sevRow);

        TextView ah = Ui.text(this, Strings.t("l10n.sessionactivity.9b987d513"), 12, Theme.MUTED, true);
        LinearLayout.LayoutParams ahlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ahlp.topMargin = Ui.dp(this, 22);
        ahlp.bottomMargin = Ui.dp(this, 6);
        root.addView(ah, ahlp);

        for (Content.Area a : areas) {
            if (a.error != null) continue;
            Model.AreaStat st = Model.areaStat(a, state);
            if (st.checked == 0) continue;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutDirection(Theme.layoutDir());
            card.setPadding(Ui.dp(this, 12), Ui.dp(this, 11), Ui.dp(this, 12), Ui.dp(this, 11));
            card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(Theme.layoutDir());
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView nm = Ui.text(this, Ui.areaName(a), 14, Theme.INK, true);
            row.addView(nm, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (state.done(a.code)) {
                TextView lk = Ui.text(this, Strings.t("l10n.sessionactivity.89ad6cdaf"), 10.5f, Theme.OK, true);
                lk.setPadding(Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 2));
                lk.setBackground(Ui.round(this, Theme.OK_SOFT, 8, 0xFFBFDCCB, 1));
                row.addView(lk);
            }
            card.addView(row);

            // the same four counters as the area screen, from the same Model.areaStat
            LinearLayout areaFour = Ui.counters(this, st.ok, st.finds, st.na, st.remaining);
            LinearLayout.LayoutParams flp3 = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp3.topMargin = Ui.dp(this, 9);
            card.addView(areaFour, flp3);
            TextView tot = Ui.text(this, Strings.t("l10n.sessionactivity.b047df877") + Ui.number(st.total) + Strings.t("l10n.sessionactivity.00c703438")
                    + Strings.t("l10n.sessionactivity.99d9da024") + Ui.number(st.checked), 10, Theme.FAINT, false);
            LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = Ui.dp(this, 6);
            card.addView(tot, tlp);

            // the N/A share of this area, and the same threshold the close guard uses
            int thr = state.naThreshold();
            boolean highNa = st.na > 0 && thr > 0 && st.naPct > thr;
            TextView naLine = Ui.text(this, Strings.t("l10n.sessionactivity.e603e690b") + Report.percent(st.na, st.total) + Strings.t("l10n.sessionactivity.e909a1c4e")
                    + (highNa ? Strings.t("l10n.sessionactivity.cf049a523") + Ui.number(thr) + Strings.t("l10n.sessionactivity.f903e4a88") : ""),
                    10, highNa ? Theme.CRIT : Theme.FAINT, highNa);
            LinearLayout.LayoutParams nalp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nalp.topMargin = Ui.dp(this, 4);
            card.addView(naLine, nalp);

            LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = Ui.dp(this, 7);
            root.addView(card, clp);
        }

        // his own words for the report, kept with the session
        TextView recHead = Ui.text(this, Strings.t("l10n.sessionactivity.94a7a111f"), 11, Theme.MUTED, true);
        LinearLayout.LayoutParams reclp2 = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        reclp2.topMargin = Ui.dp(this, 22);
        root.addView(recHead, reclp2);
        final android.widget.EditText rec = new android.widget.EditText(this);
        recBox = rec;
        rec.setText(state.sessionNote());
        rec.setHint(Strings.t("l10n.sessionactivity.bcfe01dc2"));
        rec.setTextSize(13);
        rec.setGravity(Gravity.RIGHT | Gravity.TOP);
        rec.setLayoutDirection(Theme.layoutDir());
        rec.setTextDirection(Theme.textDir());
        rec.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        rec.setMinLines(3);
        rec.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        rec.setBackground(Ui.round(this, Theme.CARD, 6, Theme.LINE, 1));
        LinearLayout.LayoutParams reclp3 = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        reclp3.topMargin = Ui.dp(this, 8);
        root.addView(rec, reclp3);
        final android.os.Handler recSaver = new android.os.Handler(android.os.Looper.getMainLooper());
        final Runnable recSave = new Runnable() {
            public void run() {
                state.setSessionNote(rec.getText().toString());
            }
        };
        rec.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }

            public void onTextChanged(CharSequence s, int a, int b, int c) { }

            public void afterTextChanged(android.text.Editable e) {
                recSaver.removeCallbacks(recSave);
                recSaver.postDelayed(recSave, 1200);
            }
        });

    }

    @Override
    protected void onPause() {
        super.onPause();
        if (recBox != null) state.setSessionNote(recBox.getText().toString());
    }

    private LinearLayout numBox(String label, String value, int color) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        box.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
        TextView v = Ui.text(this, value, 17, color, true);
        v.setGravity(Gravity.CENTER);
        box.addView(v);
        TextView l = Ui.text(this, label, 11, Theme.MUTED, false);
        l.setGravity(Gravity.CENTER);
        box.addView(l);
        return box;
    }

    private LinearLayout.LayoutParams boxLp(Activity a, int i) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = Ui.dp(a, 3);
        lp.rightMargin = Ui.dp(a, 3);
        return lp;
    }

    private ArrayList<Model.Row> findings() {
        return Model.findings(Site.apply(Content.areas(this), state), state);
    }

    private String csv() {
        return Model.csvFindings(findings(), !Strings.en(), Strings.en());
    }

    /** One PDF for management: the session, its counts, the areas and every finding with its photo. */
    private void pdf() {
        ArrayList<Content.Area> all = Site.apply(Content.areas(this), state);
        Model.Totals t = Model.totals(all, state);
        ArrayList<String> areaLines = new ArrayList<String>();
        for (Content.Area a : all) {
            if (a.error != null) continue;
            Model.AreaStat st = Model.areaStat(a, state);
            if (st.ok == 0 && st.finds == 0) continue;
            areaLines.add(a.name + " · " + Ui.number(st.ok) + Strings.t("l10n.sessionactivity.5b41fc65a") + Ui.number(st.total)
                    + (st.finds > 0 ? " · " + Ui.number(st.finds) + " finding" : ""));
        }
        String name = Strings.t("report.title", state.reportEnglish()) + " · "
                + Report.dayTime(state.session(), state.reportEnglish());
        Report.Meta m = Report.meta(name, state.session(), System.currentTimeMillis(), t, t.totalItems,
                state.reportEnglish());
        PdfReport.share(this, "jawla-report-" + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date()) + ".pdf",
                Strings.t("l10n.sessionactivity.005ff3a21"), m, areaLines, Model.findings(all, state),
                Model.naRows(all, state), state);
    }

    private void export() {
        String body = csv();
        if (body.indexOf('\n') == body.length() - 1) {
            Toast.makeText(this, Strings.t("l10n.sessionactivity.87f32f8e1"), Toast.LENGTH_SHORT).show();
            return;
        }
        String name = "jawla-" + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date()) + ".csv";
        Uri uri = null;
        try {
            File dir = new File(getFilesDir(), "exports");
            if (!dir.exists()) dir.mkdirs();
            File f = new File(dir, name);
            FileOutputStream fo = new FileOutputStream(f);
            fo.write(body.getBytes("UTF-8"));
            fo.close();
            uri = Photos.exportUri(name);
        } catch (Throwable t) {
            uri = null;
        }

        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/csv");
        i.putExtra(Intent.EXTRA_SUBJECT, Strings.t("l10n.sessionactivity.a7da52e87") + new SimpleDateFormat("d MMM yyyy", Strings.en() ? Locale.US : new Locale("ar", "EG")).format(new Date()));
        if (body.length() < 180000) i.putExtra(Intent.EXTRA_TEXT, body);
        if (uri != null) {
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.setClipData(ClipData.newUri(getContentResolver(), name, uri));
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        try {
            startActivity(Intent.createChooser(i, Strings.t("l10n.sessionactivity.17ba23139")));
        } catch (Throwable t) {
            Toast.makeText(this, Strings.t("l10n.sessionactivity.76d8e31c5"), Toast.LENGTH_LONG).show();
        }
    }
}
