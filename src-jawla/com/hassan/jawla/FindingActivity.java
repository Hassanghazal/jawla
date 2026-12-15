package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.provider.MediaStore;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;

public class FindingActivity extends Activity {

    private static final String[] SEVS = {"Critical", "Major", "Minor", "Observation"};
    private static final int REQ_PHOTO = 71;

    private State state;
    private String code, id;
    private String sev, openedSev, openedText;
    private boolean suppressPauseSave;
    private EditText note;
    /** «جارٍ الحفظ…» then «تم الحفظ», so he can see the text is on disk without leaving the screen. */
    private TextView saveState;
    private final Handler saver = new Handler(Looper.getMainLooper());
    private final Runnable saveNow = new Runnable() {
        public void run() {
            if (note == null) return;
            String typed = note.getText().toString().trim();
            if (typed.length() == 0) return;
            state.saveDraft(code, id, typed);
            state.pushDraftVersion(code, id, typed);
            paintSaveState();
        }
    };
    private TextView[] chips = new TextView[4];
    private LinearLayout photoBox;
    private String pendingPhoto;
    /** Updated in place when N/A changes, so nothing he typed is thrown away by a rebuild. */
    private TextView naBox, follow, del, rep;
    private LinearLayout root, voiceBox;
    private TextView voiceMain, voicePlay, voiceDelete, voiceMeta;
    private String recName = "";
    private long recStart;
    private final Handler ticker = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        public void run() {
            if (voiceMain == null || recName.length() == 0) return;
            paintVoice();
            ticker.postDelayed(this, 500);
        }
    };
    private static final int REQ_MIC = 72;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    private void showKpiRecord(String archived) {
        boolean history = archived != null && !archived.isEmpty();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);
        page.addView(Ui.header(this, Strings.t("l10n.findingactivity.e776b0209"),
                Strings.t(history ? "kpi.archive" : "kpi.detail"), id, v -> finish()));
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(Theme.layoutDir());
        int p = Ui.dp(this, 14);
        root.setPadding(p,p,p,p);
        scroll.addView(root);
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1f));
        setContentView(Ui.constrain(this,page));
        Model.Row row = null;
        Content.Item item = null;
        if (history) {
            Sessions.Snapshot sn = new Sessions.Snapshot();
            sn.id = archived;
            sn.json = Sessions.get(this, archived);
            Sessions.Info info = Sessions.info(this, archived);
            if (info != null) { sn.name = info.name; sn.start = info.start; }
            row = Model.archiveFinding(sn, code, id);
        } else {
            Content.Area area = getIntent().getBooleanExtra("catalogue_ref",false)
                    ? Content.byCode(this,code) : Site.byCode(Site.apply(Content.areas(this), state), code);
            if (area != null) {
                for (Content.Item i : area.items) if (id.equals(i.id)) { item = i; break; }
                for (Model.Row got : Model.metricRows(area, state, true)) if (id.equals(got.id)) { row = got; break; }
            }
        }
        if (row == null) {
            root.addView(Ui.text(this, Strings.t(history ? "kpi.archive.missing" : "kpi.empty.coverage"), 13, Theme.MUTED, false));
            return;
        }
        if (history) root.addView(Ui.text(this, row.sessionTitle, 13, Theme.MUTED, true));
        root.addView(Ui.text(this, Ui.areaName(row.areaCode, row.areaName), 13, Theme.MUTED, true));
        root.addView(Ui.text(this, row.itemText(), 17, Theme.INK, true));
        String disposition = row.na ? Strings.t("ui.na") : row.ok ? Strings.t("kpi.passed")
                : row.sev == null ? Strings.t("kpi.unchecked") : Ui.sevAr(row.sev);
        root.addView(Ui.text(this, disposition, 13, Theme.INK, true));
        if (item != null) {
            root.addView(Ui.text(this, Strings.t("l10n.areaactivity.d0218396e") + item.displayGood(), 13, Theme.MUTED, false));
            Ui.translationContext(this,root,item,true);
            root.addView(Ui.text(this, item.ref, 12, Theme.MUTED, false));
        }
        if (history && row.text.equals(row.id)) root.addView(Ui.text(this, Strings.t("kpi.archive.legacy"), 12, Theme.MUTED, false));
        if (row.sev != null) root.addView(Ui.text(this, FindingsActivity.statusAr(row.status), 12, Theme.MUTED, true));
        if (!row.note.isEmpty()) root.addView(Ui.text(this, row.note, 13, Theme.INK, false));
        if (!row.naReason.isEmpty()) root.addView(Ui.text(this, row.naReason, 13, Theme.INK, false));
        if (!row.owner.isEmpty() || !row.due.isEmpty()) root.addView(Ui.text(this,
                Strings.t("l10n.findingsactivity.8c28244c6") + row.owner + Strings.t("l10n.findingsactivity.6c2622a7a") + row.due,
                12, Theme.MUTED, false));
        if (history) {
            TextView jump = Ui.text(this, Strings.t("kpi.openArchive"), 13, Theme.ACCENT, true);
            jump.setMinHeight(Ui.dp(this,Theme.TOUCH));
            jump.setOnClickListener(v -> startActivity(new Intent(this, ArchiveActivity.class).putExtra("id", archived)));
            root.addView(jump);
        }
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        state = new State(this);
        code = getIntent().getStringExtra("code");
        id = getIntent().getStringExtra("id");
        String archived = getIntent().getStringExtra("archive_session");
        String route = getIntent().getStringExtra(Command.DRILL);
        if ((archived != null && !archived.isEmpty()) || "coverage".equals(route) || "compliance".equals(route)) {
            showKpiRecord(archived);
            return;
        }
        Content.Area area = Site.byCode(Site.apply(Content.areas(this), state), code);
        Content.Item item = null;
        if (area != null) {
            for (Content.Item it : area.items) if (it.id.equals(id)) item = it;
        }
        sev = state.findingSev(code, id);
        if (sev == null) sev = item == null ? "Major" : item.sev;
        boolean known = false;
        for (String s : SEVS) if (s.equals(sev)) known = true;
        if (!known) sev = "Major";

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        // ---- dark bar: cancel / title / save ----
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setLayoutDirection(Theme.layoutDir());
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(Theme.HEAD);
        bar.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));

        TextView cancel = Ui.text(this, Strings.t("l10n.findingactivity.e776b0209"), 12.5f, Theme.HEAD_SUB, false);
        cancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        bar.addView(cancel);

        TextView title = Ui.text(this, "finding", 16, Theme.HEAD_INK, true);
        title.setGravity(Gravity.CENTER);
        bar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView save = Ui.text(this, Strings.t("l10n.findingactivity.56ee6e0d2"), 12.5f, Theme.HEAD_INK, true);
        save.setPadding(Ui.dp(this, 12), Ui.dp(this, 6), Ui.dp(this, 12), Ui.dp(this, 6));
        save.setBackground(Ui.round(this, 0, 6, Theme.HEAD_LINE, 1));
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                suppressPauseSave = true;
                String typed = note.getText().toString().trim();
                if (state.naReason(code, id) != null) {
                    // the item is not applicable: keep that, and keep what he wrote as a draft
                    state.saveDraft(code, id, typed);
                } else {
                    if (!state.updateFinding(code,id,sev,typed)) state.setFinding(code, id, sev, typed);
                    state.clearDraft(code, id);
                }
                finish();
            }
        });
        bar.addView(save);
        page.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(Theme.BG);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(Theme.layoutDir());
        int p = Ui.dp(this, 14);
        root.setPadding(p, Ui.dp(this, 14), p, Ui.dp(this, 24));
        sc.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(sc, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView meta = Ui.text(this, code + " · " + id, 10, Theme.FAINT, true);
        root.addView(meta);

        if (item != null) {
            TextView t = Ui.text(this, item.displayText(), 17, Theme.INK, true);
            LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = Ui.dp(this, 6);
            root.addView(t, tlp);

            LinearLayout goodBox = new LinearLayout(this);
            goodBox.setOrientation(LinearLayout.VERTICAL);
            goodBox.setLayoutDirection(Theme.layoutDir());
            goodBox.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
            goodBox.setBackground(Ui.round(this, Theme.CARD, 6, Theme.LINE, 1));
            goodBox.addView(Ui.text(this, Strings.t("l10n.findingactivity.ca8493126"), 10, Theme.MUTED, true));
            goodBox.addView(Ui.text(this, item.displayGood(), 13, Theme.MUTED, false));
            LinearLayout.LayoutParams gb = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            gb.topMargin = Ui.dp(this, 12);
            root.addView(goodBox, gb);
            Ui.translationContext(this, root, item, true);

            if (item.ref.length() > 0) {
                TextView r = Ui.text(this, item.ref + (item.refSuggested ? Strings.t("l10n.findingactivity.70b71936f") : ""), 10, Theme.FAINT, false);
                LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.topMargin = Ui.dp(this, 8);
                root.addView(r, rlp);
            }
        }

        // ---- the problem came back? the last finding on this same item in a closed session ----
        Sessions.Prev prev = Sessions.previous(this, code, id);
        if (prev != null) {
            LinearLayout again = new LinearLayout(this);
            again.setOrientation(LinearLayout.VERTICAL);
            again.setLayoutDirection(Theme.layoutDir());
            again.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
            again.setBackground(Ui.round(this, Theme.CARD, 6, Ui.sevColor(prev.sev), 1));
            again.addView(Ui.text(this, Strings.t("l10n.findingactivity.57f2f819e"), 10, Ui.sevColor(prev.sev), true));
            again.addView(Ui.text(this, prev.sessionName + " · " + Ui.dayTime(prev.at) + " · " + Ui.sevAr(prev.sev),
                    11.5f, Theme.MUTED, false));
            if (prev.note.length() > 0) {
                TextView pn = Ui.text(this, prev.note, 12, Theme.INK, false);
                LinearLayout.LayoutParams pnlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                pnlp.topMargin = Ui.dp(this, 5);
                again.addView(pn, pnlp);
            }
            LinearLayout.LayoutParams aglp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            aglp.topMargin = Ui.dp(this, 14);
            root.addView(again, aglp);
        }

        rep = Ui.text(this, "", 11, Theme.CRIT, true);
        rep.setGravity(Gravity.CENTER);
        rep.setPadding(0, Ui.dp(this, 7), 0, Ui.dp(this, 7));
        rep.setBackground(Ui.round(this, Theme.CARD, Theme.R_BADGE, Theme.CRIT, 1));
        rep.setVisibility(View.GONE);
        LinearLayout.LayoutParams replp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        replp.topMargin = Ui.dp(this, 12);
        root.addView(rep, replp);

        // ---- follow-up flag: kept even after the session closes ----
        follow = Ui.text(this, "", 12, Theme.INK, true);
        follow.setGravity(Gravity.CENTER);
        follow.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
        follow.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                state.setFollow(code, id, !state.follow(code, id));
                paintFollow(follow);
            }
        });
        paintFollow(follow);
        LinearLayout.LayoutParams flp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = Ui.dp(this, 14);
        root.addView(follow, flp);

        // ---- not applicable, with a reason he has to type ----
        naBox = Ui.text(this, "", 12, Theme.INK, true);
        naBox.setGravity(Gravity.CENTER);
        naBox.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
        naBox.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                // whatever is in the note box is kept before the state changes under it
                state.saveDraft(code, id, note.getText().toString().trim());
                if (state.naReason(code, id) != null) {
                    state.clearNa(code, id);
                    refresh();
                } else {
                    askNa();
                }
            }
        });
        paintNa();
        LinearLayout.LayoutParams nalp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nalp.topMargin = Ui.dp(this, 8);
        root.addView(naBox, nalp);

        TextView sl = Ui.text(this, Strings.t("l10n.findingactivity.faa3ab1b3"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams sllp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sllp.topMargin = Ui.dp(this, 18);
        root.addView(sl, sllp);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams rowlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, Theme.TOUCH));
        rowlp.topMargin = Ui.dp(this, 8);
        row.setLayoutParams(rowlp);
        for (int i = 0; i < SEVS.length; i++) {
            final String s = SEVS[i];
            // the mark travels with the name, so the severity never depends on colour alone
            chips[i] = Ui.chip(this, Ui.sevGlyph(s) + " " + Ui.sevAr(s), s.equals(sev));
            chips[i].setTag(s);
            chips[i].setTextSize(12);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, Theme.TOUCH), 1f);
            lp.leftMargin = Ui.dp(this, 3);
            lp.rightMargin = Ui.dp(this, 3);
            chips[i].setGravity(Gravity.CENTER);
            chips[i].setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    sev = s;
                    paint();
                }
            });
            row.addView(chips[i], lp);
        }
        root.addView(row);

        TextView nl = Ui.text(this, Strings.t("l10n.findingactivity.8fca520bb"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams nllp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nllp.topMargin = Ui.dp(this, 18);
        root.addView(nl, nllp);

        note = new EditText(this);
        String stored = state.findingNote(code, id);
        String draft = state.draft(code, id);
        note.setText(stored.length() > 0 ? stored : draft);
        openedText=note.getText().toString().trim();openedSev=sev;
        note.setHint(Strings.t("l10n.findingactivity.1e58b1081"));
        note.setTextSize(14);
        note.setTypeface(Typeface.DEFAULT);
        note.setGravity(Gravity.RIGHT | Gravity.TOP);
        note.setLayoutDirection(Theme.layoutDir());
        note.setTextDirection(Theme.textDir());
        note.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        note.setMinLines(4);
        note.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        note.setBackground(Ui.round(this, Theme.CARD, 6, Theme.LINE, 1));
        LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(this, 8);
        root.addView(note, nlp);

        saveState = Ui.text(this, draft.length() > 0 ? Strings.t("l10n.findingactivity.4e6d5bc24") + Ui.clock(state.draftAt(code, id)) : "",
                10f, draft.length() > 0 ? Theme.OK : Theme.FAINT, false);
        LinearLayout.LayoutParams sslp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sslp.topMargin = Ui.dp(this, 5);
        root.addView(saveState, sslp);

        // the keystroke is on disk within a couple of seconds, without leaving the screen
        note.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }

            public void onTextChanged(CharSequence s, int a, int b, int c) { }

            public void afterTextChanged(Editable e) {
                if (saveState == null) return;
                saveState.setText(Strings.t("l10n.findingactivity.97f917e11"));
                saveState.setTextColor(Theme.MUTED);
                saver.removeCallbacks(saveNow);
                saver.postDelayed(saveNow, 1200);
            }
        });

        TextView pl = Ui.text(this, Strings.t("l10n.findingactivity.e5eeddcc3"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams plp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.topMargin = Ui.dp(this, 18);
        root.addView(pl, plp);

        photoBox = new LinearLayout(this);
        photoBox.setOrientation(LinearLayout.VERTICAL);
        photoBox.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams pblp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pblp.topMargin = Ui.dp(this, 8);
        root.addView(photoBox, pblp);
        paintPhoto();

        voiceBox = new LinearLayout(this);
        voiceBox.setOrientation(LinearLayout.VERTICAL);
        voiceBox.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams vblp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vblp.topMargin = Ui.dp(this, 18);
        root.addView(voiceBox, vblp);
        paintVoice();
        root.addView(shareRow());

        del = Ui.text(this, Strings.t("l10n.findingactivity.4bfdb6771"), 12.5f, Theme.CRIT, true);
        del.setGravity(Gravity.CENTER);
        del.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 14));
        del.setBackground(Ui.round(this, Theme.CARD, 6, Theme.CRIT, 1));
        del.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                suppressPauseSave=true;
                Voice.stopPlay();
                String gone = state.audio(code, id);
                if (gone.length() > 0) {
                    java.io.File f = state.audioFile(gone);
                    if (f.isFile()) f.delete();
                }
                state.clearFinding(code, id);
                state.clearDraft(code, id);
                finish();
            }
        });
        LinearLayout.LayoutParams dlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = Ui.dp(this, 20);
        root.addView(del, dlp);

        setContentView(Ui.constrain(this, page));
        refresh();

        if (note.getText().toString().trim().length() == 0) {
            note.requestFocus();
            getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
    }

    private void paintNa() {
        if (naBox == null) return;
        String reason = state.naReason(code, id);
        if (reason != null) {
            naBox.setText(Strings.t("l10n.findingactivity.f84802062") + reason + Strings.t("l10n.findingactivity.adeb80d70"));
            naBox.setTextColor(Theme.OBS);
            naBox.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.OBS, 1));
        } else {
            naBox.setText(Strings.t("l10n.findingactivity.1ff5189d7"));
            naBox.setTextColor(Theme.INK);
            naBox.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        }
    }

    /** N/A is only allowed with a reason: it takes the item out of the denominator, so it has to say why. */
    private void askNa() {
        final EditText in = new EditText(this);
        String keptReason = state.naReason(code, id);
        if (keptReason == null || keptReason.length() == 0) keptReason = state.naDraft(code, id);
        in.setText(keptReason == null ? "" : keptReason);
        in.setHint(Strings.t("l10n.findingactivity.5b9a5f7c2"));
        in.setTextSize(Ui.sp(14));
        in.setGravity(Gravity.RIGHT | Gravity.TOP);
        in.setLayoutDirection(Theme.layoutDir());
        in.setTextDirection(Theme.textDir());
        in.setInputType(InputType.TYPE_CLASS_TEXT);
        in.setMinLines(2);
        int p = Ui.dp(this, 16);
        in.setPadding(p, Ui.dp(this, 10), p, Ui.dp(this, 10));
        // the reason is on disk within a couple of seconds, so a kill inside the dialog keeps it
        final Handler naSaver = new Handler(Looper.getMainLooper());
        final Runnable naSave = new Runnable() {
            public void run() {
                state.saveNaDraft(code, id, in.getText().toString().trim());
            }
        };
        in.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }

            public void onTextChanged(CharSequence s, int a, int b, int c) { }

            public void afterTextChanged(Editable e) {
                naSaver.removeCallbacks(naSave);
                naSaver.postDelayed(naSave, 1200);
            }
        });

        new android.app.AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.findingactivity.7ad7133b5"))
                .setMessage(Strings.t("l10n.findingactivity.c93d7f340"))
                .setView(in)
                .setPositiveButton(Strings.t("l10n.findingactivity.56ee6e0d2"), new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface d, int w) {
                        String why = in.getText().toString().trim();
                        naSaver.removeCallbacks(naSave);
                        if (!state.setNa(code, id, why)) {
                            state.saveNaDraft(code, id, why);
                            Toast.makeText(FindingActivity.this, Strings.t("l10n.findingactivity.4440d58c8"), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        refresh();
                    }
                })
                .setNegativeButton(Strings.t("l10n.findingactivity.e776b0209"), null)
                .show();
    }

    /**
     * Everything that changes when the item's state changes, repainted where it stands.
     * No recreate(): the note box, the photo and the scroll position stay exactly as he left them.
     */
    private void refresh() {
        paintNa();
        paintPhoto();
        paint();
        paintFollow(follow);
        boolean hasFinding = state.findingSev(code, id) != null;
        boolean na = state.naReason(code, id) != null;
        if (del != null) del.setVisibility(hasFinding ? View.VISIBLE : View.GONE);
        for (TextView c : chips) {
            if (c == null) continue;
            c.setEnabled(!na);
            c.setAlpha(na ? 0.45f : 1f);
        }
        if (rep != null) {
            int n = Sessions.repeatCount(this, code, id);
            rep.setVisibility(n >= 2 ? View.VISIBLE : View.GONE);
            rep.setText(Strings.t("l10n.findingactivity.dc45efdc5") + Ui.number(n) + Strings.t("l10n.findingactivity.656039d1d"));
        }
        if (na && note != null && note.getText().toString().trim().length() > 0) {
            state.saveDraft(code, id, note.getText().toString().trim());
        }
    }

    /** Nothing typed is ever lost: the note is saved on the way out, as a finding or as a draft. */
    private void paintSaveState() {
        if (saveState == null) return;
        saveState.setText(Strings.t("l10n.findingactivity.2882a2644") + Ui.clock(System.currentTimeMillis()));
        saveState.setTextColor(Theme.OK);
    }

    @Override
    protected void onPause() {
        super.onPause();
        saver.removeCallbacks(saveNow);
        if (note == null || suppressPauseSave) return;
        String typed = note.getText().toString().trim();
        if (typed.equals(openedText) && sev.equals(openedSev)) return;
        if (state.findingSev(code, id) != null) {
            state.updateFinding(code,id,sev,typed);
            state.clearDraft(code, id);
        } else {
            state.saveDraft(code, id, typed);
            state.pushDraftVersion(code, id, typed);
        }
        openedSev=sev;openedText=typed;
    }

    private void paintFollow(TextView follow) {
        if (follow == null) return;
        boolean on = state.follow(code, id);
        follow.setText(on ? Strings.t("l10n.findingactivity.47824406a") : Strings.t("l10n.findingactivity.0e4603476"));
        follow.setTextColor(on ? 0xFFFFFFFF : Theme.INK);
        follow.setBackground(Ui.round(this, on ? Theme.ACCENT : Theme.CARD, Theme.R_BTN,
                on ? 0 : Theme.LINE, on ? 0 : 1));
    }

    private void paintPhoto() {
        if (photoBox == null) return;
        photoBox.removeAllViews();
        String name = state.photo(code, id);
        File f = name.length() == 0 ? null : state.photoFile(name);

        if (f != null && f.exists() && f.length() > 0) {
            Bitmap bm = null;
            try {
                BitmapFactory.Options o = new BitmapFactory.Options();
                o.inSampleSize = 4;
                bm = BitmapFactory.decodeFile(f.getAbsolutePath(), o);
            } catch (Throwable t) {
            }
            if (bm != null) {
                ImageView iv = new ImageView(this);
                iv.setImageBitmap(bm);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                photoBox.addView(iv, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 170)));
            }
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(Theme.layoutDir());
            LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = Ui.dp(this, 8);
            row.setLayoutParams(rlp);

            TextView again = Ui.text(this, Strings.t("l10n.findingactivity.3231f904d"), 12, Theme.INK, true);
            again.setGravity(Gravity.CENTER);
            again.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
            again.setBackground(Ui.round(this, Theme.CARD, 6, Theme.LINE, 1));
            again.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { capture(); }
            });
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            alp.leftMargin = Ui.dp(this, 4);
            row.addView(again, alp);

            TextView rm = Ui.text(this, Strings.t("l10n.findingactivity.bd7fedec9"), 12, Theme.CRIT, true);
            rm.setGravity(Gravity.CENTER);
            rm.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
            rm.setBackground(Ui.round(this, Theme.CARD, 6, Theme.CRIT, 1));
            rm.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    String n = state.photo(code, id);
                    if (n.length() > 0) state.photoFile(n).delete();
                    state.setPhoto(code, id, "");
                    paintPhoto();
                }
            });
            LinearLayout.LayoutParams rmlp = new LinearLayout.LayoutParams(Ui.dp(this, 84), ViewGroup.LayoutParams.WRAP_CONTENT);
            rmlp.rightMargin = Ui.dp(this, 4);
            row.addView(rm, rmlp);
            photoBox.addView(row);
        } else {
            TextView add = Ui.text(this, Strings.t("l10n.findingactivity.43bded6d3"), 12, Theme.INK, true);
            add.setGravity(Gravity.CENTER);
            add.setPadding(0, Ui.dp(this, 13), 0, Ui.dp(this, 13));
            add.setBackground(Ui.round(this, Theme.CARD, 6, Theme.LINE, 1));
            add.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { capture(); }
            });
            photoBox.addView(add, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    private void capture() {
        String name = state.newPhotoName();
        File f = state.photoFile(name);
        try {
            f.getParentFile().mkdirs();
        } catch (Throwable t) {
        }
        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        i.putExtra(MediaStore.EXTRA_OUTPUT, Photos.uriFor(name));
        i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        pendingPhoto = name;
        try {
            startActivityForResult(i, REQ_PHOTO);
        } catch (Throwable t) {
            f.delete();
            pendingPhoto = null;
            Toast.makeText(this, Strings.t("l10n.findingactivity.8ce70a542"), Toast.LENGTH_LONG).show();
            photoBox.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != REQ_PHOTO) return;
        String name = pendingPhoto;
        pendingPhoto = null;
        if (name == null) return;
        File f = state.photoFile(name);
        if (res == RESULT_OK && f.exists() && f.length() > 0) {
            // a 12 megapixel capture is 4-6 MB; the page prints it 150 points tall, so cap the long edge
            if (!state.keepOriginalPhoto()) Photos.compress(f, 1600, 82);
            String old = state.photo(code, id);
            if (old.length() > 0 && !old.equals(name)) state.photoFile(old).delete();
            state.setPhoto(code, id, name);
        } else {
            f.delete();
        }
        paintPhoto();
    }

    private void paint() {
        for (TextView c : chips) {
            if (c == null) continue;
            String s = (String) c.getTag();
            if (s.equals(sev)) {
                c.setTextColor(0xFFFFFFFF);
                c.setBackground(Ui.round(this, Ui.sevColor(s), Theme.R_CHIP, 0, 0));
            } else {
                c.setTextColor(Theme.MUTED);
                c.setBackground(Ui.round(this, Theme.CARD, Theme.R_CHIP, Theme.LINE, 1));
            }
        }
    }
    // ---- the voice note: the audio is the record, the text stays his own ----

    private void paintVoice() {
        if (voiceBox == null) return;
        voiceBox.removeAllViews();
        voiceBox.addView(Ui.text(this, Strings.t("voice.label"), 10.5f, Theme.MUTED, true));
        String stored = state.audio(code, id);
        long ms = state.audioMs(code, id);
        if (Voice.recording() && recName.length() > 0) {
            long elapsed = recStart == 0 ? 0 : System.currentTimeMillis() - recStart;
            voiceMain = Ui.text(this, Strings.f("voice.stop", Clock.of(elapsed)), 13, 0xFFFFFFFF, true);
            voiceMain.setGravity(Gravity.CENTER);
            voiceMain.setMinHeight(Ui.dp(this, Theme.TOUCH));
            voiceMain.setBackground(Ui.round(this, Theme.CRIT, Theme.R_BTN, 0, 0));
            voiceMain.setOnClickListener(v -> stopRecording());
        } else if (stored.length() > 0) {
            boolean on = Voice.playing(stored);
            voiceMain = Ui.text(this, on ? Strings.f("voice.playing", Voice.clock(ms))
                    : Strings.f("voice.play", Voice.clock(ms)), 13, Theme.ACCENT, true);
            voiceMain.setGravity(Gravity.CENTER);
            voiceMain.setMinHeight(Ui.dp(this, Theme.TOUCH));
            voiceMain.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.ACCENT, 1));
            voiceMain.setOnClickListener(v -> togglePlay(stored));
            voiceDelete = Ui.text(this, Strings.t("voice.delete"), 11.5f, Theme.CRIT, true);
            voiceDelete.setGravity(Gravity.CENTER);
            voiceDelete.setMinHeight(Ui.dp(this, Theme.TOUCH));
            voiceDelete.setOnClickListener(v -> deleteAudio(stored));
        } else {
            voiceMain = Ui.text(this, Strings.t("voice.record"), 13, 0xFFFFFFFF, true);
            voiceMain.setGravity(Gravity.CENTER);
            voiceMain.setMinHeight(Ui.dp(this, Theme.TOUCH));
            voiceMain.setBackground(Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0));
            voiceMain.setOnClickListener(v -> startRecording());
        }
        LinearLayout.LayoutParams mlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = Ui.dp(this, 6);
        voiceBox.addView(voiceMain, mlp);
        if (voiceDelete != null && stored.length() > 0 && !Voice.recording()) {
            voiceBox.addView(voiceDelete, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            voiceDelete = null;
        }
        voiceBox.addView(Ui.text(this, Strings.t("voice.note"), 10, Theme.FAINT, false));
    }

    private boolean micAllowed() {
        if (android.os.Build.VERSION.SDK_INT < 23) return true;
        return checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
                == android.content.pm.PackageManager.PERMISSION_GRANTED;
    }

    private void startRecording() {
        if (!micAllowed()) {
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, REQ_MIC);
            return;
        }
        Voice.stopPlay();
        recName = state.newAudioName();
        String err = Voice.start(state.audioFile(recName));
        recStart = System.currentTimeMillis();
        if (err.length() > 0) {
            recName = "";
            Toast.makeText(this, Strings.t("voice.failed"), Toast.LENGTH_LONG).show();
            return;
        }
        paintVoice();
        ticker.post(tick);
    }

    private void stopRecording() {
        ticker.removeCallbacks(tick);
        if (recName.length() == 0) return;
        java.io.File f = state.audioFile(recName);
        long ms = Voice.stop(f);
        if (ms <= 0) {
            recName = "";
            Toast.makeText(this, Strings.t("voice.failed"), Toast.LENGTH_LONG).show();
            paintVoice();
            return;
        }
        String old = state.audio(code, id);
        state.setAudio(code, id, recName, ms);
        if (old.length() > 0 && !old.equals(recName)) {
            java.io.File previous = state.audioFile(old);
            if (previous.isFile()) previous.delete();
        }
        recName = "";
        recStart = 0;
        Toast.makeText(this, Strings.t("voice.saved"), Toast.LENGTH_SHORT).show();
        paintVoice();
    }

    private void togglePlay(String name) {
        if (Voice.playing(name)) {
            Voice.stopPlay();
            paintVoice();
            return;
        }
        java.io.File f = state.audioFile(name);
        if (!f.isFile()) {
            Toast.makeText(this, Strings.t("voice.missing"), Toast.LENGTH_LONG).show();
            return;
        }
        boolean ok = Voice.play(f, () -> paintVoice());
        if (!ok) {
            Toast.makeText(this, Strings.t("voice.playFailed"), Toast.LENGTH_LONG).show();
            return;
        }
        paintVoice();
    }

    private void deleteAudio(final String name) {
        new AlertDialog.Builder(this).setTitle(Strings.t("voice.delete")).setMessage(Strings.t("voice.note"))
                .setNegativeButton(Strings.t("settings.cancel"), null)
                .setPositiveButton(Strings.t("voice.delete"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        Voice.stopPlay();
                        state.setAudio(code, id, "", 0);
                        java.io.File f = state.audioFile(name);
                        if (f.isFile()) f.delete();
                        Toast.makeText(FindingActivity.this, Strings.t("voice.deleted"), Toast.LENGTH_SHORT).show();
                        paintVoice();
                    }
                }).show();
    }

    @Override
    public void onRequestPermissionsResult(int req, String[] perms, int[] granted) {
        super.onRequestPermissionsResult(req, perms, granted);
        if (req != REQ_MIC) return;
        if (granted.length > 0 && granted[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) startRecording();
        else Toast.makeText(this, Strings.t("voice.noMic"), Toast.LENGTH_LONG).show();
    }

    // ---- share: the photo, the clause and the note in one message ----

    private View shareRow() {
        TextView share = Ui.text(this, Strings.t("share.action"), 12.5f, Theme.INK, true);
        share.setGravity(Gravity.CENTER);
        share.setMinHeight(Ui.dp(this, Theme.TOUCH));
        share.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        share.setOnClickListener(v -> {
            Content.Area area = Site.byCode(Site.apply(Content.areas(this), state), code);
            Content.Item item = null;
            if (area != null) for (Content.Item it : area.items) if (it.id.equals(id)) item = it;
            String typed = note == null || note.getText() == null ? "" : note.getText().toString().trim();
            String photo = state.photo(code, id);
            Share.item(this, item, area == null ? "" : area.name, sev, typed, photo);
        });
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 10);
        share.setLayoutParams(lp);
        return share;
    }

}
