package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.widget.EditText;
import android.widget.Toast;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class FindingsActivity extends Activity {

    private State state;
    private String drill = "", drillArea = "";
    private int refClass = -1;

    private boolean metric() { return "coverage".equals(drill) || "compliance".equals(drill); }
    private boolean coverage() { return "coverage".equals(drill); }
    private String drillTitle() {
        switch (drill) {
            case "marked": return Strings.t("l10n.mainactivity.d48f4e3da");
            case "unchecked": return Strings.t("l10n.mainactivity.308c2bafd");
            case "locked": return Strings.t("l10n.mainactivity.1001325df");
            case "coverage": return Strings.t("l10n.command.c7baa572c");
            case "compliance": return Strings.t("l10n.command.643eb8e52");
            case "overdue": return Strings.t("l10n.command.d129cea11");
            case "livefindings": return Strings.t("l10n.commandactivity.de6330378");
            case "risk": return Strings.t("l10n.commandactivity.69d4c7df1");
            case "priority": return Strings.t("l10n.commandactivity.685a24a44");
            case "criticaltodo": return Strings.t("kpi.priority.critical");
            case "coretodo": return Strings.t("kpi.priority.core");
            case "triggers": return Strings.t("kpi.trigger.items");
            case "references": return Strings.t("references.scope");
            case "openfindings": return Strings.t("l10n.command.1d977f18f");
            default: return Strings.t("l10n.findingsactivity.b172fc1d3");
        }
    }
    private LinearLayout list, exportBox, root;
    /** What the list is showing: findings, one severity, the OK marks, or everything recorded. */
    private String mode = "FIND";
    private ArrayList<Model.Row> shown = new ArrayList<Model.Row>();

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        state = new State(this);
        String requested = getIntent().getStringExtra(Command.DRILL);
        if ("coverage".equals(requested) || "compliance".equals(requested)
                || "openfindings".equals(requested) || "overdue".equals(requested)
                || "livefindings".equals(requested) || "risk".equals(requested) || "priority".equals(requested)
                || "criticaltodo".equals(requested) || "coretodo".equals(requested)
                || "triggers".equals(requested) || "references".equals(requested)
                || "marked".equals(requested) || "unchecked".equals(requested) || "locked".equals(requested)) drill = requested;
        refClass = getIntent().getIntExtra("ref_class",-1);
        String area = getIntent().getStringExtra(Command.DRILL_AREA);
        if (area != null) drillArea = area;

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        LinearLayout header = Ui.header(this, Strings.t("l10n.findingsactivity.69c86923c"), drillTitle(), null, new View.OnClickListener() {
            public void onClick(View v) { finish(); }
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

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setLayoutDirection(Theme.layoutDir());
        root.addView(list, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        exportBox = new LinearLayout(this);
        exportBox.setOrientation(LinearLayout.HORIZONTAL);
        exportBox.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams elp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        elp.topMargin = Ui.dp(this, 16);
        root.addView(exportBox, elp);

        TextView csv = Ui.text(this, Strings.t("l10n.findingsactivity.8dfb0cb1f"), 13, 0xFFFFFFFF, true);
        csv.setGravity(Gravity.CENTER);
        csv.setPadding(0, Ui.dp(this, 13), 0, Ui.dp(this, 13));
        csv.setBackground(Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0));
        csv.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { share(true); }
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.leftMargin = Ui.dp(this, 4);
        exportBox.addView(csv, clp);

        TextView txt = Ui.text(this, Strings.t("l10n.findingsactivity.0a65a2006"), 13, Theme.INK, true);
        txt.setGravity(Gravity.CENTER);
        txt.setPadding(0, Ui.dp(this, 13), 0, Ui.dp(this, 13));
        txt.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        txt.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { share(false); }
        });
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.rightMargin = Ui.dp(this, 4);
        exportBox.addView(txt, tlp);


        setContentView(Ui.constrain(this, page));
        fill();
    }

    /** Every mark in this session, the OK ones included: the screen filters what it shows. */
    private ArrayList<Model.Row> rows() {
        return Model.recorded(Site.apply(Content.areas(this), state), state);
    }

    /** The rows the current filter keeps. The rule itself lives in Model so the harness can test it. */
    private ArrayList<Model.Row> filtered(ArrayList<Model.Row> all) {
        return Model.filterRecorded(all, mode);
    }

    private void metricSummary(ArrayList<Content.Area> areas) {
        Model.Totals totals = Model.totals(areas, state);
        int numerator = coverage() ? totals.checked : totals.oks;
        int denominator = coverage() ? totals.totalItems : totals.oks + totals.finds;
        summaryLine(numerator, denominator);
        list.addView(Ui.text(this, Strings.t("kpi.metricRule"),12,Theme.MUTED,false));
        if (denominator == 0) {
            list.addView(Ui.text(this, Strings.t(coverage() ? "kpi.empty.coverage" : "kpi.empty.compliance"),
                    13, Theme.MUTED, false));
            return;
        }
        if (coverage() && numerator == 0) list.addView(Ui.text(this, Strings.t("kpi.empty.coverage.unmarked"), 13, Theme.MUTED, false));
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            Model.AreaStat st = Model.areaStat(a, state);
            int n = coverage() ? st.checked : st.ok;
            int d = coverage() ? st.total : st.ok + st.finds;
            if (d == 0) continue;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
            item.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, 1));
            item.addView(Ui.text(this, Ui.areaName(a), 14, Theme.INK, true));
            item.addView(Ui.text(this, Strings.f("kpi.metricArea", Command.fraction(n,d), Command.ratio(n,d)), 12, Theme.MUTED, false));
            LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = Ui.dp(this, 8);
            list.addView(item, lp);
            item.setOnClickListener(v -> startActivity(new Intent(this, FindingsActivity.class)
                    .putExtra(Command.DRILL, drill).putExtra(Command.DRILL_AREA, a.code)));
        }
    }

    private void summaryLine(int n, int d) {
        TextView summary = Ui.text(this, Strings.f("kpi.metricArea", Command.fraction(n,d), Command.ratio(n,d)), 15, Theme.INK, true);
        summary.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 12));
        list.addView(summary);
    }

    private void fill() {
        list.removeAllViews();
        if (!drill.isEmpty()) {
            fillDrill();
            return;
        }
        ArrayList<Model.Row> all = rows();
        ArrayList<Model.Row> rs = filtered(all);
        shown = rs;

        if (all.isEmpty()) {
            list.addView(Ui.emptyArt(this, R.drawable.ic_nav_log, Strings.t("l10n.findingsactivity.e6b1c1d3c"),
                    Strings.t("l10n.findingsactivity.fd48fc591")));
            exportBox.setVisibility(View.GONE);
            return;
        }

        list.addView(filterRow(all));

        if (rs.isEmpty()) {
            TextView e = Ui.text(this, Strings.t("l10n.findingsactivity.1cae23527"), 13, Theme.MUTED, false);
            e.setPadding(0, Ui.dp(this, 18), 0, Ui.dp(this, 8));
            list.addView(e);
            exportBox.setVisibility(rs.isEmpty() ? View.GONE : View.VISIBLE);
            return;
        }
        exportBox.setVisibility(View.VISIBLE);

        String word = "ALL".equals(mode) ? Strings.t("l10n.findingsactivity.77db8323e") : ("OK".equals(mode) ? Strings.t("l10n.findingsactivity.c6820967d") : Strings.t("l10n.findingsactivity.8fca520bb"));
        TextView head = Ui.text(this, Ui.number(rs.size()) + " " + word + Strings.t("l10n.findingsactivity.b5e2f290a") + Ui.number(countAreas(rs)) + Strings.t("l10n.findingsactivity.529877322"),
                11, Theme.MUTED, false);
        LinearLayout.LayoutParams hlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.bottomMargin = Ui.dp(this, 8);
        list.addView(head, hlp);

        addRows(rs);
    }

    private void drillRow(String title, String caption, Intent dest, int icon, int swatch) {
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this,8);
        list.addView(VisualUi.actionRow(this,icon,swatch,title,caption,v -> startActivity(dest)),lp);
    }

    private Intent drillIntent(String type,String code) {
        return new Intent(this,FindingsActivity.class).putExtra(Command.DRILL,type).putExtra(Command.DRILL_AREA,code);
    }

    private void showRisk(ArrayList<Content.Area> areas) {
        ArrayList<Model.Row> live = Model.findings(areas,state);
        ArrayList<Recur.Item> repeats = Recur.run(areas,Sessions.snapshots(this)).items;
        if (drillArea.isEmpty()) {
            int visible=0;
            for (Content.Area area : areas) {
                Command.RiskRows e=Command.riskRows(live,repeats,area.code);
                if (e.score()==0) continue;
                visible++;
                drillRow(Ui.areaName(area),Strings.f("kpi.risk.findingWeight",Command.findingCount(e.findings.size(),true),Ui.number(e.score())),
                        drillIntent("risk",area.code),R.drawable.ic_module_shield,3);
            }
            if (visible==0) list.addView(Ui.text(this,Strings.t("kpi.risk.empty"),13,Theme.MUTED,false));
            return;
        }
        Command.RiskRows e=Command.riskRows(live,repeats,drillArea);
        list.addView(Ui.text(this,Ui.areaName(drillArea,drillArea),15,Theme.INK,true));
        list.addView(Ui.text(this,Strings.t("l10n.commandactivity.df18bc0f1")+Ui.number(e.score()),15,Theme.INK,true));
        for (Model.Row row : e.findings) {
            int points="Critical".equals(Model.sevKey(row.sev)) ? 3 : 2;
            drillRow(row.id+" · "+row.itemText(),Strings.f("kpi.risk.findingWeight",Ui.sevAr(row.sev),Ui.number(points)),
                    new Intent(this,FindingActivity.class).putExtra("code",row.areaCode).putExtra("id",row.id),R.drawable.ic_nav_log,0);
        }
        for (Recur.Item item : e.repeats) drillRow(item.id+" · "+item.text,
                Strings.f("kpi.risk.repeatWeight",Ui.number(item.sessions),Ui.number(3)),
                new Intent(this,RecurrenceActivity.class).putExtra(RecurrenceActivity.AREA,item.code).putExtra(RecurrenceActivity.ITEM,item.id),R.drawable.ic_module_arrowflow,3);
        list.addView(Ui.text(this,Strings.t("kpi.risk.detail"),12,Theme.MUTED,false));
        list.addView(Ui.text(this,e.score()==0 ? Strings.t("kpi.risk.empty") : Command.formula(),12,Theme.MUTED,false));
    }

    private boolean matchesCatalogue(Content.Item it,Content.Area area) {
        switch (drill) {
            case "references": return refClass<0 || Content.referenceClass(it.ref)==refClass;
            case "marked": return Model.itemState(it,area,state)!=Model.OPEN;
            case "unchecked": return Model.itemState(it,area,state)==Model.OPEN;
            case "triggers": return Command.triggered(it,area,state);
            case "criticaltodo": return Command.priority(it,area,state,true);
            case "coretodo": return Command.priority(it,area,state,false);
            default: return false;
        }
    }

    private void showCatalogue(ArrayList<Content.Area> areas) {
        if ("priority".equals(drill)) {
            Content.Area a=Site.byCode(areas,drillArea);
            int critical=0,core=0;
            if(a!=null) for (Content.Item i:a.items) {
                if(Command.priority(i,a,state,true)) critical++;
                if(Command.priority(i,a,state,false)) core++;
            }
            drillRow(Strings.t("kpi.priority.critical"),Ui.number(critical),drillIntent("criticaltodo",drillArea),R.drawable.ic_module_shield,3);
            drillRow(Strings.t("kpi.priority.core"),Ui.number(core),drillIntent("coretodo",drillArea),R.drawable.ic_module_document,2);
            return;
        }
        boolean section = !drillArea.isEmpty();
        int total=0;
        int idx=list.getChildCount();
        if ("references".equals(drill)) list.addView(Ui.text(this,Strings.t("references.definition"),12,Theme.MUTED,false));
        if ("triggers".equals(drill)) {
            StringBuilder active=new StringBuilder();int triggers=0;
            for(Content.Area a:areas) if (a.error==null && (!section || a.code.equals(drillArea))) {
                for(String key:Command.TRIGGERS) if(state.trigger(a.code,key)) {
                    if(active.length()>0) active.append(" · ");
                    active.append(a.code).append(": ").append(Model.triggerName(key));triggers++;
                }
            }
            list.addView(Ui.text(this,Command.rowCount(triggers),12,Theme.MUTED,true));
            if(triggers>0) list.addView(Ui.text(this,active.toString(),12,Theme.MUTED,false));
        }
        for(Content.Area a:areas) {
            if(a.error!=null || section && !a.code.equals(drillArea)) continue;
            int count=0;
            for(Content.Item it:a.items) if(matchesCatalogue(it,a)) {
                count++;
                if(section) drillRow(it.id+" · "+it.displayText(), "references".equals(drill) ? it.ref : "",
                        new Intent(this,FindingActivity.class).putExtra(Command.DRILL,"coverage").putExtra("catalogue_ref","references".equals(drill))
                                .putExtra("code",a.code).putExtra("id",it.id),R.drawable.ic_module_document,3);
            }
            total+=count;
            if(!section && count>0) drillRow(Ui.areaName(a),Command.rowCount(count),
                    drillIntent(drill,a.code).putExtra("ref_class",refClass),R.drawable.ic_module_document,3);
        }
        list.addView(Ui.text(this,Command.rowCount(total),13,Theme.INK,true),idx);
        if(total==0) list.addView(Ui.text(this,Strings.t("kpi.filter.none"),13,Theme.MUTED,false));
    }

    private void fillDrill() {
        exportBox.setVisibility(View.GONE);
        ArrayList<Content.Area> areas = Site.apply(Content.areas(this), state);
        switch (drill) {
            case "risk": showRisk(areas); return;
            case "references": showCatalogue(Content.areas(this)); return;
            case "triggers": case "priority": case "criticaltodo": case "coretodo": case "marked":case "unchecked": showCatalogue(areas); return;
            case "locked":
                int locked=0;
                for(Content.Area area:areas) if(area.error==null && state.done(area.code)) {
                    locked++;
                    drillRow(Ui.areaName(area),"",drillIntent("coverage",area.code),R.drawable.ic_module_shield,2);
                }
                list.addView(Ui.text(this,Command.rowCount(locked),13,Theme.INK,true),0);
                if(locked==0) list.addView(Ui.text(this,Strings.t("kpi.filter.none"),13,Theme.MUTED,false));
                return;
            case "livefindings":
                ArrayList<Model.Row> live = Model.findings(areas,state);
                shown = Command.activeFindings(live,drillArea);
                list.addView(Ui.text(this,Command.findingCount(shown.size(),!drillArea.isEmpty()),13,Theme.INK,true));
                int crit=0,maj=0,min=0,obs=0;
                for(Model.Row row:shown) switch(Model.sevKey(row.sev)) {
                    case "Critical":crit++;break;case "Major":maj++;break;case "Minor":min++;break;default:obs++;
                }
                if(!shown.isEmpty()) list.addView(Ui.text(this,Strings.t("ui.critical")+" "+Ui.number(crit)+" · "+Strings.t("ui.major")+" "+Ui.number(maj)
                        +" · "+Strings.t("ui.minor")+" "+Ui.number(min)+" · "+Strings.t("ui.observation")+" "+Ui.number(obs),12,Theme.MUTED,false));
                addRows(shown);
                return;
        }
        if (metric() && drillArea.isEmpty()) {
            metricSummary(areas);
            return;
        }
        String empty;
        if (metric()) {
            Content.Area area = Site.byCode(areas, drillArea);
            shown = Model.metricRows(area, state, coverage());
            if (area != null) {
                list.addView(Ui.text(this, Ui.areaName(area), 14, Theme.INK, true));
                drillRow(Strings.t("kpi.inspectArea"), "",new Intent(this,AreaActivity.class).putExtra("code",area.code),R.drawable.ic_nav_inspections,3);
                if(coverage()) {
                    Model.AreaStat stat=Model.areaStat(area,state);
                    int open=Command.activeFindings(Model.findings(areas,state),area.code).size();
                    drillRow(Strings.t("l10n.command.643eb8e52"),Command.fraction(stat.ok,stat.ok+stat.finds),
                            drillIntent("compliance",area.code),R.drawable.ic_module_shield,2);
                    drillRow(Strings.t("l10n.command.1d977f18f"),Command.findingCount(open,true),
                            drillIntent("livefindings",area.code),R.drawable.ic_nav_log,0);
                }
            }
            int numerator = 0;
            for (Model.Row row : shown) {
                if (row.ok || (coverage() && (row.na || row.sev != null))) numerator++;
            }
            summaryLine(numerator, shown.size());
            if (coverage() && numerator == 0 && !shown.isEmpty()) list.addView(Ui.text(this, Strings.t("kpi.empty.coverage.unmarked"), 12, Theme.MUTED, false));
            empty = coverage() ? "kpi.empty.coverage" : "kpi.empty.compliance";
        } else {
            String today = Command.today();
            Command.FindingSlice slice = Command.findings(areas, state, Sessions.snapshots(this), today);
            boolean late = "overdue".equals(drill);
            shown = late ? slice.overdue : slice.open;
            empty = late ? (slice.life.anyDue ? "kpi.empty.overdue" : "kpi.empty.noDue") : "kpi.empty.findings";
            list.addView(Ui.text(this, Command.rowCount(shown.size()), 11, Theme.MUTED, true));
        }
        if (shown.isEmpty()) list.addView(Ui.text(this, Strings.t(empty), 13, Theme.MUTED, false));
        else addRows(shown);
    }

    private void addRows(ArrayList<Model.Row> rs) {
        String last = null;
        for (Model.Row r : rs) {
            if (!r.areaCode.equals(last)) {
                last = r.areaCode;
                TextView g = Ui.text(this, Ui.areaName(r.areaCode, r.areaName), 10.5f, Theme.FAINT, true);
                LinearLayout.LayoutParams glp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                glp.topMargin = Ui.dp(this, 12);
                glp.bottomMargin = Ui.dp(this, 5);
                list.addView(g, glp);
            }

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutDirection(Theme.layoutDir());
            card.setPadding(Ui.dp(this, 12), Ui.dp(this, 11), Ui.dp(this, 12), Ui.dp(this, 11));
            card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));

            LinearLayout hr = new LinearLayout(this);
            hr.setOrientation(LinearLayout.HORIZONTAL);
            hr.setLayoutDirection(Theme.layoutDir());
            hr.setGravity(Gravity.CENTER_VERTICAL);

            String badge = r.na ? Strings.t("l10n.findingsactivity.7ad7133b5") : (r.ok ? Strings.t("l10n.findingsactivity.c6820967d") : r.sev == null ? Strings.t("kpi.unchecked") : Ui.sevAr(r.sev));
            int badgeCol = r.na ? Theme.OBS : (r.ok ? Theme.OK : r.sev == null ? Theme.HEAD : Ui.sevColor(r.sev));
            TextView sev = Ui.text(this, badge, 9.5f, 0xFFFFFFFF, true);
            sev.setPadding(Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 2));
            sev.setBackground(Ui.round(this, badgeCol, Theme.R_BADGE, 0, 0));
            hr.addView(sev);

            TextView idv = Ui.text(this, r.id, 9.5f, Theme.FAINT, true);
            idv.setPadding(Ui.dp(this, 8), 0, 0, 0);
            hr.addView(idv);

            TextView when = Ui.text(this, r.at > 0 ? stamp(r.at) : "", 9.5f, Theme.FAINT, false);
            when.setGravity(Gravity.END);
            hr.addView(when, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(hr);

            if (!r.sessionId.isEmpty()) card.addView(Ui.text(this, r.sessionTitle, 10.5f, Theme.MUTED, true));
            TextView t = Ui.text(this, r.itemText(), 13.5f, Theme.INK, true);
            t.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = Ui.dp(this, 7);
            card.addView(t, tlp);

            String audio = state.audio(r.areaCode, r.id);
            if (audio.length() > 0) {
                final String code = r.areaCode, itemId = r.id, name = audio;
                long ms = state.audioMs(code, itemId);
                TextView play = Ui.text(this, Strings.f("voice.play", Voice.clock(ms)), 11.5f, Theme.ACCENT, true);
                play.setMinHeight(Ui.dp(this, Theme.TOUCH));
                play.setOnClickListener(v -> {
                    java.io.File f = new State(FindingsActivity.this).audioFile(name);
                    if (Voice.playing(name)) {
                        Voice.stopPlay();
                        Toast.makeText(FindingsActivity.this, Strings.f("voice.playing", Voice.clock(ms)), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!Voice.play(f, null))
                        Toast.makeText(FindingsActivity.this, Strings.t("voice.playFailed"), Toast.LENGTH_LONG).show();
                });
                LinearLayout.LayoutParams plp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                plp.topMargin = Ui.dp(this, 4);
                card.addView(play, plp);
            }
            if (r.note.length() > 0) {
                TextView n = Ui.text(this, r.note, 12, Theme.MUTED, false);
                LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                nlp.topMargin = Ui.dp(this, 5);
                card.addView(n, nlp);
            }

            if (r.sev != null && r.sev.length() > 0) {
                final Model.Row row = r;
                TextView share = Ui.text(this, Strings.t("share.action"), 11.5f, Theme.ACCENT, true);
                share.setMinHeight(Ui.dp(this, Theme.TOUCH));
                share.setOnClickListener(v -> {
                    Content.Area area = Site.byCode(Site.apply(Content.areas(FindingsActivity.this),
                            new State(FindingsActivity.this)), row.areaCode);
                    Content.Item item = null;
                    if (area != null) for (Content.Item it : area.items) if (it.id.equals(row.id)) item = it;
                    Share.item(FindingsActivity.this, item, row.areaName, row.sev, row.note,
                            new State(FindingsActivity.this).photo(row.areaCode, row.id));
                });
                card.addView(share);
            }

            // the lifecycle lives here, on the findings list, never in the tour: a status to move,
            // and an owner and a due date to set. A new finding is already «لسه» with nothing to tap.
            if (r.sev != null && r.sev.length() > 0) {
                LinearLayout lifeRow = new LinearLayout(this);
                lifeRow.setOrientation(LinearLayout.HORIZONTAL);
                lifeRow.setLayoutDirection(Theme.layoutDir());
                lifeRow.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                llp.topMargin = Ui.dp(this, 7);

                final String st = r.status == null || r.status.length() == 0 ? State.OPEN : r.status;
                TextView stChip = Ui.text(this, statusAr(st), 10, 0xFFFFFFFF, true);
                stChip.setPadding(Ui.dp(this, 8), Ui.dp(this, 3), Ui.dp(this, 8), Ui.dp(this, 3));
                stChip.setBackground(Ui.round(this, statusColor(st), Theme.R_BADGE, 0, 0));
                lifeRow.addView(stChip);

                String who = r.owner.length() > 0 ? r.owner : "—";
                String dueTxt = r.due.length() > 0 ? r.due : "—";
                TextView meta = Ui.text(this, Strings.t("l10n.findingsactivity.8c28244c6") + who + Strings.t("l10n.findingsactivity.6c2622a7a") + dueTxt, 10.5f, Theme.MUTED, false);
                meta.setPadding(Ui.dp(this, 8), 0, 0, 0);
                lifeRow.addView(meta, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                final String fcode = r.areaCode, fid = r.id;
                if (r.sessionId.isEmpty() && !metric()) stChip.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        pickStatus(fcode, fid, st);
                    }
                });
                if (r.sessionId.isEmpty() && !metric()) meta.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        editOwnerDue(fcode, fid);
                    }
                });
                card.addView(lifeRow, llp);
            }

            final String code = r.areaCode;
            final String iid = r.id;
            card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i = new Intent(FindingsActivity.this, FindingActivity.class);
                    i.putExtra("code", code);
                    i.putExtra("id", iid);
                    if (!r.sessionId.isEmpty()) i.putExtra("archive_session", r.sessionId);
                    if (!drill.isEmpty()) i.putExtra(Command.DRILL, drill);
                    startActivity(i);
                }
            });

            LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = Ui.dp(this, 7);
            list.addView(card, clp);
        }
    }

    static String statusAr(String st) {
        if (State.PROG.equals(st)) return Strings.t("l10n.findingsactivity.fec837f43");
        if (State.DONE.equals(st)) return Strings.t("l10n.findingsactivity.89ad6cdaf");
        return Strings.t("l10n.findingsactivity.36a02563d");
    }

    private static int statusColor(String st) {
        if (State.PROG.equals(st)) return Theme.ACCENT;
        if (State.DONE.equals(st)) return Theme.OK;
        return Theme.CRIT;
    }

    /** The three states, in his words, with the current one marked. */
    private void pickStatus(final String code, final String id, String now) {
        final String[] keys = {State.OPEN, State.PROG, State.DONE};
        String[] labels = {Strings.t("l10n.findingsactivity.36a02563d"), Strings.t("l10n.findingsactivity.fec837f43"), Strings.t("l10n.findingsactivity.89ad6cdaf")};
        int checked = State.PROG.equals(now) ? 1 : (State.DONE.equals(now) ? 2 : 0);
        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.findingsactivity.3df9746bd"))
                .setSingleChoiceItems(labels, checked, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        state.setStatus(code, id, keys[which]);
                        d.dismiss();
                        fill();
                    }
                })
                .setNegativeButton(Strings.t("l10n.findingsactivity.e776b0209"), null)
                .show();
    }

    /** Owner and due date. Both optional, both set here and never during the tour. */
    private void editOwnerDue(final String code, final String id) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(Theme.layoutDir());
        int p = Ui.dp(this, 16);
        box.setPadding(p, Ui.dp(this, 8), p, 0);

        final EditText owner = new EditText(this);
        owner.setHint(Strings.t("l10n.findingsactivity.eb1888d9a"));
        owner.setTextSize(14);
        owner.setGravity(Gravity.RIGHT);
        owner.setText(state.owner(code, id));
        box.addView(owner);

        final String[] due = {state.due(code, id)};
        final TextView pick = Ui.text(this, due[0].length() > 0 ? Strings.t("l10n.findingsactivity.9bc18b749") + due[0] : Strings.t("l10n.findingsactivity.b9eb48ef7"),
                13, Theme.ACCENT, true);
        pick.setGravity(Gravity.CENTER);
        pick.setMinHeight(Ui.dp(this, 44));
        pick.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                java.util.Calendar c = java.util.Calendar.getInstance();
                if (due[0].length() >= 10) {
                    c.set(Integer.parseInt(due[0].substring(0, 4)),
                            Integer.parseInt(due[0].substring(5, 7)) - 1,
                            Integer.parseInt(due[0].substring(8, 10)));
                }
                new DatePickerDialog(FindingsActivity.this, new DatePickerDialog.OnDateSetListener() {
                    public void onDateSet(android.widget.DatePicker dp, int y, int m, int d) {
                        due[0] = String.format(java.util.Locale.US, "%04d-%02d-%02d", y, m + 1, d);
                        pick.setText(Strings.t("l10n.findingsactivity.9bc18b749") + due[0]);
                    }
                }, c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH),
                        c.get(java.util.Calendar.DAY_OF_MONTH)).show();
            }
        });
        box.addView(pick);

        TextView clear = Ui.text(this, Strings.t("l10n.findingsactivity.7df8dea35"), 11.5f, Theme.MUTED, false);
        clear.setGravity(Gravity.CENTER);
        clear.setMinHeight(Ui.dp(this, 36));
        clear.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                due[0] = "";
                pick.setText(Strings.t("l10n.findingsactivity.b9eb48ef7"));
            }
        });
        box.addView(clear);

        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.findingsactivity.f6b2d6965"))
                .setView(box)
                .setPositiveButton(Strings.t("l10n.findingsactivity.56ee6e0d2"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        state.setOwner(code, id, owner.getText().toString());
                        state.setDue(code, id, due[0]);
                        fill();
                    }
                })
                .setNegativeButton(Strings.t("l10n.findingsactivity.e776b0209"), null)
                .show();
    }

    private int countAreas(ArrayList<Model.Row> rs) {
        ArrayList<String> seen = new ArrayList<String>();
        for (Model.Row r : rs) if (!seen.contains(r.areaCode)) seen.add(r.areaCode);
        return seen.size();
    }

    private String stamp(long at) {
        if (at == 0) return "";
        return new SimpleDateFormat("d/M HH:mm", Locale.US).format(new Date(at));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (list != null) fill();
    }

    /**
     * The chips: what was recorded, then the four severities, then the OK marks. They scroll sideways
     * rather than share the width, so seven chips stay readable on a phone instead of shrinking.
     */
    private View filterRow(ArrayList<Model.Row> all) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());

        String[] keys = {"FIND", "Critical", "Major", "Minor", "Observation", "OK", "ALL"};
        String[] labels = {Strings.t("l10n.findingsactivity.480656340"), Strings.t("l10n.findingsactivity.578fc664c"), Strings.t("l10n.findingsactivity.ee77c6c70"), Strings.t("l10n.findingsactivity.c78e43427"), Strings.t("l10n.findingsactivity.8fca520bb"), Strings.t("l10n.findingsactivity.c6820967d"), Strings.t("l10n.findingsactivity.a674738fa")};
        for (int i = 0; i < keys.length; i++) {
            final String k = keys[i];
            int n = 0;
            for (Model.Row r : all) if (Model.keepsRecorded(r, k)) n++;
            TextView chip = Ui.chip(this, labels[i] + " " + Ui.number(n), k.equals(mode));
            chip.setTextSize(Ui.sp(11));
            chip.setGravity(Gravity.CENTER);
            chip.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    mode = k;
                    fill();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = Ui.dp(this, 2);
            lp.rightMargin = Ui.dp(this, 2);
            row.addView(chip, lp);
        }

        android.widget.HorizontalScrollView sc = new android.widget.HorizontalScrollView(this);
        sc.setHorizontalScrollBarEnabled(false);
        sc.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams slp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.bottomMargin = Ui.dp(this, 10);
        sc.setLayoutParams(slp);
        sc.addView(row);
        return sc;
    }

    private void share(boolean csv) {
        ArrayList<Model.Row> rs = shown;
        if (rs.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        if (csv) {
            sb.append(Model.csvFindings(rs, false, Strings.en()));
        } else {
            String title = "ALL".equals(mode) ? Strings.t("l10n.findingsactivity.a674738fa") : ("OK".equals(mode) ? Strings.t("l10n.findingsactivity.7cf0475f7") : Strings.t("l10n.findingsactivity.b172fc1d3"));
            sb.append(Strings.t("l10n.findingsactivity.1ad15639d")).append(title).append('\n');
            sb.append(Ui.dayTime(state.session())).append('\n');
            sb.append(Strings.t("l10n.findingsactivity.f8a4d9d7d")).append(Ui.number(rs.size())).append("\n\n");
            String last = null;
            for (Model.Row r : rs) {
                if (!r.areaCode.equals(last)) {
                    last = r.areaCode;
                    sb.append("== ").append(Ui.areaName(r.areaCode, r.areaName)).append(" (").append(r.areaCode).append(")\n");
                }
                String tag = r.na ? Strings.t("l10n.findingsactivity.7ad7133b5") : (r.ok ? Strings.t("l10n.findingsactivity.c6820967d") : r.sev);
                sb.append("• [").append(tag).append("] ").append(r.id).append(" — ").append(r.itemText()).append('\n');
                if (r.note.length() > 0) sb.append(Strings.t("l10n.findingsactivity.bc2b98866")).append(r.note).append('\n');
                if (r.at != 0) sb.append("   ").append(stamp(r.at)).append('\n');
            }
        }
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType(csv ? "text/csv" : "text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT, csv ? "jawla-findings.csv" : Strings.t("l10n.findingsactivity.794889ad1"));
        i.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(i, Strings.t("l10n.findingsactivity.b6bd908c4")));
    }

    private String q(String s) {
        if (s == null) return "\"\"";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
