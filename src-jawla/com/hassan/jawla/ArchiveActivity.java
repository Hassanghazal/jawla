package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/** One closed session, opened as it was. Read-only: adding anything starts a new session. */
public class ArchiveActivity extends Activity {

    private String id;
    private JSONObject json;
    private State state;
    private ArrayList<Content.Area> areas;
    private LinearLayout root;
    private TextView titleView;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        id = getIntent() == null ? "" : getIntent().getStringExtra("id");
        json = Sessions.get(this, id);
        if (json == null) {
            Toast.makeText(this, Strings.t("l10n.archiveactivity.465583e20"), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        state = new State(this, json, true);
        areas = Site.apply(Content.areas(this), state);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        LinearLayout header = Ui.header(this, Strings.t("l10n.archiveactivity.69c86923c"), title(), meta(), new View.OnClickListener() {
            public void onClick(View v) {
                finish();
            }
        });
        page.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(Theme.BG);
        sc.setLayoutDirection(Theme.layoutDir());
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(Theme.layoutDir());
        int p = Ui.dp(this, 12);
        root.setPadding(p, Ui.dp(this, 12), p, Ui.dp(this, 24));
        sc.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(sc, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(Ui.constrain(this, page));
        build();
    }

    private String title() {
        Sessions.Info i = Sessions.info(this, id);
        if (i != null && i.named()) return i.name;
        return Ui.dayTime(state.session());
    }

    private String meta() {
        Sessions.Info i = Sessions.info(this, id);
        long end = i != null && i.end > 0 ? i.end : state.sessionEnd();
        return Strings.t("l10n.archiveactivity.9f89afc7a") + Ui.dayTime(state.session())
                + (end > 0 ? Strings.t("l10n.archiveactivity.ca3030d06") + Ui.dayTime(end) : "");
    }

    private void build() {
        root.removeAllViews();
        Model.Totals t = Model.totals(areas, state);
        Sessions.Snapshot snapshot = new Sessions.Snapshot(); snapshot.id=id; snapshot.json=json;
        ArrayList<Sessions.Part> parts = Sessions.parts(areas,snapshot);
        if (!parts.isEmpty()) {
            root.addView(Ui.text(this,Strings.t("design.sessionScope"),16,Theme.INK,true));
            root.addView(Ui.text(this,Strings.t("design.scopeRule"),11,Theme.MUTED,false));
            for (Sessions.Part part : parts) {
                String more = part.unknown ? Strings.f("design.scopeUnknown",Ui.number(part.checked))
                        : Strings.f(part.estimated ? "design.scopeEstimate" : "design.scopeExact",Ui.number(part.checked),Ui.number(part.total));
                TextView row = Ui.text(this,Ui.areaName(part.code,part.code) + " · " + more,12, Theme.MUTED,false);
                row.setPadding(0,Ui.dp(this,6),0,Ui.dp(this,7)); root.addView(row);
            }
        }

        ArrayList<Model.Row> rows = Model.recorded(areas, state);
        final ArrayList<Model.Row> finds = Model.findings(areas, state);

        // actions: rename, export
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setLayoutDirection(Theme.layoutDir());
        actions.setGravity(Gravity.CENTER_VERTICAL);

        TextView pdf = Ui.text(this, Strings.t("l10n.archiveactivity.872a9d1d0"), 12.5f, 0xFFFFFFFF, true);
        pdf.setGravity(Gravity.CENTER);
        pdf.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        pdf.setBackground(Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0));
        pdf.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                pdf();
            }
        });
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        plp.leftMargin = Ui.dp(this, 3);
        actions.addView(pdf, plp);

        TextView csv = Ui.text(this, "CSV", 12.5f, Theme.INK, true);
        csv.setGravity(Gravity.CENTER);
        csv.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        csv.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        csv.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                export(finds);
            }
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.leftMargin = Ui.dp(this, 3);
        actions.addView(csv, clp);

        TextView rename = Ui.text(this, Strings.t("l10n.archiveactivity.060ba0b0b"), 12.5f, Theme.INK, true);
        rename.setGravity(Gravity.CENTER);
        rename.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        rename.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        rename.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                rename();
            }
        });
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rlp.rightMargin = Ui.dp(this, 3);
        actions.addView(rename, rlp);
        root.addView(actions);

        // numbers
        LinearLayout nums = new LinearLayout(this);
        nums.setOrientation(LinearLayout.HORIZONTAL);
        nums.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(this, 14);
        nums.setLayoutParams(nlp);
        nums.addView(numBox(Strings.t("l10n.archiveactivity.b096134ed"), Ui.number(t.checked), Theme.ACCENT), boxLp(0));
        nums.addView(numBox("findings", Ui.number(t.finds), t.finds > 0 ? Theme.CRIT : Theme.MUTED), boxLp(1));
        nums.addView(numBox(Strings.t("l10n.archiveactivity.697612830"), Ui.number(t.covered), Theme.MUTED), boxLp(2));
        root.addView(nums);

        // severity mix
        LinearLayout sevRow = new LinearLayout(this);
        sevRow.setOrientation(LinearLayout.HORIZONTAL);
        sevRow.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams slp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(this, 8);
        sevRow.setLayoutParams(slp);
        int[] vals = {t.crit, t.maj, t.min, t.obs};
        String[] names = {Strings.t("l10n.archiveactivity.578fc664c"), Strings.t("l10n.archiveactivity.ee77c6c70"), Strings.t("l10n.archiveactivity.c78e43427"), Strings.t("l10n.archiveactivity.8fca520bb")};
        String[] keys = {"Critical", "Major", "Minor", "Observation"};
        for (int i = 0; i < 4; i++) {
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER);
            box.setPadding(0, Ui.dp(this, 9), 0, Ui.dp(this, 9));
            box.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
            TextView n = Ui.text(this, Ui.number(vals[i]), 18, vals[i] > 0 ? Ui.sevColor(keys[i]) : Theme.FAINT, true);
            n.setGravity(Gravity.CENTER);
            box.addView(n);
            TextView l = Ui.text(this, names[i], 10.5f, Theme.MUTED, false);
            l.setGravity(Gravity.CENTER);
            box.addView(l);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            blp.leftMargin = Ui.dp(this, 3);
            blp.rightMargin = Ui.dp(this, 3);
            sevRow.addView(box, blp);
        }
        root.addView(sevRow);

        if (rows.isEmpty()) {
            TextView e = Ui.text(this, Strings.t("l10n.archiveactivity.fe67caf39"), 13, Theme.MUTED, false);
            e.setPadding(0, Ui.dp(this, 18), 0, 0);
            root.addView(e);
        } else {
            TextView sh = Ui.text(this, Strings.t("l10n.archiveactivity.2f7faa6fd"), 10.5f, Theme.FAINT, true);
            LinearLayout.LayoutParams shlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            shlp.topMargin = Ui.dp(this, 18);
            shlp.bottomMargin = Ui.dp(this, 6);
            root.addView(sh, shlp);

            for (Content.Area a : areas) {
                if (a.error != null) continue;
                Model.AreaStat st = Model.areaStat(a, state);
                if (st.ok == 0 && st.finds == 0 && !st.done) continue;
                root.addView(areaRow(a, st));
            }

            TextView rh = Ui.text(this, Strings.t("l10n.archiveactivity.9b049177e"), 10.5f, Theme.FAINT, true);
            LinearLayout.LayoutParams rhlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rhlp.topMargin = Ui.dp(this, 18);
            rhlp.bottomMargin = Ui.dp(this, 6);
            root.addView(rh, rhlp);

            String last = null;
            for (Model.Row r : rows) {
                if (!r.areaCode.equals(last)) {
                    last = r.areaCode;
                    TextView g = Ui.text(this, Ui.areaName(r.areaCode, r.areaName), 10.5f, Theme.FAINT, true);
                    LinearLayout.LayoutParams glp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    glp.topMargin = Ui.dp(this, 12);
                    glp.bottomMargin = Ui.dp(this, 5);
                    root.addView(g, glp);
                }
                root.addView(rowCard(r));
            }
        }

    }

    private View areaRow(Content.Area a, Model.AreaStat st) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        row.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));

        TextView nm = Ui.text(this, Ui.areaName(a), 13.5f, Theme.INK, true);
        row.addView(nm, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (st.done) {
            TextView lk = Ui.text(this, Strings.t("l10n.archiveactivity.1e746a8b9"), 10, Theme.OK, true);
            lk.setPadding(Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 2));
            lk.setBackground(Ui.round(this, Theme.OK_SOFT, 8, 0xFFBFDCCB, 1));
            row.addView(lk);
        }

        TextView nums = Ui.text(this, Ui.number(st.ok) + Strings.t("l10n.archiveactivity.5b41fc65a") + Ui.number(st.total)
                + (st.finds > 0 ? " · " + Ui.number(st.finds) + " finding" : ""),
                11.5f, st.finds > 0 ? Theme.CRIT : Theme.MUTED, false);
        nums.setPadding(Ui.dp(this, 8), 0, 0, 0);
        row.addView(nums);

        LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = Ui.dp(this, 6);
        row.setLayoutParams(rlp);
        return row;
    }

    private View rowCard(Model.Row r) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        card.setPadding(Ui.dp(this, 11), Ui.dp(this, 10), Ui.dp(this, 11), Ui.dp(this, 10));
        card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));

        LinearLayout hr = new LinearLayout(this);
        hr.setOrientation(LinearLayout.HORIZONTAL);
        hr.setLayoutDirection(Theme.layoutDir());
        hr.setGravity(Gravity.CENTER_VERTICAL);

        String label = r.sev != null ? Ui.sevAr(r.sev) : Strings.t("l10n.archiveactivity.c6820967d");
        int col = r.sev != null ? Ui.sevColor(r.sev) : Theme.OK;
        TextView chip = Ui.text(this, label, 9.5f, 0xFFFFFFFF, true);
        chip.setPadding(Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 2));
        chip.setBackground(Ui.round(this, col, Theme.R_BADGE, 0, 0));
        hr.addView(chip);

        TextView idv = Ui.text(this, r.id, 9.5f, Theme.FAINT, true);
        idv.setPadding(Ui.dp(this, 8), 0, 0, 0);
        hr.addView(idv);

        TextView when = Ui.text(this, Ui.clock(r.at), 9.5f, Theme.FAINT, false);
        when.setGravity(Gravity.END);
        hr.addView(when, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(hr);

        TextView t = Ui.text(this, r.text, 12.5f, Theme.INK, r.sev != null);
        if (r.sev != null) t.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(this, 6);
        card.addView(t, tlp);

        if (r.note != null && r.note.length() > 0) {
            TextView n = Ui.text(this, r.note, 12, Theme.MUTED, false);
            n.setLineSpacing(Ui.dp(this, 3), 1f);
            LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = Ui.dp(this, 5);
            card.addView(n, nlp);
        }

        String photo = state.photo(r.areaCode, r.id);
        if (photo.length() > 0) {
            File f = state.photoFile(photo);
            if (f.exists() && f.length() > 0) {
                Bitmap bm = null;
                try {
                    BitmapFactory.Options o = new BitmapFactory.Options();
                    o.inSampleSize = 4;
                    bm = BitmapFactory.decodeFile(f.getAbsolutePath(), o);
                } catch (Throwable th) {
                }
                if (bm != null) {
                    ImageView iv = new ImageView(this);
                    iv.setImageBitmap(bm);
                    iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    LinearLayout.LayoutParams ilp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 150));
                    ilp.topMargin = Ui.dp(this, 8);
                    card.addView(iv, ilp);
                }
            } else {
                TextView miss = Ui.text(this, Strings.t("l10n.archiveactivity.d664e68d0"), 10.5f, Theme.FAINT, false);
                LinearLayout.LayoutParams mlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                mlp.topMargin = Ui.dp(this, 6);
                card.addView(miss, mlp);
            }
        }

        LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Ui.dp(this, 7);
        card.setLayoutParams(clp);
        return card;
    }

    private LinearLayout numBox(String label, String value, int color) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
        box.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
        TextView v = Ui.text(this, value, 17, color, true);
        v.setGravity(Gravity.CENTER);
        box.addView(v);
        TextView l = Ui.text(this, label, 10.5f, Theme.MUTED, false);
        l.setGravity(Gravity.CENTER);
        box.addView(l);
        return box;
    }

    private LinearLayout.LayoutParams boxLp(int i) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = Ui.dp(this, 3);
        lp.rightMargin = Ui.dp(this, 3);
        return lp;
    }

    private void rename() {
        final EditText in = new EditText(this);
        in.setText(Sessions.info(this, id) == null ? "" : Sessions.info(this, id).name);
        in.setHint(Strings.t("l10n.archiveactivity.498021ac4"));
        in.setTextSize(15);
        in.setGravity(Gravity.RIGHT);
        in.setLayoutDirection(Theme.layoutDir());
        in.setTextDirection(Theme.textDir());
        in.setInputType(InputType.TYPE_CLASS_TEXT);
        int p = Ui.dp(this, 16);
        in.setPadding(p, Ui.dp(this, 10), p, Ui.dp(this, 10));

        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.archiveactivity.498021ac4"))
                .setMessage(Strings.t("l10n.archiveactivity.7bad0215f"))
                .setView(in)
                .setPositiveButton(Strings.t("l10n.archiveactivity.56ee6e0d2"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        Sessions.setName(ArchiveActivity.this, id, in.getText().toString());
                        recreate();
                    }
                })
                .setNegativeButton(Strings.t("l10n.archiveactivity.e776b0209"), null)
                .setNeutralButton(Strings.t("l10n.archiveactivity.fe56b735b"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        Sessions.setName(ArchiveActivity.this, id, "");
                        recreate();
                    }
                })
                .show();
    }

    /** The same report as the live session, drawn from the closed record. */
    private void pdf() {
        Model.Totals t = Model.totals(areas, state);
        ArrayList<String> areaLines = new ArrayList<String>();
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            Model.AreaStat st = Model.areaStat(a, state);
            if (st.ok == 0 && st.finds == 0) continue;
            areaLines.add(a.name + " · " + Ui.number(st.ok) + Strings.t("l10n.archiveactivity.5b41fc65a") + Ui.number(st.total)
                    + (st.finds > 0 ? " · " + Ui.number(st.finds) + " finding" : ""));
        }
        Sessions.Info i = Sessions.info(this, id);
        Report.Meta m = Report.meta(i != null && i.named() ? i.name : Report.dayTime(state.session(), state.reportEnglish()), state.session(), i == null ? state.sessionEnd() : i.end,
                t, t.totalItems, state.reportEnglish());
        PdfReport.share(this, "jawla-report-" + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date()) + ".pdf",
                Strings.t("l10n.archiveactivity.e54c0f6f0"), m, areaLines, Model.findings(areas, state),
                Model.naRows(areas, state), state);
    }

    private void export(ArrayList<Model.Row> finds) {
        String body = Model.csvFindings(finds, !Strings.en(), Strings.en());
        if (finds.isEmpty()) {
            Toast.makeText(this, Strings.t("l10n.archiveactivity.a3668c03f"), Toast.LENGTH_SHORT).show();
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
        i.putExtra(Intent.EXTRA_SUBJECT, Strings.t("l10n.archiveactivity.a6e7906ce") + title());
        if (body.length() < 180000) i.putExtra(Intent.EXTRA_TEXT, body);
        if (uri != null) {
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.setClipData(ClipData.newUri(getContentResolver(), name, uri));
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        try {
            startActivity(Intent.createChooser(i, Strings.t("l10n.archiveactivity.17ba23139")));
        } catch (Throwable t) {
            Toast.makeText(this, Strings.t("l10n.archiveactivity.76d8e31c5"), Toast.LENGTH_LONG).show();
        }
    }
}
