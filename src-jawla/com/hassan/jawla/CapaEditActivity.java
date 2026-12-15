package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.Locale;

/**
 * One CAPA, with the whole of his Phase 6 list on it.
 *
 * Three things this screen refuses to blur:
 *   - Correction, corrective action and preventive action are three separate fields under three
 *     headings, each saying what it is and what it is not.
 *   - A root cause carries a label: a hypothesis until he marks the investigation complete, and only
 *     then a cause. The label comes from the record, so it cannot be talked around.
 *   - Closing asks for evidence, a criterion, a result and a date. If any is missing the screen lists
 *     exactly what is missing instead of refusing with one word.
 */
public class CapaEditActivity extends Activity {

    private Capa.Rec rec;
    private String id = "";
    private LinearLayout page, body;
    private final LinkedHashMap<String, EditText> f = new LinkedHashMap<String, EditText>();
    private static final int REQ_PHOTO = 7;
    private String pendingPhoto;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        id = getIntent() == null ? "" : getIntent().getStringExtra("id");
        if (id == null) id = "";
        rec = id.length() == 0 ? new Capa.Rec() : Capa.get(this, id);
        if (rec == null) {
            Toast.makeText(this, Strings.t("l10n.capaeditactivity.3f4408e8e"), Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        if (id.length() == 0) {
            String st = getIntent().getStringExtra("srcType");
            String si = getIntent().getStringExtra("srcId");
            if (st != null && si != null && st.length() > 0) {
                rec.srcType = st;
                rec.srcId = si;
            }
        }

        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        LinearLayout header=Ui.header(this, "‹ CAPA",id.isEmpty()?Strings.t("l10n.capaeditactivity.4fb2db0a6"):id,subtitle(),v->finish());
        if(!id.isEmpty()) {
            TextView menu=RecordUi.action(this,"⋮",Theme.HEAD_INK,this::menu);
            menu.setTextSize(22);menu.setContentDescription(Strings.t("record.more"));header.addView(menu);
        }
        page.addView(header,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(Theme.BG);
        sc.setLayoutDirection(Theme.layoutDir());
        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setLayoutDirection(Theme.layoutDir());
        int p = Ui.dp(this, 12);
        body.setPadding(p, Ui.dp(this, 12), p, Ui.dp(this, 28));
        sc.addView(body, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(sc, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(Ui.constrain(this, page));
        rebuild();
    }

    private String subtitle() {
        if (id.length() == 0) return Strings.t("l10n.capaeditactivity.d97d074ea");
        return Capa.statusAr(rec.status) + Strings.t("l10n.capaeditactivity.2980b45cb") + Capa.sourceLabel(this, rec);
    }

    // ---- the frame: collect what is typed, then draw the whole screen again

    private void collect() {
        for (java.util.Map.Entry<String, EditText> e : f.entrySet()) {
            EditText t = e.getValue();
            String v = t.getText() == null ? "" : t.getText().toString().trim();
            put(e.getKey(), v);
        }
    }

    private void put(String key, String v) {
        if ("problem".equals(key)) rec.problem = v;
        else if ("riskNote".equals(key)) rec.riskNote = v;
        else if ("correction".equals(key)) rec.correction = v;
        else if ("containment".equals(key)) rec.containment = v;
        else if ("investigation".equals(key)) rec.investigation = v;
        else if ("rootCause".equals(key)) rec.rootCause = v;
        else if ("responsible".equals(key)) rec.responsible = v;
        else if ("evidence".equals(key)) rec.evidence = v;
        else if ("verification".equals(key)) rec.verification = v;
        else if ("effCriteria".equals(key)) rec.effCriteria = v;
        else if ("reviewedBy".equals(key)) rec.reviewedBy = v;
        else if ("closureNotes".equals(key)) rec.closureNotes = v;
    }

    private void rebuild() {
        collect();
        f.clear();
        body.removeAllViews();

        section(Strings.t("l10n.capaeditactivity.7a466b92d"), Strings.t("l10n.capaeditactivity.52a7cadd8"));
        sourceBox();

        section(Strings.t("l10n.capaeditactivity.2a252ae14"), Strings.t("l10n.capaeditactivity.f5f9d7140"));
        f.put("problem", field(Strings.t("l10n.capaeditactivity.2a252ae14"), rec.problem, true));

        section(Strings.t("l10n.capaeditactivity.60efe3abd"), Strings.t("l10n.capaeditactivity.1cae06251"));
        riskBox();

        section(Strings.t("l10n.capaeditactivity.9e85324d1"), Strings.t("l10n.capaeditactivity.c93be284c")
                + Strings.t("l10n.capaeditactivity.2bb79e332"));
        f.put("containment", field(Strings.t("l10n.capaeditactivity.56c30c61a"), rec.containment, true));
        f.put("correction", field(Strings.t("l10n.capaeditactivity.4f2658cc9"), rec.correction, true));

        section(Strings.t("l10n.capaeditactivity.f889aac8a"), Strings.t("l10n.capaeditactivity.97f058743"));
        f.put("investigation", field(Strings.t("l10n.capaeditactivity.adee3df68"), rec.investigation, true));
        whysBox();
        fishboneBox();
        rootCauseBox();

        section(Strings.t("l10n.capaeditactivity.689bf17b3"), Strings.t("l10n.capaeditactivity.fe2fe1e56"));
        actionBox("corrective");

        section(Strings.t("l10n.capaeditactivity.6bd82487d"), Strings.t("l10n.capaeditactivity.ed588a6f2"));
        actionBox("preventive");

        section(Strings.t("l10n.capaeditactivity.0cbf0bc2b"), null);
        f.put("responsible", field(Strings.t("l10n.capaeditactivity.53da28bba"), rec.responsible, false));
        dueButton();

        section(Strings.t("l10n.capaeditactivity.179cf27a1"), Strings.t("l10n.capaeditactivity.898567ad3"));
        f.put("evidence", field(Strings.t("l10n.capaeditactivity.ed630af50"), rec.evidence, true));
        photoRow();
        f.put("verification", field(Strings.t("l10n.capaeditactivity.db94cf89d"), rec.verification, true));

        section(Strings.t("l10n.capaeditactivity.d2245ece0"), Strings.t("l10n.capaeditactivity.05f2931b9"));
        f.put("effCriteria", field(Strings.t("l10n.capaeditactivity.18acf2799"), rec.effCriteria, true));
        effBox();

        section(Strings.t("l10n.capaeditactivity.6c3c56bc1"), null);
        f.put("reviewedBy", field(Strings.t("l10n.capaeditactivity.ebd284541"), rec.reviewedBy, false));
        f.put("closureNotes", field(Strings.t("l10n.capaeditactivity.ffbe4ad2e"), rec.closureNotes, true));
        closeRow();

        if (id.length() > 0) historyBox();

        if(rec.active()) {
            body.addView(saveButton());
            if(id.length()>0) body.addView(archiveButton());
        } else {
            lock(body);
            body.addView(Ui.text(this,Strings.t("record.inactive"),12,Theme.MUTED,false));
            body.addView(RecordUi.action(this,rec.deleted()?Strings.t("record.restore"):Strings.t("record.reopen"),Theme.ACCENT,v->restore()));
        }
    }

    private void section(String label, String note) {
        TextView t = Ui.text(this, label, 12.5f, Theme.INK, true);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 18);
        body.addView(t, lp);
        if (note != null) {
            TextView n = Ui.text(this, note, 10.5f, Theme.MUTED, false);
            LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = Ui.dp(this, 3);
            nlp.bottomMargin = Ui.dp(this, 4);
            body.addView(n, nlp);
        }
    }

    private EditText field(String label, String value, boolean multi) {
        TextView l = Ui.text(this, label, 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(this, 8);
        body.addView(l, llp);

        EditText e = new EditText(this);
        e.setText(value == null ? "" : value);
        e.setTextSize(13);
        e.setTextColor(Theme.INK);
        e.setHintTextColor(Theme.FAINT);
        e.setLayoutDirection(Theme.layoutDir());
        e.setTextDirection(Theme.textDir());
        e.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, Theme.BORDER ? 1 : 0));
        e.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
        if (multi) {
            e.setMinLines(2);
            e.setGravity(Gravity.TOP | Gravity.START);
            e.setSingleLine(false);
        } else {
            e.setSingleLine(true);
        }
        LinearLayout.LayoutParams elp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        elp.topMargin = Ui.dp(this, 3);
        body.addView(e, elp);
        return e;
    }

    private TextView pill(String label, int color) {
        TextView t = Ui.text(this, label, 11, 0xFFFFFFFF, true);
        t.setPadding(Ui.dp(this, 9), Ui.dp(this, 4), Ui.dp(this, 9), Ui.dp(this, 4));
        t.setBackground(Ui.round(this, color, Theme.R_BADGE, 0, 0));
        return t;
    }

    private TextView action(String label, boolean primary) {
        TextView t = Ui.text(this, label, 12.5f, primary ? 0xFFFFFFFF : Theme.INK, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        t.setBackground(primary ? Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0)
                : Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, Theme.BORDER ? 1 : 0));
        return t;
    }

    // ---- the source link

    private void sourceBox() {
        TextView t = Ui.text(this, Capa.sourceLabel(this, rec), 12.5f, Theme.INK, false);
        t.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        t.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, Theme.BORDER ? 1 : 0));
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { openSource(); }
        });
        body.addView(t, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void openSource() {
        if ("issue".equals(rec.srcType)) {
            Issues.Issue i = Issues.get(this, rec.srcId);
            if (i == null) {
                Toast.makeText(this, Strings.t("l10n.capaeditactivity.26626f9ee"), Toast.LENGTH_SHORT).show();
                return;
            }
            Intent it = new Intent(this, IssueActivity.class);
            it.putExtra("id", i.id);
            startActivity(it);
            return;
        }
        Toast.makeText(this, Strings.t("l10n.capaeditactivity.b8b834d46"), Toast.LENGTH_SHORT).show();
    }

    // ---- the risk matrix

    private void riskBox() {
        TextView sl = Ui.text(this, Strings.t("l10n.capaeditactivity.43db29b39"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams slp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(this, 6);
        body.addView(sl, slp);
        body.addView(scaleRow(true), Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView ll = Ui.text(this, Strings.t("l10n.capaeditactivity.4ad0dc8ee"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(this, 8);
        body.addView(ll, llp);
        body.addView(scaleRow(false), Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        int score = Capa.riskScore(rec.riskSev, rec.riskLik);
        String band = Capa.riskBand(score);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(this, 10);
        row.addView(pill(Capa.riskBandAr(band) + " · " + Ui.number(score) + Strings.t("l10n.capaeditactivity.16f696405"), riskColor(band)));
        body.addView(row, rlp);

        f.put("riskNote", field(Strings.t("l10n.capaeditactivity.afa05297c"), rec.riskNote, true));
    }

    private LinearLayout scaleRow(final boolean severity) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        for (int i = 1; i <= 5; i++) {
            final int v = i;
            boolean on = severity ? rec.riskSev == i : rec.riskLik == i;
            TextView c = Ui.chip(this, Capa.severityLabels()[i - 1], on);
            c.setOnClickListener(new View.OnClickListener() {
                public void onClick(View x) {
                    if (severity) rec.riskSev = v;
                    else rec.riskLik = v;
                    rebuild();
                }
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 1) clp.rightMargin = Ui.dp(this, 4);
            if (i < 5) clp.leftMargin = Ui.dp(this, 4);
            row.addView(c, clp);
        }
        return row;
    }

    static int riskColor(String band) {
        if ("critical".equals(band)) return Theme.CRIT;
        if ("high".equals(band)) return Theme.MAJ;
        if ("medium".equals(band)) return Theme.MIN;
        return Theme.OBS;
    }

    // ---- 5 whys

    private void whysBox() {
        TextView l = Ui.text(this, Strings.t("l10n.capaeditactivity.1fbcdc6fc"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(this, 10);
        body.addView(l, llp);

        for (int i = 0; i < rec.whys.size(); i++) {
            final int idx = i;
            Capa.Why w = rec.whys.get(i);
            String line = Ui.number(w.n) + Strings.t("l10n.capaeditactivity.bd1e87385") + (w.a.length() > 0 ? w.a : "—");
            TextView row = Ui.text(this, line, 11.5f, w.a.length() > 0 ? Theme.INK : Theme.FAINT, false);
            row.setPadding(Ui.dp(this, 10), Ui.dp(this, 9), Ui.dp(this, 10), Ui.dp(this, 9));
            row.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, Theme.BORDER ? 1 : 0));
            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { editWhy(idx); }
            });
            LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = Ui.dp(this, 4);
            body.addView(row, rlp);
        }

        TextView add = action(Strings.t("l10n.capaeditactivity.e97604001"), false);
        add.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Capa.Why w = new Capa.Why();
                w.n = rec.whys.size() + 1;
                rec.whys.add(w);
                rebuild();
            }
        });
        LinearLayout.LayoutParams alp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = Ui.dp(this, 6);
        body.addView(add, alp);
    }

    private void editWhy(final int idx) {
        final Capa.Why w = rec.whys.get(idx);
        final EditText e = new EditText(this);
        e.setText(w.a);
        e.setHint(Strings.t("l10n.capaeditactivity.739ba123e"));
        e.setLayoutDirection(Theme.layoutDir());
        e.setTextDirection(Theme.textDir());
        LinearLayout wrap = new LinearLayout(this);
        int p = Ui.dp(this, 12);
        wrap.setPadding(p, Ui.dp(this, 4), p, 0);
        wrap.addView(e, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.capaeditactivity.5fd161ca6") + (idx + 1) + ")")
                .setView(wrap)
                .setPositiveButton(Strings.t("l10n.capaeditactivity.56ee6e0d2"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int x) {
                        w.a = e.getText() == null ? "" : e.getText().toString().trim();
                        rebuild();
                    }
                })
                .setNeutralButton(Strings.t("l10n.capaeditactivity.2d2bbdc2d"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int x) {
                        rec.whys.remove(idx);
                        for (int k = 0; k < rec.whys.size(); k++) rec.whys.get(k).n = k + 1;
                        rebuild();
                    }
                })
                .setNegativeButton(Strings.t("l10n.capaeditactivity.e776b0209"), null)
                .show();
    }

    // ---- fishbone

    private void fishboneBox() {
        TextView l = Ui.text(this, Strings.t("l10n.capaeditactivity.ebc51baa1"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(this, 10);
        body.addView(l, llp);

        for (int c = 0; c < Capa.RCA.length; c++) {
            final String cat = Capa.RCA[c];
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(Theme.layoutDir());
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = Ui.dp(this, 5);

            TextView name = Ui.text(this, Capa.rcaLabels()[c], 11.5f, Theme.INK, true);
            row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView plus = Ui.text(this, "＋", 15, Theme.ACCENT, true);
            plus.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { addCause(cat); }
            });
            row.addView(plus);
            body.addView(row, rlp);

            for (int k = 0; k < rec.fishbone.size(); k++) {
                final int idx = k;
                String[] fb = rec.fishbone.get(k);
                if (!fb[0].equals(cat)) continue;
                TextView cause = Ui.text(this, "• " + fb[1], 11.5f, Theme.MUTED, false);
                cause.setPadding(Ui.dp(this, 8), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 6));
                cause.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) { editCause(idx); }
                });
                body.addView(cause, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
        }
    }

    private void addCause(final String cat) {
        final EditText e = new EditText(this);
        e.setHint(Strings.t("l10n.capaeditactivity.3bcbe59f7"));
        e.setLayoutDirection(Theme.layoutDir());
        e.setTextDirection(Theme.textDir());
        LinearLayout wrap = new LinearLayout(this);
        int p = Ui.dp(this, 12);
        wrap.setPadding(p, Ui.dp(this, 4), p, 0);
        wrap.addView(e, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.capaeditactivity.8caeef827") + rcaAr(cat))
                .setView(wrap)
                .setPositiveButton(Strings.t("l10n.capaeditactivity.5e3a3fdfc"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int x) {
                        String v = e.getText() == null ? "" : e.getText().toString().trim();
                        if (v.length() == 0) return;
                        rec.fishbone.add(new String[]{cat, v});
                        rebuild();
                    }
                })
                .setNegativeButton(Strings.t("l10n.capaeditactivity.e776b0209"), null)
                .show();
    }

    private void editCause(final int idx) {
        final String[] fb = rec.fishbone.get(idx);
        final EditText e = new EditText(this);
        e.setText(fb[1]);
        e.setLayoutDirection(Theme.layoutDir());
        e.setTextDirection(Theme.textDir());
        LinearLayout wrap = new LinearLayout(this);
        int p = Ui.dp(this, 12);
        wrap.setPadding(p, Ui.dp(this, 4), p, 0);
        wrap.addView(e, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(this)
                .setTitle(rcaAr(fb[0]))
                .setView(wrap)
                .setPositiveButton(Strings.t("l10n.capaeditactivity.56ee6e0d2"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int x) {
                        fb[1] = e.getText() == null ? "" : e.getText().toString().trim();
                        rebuild();
                    }
                })
                .setNeutralButton(Strings.t("l10n.capaeditactivity.2d2bbdc2d"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int x) {
                        rec.fishbone.remove(idx);
                        rebuild();
                    }
                })
                .setNegativeButton(Strings.t("l10n.capaeditactivity.e776b0209"), null)
                .show();
    }

    static String rcaAr(String key) {
        for (int i = 0; i < Capa.RCA.length; i++) if (Capa.RCA[i].equals(key)) return Capa.rcaLabels()[i];
        return key;
    }

    // ---- the root cause, and the switch that decides what it is

    private void rootCauseBox() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(this, 10);

        final TextView done = Ui.chip(this, rec.investigationDone ? Strings.t("l10n.capaeditactivity.f3f48c46d") : Strings.t("l10n.capaeditactivity.f896ebdc9"),
                rec.investigationDone);
        done.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                rec.investigationDone = !rec.investigationDone;
                rebuild();
            }
        });
        row.addView(done, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        body.addView(row, rlp);

        TextView label = Ui.text(this, Capa.rootCauseLabel(rec), 10.5f,
                Capa.rootCauseIsFact(rec) ? Theme.OK_INK : Theme.MAJ_INK, true);
        LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(this, 8);
        body.addView(label, llp);

        f.put("rootCause", field(Strings.t("l10n.capaeditactivity.d80e1e138"), rec.rootCause, true));
    }

    // ---- corrective and preventive actions

    private void actionBox(final String kind) {
        ArrayList<Capa.Action> list = "corrective".equals(kind) ? rec.corrective : rec.preventive;
        for (int i = 0; i < list.size(); i++) {
            final int idx = i;
            Capa.Action a = list.get(i);
            String line = a.text;
            if (a.owner.length() > 0 || a.due.length() > 0) {
                line = line + " · " + (a.owner.length() > 0 ? a.owner : "—")
                        + " · " + (a.due.length() > 0 ? a.due : Strings.t("l10n.capaeditactivity.f443f9011"));
            }
            TextView row = Ui.text(this, line, 11.5f, Theme.INK, false);
            row.setPadding(Ui.dp(this, 10), Ui.dp(this, 9), Ui.dp(this, 10), Ui.dp(this, 9));
            row.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, Theme.BORDER ? 1 : 0));
            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { editAction(kind, idx); }
            });
            LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = Ui.dp(this, 4);
            body.addView(row, rlp);
        }

        TextView add = action(Strings.t("l10n.capaeditactivity.73d022a6c"), false);
        add.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { editAction(kind, -1); }
        });
        LinearLayout.LayoutParams alp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = Ui.dp(this, 6);
        body.addView(add, alp);
    }

    private void editAction(final String kind, final int idx) {
        final boolean newRow = idx < 0;
        final Capa.Action a = newRow ? new Capa.Action()
                : ("corrective".equals(kind) ? rec.corrective.get(idx) : rec.preventive.get(idx));

        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 12);
        wrap.setPadding(p, Ui.dp(this, 4), p, 0);

        final EditText text = new EditText(this);
        text.setText(a.text);
        text.setHint(Strings.t("l10n.capaeditactivity.3b0975beb"));
        text.setLayoutDirection(Theme.layoutDir());
        text.setTextDirection(Theme.textDir());
        wrap.addView(text, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final EditText owner = new EditText(this);
        owner.setText(a.owner);
        owner.setHint(Strings.t("l10n.capaeditactivity.e4641409a"));
        owner.setLayoutDirection(Theme.layoutDir());
        owner.setTextDirection(Theme.textDir());
        wrap.addView(owner, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final EditText due = new EditText(this);
        due.setText(a.due);
        due.setHint(Strings.t("l10n.capaeditactivity.4d5619783"));
        due.setLayoutDirection(Theme.layoutDir());
        due.setTextDirection(Theme.textDir());
        wrap.addView(due, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        new AlertDialog.Builder(this)
                .setTitle("corrective".equals(kind) ? Strings.t("l10n.capaeditactivity.111aa2249") : Strings.t("l10n.capaeditactivity.51129ab20"))
                .setView(wrap)
                .setPositiveButton(Strings.t("l10n.capaeditactivity.56ee6e0d2"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int x) {
                        a.text = text.getText() == null ? "" : text.getText().toString().trim();
                        a.owner = owner.getText() == null ? "" : owner.getText().toString().trim();
                        a.due = due.getText() == null ? "" : due.getText().toString().trim();
                        if (newRow) {
                            if ("corrective".equals(kind)) rec.corrective.add(a);
                            else rec.preventive.add(a);
                        }
                        rebuild();
                    }
                })
                .setNeutralButton(newRow ? Strings.t("l10n.capaeditactivity.e776b0209") : Strings.t("l10n.capaeditactivity.2d2bbdc2d"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int x) {
                        if (newRow) return;
                        if ("corrective".equals(kind)) rec.corrective.remove(idx);
                        else rec.preventive.remove(idx);
                        rebuild();
                    }
                })
                .setNegativeButton(newRow ? null : Strings.t("l10n.capaeditactivity.e776b0209"), null)
                .show();
    }

    // ---- responsibility, evidence, effectiveness, closure

    private void dueButton() {
        TextView l = Ui.text(this, Strings.t("l10n.capaeditactivity.05f003132"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(this, 8);
        body.addView(l, llp);

        TextView t = Ui.text(this, rec.due.length() >= 10 ? rec.due : Strings.t("l10n.capaeditactivity.b8db6e489"), 13, Theme.INK, false);
        t.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        t.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, Theme.BORDER ? 1 : 0));
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickDate(); }
        });
        LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(this, 3);
        body.addView(t, tlp);
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            public void onDateSet(DatePicker v, int y, int m, int d) {
                rec.due = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
                rebuild();
            }
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void photoRow() {
        String label = rec.photo == null || rec.photo.length() == 0 ? Strings.t("l10n.capaeditactivity.9a62c59ab") : Strings.t("l10n.capaeditactivity.77ba30daa") + rec.photo;
        TextView t = action(label, false);
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { capture(); }
        });
        LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(this, 6);
        body.addView(t, tlp);
    }

    private void capture() {
        try {
            pendingPhoto = "capa-" + System.currentTimeMillis() + ".jpg";
            File dir = new File(getFilesDir(), "photos");
            if (!dir.exists()) dir.mkdirs();
            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            i.putExtra(MediaStore.EXTRA_OUTPUT, Photos.uriFor(pendingPhoto));
            startActivityForResult(i, REQ_PHOTO);
        } catch (Throwable t) {
            Toast.makeText(this, Strings.t("l10n.capaeditactivity.1d808785a"), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != REQ_PHOTO) return;
        String name = pendingPhoto;
        pendingPhoto = null;
        if (name == null) return;
        File f2 = new File(new File(getFilesDir(), "photos"), name);
        if (res == RESULT_OK && f2.exists() && f2.length() > 0) {
            rec.photo = name;
            rebuild();
        } else {
            f2.delete();
        }
    }

    private void effBox() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(this, 8);
        String[] keys = {Capa.EFF_NONE, Capa.EFF_MET, Capa.EFF_FAILED};
        String[] labels = {Strings.t("l10n.capaeditactivity.ddaa43736"), Strings.t("l10n.capaeditactivity.5b0c3536a"), Strings.t("l10n.capaeditactivity.9fa00bdb7")};
        for (int i = 0; i < keys.length; i++) {
            final String k = keys[i];
            boolean on = k.equals(rec.effResult);
            TextView c = Ui.chip(this, labels[i], on);
            c.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { setEff(k); }
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) clp.rightMargin = Ui.dp(this, 4);
            if (i < keys.length - 1) clp.leftMargin = Ui.dp(this, 4);
            row.addView(c, clp);
        }
        body.addView(row, rlp);

        TextView t = Ui.text(this, rec.effDate.length() >= 10 ? Strings.t("l10n.capaeditactivity.f6aa6b08e") + rec.effDate : Strings.t("l10n.capaeditactivity.aa773ae6b"),
                12, Theme.INK, false);
        t.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        t.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, Theme.BORDER ? 1 : 0));
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickEffDate(); }
        });
        LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(this, 8);
        body.addView(t, tlp);
    }

    private void setEff(String result) {
        rec.effResult = result;
        if (id.length() > 0) {
            Capa.setEffectiveness(this, id, result, rec.effDate);
            rec = Capa.get(this, id);   // a failed check reopens the record, so read it back
        }
        rebuild();
    }

    private void pickEffDate() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            public void onDateSet(DatePicker v, int y, int m, int d) {
                String ymd = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
                rec.effDate = ymd;
                if (id.length() > 0) Capa.setEffectiveness(CapaEditActivity.this, id, rec.effResult, ymd);
                rebuild();
            }
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void closeRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(this, 10);

        if ("closed".equals(rec.status)) {
            TextView reopen = action(Strings.t("l10n.capaeditactivity.d84b42d29"), false);
            reopen.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Capa.reopen(CapaEditActivity.this, id);
                    rec = Capa.get(CapaEditActivity.this, id);
                    rebuild();
                }
            });
            row.addView(reopen, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            body.addView(row, rlp);

            if (rec.closedAt != null && rec.closedAt.length() > 0) {
                TextView closedOn = Ui.text(this, Strings.t("l10n.capaeditactivity.ed87b7b20") + rec.closedAt, 10.5f, Theme.OK_INK, true);
                body.addView(closedOn, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            return;
        }

        TextView close = action(Strings.t("l10n.capaeditactivity.063881b8e"), true);
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { closeNow(); }
        });
        row.addView(close, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        body.addView(row, rlp);

        ArrayList<String> gaps = Capa.closureGaps(rec);
        if (!gaps.isEmpty()) {
            TextView why = Ui.text(this, Strings.t("l10n.capaeditactivity.ccd558562"), 10.5f, Theme.MUTED, true);
            LinearLayout.LayoutParams wlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wlp.topMargin = Ui.dp(this, 8);
            body.addView(why, wlp);
            for (String g : gaps) {
                TextView line = Ui.text(this, "• " + g, 11, Theme.MAJ_INK, false);
                body.addView(line, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
        } else {
            TextView ok = Ui.text(this, Strings.t("l10n.capaeditactivity.bf5264ba6"), 11, Theme.OK_INK, false);
            LinearLayout.LayoutParams okp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            okp.topMargin = Ui.dp(this, 8);
            body.addView(ok, okp);
        }
    }

    private void closeNow() {
        collect();
        if (id.length() == 0) {
            Toast.makeText(this, Strings.t("l10n.capaeditactivity.f7cbe8aa0"), Toast.LENGTH_LONG).show();
            return;
        }
        Capa.update(this, rec);
        ArrayList<String> gaps = Capa.close(this, id, Command.today());
        if (!gaps.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String g : gaps) sb.append("• ").append(g).append("\n");
            new AlertDialog.Builder(this).setTitle(Strings.t("l10n.capaeditactivity.934df2910")).setMessage(sb.toString().trim())
                    .setPositiveButton(Strings.t("l10n.capaeditactivity.11a3826e6"), null).show();
            return;
        }
        rec = Capa.get(this, id);
        rebuild();
        Toast.makeText(this, Strings.t("l10n.capaeditactivity.3468a0304"), Toast.LENGTH_SHORT).show();
    }

    private void historyBox() {
        section(Strings.t("l10n.capaeditactivity.082eaf202"), Strings.t("l10n.capaeditactivity.db08bff68"));
        for (int k = rec.log.length() - 1; k >= 0; k--) {
            org.json.JSONObject row = rec.log.optJSONObject(k);
            if (row == null) continue;
            String from = row.optString("from", "");
            String to = row.optString("to", "");
            long at = row.optLong("at", 0);
            String line = RecordUi.event(this,row,true);
            if (line.isEmpty()) line = from.length() == 0
                    ? Strings.t("l10n.capaeditactivity.7a48b72cd") + Capa.statusAr(to)
                    : Capa.statusAr(from) + " ← " + Capa.statusAr(to);
            TextView r = Ui.text(this, line + " · " + QualityLogActivity.stamp(at), 11, Theme.MUTED, false);
            LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = Ui.dp(this, 4);
            body.addView(r, rlp);
        }
        if (rec.audit.length() > 0) {
            TextView head = Ui.text(this, Strings.t("audit.title"), 10.5f, Theme.FAINT, true);
            LinearLayout.LayoutParams hlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hlp.topMargin = Ui.dp(this, 10);
            body.addView(head, hlp);
            for (int k = rec.audit.length() - 1; k >= 0; k--) {
                org.json.JSONObject row = rec.audit.optJSONObject(k);
                if (row == null) continue;
                TextView r = Ui.text(this, Audit.line(row) + " · " + QualityLogActivity.stamp(row.optLong("at", 0)),
                        11, Theme.MUTED, false);
                LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.topMargin = Ui.dp(this, 4);
                body.addView(r, rlp);
            }
            if (rec.auditDropped > 0) {
                body.addView(Ui.text(this, Strings.f("audit.dropped", Ui.number(rec.auditDropped)), 10, Theme.FAINT, false));
            }
        }
    }

    // ---- saving

    private LinearLayout saveButton() {
        TextView save = action(Strings.t("l10n.capaeditactivity.56ee6e0d2"), true);
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { save(); }
        });
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams wlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.topMargin = Ui.dp(this, 20);
        wrap.addView(save, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        wrap.setLayoutParams(wlp);
        return wrap;
    }

    private void save() {
        collect();
        if (rec.problem == null || rec.problem.trim().length() == 0) {
            Toast.makeText(this, Strings.t("l10n.capaeditactivity.26836b7c9"), Toast.LENGTH_LONG).show();
            return;
        }
        if (id.length() == 0) {
            Capa.Rec made = Capa.create(this, rec);
            id = made.id;
            Toast.makeText(this, Strings.t("l10n.capaeditactivity.fc8e71840") + made.id, Toast.LENGTH_SHORT).show();
        } else {
            Capa.update(this, rec);
            Toast.makeText(this, Strings.t("l10n.capaeditactivity.30fca362b"), Toast.LENGTH_SHORT).show();
        }
        rec = Capa.get(this, id);
        rebuild();
    }

    private void lock(View v) {
        if(v instanceof ViewGroup) {
            ViewGroup group=(ViewGroup)v;
            for(int i=0;i<group.getChildCount();i++) lock(group.getChildAt(i));
        }
        if(v instanceof EditText) v.setEnabled(false);
        if(v.isClickable()) v.setOnClickListener(null);
        if(v.isLongClickable()) v.setOnLongClickListener(null);
        v.setClickable(false);v.setLongClickable(false);
    }

    private void restore() {
        boolean ok=rec.deleted()?Capa.restore(this,id):Capa.unarchive(this,id);
        if(ok){RecordUi.notice(this,rec.deleted()?"record.restoreDone":"record.reopenDone");recreate();}
    }

    private void menu(View v) {
        android.widget.PopupMenu m=new android.widget.PopupMenu(this,v);
        if(!rec.active())m.getMenu().add(0,1,0,Strings.t(rec.deleted()?"record.restore":"record.reopen"));
        if(!rec.deleted())m.getMenu().add(0,2,0,Strings.t("record.delete"));
        m.setOnMenuItemClickListener(item->{
            if(item.getItemId()==1)restore();
            if(item.getItemId()==2)RecordUi.delete(this,id,rec.problem,()->{
                if(Capa.delete(this,id)){RecordUi.notice(this,"record.deleteDone");finish();}
            });
            return true;
        });m.show();
    }

    private LinearLayout archiveButton() {
        TextView arch = action(Strings.t("l10n.capaeditactivity.b42d1d08a"), false);
        arch.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new AlertDialog.Builder(CapaEditActivity.this)
                        .setTitle(Strings.t("l10n.capaeditactivity.bdc133905") + rec.id + Strings.t("l10n.capaeditactivity.d14862b0b"))
                        .setMessage(Strings.t("l10n.capaeditactivity.d0c1af6b1"))
                        .setPositiveButton(Strings.t("l10n.capaeditactivity.b42d1d08a"), new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int w) {
                                Capa.archive(CapaEditActivity.this, rec.id);
                                finish();
                            }
                        })
                        .setNegativeButton(Strings.t("l10n.capaeditactivity.e776b0209"), null)
                        .show();
            }
        });
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams wlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.topMargin = Ui.dp(this, 8);
        wrap.addView(arch, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        wrap.setLayoutParams(wlp);
        return wrap;
    }
}
