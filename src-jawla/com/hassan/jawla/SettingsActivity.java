package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

/** Comfort: text size and night mode, both remembered. */
public class SettingsActivity extends Activity {

    private LinearLayout sizeRow;
    private LinearLayout densityRow;
    private TextView nightBox;
    private TextView preview;
    private TextView practiceBox, mineNote, reportAr, reportEn;
    private TextView photoLine, cleanupBtn, remBox, remNote;
    private static final int REQ_NOTIF = 93;
    private TextView[] thrChips;
    private EditText inspField, siteField;
    private State state;
    private int practiceCount;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        state = new State(this);
        practiceCount = Site.practiceCount(Content.areas(this));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        LinearLayout header = Ui.header(this, Strings.t("settings.back"), Strings.t("settings.title"), Strings.t("settings.local"), new View.OnClickListener() {
            public void onClick(View v) {
                finish();
            }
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

        root.addView(Ui.text(this, Strings.t("settings.size"), 10.5f, Theme.MUTED, true));
        sizeRow = new LinearLayout(this);
        sizeRow.setOrientation(LinearLayout.HORIZONTAL);
        sizeRow.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams srlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srlp.topMargin = Ui.dp(this, 8);
        root.addView(sizeRow, srlp);

        final float[] sizes = {0.9f, 1f, 1.15f, 1.3f};
        final String[] labels = {Strings.t("settings.size.small"), Strings.t("settings.size.default"), Strings.t("settings.size.large"), Strings.t("settings.size.largest")};
        for (int i = 0; i < sizes.length; i++) {
            final float v = sizes[i];
            TextView t = Ui.text(this, labels[i], 12.5f, Theme.INK, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
            t.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    Theme.setScale(SettingsActivity.this, v);
                    recreate();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.leftMargin = Ui.dp(this, 3);
            lp.rightMargin = Ui.dp(this, 3);
            sizeRow.addView(t, lp);
        }

        preview = Ui.text(this, Strings.t("settings.preview"),
                13, Theme.INK, false);
        LinearLayout.LayoutParams plp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.topMargin = Ui.dp(this, 12);
        root.addView(preview, plp);

        TextView dl = Ui.text(this, Strings.t("settings.density"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams dllp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dllp.topMargin = Ui.dp(this, 22);
        root.addView(dl, dllp);

        densityRow = new LinearLayout(this);
        densityRow.setOrientation(LinearLayout.HORIZONTAL);
        densityRow.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams drlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        drlp.topMargin = Ui.dp(this, 8);
        root.addView(densityRow, drlp);

        final int[] dirs = {Theme.A, Theme.B};
        final String[] dirLabels = {Strings.t("settings.density.comfort"), Strings.t("settings.density.compact")};
        for (int i = 0; i < dirs.length; i++) {
            final int v = dirs[i];
            TextView t = Ui.text(this, dirLabels[i], 12.5f, Theme.INK, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
            t.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    Theme.setDir(SettingsActivity.this, v);
                    recreate();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.leftMargin = Ui.dp(this, 3);
            lp.rightMargin = Ui.dp(this, 3);
            densityRow.addView(t, lp);
        }

        TextView nl = Ui.text(this, Strings.t("settings.night"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams nllp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nllp.topMargin = Ui.dp(this, 22);
        root.addView(nl, nllp);

        nightBox = Ui.text(this, "", 13, Theme.INK, true);
        nightBox.setGravity(Gravity.CENTER);
        nightBox.setPadding(0, Ui.dp(this, 15), 0, Ui.dp(this, 15));
        nightBox.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Theme.setNight(SettingsActivity.this, !Theme.night);
                recreate();
            }
        });
        LinearLayout.LayoutParams blp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = Ui.dp(this, 8);
        root.addView(nightBox, blp);

        // The app language and direction are independent of the PDF language.
        TextView al = Ui.text(this, Strings.t("settings.language"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams allp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        allp.topMargin = Ui.dp(this, 22);
        root.addView(al, allp);

        LinearLayout appRow = new LinearLayout(this);
        appRow.setOrientation(LinearLayout.VERTICAL);
        appRow.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams arlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        arlp.topMargin = Ui.dp(this, 8);
        root.addView(appRow, arlp);

        String[] codes = {Theme.AR, Theme.EN, Theme.MIXED};
        String[] labelsMode = {Strings.t("settings.mode.ar"), Strings.t("settings.mode.en"), Strings.t("settings.mode.mixed")};
        for (int i = 0; i < codes.length; i++) {
            final String code = codes[i];
            boolean on = code.equals(Theme.lang);
            TextView seg = Ui.text(this, labelsMode[i],
                    12.5f, on ? Theme.HERO_BG : Theme.INK, true);
            seg.setGravity(Gravity.CENTER);
            seg.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
            seg.setBackground(Ui.round(this, on ? Theme.HERO_FILL : Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
            seg.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (code.equals(Theme.lang)) return;
                    Theme.setLang(SettingsActivity.this, code);
                    recreate();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.leftMargin = Ui.dp(this, 3);
            lp.rightMargin = Ui.dp(this, 3);
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.weight = 0;
            lp.topMargin = Ui.dp(this, 5);
            seg.setMinHeight(Ui.dp(this, Theme.TOUCH));
            appRow.addView(seg, lp);
        }
        TextView appNote = Ui.text(this, Strings.f("settings.translated", Ui.number(Content.translatedCount(this)),
                Ui.number(Content.totalItems(this))), 10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams anlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        anlp.topMargin = Ui.dp(this, 7);
        root.addView(appNote, anlp);

        TextView reml = Ui.text(this, Strings.t("rem.switch"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams remllp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        remllp.topMargin = Ui.dp(this, 22);
        root.addView(reml, remllp);
        remBox = Ui.text(this, "", 13, Theme.INK, true);
        remBox.setGravity(Gravity.CENTER);
        remBox.setMinHeight(Ui.dp(this, Theme.TOUCH));
        remBox.setOnClickListener(v -> toggleReminder());
        LinearLayout.LayoutParams remblp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        remblp.topMargin = Ui.dp(this, 8);
        root.addView(remBox, remblp);
        remNote = Ui.text(this, Strings.t("rem.switchNote"), 10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams remnlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        remnlp.topMargin = Ui.dp(this, 6);
        root.addView(remNote, remnlp);

        TextView rl = Ui.text(this, Strings.t("settings.report"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams rllp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rllp.topMargin = Ui.dp(this, 22);
        root.addView(rl, rllp);

        LinearLayout langRow = new LinearLayout(this);
        langRow.setOrientation(LinearLayout.HORIZONTAL);
        langRow.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams lrlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lrlp.topMargin = Ui.dp(this, 8);
        root.addView(langRow, lrlp);

        reportAr = Ui.text(this, Strings.t("settings.arabic"), 12.5f, Theme.INK, true);
        reportEn = Ui.text(this, Strings.t("settings.english"), 12.5f, Theme.INK, true);
        TextView[] langs = {reportAr, reportEn};
        for (int i = 0; i < langs.length; i++) {
            final boolean en = i == 1;
            langs[i].setGravity(Gravity.CENTER);
            langs[i].setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
            langs[i].setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    state.setReportEnglish(en);
                    paint();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.leftMargin = Ui.dp(this, 3);
            lp.rightMargin = Ui.dp(this, 3);
            langRow.addView(langs[i], lp);
        }
        TextView langNote = Ui.text(this, Strings.t("settings.report.note"),
                10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams lnlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lnlp.topMargin = Ui.dp(this, 7);
        root.addView(langNote, lnlp);

        TextView spl = Ui.text(this, Strings.t("settings.profile"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams splp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        splp.topMargin = Ui.dp(this, 22);
        root.addView(spl, splp);

        practiceBox = Ui.text(this, "", 13, Theme.INK, true);
        practiceBox.setGravity(Gravity.CENTER);
        practiceBox.setPadding(0, Ui.dp(this, 15), 0, Ui.dp(this, 15));
        practiceBox.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                state.setSiteHidden(!state.siteHidden());
                paint();
            }
        });
        LinearLayout.LayoutParams pblp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pblp.topMargin = Ui.dp(this, 8);
        root.addView(practiceBox, pblp);

        mineNote = Ui.text(this, "", 10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams mnlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mnlp.topMargin = Ui.dp(this, 7);
        root.addView(mineNote, mnlp);

        TextView rlh = Ui.text(this, Strings.t("settings.governance"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams rlhlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlhlp.topMargin = Ui.dp(this, 22);
        root.addView(rlh, rlhlp);

        TextView rln = Ui.text(this, Strings.t("settings.names.note"),
                10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams rlnlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlnlp.topMargin = Ui.dp(this, 6);
        root.addView(rln, rlnlp);

        inspField = field(Strings.t("settings.inspector"), state.inspector());
        LinearLayout.LayoutParams iflp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        iflp.topMargin = Ui.dp(this, 8);
        root.addView(inspField, iflp);

        siteField = field(Strings.t("settings.site"), state.siteName());
        LinearLayout.LayoutParams sflp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sflp.topMargin = Ui.dp(this, 6);
        root.addView(siteField, sflp);

        TextView thl = Ui.text(this, Strings.t("settings.naLimit"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams thllp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        thllp.topMargin = Ui.dp(this, 16);
        root.addView(thl, thllp);

        TextView thn = Ui.text(this, Strings.t("settings.threshold.note"),
                10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams thnlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        thnlp.topMargin = Ui.dp(this, 6);
        root.addView(thn, thnlp);

        LinearLayout thrRow = new LinearLayout(this);
        thrRow.setOrientation(LinearLayout.HORIZONTAL);
        thrRow.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams thrlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        thrlp.topMargin = Ui.dp(this, 8);
        root.addView(thrRow, thrlp);
        final int[] thrs = {0, 10, 20, 30, 50};
        String[] thrLabels = {Strings.t("settings.off"), Strings.t("settings.thr10"), Strings.t("settings.thr20"), Strings.t("settings.thr30"), Strings.t("settings.thr50")};
        thrChips = new TextView[thrs.length];
        for (int i = 0; i < thrs.length; i++) {
            final int v = thrs[i];
            TextView t = Ui.text(this, thrLabels[i], 12, Theme.INK, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    state.setNaThreshold(v);
                    paint();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.leftMargin = Ui.dp(this, 3);
            lp.rightMargin = Ui.dp(this, 3);
            thrRow.addView(t, lp);
            thrChips[i] = t;
        }

        TextView phl = Ui.text(this, Strings.t("settings.photos"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams phllp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        phllp.topMargin = Ui.dp(this, 18);
        root.addView(phl, phllp);

        photoLine = Ui.text(this, "", 11, Theme.INK, false);
        LinearLayout.LayoutParams phllp2 = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        phllp2.topMargin = Ui.dp(this, 6);
        root.addView(photoLine, phllp2);

        cleanupBtn = Ui.text(this, Strings.t("settings.photos.delete"), 12.5f, Theme.INK, true);
        cleanupBtn.setGravity(Gravity.CENTER);
        cleanupBtn.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        cleanupBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                cleanup();
            }
        });
        LinearLayout.LayoutParams cblp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cblp.topMargin = Ui.dp(this, 8);
        root.addView(cleanupBtn, cblp);

        TextView phNote = Ui.text(this, Strings.t("settings.cleanup.note"), 10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams pnlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pnlp.topMargin = Ui.dp(this, 6);
        root.addView(phNote, pnlp);

        LinearLayout.LayoutParams aboutLp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        aboutLp.topMargin = Ui.dp(this, 16);
        root.addView(VisualUi.actionRow(this,R.drawable.ic_nav_settings,3,Strings.t("design.about"),"",v ->
                new android.app.AlertDialog.Builder(this).setTitle(Strings.t("design.about"))
                        .setMessage(Strings.f("ui.build",getString(R.string.build_tag_short)))
                        .setPositiveButton(Strings.t("design.back"),null).show()),aboutLp);

        Nav.attach(this, page, "nav.settings");
        setContentView(Ui.constrain(this, page));
        paint();
    }

    private EditText field(String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value == null ? "" : value);
        e.setTextSize(13);
        e.setSingleLine(true);
        e.setLayoutDirection(Theme.layoutDir());
        e.setTextDirection(Theme.rtl() ? View.TEXT_DIRECTION_FIRST_STRONG_RTL : View.TEXT_DIRECTION_FIRST_STRONG_LTR);
        e.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        e.setTextColor(Theme.INK);
        e.setHintTextColor(Theme.FAINT);
        e.setPadding(Ui.dp(this, 12), Ui.dp(this, 9), Ui.dp(this, 12), Ui.dp(this, 9));
        e.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, Theme.BORDER ? 1 : 0));
        return e;
    }

    /** The names are saved as he types away from the field, and again when the screen pauses. */
    private void saveNames() {
        if (inspField != null) state.setInspector(inspField.getText().toString());
        if (siteField != null) state.setSiteName(siteField.getText().toString());
    }

    @Override
    protected void onPause() {
        saveNames();
        super.onPause();
    }

    /** A size in the words a phone screen can hold: KB under a megabyte, then one decimal. */
    private String size(long bytes) {
        if (bytes < 1024) return Strings.f("settings.bytes", Ui.number((int) bytes));
        if (bytes < 1024 * 1024) return Strings.f("settings.kb", Ui.number((int) (bytes / 1024)));
        long tenths = Math.round(bytes / (1024.0 * 1024.0) * 10);
        return Strings.f("settings.mb", Ui.number((int) (tenths / 10)), Ui.number((int) (tenths % 10)));
    }

    /** Counts first, then the delete: he sees how many and how much before anything goes. */
    private void cleanup() {
        ArrayList<Content.Area> areas = Site.apply(Content.areas(this), state);
        long[] o = Photos.orphans(this, state, areas);
        if (o[0] == 0) {
            Toast.makeText(this, Strings.t("settings.photos.none"), Toast.LENGTH_LONG).show();
            return;
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(Strings.t("settings.photos.confirm"))
                .setMessage(Strings.f("settings.cleanup.count", Ui.number((int) o[0]), size(o[1]), Ui.number((int) o[2])))
                .setPositiveButton(Strings.t("settings.delete"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        long[] r = Photos.cleanup(SettingsActivity.this, state,
                                Site.apply(Content.areas(SettingsActivity.this), state));
                        Toast.makeText(SettingsActivity.this, Strings.f("settings.cleanup.done", Ui.number((int) r[0]), size(r[1])), Toast.LENGTH_LONG).show();
                        paintPhotos();
                    }
                })
                .setNegativeButton(Strings.t("settings.cancel"), null)
                .create();
        if (dialog.getWindow() != null) dialog.getWindow().getDecorView().setLayoutDirection(Theme.layoutDir());
        dialog.show();
    }

    private void paintPhotos() {
        long[] u = Photos.usage(this);
        long[] o = Photos.orphans(this, state, Site.apply(Content.areas(this), state));
        photoLine.setText(Strings.f("settings.photo.count", Ui.number((int) u[0]), size(u[1]), Ui.number((int) o[0]), size(o[1]), Ui.number((int) o[2])));
        boolean any = o[0] > 0;
        cleanupBtn.setTextColor(any ? Theme.INK : Theme.FAINT);
        cleanupBtn.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
    }

    private void paint() {
        paintReminder();
        for (int i = 0; i < sizeRow.getChildCount(); i++) {
            TextView t = (TextView) sizeRow.getChildAt(i);
            float[] sizes = {0.9f, 1f, 1.15f, 1.3f};
            boolean on = Math.abs(sizes[i] - Theme.scale) < 0.01f;
            t.setTextColor(on ? 0xFFFFFFFF : Theme.INK);
            t.setBackground(Ui.round(this, on ? Theme.ACCENT : Theme.CARD, Theme.R_BTN,
                    on ? 0 : Theme.LINE, on ? 0 : 1));
        }
        for (int i = 0; i < densityRow.getChildCount(); i++) {
            TextView t = (TextView) densityRow.getChildAt(i);
            int[] dirs = {Theme.A, Theme.B};
            boolean on = dirs[i] == Theme.dir;
            t.setTextColor(on ? 0xFFFFFFFF : Theme.INK);
            t.setBackground(Ui.round(this, on ? Theme.ACCENT : Theme.CARD, Theme.R_BTN,
                    on ? 0 : Theme.LINE, on ? 0 : 1));
        }
        nightBox.setText(Theme.night ? Strings.t("settings.night.on") : Strings.t("settings.night.off"));
        nightBox.setTextColor(Theme.night ? 0xFFFFFFFF : Theme.INK);
        nightBox.setBackground(Ui.round(this, Theme.night ? Theme.ACCENT : Theme.CARD, Theme.R_BTN,
                Theme.night ? 0 : Theme.LINE, Theme.night ? 0 : 1));

        boolean en = state.reportEnglish();
        reportAr.setTextColor(en ? Theme.INK : 0xFFFFFFFF);
        reportAr.setBackground(Ui.round(this, en ? Theme.CARD : Theme.ACCENT, Theme.R_BTN,
                en ? Theme.LINE : 0, en ? 1 : 0));
        reportEn.setTextColor(en ? 0xFFFFFFFF : Theme.INK);
        reportEn.setBackground(Ui.round(this, en ? Theme.ACCENT : Theme.CARD, Theme.R_BTN,
                en ? 0 : Theme.LINE, en ? 0 : 1));

        boolean hidden = state.siteHidden();
        practiceBox.setText(hidden
                ? Strings.t("settings.practice.hidden")
                : Strings.t("settings.practice.visible"));
        practiceBox.setTextColor(hidden ? 0xFFFFFFFF : Theme.INK);
        practiceBox.setBackground(Ui.round(this, hidden ? Theme.ACCENT : Theme.CARD, Theme.R_BTN,
                hidden ? 0 : Theme.LINE, hidden ? 0 : 1));
        int thr = state.naThreshold();
        int[] thrs = {0, 10, 20, 30, 50};
        for (int i = 0; i < thrs.length; i++) {
            boolean on = thrs[i] == thr;
            thrChips[i].setTextColor(on ? 0xFFFFFFFF : Theme.INK);
            thrChips[i].setBackground(Ui.round(this, on ? Theme.ACCENT : Theme.CARD, Theme.R_BTN,
                    on ? 0 : Theme.LINE, on ? 0 : 1));
        }
        paintPhotos();
        int mine = state.customCount();
        mineNote.setText(Strings.f("settings.practice.count", Ui.number(practiceCount), Ui.number(mine), mine == 0 ? Strings.t("settings.practice.add") : Strings.t("settings.practice.keep")));
    }
    private void paintReminder() {
        if (remBox == null) return;
        boolean on = Reminders.on(this);
        String time = Ui.number(Reminders.hour(this)) + Strings.t("settings.clock");
        remBox.setText(on ? Strings.f("rem.on", time) : Strings.t("rem.off"));
        remBox.setBackground(Ui.round(this, on ? Theme.OK_SOFT : Theme.CARD, Theme.R_BTN,
                on ? Theme.OK : Theme.LINE, 1));
    }

    private void toggleReminder() {
        if (!Reminders.on(this)) {
            if (!Reminders.allowed(this) && android.os.Build.VERSION.SDK_INT >= 33) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, REQ_NOTIF);
                return;
            }
            Reminders.set(this, true);
            Toast.makeText(this, Strings.f("rem.on", Ui.number(Reminders.hour(this)) + Strings.t("settings.clock")),
                    Toast.LENGTH_SHORT).show();
            paintReminder();
            return;
        }
        Reminders.set(this, false);
        paintReminder();
    }

    @Override
    public void onRequestPermissionsResult(int req, String[] perms, int[] granted) {
        super.onRequestPermissionsResult(req, perms, granted);
        if (req != REQ_NOTIF) return;
        if (granted.length > 0 && granted[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            Reminders.set(this, true);
            paintReminder();
        } else {
            Toast.makeText(this, Strings.t("rem.denied"), Toast.LENGTH_LONG).show();
            paintReminder();
        }
    }

}
