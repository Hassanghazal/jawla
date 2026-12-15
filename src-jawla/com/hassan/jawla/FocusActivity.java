package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Locale;

/**
 * A tour over a subset he chooses: the core items only, or the exact items he ticks. The scope is
 * stored with the session, so the tour, the coverage and the report all measure the same items.
 */
public class FocusActivity extends Activity {

    private final LinkedHashSet<String> picked = new LinkedHashSet<String>();
    private String query = "";
    private String openArea = "";
    private boolean coreMode;
    private LinearLayout list;
    private TextView start;
    private ArrayList<Content.Area> areas = new ArrayList<Content.Area>();
    private State state;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        state = new State(this);
        areas = Site.apply(Content.areas(this), state);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);
        page.addView(Ui.header(this, Strings.t("focus.back"), Strings.t("focus.title"), Strings.t("focus.intro"), v -> finish()),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(Theme.BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(Theme.layoutDir());
        int p = Ui.dp(this, 12);
        root.setPadding(p, Ui.dp(this, 12), p, Ui.dp(this, 24));
        sc.addView(root, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout modes = new LinearLayout(this);
        modes.setOrientation(LinearLayout.HORIZONTAL);
        modes.setLayoutDirection(Theme.layoutDir());
        root.addView(modes);
        TextView core = modeChip(Strings.t("focus.core"), true);
        TextView pick = modeChip(Strings.t("focus.pick"), false);
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, Ui.dp(this, Theme.TOUCH), 1f);
        half.leftMargin = Ui.dp(this, 3);
        half.rightMargin = Ui.dp(this, 3);
        modes.addView(core, half);
        modes.addView(pick, half);
        core.setOnClickListener(v -> {
            coreMode = true;
            rebuild();
        });
        pick.setOnClickListener(v -> {
            coreMode = false;
            rebuild();
        });

        EditText search = new EditText(this);
        search.setHint(Strings.t("focus.search"));
        search.setTextSize(13);
        search.setSingleLine(true);
        search.setTextColor(Theme.INK);
        search.setHintTextColor(Theme.FAINT);
        search.setLayoutDirection(Theme.layoutDir());
        search.setTextDirection(Theme.textDir());
        search.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        search.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
        LinearLayout.LayoutParams slp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(this, 12);
        root.addView(search, slp);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }

            public void onTextChanged(CharSequence s, int a, int b, int c) { }

            public void afterTextChanged(Editable e) {
                query = e.toString().trim().toLowerCase(Locale.US);
                rebuild();
            }
        });

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setLayoutDirection(Theme.layoutDir());
        root.addView(list);

        start = Ui.text(this, Strings.t("focus.start"), 14, 0xFFFFFFFF, true);
        start.setGravity(Gravity.CENTER);
        start.setMinHeight(Ui.dp(this, Theme.TOUCH));
        start.setPadding(0, Ui.dp(this, 13), 0, Ui.dp(this, 13));
        start.setBackground(Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0));
        start.setOnClickListener(v -> begin());
        LinearLayout.LayoutParams stlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stlp.topMargin = Ui.dp(this, 18);
        root.addView(start, stlp);

        setContentView(Ui.constrain(this, page));
        rebuild();
    }

    private TextView modeChip(String label, boolean isCore) {
        boolean on = coreMode == isCore;
        TextView t = Ui.text(this, label, 12.5f, on ? 0xFFFFFFFF : Theme.INK, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.round(this, on ? Theme.ACCENT : Theme.CARD, Theme.R_BTN, on ? 0 : Theme.LINE, 1));
        return t;
    }

    private boolean matches(Content.Item it, Content.Area a) {
        if (query.length() == 0) return true;
        String hay = (it.id + " " + it.text + " " + a.code + " " + a.name).toLowerCase(Locale.US);
        return hay.contains(query);
    }

    private void rebuild() {
        list.removeAllViews();
        if (coreMode) {
            int n = 0;
            for (Content.Area a : areas) if (a.error == null) n += Content.coreCount(a);
            list.addView(Ui.text(this, Strings.f("focus.coreCount", Ui.number(n)), 12.5f, Theme.INK, true));
            list.addView(Ui.text(this, Strings.t("focus.coreNote"), 11, Theme.MUTED, false));
            start.setText(Strings.f("focus.startCount", Ui.number(n)));
            start.setBackground(Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0));
            return;
        }
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            ArrayList<Content.Item> hits = new ArrayList<Content.Item>();
            for (Content.Item it : a.items) if (matches(it, a)) hits.add(it);
            if (hits.isEmpty()) continue;
            list.addView(areaRow(a, hits));
            if (openArea.equals(a.code) || query.length() > 0) {
                for (Content.Item it : hits) list.addView(itemRow(a, it));
            }
        }
        int n = picked.size();
        start.setText(n == 0 ? Strings.t("focus.start") : Strings.f("focus.startCount", Ui.number(n)));
        start.setBackground(Ui.round(this, n == 0 ? Theme.MUTED : Theme.ACCENT, Theme.R_BTN, 0, 0));
    }

    private View areaRow(final Content.Area a, ArrayList<Content.Item> hits) {
        int inside = 0;
        for (Content.Item it : hits) if (picked.contains(Scope.key(a.code, it.id))) inside++;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12));
        row.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
        LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(this, 6);
        row.setLayoutParams(rlp);
        TextView name = Ui.text(this, Ui.areaName(a) + " · " + Ui.number(inside) + "/" + Ui.number(hits.size()),
                12.5f, Theme.INK, true);
        row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView all = Ui.text(this, Strings.t("focus.allInArea"), 11, Theme.ACCENT, true);
        all.setPadding(Ui.dp(this, 8), 0, 0, 0);
        all.setOnClickListener(v -> {
            boolean every = true;
            for (Content.Item it : hits) if (!picked.contains(Scope.key(a.code, it.id))) every = false;
            for (Content.Item it : hits) {
                String k = Scope.key(a.code, it.id);
                if (every) picked.remove(k);
                else picked.add(k);
            }
            rebuild();
        });
        row.addView(all);
        row.setOnClickListener(v -> {
            openArea = a.code.equals(openArea) ? "" : a.code;
            rebuild();
        });
        return row;
    }

    private View itemRow(final Content.Area a, final Content.Item it) {
        final String key = Scope.key(a.code, it.id);
        boolean on = picked.contains(key);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 10));
        row.setBackground(Ui.round(this, on ? Theme.ACCENT_SOFT : Theme.BG, Theme.R_BTN, Theme.LINE, 1));
        LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(this, 4);
        row.setLayoutParams(rlp);
        TextView box = Ui.text(this, on ? "✓" : "○", 14, on ? Theme.ACCENT : Theme.FAINT, true);
        box.setMinWidth(Ui.dp(this, 26));
        row.addView(box);
        TextView label = Ui.text(this, it.id + " · " + it.displayText(), 11.5f, Theme.INK, false);
        label.setLayoutDirection(Theme.layoutDir());
        label.setTextDirection(Theme.textDir());
        row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (it.core) {
            TextView core = Ui.text(this, Strings.t("focus.coreTag"), 9.5f, Theme.MUTED, true);
            core.setPadding(Ui.dp(this, 6), 0, 0, 0);
            row.addView(core);
        }
        row.setOnClickListener(v -> {
            if (picked.contains(key)) picked.remove(key);
            else picked.add(key);
            rebuild();
        });
        return row;
    }

    private void begin() {
        JSONObject focus = coreMode ? Scope.core() : Scope.items(picked);
        if (!Scope.active(focus)) {
            Toast.makeText(this, Strings.t("focus.needOne"), Toast.LENGTH_SHORT).show();
            return;
        }
        State s = new State(this);
        Model.Totals t = Model.totals(areas, s);
        if (t.checked > 0 || t.locked > 0) {
            new AlertDialog.Builder(this).setTitle(Strings.t("focus.title")).setMessage(Strings.t("focus.closeFirst"))
                    .setNegativeButton(Strings.t("settings.cancel"), null)
                    .setPositiveButton(Strings.t("focus.closeYes"), new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface d, int w) {
                            Sessions.close(FocusActivity.this);
                            apply(coreMode ? Scope.core() : Scope.items(picked));
                        }
                    }).show();
            return;
        }
        apply(focus);
    }

    private void apply(JSONObject focus) {
        State s = new State(this);
        if (s.session() == 0) s.startSession();
        s.setFocus(focus);
        Intent it = new Intent(this, MainActivity.class);
        it.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(it);
        finish();
    }
}
