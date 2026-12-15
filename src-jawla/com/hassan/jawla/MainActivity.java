package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends Activity {

    private LinearLayout root;
    private LinearLayout areaList;
    private State state;
    private ArrayList<Content.Area> areas;
    private String filter = "";
    private int sortMode = 0;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        state = new State(this);
        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(Theme.BG);
        sc.setLayoutDirection(Theme.layoutDir());
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(Theme.layoutDir());
        sc.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        // the seven destinations stay put at the bottom while the areas scroll
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setLayoutDirection(Theme.layoutDir());
        outer.setBackgroundColor(Theme.BG);
        LinearLayout header = Ui.topBar(this, Strings.t("l10n.mainactivity.28d24a93f"),
                Strings.t("l10n.mainactivity.434e97632"), v -> finish(),
                Strings.t("l10n.mainactivity.8e3ec5693"), v -> closeSession());
        outer.addView(header);
        Ui.edgeTop(this,outer,header);
        outer.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        Nav.attach(this, outer, "nav.inspections");
        setContentView(Ui.constrain(this, outer));

        if (state.session() == 0) state.startSession();
        // the widget's shortcut lands here: the tour is this screen, so nothing else to open
        loading();
        new Thread(new Runnable() {
            public void run() {
                areas = Site.apply(Content.areas(MainActivity.this), new State(MainActivity.this));
                runOnUiThread(new Runnable() {
                    public void run() {
                        build();
                    }
                });
            }
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (areas != null) build();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (areas != null) {
            Backup.writeAuto(this);
            TourWidget.refresh(this);
        }
    }

    private void loading() {
        root.removeAllViews();
        TextView pending = Ui.text(this,Strings.t("l10n.mainactivity.78e90a4c5") + " · " + Strings.t("l10n.mainactivity.d561b7ceb"),13,Theme.MUTED,false);
        pending.setPadding(Ui.dp(this,16),Ui.dp(this,15),Ui.dp(this,16),Ui.dp(this,15));
        root.addView(pending);
    }

    private void build() {
        root.removeAllViews();
        if (areas == null) {
            loading();
            return;
        }

        Model.Totals tt = Model.totals(areas, state);
        int totalItems = tt.totalItems, totalCore = tt.totalCore;
        int checked = tt.checked, finds = tt.finds, locked = tt.locked;

        // ---- the session card: when it started, how far it is, and the way back into it ----
        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.VERTICAL);
        strip.setLayoutDirection(Theme.layoutDir());
        strip.setBackground(Ui.round(this,Theme.CARD,Theme.R_HERO,Theme.LINE,1));
        LinearLayout.LayoutParams stripLp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        stripLp.setMargins(Ui.dp(this,12),Ui.dp(this,10),Ui.dp(this,12),Ui.dp(this,4));
        strip.setLayoutParams(stripLp);
        strip.setPadding(Ui.dp(this, Theme.SP16), Ui.dp(this, Theme.SP12), Ui.dp(this, Theme.SP16), Ui.dp(this, Theme.SP12));

        LinearLayout stripTop = new LinearLayout(this);
        stripTop.setOrientation(LinearLayout.HORIZONTAL);
        stripTop.setLayoutDirection(Theme.layoutDir());
        stripTop.setGravity(Gravity.CENTER_VERTICAL);
        stripTop.addView(Ui.text(this, Strings.t("l10n.mainactivity.6d72ed1c8") + Ui.when(state.session()), 11.5f, Theme.MUTED, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        int pctAll = totalItems <= 0 ? 0 : Math.round(checked * 100f / totalItems);
        // two views, not one string: Arabic-Indic digits merge across a neutral separator, and «٠٪ · ١٨»
        // reads on screen as «١٨٠٪». Kept apart, no bidi reordering can join them.
        TextView pctView = Ui.text(this, Ui.number(pctAll) + Strings.t("l10n.mainactivity.a367d4888"), 12, Theme.INK, true);
        LinearLayout.LayoutParams pctLp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pctLp.setMarginStart(Ui.dp(this, Theme.SP8));
        stripTop.addView(pctView, pctLp);
        TextView countView = Ui.text(this, Strings.t("l10n.mainactivity.5ed88ac8d") + Ui.number(checked) + Strings.t("l10n.mainactivity.5b41fc65a") + Ui.number(totalItems),
                11.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams countLp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countLp.setMarginStart(Ui.dp(this, Theme.SP8));
        stripTop.addView(countView, countLp);
        strip.addView(stripTop);
        stripTop.setMinimumHeight(Ui.dp(this,Theme.TOUCH));
        stripTop.setOnClickListener(v->startActivity(new Intent(this,FindingsActivity.class).putExtra(Command.DRILL,"coverage")));

        String back = state.lastArea();
        Content.Area backArea = null;
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            if (backArea == null) backArea = a;
            if (back.length() > 0 && back.equals(a.code)) backArea = a;
        }
        // one row: the bar fills what is left, the way back in keeps a full touch target beside it.
        // Nothing is hidden and nothing is smaller; the card is one row instead of three.
        LinearLayout barRow = new LinearLayout(this);
        barRow.setOrientation(LinearLayout.HORIZONTAL);
        barRow.setLayoutDirection(Theme.layoutDir());
        barRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout barLp = Ui.progress(this, checked, totalItems);
        barRow.addView(barLp, new LinearLayout.LayoutParams(0, Ui.dp(this, 6), 1f));

        if (backArea != null) {
            final Content.Area target = backArea;
            Model.AreaStat bst = Model.areaStat(target, state);
            TextView cont = Ui.text(this, bst.checked > 0 && !bst.done
                            ? Strings.t("l10n.mainactivity.33cbd5df5") + target.code + " " + Ui.number(bst.checked) + "/" + Ui.number(bst.total)
                            : Strings.t("l10n.mainactivity.e56cdafcb") + target.code,
                    12, 0xFFFFFFFF, true);
            cont.setGravity(Gravity.CENTER);
            cont.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 14), 0);
            cont.setMinHeight(Ui.dp(this, Theme.TOUCH));
            cont.setBackground(Ui.round(this, Theme.TEAL, Theme.R_BTN, 0, 0));
            cont.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i = new Intent(MainActivity.this, AreaActivity.class);
                    i.putExtra("code", target.code);
                    startActivity(i);
                }
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, Theme.TOUCH));
            clp.setMarginStart(Ui.dp(this, Theme.SP8));
            barRow.addView(cont, clp);
        }
        LinearLayout.LayoutParams brlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        brlp.topMargin = Ui.dp(this, Theme.SP8);
        strip.addView(barRow, brlp);
        root.addView(strip);
        root.addView(focusBox());

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setLayoutDirection(Theme.layoutDir());
        int bp = Ui.dp(this, 12);
        body.setPadding(bp, Ui.dp(this, Theme.SP8), bp, Ui.dp(this, 24));
        root.addView(body);



        // ---- regressions since the last tour, before anything else ----
        ArrayList<Compare.Row> cmp = Compare.run(areas, state, Sessions.snapshots(this));
        ArrayList<Compare.Row> worse = Compare.worse(cmp, 3);
        if (!worse.isEmpty()) {
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setLayoutDirection(Theme.layoutDir());
            box.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
            box.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.CRIT, 1));
            box.addView(Ui.text(this, Strings.t("l10n.mainactivity.292289e49"), 10, Theme.CRIT, true));
            for (Compare.Row r : worse) {
                LinearLayout line = new LinearLayout(this);
                line.setOrientation(LinearLayout.HORIZONTAL);
                line.setLayoutDirection(Theme.layoutDir());
                line.setGravity(Gravity.CENTER_VERTICAL);
                TextView n = Ui.text(this, Ui.areaName(r.code, r.name), 12.5f, Theme.INK, true);
                line.addView(n, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                line.addView(Ui.text(this, "↓ " + Ui.number(Math.abs(r.delta)) + "%", 11.5f, Theme.CRIT, true));
                LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                llp.topMargin = Ui.dp(this, 5);
                box.addView(line, llp);
            }
            box.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, ComparisonActivity.class));
                }
            });
            LinearLayout.LayoutParams blp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.bottomMargin = Ui.dp(this, 10);
            body.addView(box, blp);
        }

        TextView search = Ui.text(this, Strings.t("l10n.mainactivity.3ebb7a0a4") + Ui.number(totalItems) + Strings.t("l10n.mainactivity.03d2fb64b"), 11.5f, Theme.MUTED, false);
        search.setGravity(Gravity.CENTER);
        search.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
        search.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        search.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SearchActivity.class));
            }
        });
        LinearLayout.LayoutParams srchp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srchp.topMargin = Ui.dp(this, 8);
        body.addView(search, srchp);

        TextView closed = Ui.text(this, Strings.t("l10n.mainactivity.078f89289") + Ui.number(Sessions.list(this).size()), 11, Theme.INK, true);
        closed.setGravity(Gravity.CENTER);
        closed.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
        closed.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        closed.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SessionsActivity.class));
            }
        });
        LinearLayout.LayoutParams cllp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cllp.topMargin = Ui.dp(this, 8);
        body.addView(closed, cllp);

        LinearLayout insight = new LinearLayout(this);
        insight.setOrientation(LinearLayout.HORIZONTAL);
        insight.setLayoutDirection(Theme.layoutDir());

        TextView cmpBtn = Ui.text(this, Strings.t("l10n.mainactivity.52e2e83d6"), 11, Theme.MUTED, false);
        cmpBtn.setGravity(Gravity.CENTER);
        cmpBtn.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
        cmpBtn.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        cmpBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ComparisonActivity.class));
            }
        });
        LinearLayout.LayoutParams cmplp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cmplp.rightMargin = Ui.dp(this, 3);
        insight.addView(cmpBtn, cmplp);

        TextView recBtn = Ui.text(this, Strings.t("l10n.mainactivity.bf735259d"), 11, Theme.MUTED, false);
        recBtn.setGravity(Gravity.CENTER);
        recBtn.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
        recBtn.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        recBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, RecurrenceActivity.class));
            }
        });
        LinearLayout.LayoutParams reclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        reclp.leftMargin = Ui.dp(this, 3);
        insight.addView(recBtn, reclp);

        LinearLayout.LayoutParams ilp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ilp.topMargin = Ui.dp(this, 8);
        body.addView(insight, ilp);

        TextView analytics = Ui.text(this, Strings.t("l10n.mainactivity.e2609473b"), 12, 0xFFFFFFFF, true);
        analytics.setGravity(Gravity.CENTER);
        analytics.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        analytics.setBackground(Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0));
        analytics.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AnalyticsActivity.class));
            }
        });
        LinearLayout.LayoutParams anlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        anlp.topMargin = Ui.dp(this, 8);
        body.addView(analytics, anlp);

        LinearLayout tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        tools.setLayoutDirection(Theme.layoutDir());

        TextView draftsBtn = Ui.text(this, Strings.t("l10n.mainactivity.e586760ad"), 11, Theme.MUTED, false);
        draftsBtn.setGravity(Gravity.CENTER);
        draftsBtn.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
        draftsBtn.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        int openDrafts = state.draftCount();
        draftsBtn.setText(openDrafts > 0 ? Strings.t("l10n.mainactivity.1dc05615a") + Ui.number(openDrafts) : Strings.t("l10n.mainactivity.e586760ad"));
        draftsBtn.setTextColor(openDrafts > 0 ? Theme.MAJ : Theme.MUTED);
        draftsBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, DraftsActivity.class));
            }
        });
        LinearLayout.LayoutParams dblp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        dblp.leftMargin = Ui.dp(this, 3);
        dblp.rightMargin = Ui.dp(this, 3);
        tools.addView(draftsBtn, dblp);

        TextView backup = Ui.text(this, Strings.t("l10n.mainactivity.94837638a"), 11, Theme.MUTED, false);
        backup.setGravity(Gravity.CENTER);
        backup.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
        backup.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        backup.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, BackupActivity.class));
            }
        });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        blp.rightMargin = Ui.dp(this, 3);
        tools.addView(backup, blp);

        TextView look = Ui.text(this, Strings.t("l10n.mainactivity.86832b2ce") + (Theme.night ? Strings.t("l10n.mainactivity.0c1320ea7") : ""), 11, Theme.MUTED, false);
        look.setGravity(Gravity.CENTER);
        look.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
        look.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        look.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            }
        });
        LinearLayout.LayoutParams llkp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        llkp.leftMargin = Ui.dp(this, 3);
        tools.addView(look, llkp);

        LinearLayout.LayoutParams tlp2 = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp2.topMargin = Ui.dp(this, 8);
        body.addView(tools, tlp2);

        // the editor has its own row: the three buttons above already crowd at his font size
        int siteEdits = Overlay.export(state).optJSONObject("items") == null ? 0
                : Overlay.export(state).optJSONObject("items").length();
        TextView editor = Ui.text(this, siteEdits > 0
                        ? Strings.t("l10n.mainactivity.c4dd30d1e") + Ui.number(siteEdits)
                        : Strings.t("l10n.mainactivity.b9bd03719"),
                11.5f, Theme.MUTED, false);
        editor.setGravity(Gravity.CENTER);
        editor.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
        editor.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        editor.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, EditorActivity.class));
            }
        });
        LinearLayout.LayoutParams edlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        edlp.topMargin = Ui.dp(this, 6);
        body.addView(editor, edlp);

        // if anything on the phone failed to parse, say so here instead of letting it vanish
        Recovery.Report damage = Recovery.scan(this);
        if (damage.any()) {
            TextView warn = Ui.text(this, Strings.t("l10n.mainactivity.79a132733") + Ui.number(damage.damaged.size())
                    + Strings.t("l10n.mainactivity.30f11afd1"), 11.5f, 0xFFFFFFFF, true);
            warn.setGravity(Gravity.CENTER);
            warn.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
            warn.setBackground(Ui.round(this, Theme.CRIT, Theme.R_BTN, 0, 0));
            warn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, RecoveryActivity.class));
                }
            });
            LinearLayout.LayoutParams wlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wlp.topMargin = Ui.dp(this, 8);
            body.addView(warn, wlp);
        }

        LinearLayout findRow = new LinearLayout(this);
        findRow.setOrientation(LinearLayout.HORIZONTAL);
        findRow.setLayoutDirection(Theme.layoutDir());
        findRow.setGravity(Gravity.CENTER_VERTICAL);

        final android.widget.EditText find2 = new android.widget.EditText(this);
        find2.setLayoutDirection(Theme.layoutDir());
        find2.setTextDirection(Theme.textDir());
        find2.setHint(Strings.t("l10n.mainactivity.5df11d28b"));
        find2.setTextSize(12.5f);
        find2.setSingleLine(true);
        find2.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        find2.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        int sp2 = Ui.dp(this, 10);
        find2.setPadding(sp2, sp2, sp2, sp2);
        find2.setText(filter);
        findRow.addView(find2, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView sortBtn = Ui.text(this, sortName(), 11.5f, Theme.MUTED, true);
        sortBtn.setGravity(Gravity.CENTER);
        sortBtn.setPadding(Ui.dp(this, 10), Ui.dp(this, 11), Ui.dp(this, 10), Ui.dp(this, 11));
        sortBtn.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        sortBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                sortMode = (sortMode + 1) % 4;
                sortBtn.setText(sortName());
                fillAreas();

            }
        });
        LinearLayout.LayoutParams srtLp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srtLp.rightMargin = Ui.dp(this, Theme.SP8);
        findRow.addView(sortBtn, srtLp);
        LinearLayout.LayoutParams frl = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        frl.topMargin = Ui.dp(this, Theme.SP4);
        frl.bottomMargin = Ui.dp(this, Theme.SP8);
        body.addView(findRow, frl);

        areaList = new LinearLayout(this);
        areaList.setOrientation(LinearLayout.VERTICAL);
        areaList.setLayoutDirection(Theme.layoutDir());
        body.addView(areaList);
        find2.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s2, int a2, int b2, int c2) {
            }

            public void onTextChanged(CharSequence s2, int a2, int b2, int c2) {
                filter = s2 == null ? "" : s2.toString().trim();
                fillAreas();
            }

            public void afterTextChanged(android.text.Editable e2) {
            }
        });
        fillAreas();

        // the five numbers sit under the list, not above it: the areas are what he opens the app for
        TextView sumHead = Ui.text(this, Strings.t("l10n.mainactivity.44d527958"), 10.5f, Theme.FAINT, true);
        LinearLayout.LayoutParams shlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        shlp.topMargin = Ui.dp(this, Theme.SP16);
        shlp.bottomMargin = Ui.dp(this, Theme.SP8);
        body.addView(sumHead, shlp);
        LinearLayout tiles = new LinearLayout(this);
        tiles.setOrientation(LinearLayout.HORIZONTAL);
        tiles.setLayoutDirection(Theme.layoutDir());
        tiles.setGravity(Gravity.CENTER_VERTICAL);
        int[] tileVals = {totalItems, checked, Math.max(0, totalItems - checked), finds, locked};
        String[] tileLabels = {Strings.t("l10n.mainactivity.a0b660721"), Strings.t("l10n.mainactivity.d48f4e3da"), Strings.t("l10n.mainactivity.308c2bafd"), Strings.t("l10n.findingsactivity.b172fc1d3"), Strings.t("l10n.mainactivity.1001325df")};
        int[] tileCols = {Theme.INK, Theme.OK, Theme.MUTED, finds > 0 ? Theme.MAJ : Theme.INK, Theme.OBS};
        for (int ti = 0; ti < tileVals.length; ti++) {
            LinearLayout tile = Ui.statTile(this, Ui.number(tileVals[ti]), tileLabels[ti], tileCols[ti]);
            String[] routes={"coverage","marked","unchecked","livefindings","locked"};
            final String filter=routes[ti];
            tile.setMinimumHeight(Ui.dp(this,Theme.TOUCH));
            tile.setOnClickListener(v->startActivity(new Intent(this,FindingsActivity.class).putExtra(Command.DRILL,filter)));
            tiles.addView(tile, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        body.addView(tiles);

        // the three quick actions sit under the list too: picking an area is the job, these are beside it
        TextView actHead = Ui.text(this, Strings.t("l10n.mainactivity.f1a7344f8"), 10.5f, Theme.FAINT, true);
        LinearLayout.LayoutParams ahlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ahlp.topMargin = Ui.dp(this, Theme.SP16);
        ahlp.bottomMargin = Ui.dp(this, Theme.SP8);
        body.addView(actHead, ahlp);
        // ---- actions ----
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setLayoutDirection(Theme.layoutDir());
        actions.setGravity(Gravity.CENTER_VERTICAL);

        TextView day = Ui.text(this, Strings.t("l10n.mainactivity.eb80549c0"), 12.5f, 0xFFFFFFFF, true);
        day.setGravity(Gravity.CENTER);
        day.setPadding(0, Ui.dp(this, 13), 0, Ui.dp(this, 13));
        day.setBackground(Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0));
        day.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, DailyActivity.class));
            }
        });
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        dlp.leftMargin = Ui.dp(this, 3);
        actions.addView(day, dlp);

        TextView sess = Ui.text(this, Strings.t("l10n.mainactivity.54199107b"), 12.5f, Theme.INK, true);
        sess.setGravity(Gravity.CENTER);
        sess.setPadding(0, Ui.dp(this, 13), 0, Ui.dp(this, 13));
        sess.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        sess.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SessionActivity.class));
            }
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        slp.leftMargin = Ui.dp(this, 3);
        slp.rightMargin = Ui.dp(this, 3);
        actions.addView(sess, slp);

        TextView find = Ui.text(this, Command.findingCount(finds,false), 12.5f, Theme.INK, true);
        find.setGravity(Gravity.CENTER);
        find.setPadding(0, Ui.dp(this, 13), 0, Ui.dp(this, 13));
        find.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        find.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, FindingsActivity.class).putExtra(Command.DRILL,"livefindings"));
            }
        });
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        flp.rightMargin = Ui.dp(this, 3);
        actions.addView(find, flp);
        body.addView(actions);

    }

    /** The areas as the search and the sort leave them. Empty results say so instead of showing nothing. */
    private void fillAreas() {
        if (areaList == null || areas == null) return;
        areaList.removeAllViews();
        ArrayList<Content.Area> list = new ArrayList<Content.Area>();
        String f = filter == null ? "" : filter.toLowerCase(java.util.Locale.ROOT);
        for (Content.Area a : areas) {
            if (f.length() > 0 && (a.code == null || a.name == null
                    || !(a.code.toLowerCase().contains(f) || a.name.toLowerCase().contains(f) || Ui.areaName(a).toLowerCase(java.util.Locale.ROOT).contains(f)))) continue;
            list.add(a);
        }
        if (sortMode == 1) {
            java.util.Collections.sort(list, new java.util.Comparator<Content.Area>() {
                public int compare(Content.Area x, Content.Area y) {
                    return Model.areaStat(x, state).fill - Model.areaStat(y, state).fill;
                }
            });
        } else if (sortMode == 2) {
            java.util.Collections.sort(list, new java.util.Comparator<Content.Area>() {
                public int compare(Content.Area x, Content.Area y) {
                    return Model.areaStat(y, state).finds - Model.areaStat(x, state).finds;
                }
            });
        } else if (sortMode == 3) {
            java.util.Collections.sort(list, new java.util.Comparator<Content.Area>() {
                public int compare(Content.Area x, Content.Area y) {
                    return coreCount(y) - coreCount(x);
                }
            });
        }
        if (list.isEmpty()) {
            areaList.addView(Ui.empty(this, Strings.t("l10n.mainactivity.549ee0767"),
                    Strings.t("l10n.mainactivity.6d83fa835")));
            return;
        }
        for (Content.Area a : list) areaList.addView(areaCard(a));
    }

    private int coreCount(Content.Area a) {
        int n = 0;
        for (Content.Item it : a.items) if (it.core) n++;
        return n;
    }

    private String sortName() {
        if (sortMode == 1) return Strings.t("l10n.mainactivity.72dd06f18");
        if (sortMode == 2) return Strings.t("l10n.mainactivity.23c04ca32");
        if (sortMode == 3) return Strings.t("l10n.mainactivity.a6c606954");
        return Strings.t("l10n.mainactivity.8c920f9ab");
    }

    /** The guard: show what is still open, then let him close anyway. */
    private void closeSession() {
        ArrayList<Content.Area> all = areas == null ? Site.apply(Content.areas(this), new State(this)) : areas;
        Guard.Report g = Guard.check(all, state);
        if (g.clean()) {
            confirmClose(null);
            return;
        }
        // open drafts block the close outright: the text he typed has to be saved or cleared first
        if (!g.drafts.isEmpty()) {
            StringBuilder d = new StringBuilder();
            d.append(Strings.t("l10n.mainactivity.4fa113533")).append(Ui.number(g.drafts.size())).append(Strings.t("l10n.mainactivity.6e81f9889"))
                    .append('\n');
            for (int i = 0; i < Math.min(g.drafts.size(), 4); i++) {
                State.Draft one = g.drafts.get(i);
                d.append("• ").append(one.id).append(" · ").append(one.firstLine()).append('\n');
            }
            if (g.drafts.size() > 4) d.append(Strings.t("l10n.mainactivity.304117b6c")).append(Ui.number(g.drafts.size() - 4)).append(Strings.t("l10n.mainactivity.82ab27e69"));
            d.append(Strings.t("l10n.mainactivity.9becc1334"));
            final State.Draft first = g.drafts.get(0);
            AlertDialog draftDialog = new AlertDialog.Builder(this)
                    .setTitle(Strings.t("l10n.mainactivity.82891b6b7"))
                    .setMessage(d.toString().trim())
                    .setPositiveButton(Strings.t("l10n.mainactivity.db0ff5f3c"), new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dlg, int w) {
                            Intent i = new Intent(MainActivity.this, FindingActivity.class);
                            i.putExtra("code", first.code);
                            i.putExtra("id", first.id);
                            startActivity(i);
                        }
                    })
                    .setNegativeButton(Strings.t("l10n.mainactivity.536dc605c"), null)
                    .create();
            showDialog(draftDialog);
            return;
        }
        StringBuilder msg = new StringBuilder();
        if (!g.criticals.isEmpty()) {
            msg.append(Strings.t("l10n.mainactivity.6d14e7156")).append(Ui.number(g.criticals.size())).append("):\n");
            for (int i = 0; i < Math.min(g.criticals.size(), 5); i++) {
                Guard.Item it = g.criticals.get(i);
                msg.append("• ").append(it.id).append(" · ").append(Ui.areaName(it.code, it.areaName)).append('\n');
            }
            if (g.criticals.size() > 5) msg.append(Strings.t("l10n.mainactivity.304117b6c")).append(Ui.number(g.criticals.size() - 5)).append(Strings.t("l10n.mainactivity.82ab27e69"));
            msg.append('\n');
        }
        if (!g.cores.isEmpty()) {
            msg.append(Strings.t("l10n.mainactivity.d03e98a5d")).append(Ui.number(g.cores.size())).append('\n');
            for (int i = 0; i < Math.min(g.cores.size(), 3); i++) {
                msg.append("• ").append(g.cores.get(i).id).append('\n');
            }
            if (g.cores.size() > 3) msg.append(Strings.t("l10n.mainactivity.304117b6c")).append(Ui.number(g.cores.size() - 3)).append(Strings.t("l10n.mainactivity.82ab27e69"));
            msg.append('\n');
        }
        if (!g.unclosedAreas.isEmpty()) {
            msg.append(Strings.t("l10n.mainactivity.52dd63419")).append(Ui.number(g.unclosedAreas.size())).append('\n');
            for (int i = 0; i < Math.min(g.unclosedAreas.size(), 4); i++) {
                msg.append("• ").append(g.unclosedAreas.get(i)).append('\n');
            }
            if (g.unclosedAreas.size() > 4) msg.append(Strings.t("l10n.mainactivity.304117b6c")).append(Ui.number(g.unclosedAreas.size() - 4)).append(Strings.t("l10n.mainactivity.82ab27e69"));
        }
        if (!g.highNa.isEmpty()) {
            if (msg.length() > 0) msg.append('\n');
            msg.append(Strings.t("l10n.mainactivity.3b05b0d51")).append(Ui.number(g.naThreshold)).append(Strings.t("l10n.mainactivity.911dc434d"))
                    .append(Ui.number(g.highNa.size())).append('\n');
            for (int i = 0; i < Math.min(g.highNa.size(), 4); i++) {
                msg.append("• ").append(g.highNa.get(i)).append('\n');
            }
            if (g.highNa.size() > 4) msg.append(Strings.t("l10n.mainactivity.304117b6c")).append(Ui.number(g.highNa.size() - 4)).append(Strings.t("l10n.mainactivity.82ab27e69"));
        }
        confirmClose(msg.toString().trim());
    }

    private void confirmClose(String guardText) {
        AlertDialog.Builder d = new AlertDialog.Builder(this)
                .setTitle(guardText == null ? Strings.t("l10n.mainactivity.1fcd2df93") : Strings.t("l10n.mainactivity.3f23b85ef"))
                .setMessage(guardText == null
                        ? Strings.t("l10n.mainactivity.efc628cd5")
                        : guardText)
                .setPositiveButton(guardText == null ? Strings.t("l10n.mainactivity.c53c69646") : Strings.t("l10n.mainactivity.f4254c824"),
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dlg, int w) {
                                Sessions.close(MainActivity.this);
                                build();
                            }
                        })
                .setNegativeButton(guardText == null ? Strings.t("l10n.mainactivity.98df46fbd") : Strings.t("l10n.mainactivity.536dc605c"), null);
        showDialog(d.create());
    }

    private void showDialog(AlertDialog dialog) {
        if (dialog.getWindow() != null) dialog.getWindow().getDecorView().setLayoutDirection(Theme.layoutDir());
        dialog.show();
    }

    private View areaCard(final Content.Area a) {
        boolean broken = a.error != null;
        Model.AreaStat st = Model.areaStat(a, state);
        boolean done = !broken && st.done;

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        card.setPadding(Ui.dp(this, 12), Ui.dp(this, Theme.PAD_CARD), Ui.dp(this, 12), Ui.dp(this, Theme.PAD_CARD));
        card.setBackground(Ui.round(this, done ? Theme.OK_SOFT : Theme.CARD, Theme.R_CARD,
                broken ? Theme.LINE : (done ? Theme.OK : Theme.LINE), Theme.BORDER ? 1 : 0));
        card.setElevation(Ui.dp(this, Theme.ELEV_CARD));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setLayoutDirection(Theme.layoutDir());
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView code = Ui.text(this, a.code, 10.5f, Theme.INK, true);
        code.setPadding(Ui.dp(this, 5), Ui.dp(this, 2), Ui.dp(this, 5), Ui.dp(this, 2));
        code.setBackground(Ui.round(this, Theme.PRIMARY_SOFT, Theme.R_BADGE, 0, 0));
        top.addView(ModuleIcons.forArea(this, a.code));
        top.addView(code);

        TextView name = Ui.text(this, Ui.areaName(a), Theme.T_NAME, broken ? Theme.FAINT : Theme.INK, true);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        nlp.rightMargin = Ui.dp(this, 8);
        nlp.leftMargin = Ui.dp(this, 8);
        top.addView(name, nlp);

        if (!broken) {
            int ok = st.ok;
            LinearLayout score = new LinearLayout(this);
            score.setOrientation(LinearLayout.HORIZONTAL);
            score.setLayoutDirection(Theme.layoutDir());
            score.setGravity(Gravity.CENTER_VERTICAL);
            score.addView(Ui.text(this, Ui.number(ok), Theme.T_META + 1.5f, Theme.INK, true));
            TextView mid = Ui.text(this, Strings.t("l10n.mainactivity.5b41fc65a"), Theme.T_META, Theme.FAINT, false);
            score.addView(mid);
            score.addView(Ui.text(this, Ui.number(st.total), Theme.T_META + 1.5f, Theme.INK, true));
            top.addView(score);
        }
        card.addView(top);

        if (broken) {
            TextView err = Ui.text(this, a.error, 12, Theme.CRIT, false);
            LinearLayout.LayoutParams elp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            elp.topMargin = Ui.dp(this, 6);
            card.addView(err, elp);
        } else {
            int ok = st.ok;
            int total = st.total;
            int finds = st.finds;
            int pct = st.fill;

            LinearLayout track = new LinearLayout(this);
            track.setOrientation(LinearLayout.HORIZONTAL);
            track.setLayoutDirection(Theme.layoutDir());
            track.setBackground(Ui.round(this, Theme.TRACK, 2, 0, 0));
            View fill = new View(this);
            fill.setBackground(Ui.round(this, done ? Theme.OK : Theme.ACCENT, 2, 0, 0));
            track.addView(fill, new LinearLayout.LayoutParams(0, Ui.dp(this, 6), pct));
            View rest = new View(this);
            track.addView(rest, new LinearLayout.LayoutParams(0, Ui.dp(this, 6), Math.max(100 - pct, 0)));
            LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 6));
            tlp.topMargin = Ui.dp(this, 9);
            card.addView(track, tlp);

            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            line.setLayoutDirection(Theme.layoutDir());
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.addView(Ui.text(this, Strings.t("l10n.mainactivity.444518e3b") + Ui.number(st.core), 10.5f, Theme.MUTED, false));

            LinearLayout mix = new LinearLayout(this);
            mix.setOrientation(LinearLayout.HORIZONTAL);
            mix.setLayoutDirection(Theme.layoutDir());
            int[] sevs = {st.crit, st.maj, st.min};
            int[] cols = {Theme.CRIT, Theme.MAJ, Theme.MIN};
            for (int i = 0; i < 3; i++) {
                View seg = new View(this);
                seg.setBackgroundColor(cols[i]);
                mix.addView(seg, new LinearLayout.LayoutParams(0, Ui.dp(this, 5), Math.max(sevs[i], 0) + 1));
            }
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(Ui.dp(this, 56), Ui.dp(this, 5));
            mlp.rightMargin = Ui.dp(this, 10);
            mlp.leftMargin = Ui.dp(this, 10);
            line.addView(mix, mlp);

            TextView fl = Ui.text(this, finds > 0 ? Command.findingCount(finds,false) : Strings.t("l10n.mainactivity.559db8735"),
                    10.5f, finds > 0 ? Theme.CRIT : Theme.FAINT, finds > 0);
            LinearLayout.LayoutParams fllp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            fl.setGravity(Gravity.END);
            line.addView(fl, fllp);

            LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.topMargin = Ui.dp(this, 8);
            card.addView(line, llp);

            card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i = new Intent(MainActivity.this, AreaActivity.class);
                    i.putExtra("code", a.code);
                    startActivity(i);
                }
            });
        }

        LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Ui.dp(this, Theme.GAP_CARD);
        card.setLayoutParams(clp);
        return card;
    }
    /** The focused tour: an entry point when there is none, and a banner that names its scope when there is. */
    private View focusBox() {
        org.json.JSONObject focus = state.focus();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(Theme.layoutDir());
        box.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        LinearLayout.LayoutParams blp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.setMargins(Ui.dp(this, 12), Ui.dp(this, 4), Ui.dp(this, 12), Ui.dp(this, 4));
        box.setLayoutParams(blp);
        if (!Scope.active(focus)) {
            box.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
            TextView go = Ui.text(this, Strings.t("focus.entry"), 12.5f, Theme.ACCENT, true);
            go.setMinHeight(Ui.dp(this, Theme.TOUCH));
            go.setOnClickListener(v -> startActivity(new Intent(this, FocusActivity.class)));
            box.addView(go);
            return box;
        }
        box.setBackground(Ui.round(this, Theme.ACCENT_SOFT, Theme.R_CARD, Theme.ACCENT, 1));
        int items = Scope.total(focus, areas);
        int reach = Scope.areas(focus, areas);
        TextView line = Ui.text(this, Strings.f("focus.banner", Ui.number(items), Ui.number(reach)), 12.5f, Theme.INK, true);
        box.addView(line);
        TextView clear = Ui.text(this, Strings.t("focus.clear"), 11.5f, Theme.MUTED, true);
        clear.setMinHeight(Ui.dp(this, Theme.TOUCH));
        clear.setOnClickListener(v -> {
            new State(this).clearFocus();
            Toast.makeText(this, Strings.t("focus.cleared"), Toast.LENGTH_SHORT).show();
            build();
        });
        box.addView(clear);
        return box;
    }

}
