package com.hassan.jawla;

import android.app.Activity;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

import java.util.ArrayList;

/**
 * «التحليلات»: one screen, numbers first, read only from the closed sessions on this phone.
 *
 * Below three closed sessions it says so and shows nothing else, because two sessions are not a
 * trend and a made-up trend is worse than a blank screen.
 */
public class AnalyticsActivity extends Activity {

    private State state;
    private static final String METRIC="analytics_metric", GROUP="analytics_group";
    private LinearLayout body;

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

        LinearLayout header = Ui.header(this, Strings.t("l10n.analyticsactivity.69c86923c"), Strings.t("l10n.analyticsactivity.e2609473b"),
                Strings.t("l10n.analyticsactivity.f4a3ef8fc"), new View.OnClickListener() {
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

        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setLayoutDirection(Theme.layoutDir());
        root.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));


        Nav.attach(this, page, "nav.analytics");
        setContentView(Ui.constrain(this, page));
        String drill = getIntent().getStringExtra(METRIC);
        if (drill == null) fill();
        else evidence(drill,getIntent().getStringExtra(GROUP));
    }

    private Intel.Board metrics() {
        return Intel.build(Issues.all(this), Capa.all(this), Sessions.snapshots(this),
                Site.apply(Content.areas(this),state),Issues.categories(this),new Intel.Filter(),Command.today());
    }

    private void evidence(String key,String group) {
        Intel.Item selected=null;
        for(Intel.Item i:metrics().items) if(i.key.equals(key)) { selected=i; break; }
        if(selected==null) return;
        body.addView(Ui.text(this,selected.title,18,Theme.INK,true));
        body.addView(Ui.text(this,selected.value+" · "+selected.denominator,13,Theme.INK,true));
        body.addView(Ui.text(this,selected.note,12,Theme.MUTED,false));
        if(selected.evidence.isEmpty()) {
            body.addView(Ui.text(this,selected.whyNot.isEmpty()?Strings.t("kpi.filter.none"):selected.whyNot,13,Theme.MUTED,false));
            return;
        }
        java.util.LinkedHashMap<String,ArrayList<Intel.Evidence>> groups = new java.util.LinkedHashMap<>();
        for(Intel.Evidence e:selected.evidence) groups.computeIfAbsent(e.group,k->new ArrayList<>()).add(e);
        if(group==null && !(groups.size()==1 && groups.containsKey(""))) {
            for(String g:groups.keySet()) {
                ArrayList<Intel.Evidence> rows=groups.get(g); final String chosen=g;
                String title = g.isEmpty() ? selected.title : "coverage".equals(key) ? Ui.areaName(g,g)
                        : "recurring".equals(key) ? rows.get(0).title+" · "+Ui.areaName(rows.get(0).code,rows.get(0).code) : g;
                addEvidenceDoor(title,Command.rowCount(rows.size()),v->startActivity(new Intent(this,AnalyticsActivity.class)
                        .putExtra(METRIC,key).putExtra(GROUP,chosen)));
            }
            return;
        }
        ArrayList<Intel.Evidence> records=groups.get(group==null ? "" : group);
        if(records==null||records.isEmpty()) { body.addView(Ui.text(this,Strings.t("kpi.filter.none"),13,Theme.MUTED,false));return; }
        body.addView(Ui.text(this,Command.rowCount(records.size()),12,Theme.INK,true));
        for(Intel.Evidence row:records) {
            Intent dest;
            switch(row.type) {
                case "issue":dest=new Intent(this,IssueActivity.class).putExtra("id",row.id);break;
                case "capa":dest=new Intent(this,CapaEditActivity.class).putExtra("id",row.id);break;
                case "session":dest=new Intent(this,ArchiveActivity.class).putExtra("id",row.id);break;
                case "archive_item":dest=new Intent(this,FindingActivity.class).putExtra("archive_session",row.id)
                        .putExtra("id",row.title).putExtra("code",row.code);break;
                default:dest=new Intent(this,FindingActivity.class).putExtra(Command.DRILL,"coverage").putExtra("id",row.id).putExtra("code",row.code);
            }
            addEvidenceDoor(row.title,row.detail,v->startActivity(dest));
        }
    }

    private void addEvidenceDoor(String title,String note, View.OnClickListener open) {
        LinearLayout.LayoutParams lp=Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin=Ui.dp(this,7);
        body.addView(VisualUi.actionRow(this,R.drawable.ic_module_document,3,title,note,open),lp);
    }

    /**
     * His Phase 7 list, drawn from every record on the phone and not only from the closed sessions:
     * the quality log, the CAPA register and the sessions together. Each line carries its period, its
     * denominator and the sample it rests on, and where the sample is too small it says why instead of
     * drawing a chart.
     */
    private void qualityBoard(LinearLayout parent) {
        Intel.Board board = metrics();

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setLayoutDirection(Theme.layoutDir());
        TextView t = Ui.text(this, Strings.t("l10n.analyticsactivity.9511d3ec9"), 15, Theme.INK, true);
        head.addView(t);
        TextView sub = Ui.text(this, Strings.t("l10n.analyticsactivity.468ac7df8"), 10, Theme.FAINT, false);
        head.addView(sub);
        parent.addView(head);

        TextView scope = Ui.text(this, board.filter.describe(), 10.5f, Theme.MUTED, false);
        scope.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
        scope.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, Theme.BORDER ? 1 : 0));
        LinearLayout.LayoutParams slp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(this, 6);
        parent.addView(scope, slp);

        for (Intel.Item it : board.items) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutDirection(Theme.layoutDir());
            card.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
            card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
            card.setElevation(Theme.ELEV_CARD);
            LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.topMargin = Ui.dp(this, 8);
            card.setLayoutParams(clp);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(Theme.layoutDir());
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView title = Ui.text(this, it.title, 12, Theme.INK, true);
            row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView value = Ui.text(this, it.value, 16, Theme.ACCENT, true);
            row.addView(value);
            card.addView(row);

            TextView note = Ui.text(this, it.note, 10.5f, Theme.MUTED, false);
            LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = Ui.dp(this, 4);
            card.addView(note, nlp);

            if (it.chart) {
                for (Intel.Bar bar : it.bars) {
                    LinearLayout brow = new LinearLayout(this);
                    brow.setOrientation(LinearLayout.HORIZONTAL);
                    brow.setLayoutDirection(Theme.layoutDir());
                    TextView label = Ui.text(this, bar.label, 10, Theme.INK, false);
                    brow.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    TextView num = Ui.text(this, Ui.number(bar.value), 10, Theme.MUTED, true);
                    brow.addView(num);
                    LinearLayout.LayoutParams blp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    blp.topMargin = Ui.dp(this, 3);
                    card.addView(brow, blp);
                    if (!bar.itemSession.isEmpty()) {
                        brow.setMinimumHeight(Ui.dp(this,Theme.TOUCH));
                        brow.setOnClickListener(v->startActivity(new Intent(this,ArchiveActivity.class).putExtra("id",bar.itemSession)));
                    } else {
                        boolean known=false;
                        for(Intel.Evidence record:it.evidence) if(record.group.equals(bar.group)) {known=true;break;}
                        if(known) {
                            brow.setMinimumHeight(Ui.dp(this,Theme.TOUCH));
                            brow.setOnClickListener(v->startActivity(new Intent(this,AnalyticsActivity.class).putExtra(METRIC,it.key).putExtra(GROUP,bar.group)));
                        }
                    }


                    View track = new View(this);
                    track.setBackgroundColor(Theme.TRACK);
                    LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 4));
                    tlp.topMargin = Ui.dp(this, 2);
                    card.addView(track, tlp);

                    View fill = new View(this);
                    fill.setBackgroundColor(Theme.ACCENT);
                    int pct = Math.max(0, Math.min(100, bar.pct));
                    LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(0, Ui.dp(this, 4));
                    flp.weight = pct;
                    flp.topMargin = -Ui.dp(this, 4);
                    LinearLayout barRow = new LinearLayout(this);
                    barRow.setOrientation(LinearLayout.HORIZONTAL);
                    barRow.setLayoutDirection(Theme.layoutDir());
                    barRow.addView(fill, flp);
                    barRow.addView(new View(this), new LinearLayout.LayoutParams(0, Ui.dp(this, 4), Math.max(1, 100 - pct)));
                    card.addView(barRow);
                }
            } else if (it.whyNot.length() > 0) {
                TextView why = Ui.text(this, Strings.t("l10n.analyticsactivity.1438462b0") + it.whyNot, 10, Theme.MAJ_INK, false);
                LinearLayout.LayoutParams wlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                wlp.topMargin = Ui.dp(this, 4);
                card.addView(why, wlp);
            }

            TextView foot = Ui.text(this, Strings.t("l10n.analyticsactivity.c58d553ab") + it.period + Strings.t("l10n.analyticsactivity.5741683a5") + it.denominator, 9.5f, Theme.FAINT, false);
            LinearLayout.LayoutParams flp2 = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp2.topMargin = Ui.dp(this, 6);
            card.addView(foot, flp2);
            card.addView(Ui.text(this, Strings.f("analytics.sample", Ui.number(it.sample)), 9.5f, Theme.MUTED, false));
            TextView details=Ui.text(this,Strings.t("kpi.open")+(Theme.rtl()?"  ‹":"  ›"),12,Theme.ACCENT,true);
            details.setMinHeight(Ui.dp(this,Theme.TOUCH)); details.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            View.OnClickListener drill=v->startActivity(new Intent(this,AnalyticsActivity.class).putExtra(METRIC,it.key));
            details.setOnClickListener(drill); card.setOnClickListener(drill); card.addView(details);
            parent.addView(card);
        }

        TextView caveat = Ui.text(this, board.caveat, 10, Theme.MUTED, false);
        LinearLayout.LayoutParams clp2 = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp2.topMargin = Ui.dp(this, 8);
        clp2.bottomMargin = Ui.dp(this, 14);
        parent.addView(caveat, clp2);
    }

    private void fill() {
        if (body == null) return;
        body.removeAllViews();
        qualityBoard(body);
        ArrayList<Sessions.Snapshot> snaps = Sessions.snapshots(this);
        Analytics.Report r = Analytics.run(snaps, state, Site.apply(Content.areas(this), state));

        if (!r.enough || r.sessions < Intel.MIN_TREND) {
            // what the sessions he does have actually hold, then the honest line about the trend
            Analytics.Basics b = Analytics.basics(snaps, state, Site.apply(Content.areas(this), state));
            if (b.sessions > 0) {
                body.addView(Ui.text(this, b.sessions == 1 ? Strings.t("l10n.analyticsactivity.ba27f81af") : Ui.number(b.sessions) + Strings.t("l10n.analyticsactivity.efb4f427a"),
                        14, Theme.INK, true));
                int[] vals = {b.findings, b.crit, b.maj, b.itemsWithFindings, b.areasTouched};
                String[] labels = {"finding", Strings.t("l10n.analyticsactivity.578fc664c"), Strings.t("l10n.analyticsactivity.ee77c6c70"), Strings.t("l10n.analyticsactivity.01db18242"), Strings.t("l10n.analyticsactivity.a5fdde6cb")};
                // two rows, so each digit gets real width: a bare Arabic-Indic digit is a thin stroke
                // and five of them across 390dp leaves it too small to read
                int[][] rows = {{0, 1, 2}, {3, 4}};
                for (int[] row : rows) {
                    LinearLayout tilesRow = new LinearLayout(this);
                    tilesRow.setOrientation(LinearLayout.HORIZONTAL);
                    tilesRow.setLayoutDirection(Theme.layoutDir());
                    for (int i : row) {
                        LinearLayout tile = new LinearLayout(this);
                        tile.setOrientation(LinearLayout.HORIZONTAL);
                        tile.setLayoutDirection(Theme.layoutDir());
                        tile.setGravity(android.view.Gravity.CENTER);
                        TextView num = Ui.text(this, Ui.number(vals[i]), 22, i == 1 && vals[i] > 0 ? Theme.CRIT : Theme.INK, true);
                        TextView lab = Ui.text(this, labels[i], 12, Theme.MUTED, false);
                        lab.setPadding(Ui.dp(this, 5), 0, 0, 0);
                        tile.addView(num);
                        tile.addView(lab);
                        tilesRow.addView(tile, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    }
                    if (row.length < 3) {
                        tilesRow.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
                    }
                    LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rlp.topMargin = Ui.dp(this, 6);
                    body.addView(tilesRow, rlp);
                }
                body.addView(Ui.text(this, Ui.number(b.oks) + Strings.t("l10n.analyticsactivity.f6f7f77ba") + Ui.number(b.na) + Strings.t("l10n.analyticsactivity.bc8b1d4bc"),
                        11, Theme.MUTED, false));
                body.addView(Chart.severity(this, b.crit, b.maj, b.min, b.obs),
                        Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                TextView noTrend = Ui.text(this, Strings.t("l10n.analyticsactivity.ed13af8ec") + Ui.number(Intel.MIN_TREND)
                        + Strings.t("l10n.analyticsactivity.ce1681514"), 11, Theme.MUTED, false);
                LinearLayout.LayoutParams ntlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                ntlp.topMargin = Ui.dp(this, 10);
                body.addView(noTrend, ntlp);
                return;
            }
            body.addView(Ui.text(this, Strings.t("l10n.analyticsactivity.09aee547c") + Ui.number(r.sessions) + Strings.t("l10n.analyticsactivity.acec1216a")
                    + Ui.number(Intel.MIN_TREND) + ".", 14, Theme.INK, true));
            TextView why = Ui.text(this, Strings.t("l10n.analyticsactivity.614cb94de")
                    + Ui.number(Intel.MIN_TREND) + Strings.t("l10n.analyticsactivity.43893e33d")
                    + Strings.t("l10n.analyticsactivity.cc2b35fb7") + Ui.number(Math.max(0, Intel.MIN_TREND - r.sessions)) + Strings.t("l10n.analyticsactivity.9f6ee036e"),
                    11.5f, Theme.MUTED, false);
            LinearLayout.LayoutParams wlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wlp.topMargin = Ui.dp(this, 8);
            body.addView(why, wlp);
            return;
        }

        // the recurrence rate, with its formula printed under it
        head(Strings.t("l10n.analyticsactivity.1cafd4c03"));
        body.addView(Ui.text(this, Ui.number(r.overall.pct) + Strings.t("l10n.analyticsactivity.a367d4888"), 26, Theme.ACCENT, true));
        TextView f = Ui.text(this, Analytics.formula(false), 10, Theme.FAINT, false);
        LinearLayout.LayoutParams flp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = Ui.dp(this, 4);
        body.addView(f, flp);
        body.addView(Ui.text(this, Ui.number(r.overall.repeats) + Strings.t("l10n.analyticsactivity.5b41fc65a") + Ui.number(r.overall.findings)
                + Strings.t("l10n.analyticsactivity.1c6c959f5") + Ui.number(r.sessions) + Strings.t("l10n.analyticsactivity.9be158b56"), 11, Theme.MUTED, false));

        // the effectiveness figure, named for what it measures
        head(Strings.t("l10n.analyticsactivity.0f38dd44a"));
        body.addView(Ui.text(this, Ui.number(r.effectiveness.pct) + Strings.t("l10n.analyticsactivity.a367d4888"), 22, Theme.INK, true));
        body.addView(Ui.text(this, Ui.number(r.itemsRepeated) + Strings.t("l10n.analyticsactivity.5b41fc65a") + Ui.number(r.itemsWithFindings)
                + Strings.t("l10n.analyticsactivity.a3431dd66"), 11, Theme.MUTED, false));
        TextView en = Ui.text(this, Analytics.effectivenessNote(false), 10, Theme.FAINT, false);
        LinearLayout.LayoutParams enlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        enlp.topMargin = Ui.dp(this, 3);
        body.addView(en, enlp);

        // ---- the four visuals, each with its numbers still written under it ----
        head(Strings.t("l10n.analyticsactivity.179a2149c"));
        body.addView(Chart.trend(this, r.trend, Theme.TEAL),
                Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        int crit = 0, maj = 0, min = 0, obs = 0;
        for (Analytics.TrendPoint tp : r.trend) {
            crit += tp.crit;
            maj += tp.maj;
            min += tp.min;
            obs += tp.obs;
        }
        head(Strings.t("l10n.analyticsactivity.39bad6633"));
        body.addView(Chart.severity(this, crit, maj, min, obs),
                Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ArrayList<Analytics.Repeated> top = new ArrayList<Analytics.Repeated>(r.repeated);
        java.util.Collections.sort(top, new java.util.Comparator<Analytics.Repeated>() {
            public int compare(Analytics.Repeated a, Analytics.Repeated b) {
                return b.sessions - a.sessions;
            }
        });
        if (top.size() > 10) top = new ArrayList<Analytics.Repeated>(top.subList(0, 10));
        if (!top.isEmpty()) {
            head(Strings.t("l10n.analyticsactivity.9d57b5097"));
            body.addView(Chart.pareto(this, top, Theme.MAJ),
                    Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // areas against sessions: the grid is read off the same closed sessions the rest of the screen reads
        ArrayList<Sessions.Snapshot> heatSnaps = Sessions.snapshots(this);
        ArrayList<String> areaNames = new ArrayList<String>();
        ArrayList<String> sessionNames = new ArrayList<String>();
        int[][] cells = heatCells(heatSnaps, areaNames, sessionNames);
        if (areaNames.size() > 0 && sessionNames.size() > 0) {
            head(Strings.t("l10n.analyticsactivity.b1865d1b6"));
            body.addView(Chart.heat(this, areaNames, sessionNames, cells, Theme.CRIT),
                    Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // the trend, oldest to newest, as numbers and a row of blocks
        head(Strings.t("l10n.analyticsactivity.61714b24f"));
        for (Analytics.TrendPoint tp : r.trend) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setLayoutDirection(Theme.layoutDir());
            row.setPadding(0, Ui.dp(this, 5), 0, Ui.dp(this, 5));
            row.addView(Ui.text(this, tp.name + " · " + Command.findingCount(tp.crit + tp.maj + tp.min + tp.obs,false),
                    11.5f, Theme.INK, true));
            row.addView(Ui.text(this, Strings.t("l10n.analyticsactivity.f0a156c07") + Ui.number(tp.crit) + Strings.t("l10n.analyticsactivity.d976ae3e7") + Ui.number(tp.maj)
                    + Strings.t("l10n.analyticsactivity.7784e582d") + Ui.number(tp.min) + Strings.t("l10n.analyticsactivity.be5547ad3") + Ui.number(tp.obs), 10.5f, Theme.MUTED, false));
            row.addView(bars(tp.crit, tp.maj, tp.min));
            if(!tp.sessionId.isEmpty()) row.setOnClickListener(v->startActivity(new Intent(this,ArchiveActivity.class).putExtra("id",tp.sessionId)));
            body.addView(row);
        }

        // the repeated items
        head(Strings.t("l10n.analyticsactivity.89446c542"));
        if (r.repeated.isEmpty()) {
            body.addView(Ui.text(this, Strings.t("l10n.analyticsactivity.2ca94b76d"), 11.5f, Theme.MUTED, false));
        }
        for (Analytics.Repeated rep : r.repeated) {
            LinearLayout card = card();
            card.addView(Ui.text(this, rep.id + " · " + Ui.areaName(rep.code, rep.areaName), 11.5f, Theme.INK, true));
            card.addView(Ui.text(this, itemText(rep), 11, Theme.MUTED, false));
            String dates = "";
            for (int i = 0; i < rep.dates.size(); i++) {
                if (i > 0) dates += " · ";
                dates += Ui.dayTime(rep.dates.get(i));
            }
            card.addView(Ui.text(this, Strings.t("l10n.analyticsactivity.0f26142d0") + Ui.number(rep.sessions) + Strings.t("l10n.analyticsactivity.0f3107060")
                    + Ui.number(rep.dates.size()) + ": " + dates, 10, Theme.FAINT, false));
            if (rep.persistent) {
                TextView badge = Ui.text(this, Strings.t("l10n.analyticsactivity.046850660"), 10, Theme.CRIT, true);
                badge.setPadding(Ui.dp(this, 7), Ui.dp(this, 3), Ui.dp(this, 7), Ui.dp(this, 3));
                badge.setBackground(Ui.round(this, Theme.CARD, Theme.R_BADGE, Theme.CRIT, 1));
                LinearLayout.LayoutParams blp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                blp.topMargin = Ui.dp(this, 5);
                card.addView(badge, blp);
            }
            card.setOnClickListener(v->startActivity(new Intent(this,AnalyticsActivity.class)
                    .putExtra(METRIC,"recurring").putExtra(GROUP,rep.code+"|"+rep.id)));
            body.addView(card);
        }

        // the criticals that keep coming back
        head(Strings.t("l10n.analyticsactivity.b76163bc0"));
        if (r.repeatCriticals.isEmpty()) {
            body.addView(Ui.text(this, Strings.t("l10n.analyticsactivity.6820d8e25"), 11.5f, Theme.MUTED, false));
        }
        for (Analytics.Repeated rep : r.repeatCriticals) {
            LinearLayout card = card();
            card.addView(Ui.text(this, Strings.t("l10n.analyticsactivity.6e44a7856") + rep.id + " · " + Ui.areaName(rep.code, rep.areaName), 11.5f, Theme.CRIT, true));
            card.addView(Ui.text(this, Strings.t("l10n.analyticsactivity.0f26142d0") + Ui.number(rep.sessions) + Strings.t("l10n.analyticsactivity.acc15e4ea"), 10.5f, Theme.MUTED, false));
            card.setOnClickListener(v->startActivity(new Intent(this,AnalyticsActivity.class)
                    .putExtra(METRIC,"recurring").putExtra(GROUP,rep.code+"|"+rep.id)));
            body.addView(card);
        }

        // the areas that are getting worse
        head(Strings.t("l10n.analyticsactivity.b1fc0d20a"));
        if (r.deteriorating.isEmpty()) {
            body.addView(Ui.text(this, Strings.t("l10n.analyticsactivity.9c473b9ba"), 11.5f, Theme.MUTED, false));
        }
        for (Analytics.Deteriorating d : r.deteriorating) {
            LinearLayout card = card();
            card.addView(Ui.text(this, Ui.areaName(d.code, d.name), 11.5f, Theme.INK, true));
            String steps = "";
            for (int i = 0; i < d.steps.size(); i++) {
                if (i > 0) steps += " ← ";
                steps += Ui.number(d.steps.get(i)) + Strings.t("l10n.analyticsactivity.a367d4888");
            }
            card.addView(Ui.text(this, steps + Strings.t("l10n.analyticsactivity.a863ca983") + Ui.number(d.drop) + Strings.t("l10n.analyticsactivity.f5e01d800"), 11, Theme.CRIT, true));
            body.addView(card);
        }

        // recurrence per area
        head(Strings.t("l10n.analyticsactivity.cd0c0c178"));
        for (Analytics.Rate rate : r.byArea) {
            body.addView(Ui.text(this, rate.name + " · " + Ui.number(rate.pct) + Strings.t("l10n.analyticsactivity.4fc64e489") + Ui.number(rate.repeats)
                    + Strings.t("l10n.analyticsactivity.5b41fc65a") + Ui.number(rate.findings) + ")", 11, Theme.INK, false));
        }

        // similar notes under different items, with his verdict
        head(Strings.t("l10n.analyticsactivity.346050a10"));
        if (r.similar.isEmpty()) {
            body.addView(Ui.text(this, Strings.t("l10n.analyticsactivity.0992d8bdf"), 11.5f, Theme.MUTED, false));
        }
        for (final Analytics.Pair pair : r.similar) {
            LinearLayout card = card();
            card.addView(Ui.text(this, pair.idA + " · " + pair.idB + Strings.t("l10n.analyticsactivity.f83db2977") + Ui.number(pair.score) + Strings.t("l10n.analyticsactivity.a367d4888"),
                    11.5f, Theme.INK, true));
            card.addView(Ui.text(this, pair.noteA, 11, Theme.MUTED, false));
            card.addView(Ui.text(this, pair.noteB, 11, Theme.MUTED, false));
            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setLayoutDirection(Theme.layoutDir());
            TextView same = Ui.text(this, Strings.t("l10n.analyticsactivity.ef795ca3f"), 11, Theme.INK, true);
            same.setGravity(Gravity.CENTER);
            same.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
            same.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
            same.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    state.setPairVerdict(Analytics.pairKey(pair), "same");
                    fill();
                }
            });
            TextView diff = Ui.text(this, Strings.t("l10n.analyticsactivity.df40ec110"), 11, Theme.INK, true);
            diff.setGravity(Gravity.CENTER);
            diff.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
            diff.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
            diff.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    state.setPairVerdict(Analytics.pairKey(pair), "different");
                    fill();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.leftMargin = Ui.dp(this, 3);
            lp.rightMargin = Ui.dp(this, 3);
            actions.addView(same, lp);
            actions.addView(diff, lp);
            LinearLayout.LayoutParams alp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alp.topMargin = Ui.dp(this, 7);
            card.addView(actions, alp);
            body.addView(card);
        }
    }

    private String itemText(Analytics.Repeated rep) {
        Content.Area a = Content.byCode(this, rep.code);
        if (a != null) {
            for (Content.Item it : a.items) if (it.id.equals(rep.id)) return it.displayText();
        }
        return "";
    }

    private void head(String text) {
        TextView t = Ui.text(this, text, 12, Theme.MUTED, true);
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 20);
        lp.bottomMargin = Ui.dp(this, 5);
        body.addView(t, lp);
    }

    private LinearLayout card() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        card.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 6);
        card.setLayoutParams(lp);
        return card;
    }

    /** A row of blocks for one session: critical, major, minor, drawn to the counts. */
    private View bars(int crit, int maj, int min) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        int total = crit + maj + min;
        int[] vals = {crit, maj, min};
        int[] cols = {Theme.CRIT, Theme.MAJ, Theme.MIN};
        for (int i = 0; i < 3; i++) {
            View v = new View(this);
            v.setBackgroundColor(cols[i]);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 6));
            lp.weight = total == 0 ? 0.0001f : (float) vals[i];
            lp.topMargin = Ui.dp(this, 4);
            lp.leftMargin = Ui.dp(this, 1);
            lp.rightMargin = Ui.dp(this, 1);
            row.addView(v, lp);
        }
        return row;
    }

    /**
     * Findings per area per closed session, for the grid. Read from the same snapshots the rest of the
     * screen reads; a session that never touched an area leaves a dash, not a zero.
     */
    private int[][] heatCells(ArrayList<Sessions.Snapshot> snaps, ArrayList<String> areaNames,
                              ArrayList<String> sessionNames) {
        java.util.LinkedHashMap<String, String> names = new java.util.LinkedHashMap<String, String>();
        ArrayList<Sessions.Snapshot> old = new ArrayList<Sessions.Snapshot>(snaps);
        java.util.Collections.sort(old, new java.util.Comparator<Sessions.Snapshot>() {
            public int compare(Sessions.Snapshot a, Sessions.Snapshot b) {
                return a.start == b.start ? 0 : (a.start < b.start ? -1 : 1);
            }
        });
        for (int i = 0; i < old.size(); i++) sessionNames.add(Strings.t("l10n.analyticsactivity.57af4f179") + Ui.number(i + 1));
        java.util.LinkedHashMap<String, int[]> perArea = new java.util.LinkedHashMap<String, int[]>();
        for (Sessions.Snapshot sn : old) {
            JSONObject areas = sn.json == null ? null : sn.json.optJSONObject("areas");
            if (areas == null) continue;
            for (java.util.Iterator<String> it = areas.keys(); it.hasNext(); ) {
                String code = it.next();
                JSONObject one = areas.optJSONObject(code);
                if (one == null) continue;
                int finds = 0;
                for (java.util.Iterator<String> i2 = one.keys(); i2.hasNext(); ) {
                    JSONObject e = one.optJSONObject(i2.next());
                    if (e != null && e.optString("sev", "").length() > 0) finds++;
                }
                int[] row = perArea.get(code);
                if (row == null) {
                    row = new int[old.size()];
                    java.util.Arrays.fill(row, -1);
                    perArea.put(code, row);
                }
                row[old.indexOf(sn)] = finds;
            }
        }
        int[][] cells = new int[perArea.size()][old.size()];
        int r = 0;
        for (java.util.Map.Entry<String, int[]> e : perArea.entrySet()) {
            areaNames.add(e.getKey());
            for (int c = 0; c < old.size(); c++) cells[r][c] = Math.max(0, e.getValue()[c]);
            r++;
        }
        return cells;
    }

}
