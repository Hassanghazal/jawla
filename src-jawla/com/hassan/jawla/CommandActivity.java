package com.hassan.jawla;

import android.app.Activity;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * The dashboard. Every number on it is a count of something the app recorded, and every number
 * carries its definition, its calculation, its data source and its period, on the screen, one tap
 * away at most. Coverage and compliance are separate cards because they are separate questions.
 *
 * A panel the app cannot back does not appear at all: there is no CAPA panel, because there is no
 * CAPA module yet, and printing a zero for it would be a lie with a number on it.
 */
public class CommandActivity extends Activity {

    private State state;
    private ArrayList<Content.Area> areas;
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
        areas = Site.apply(Content.areas(this), state);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        LinearLayout head = Ui.topBar(this, Strings.t("app.name") + " · " + Strings.t("nav.dashboard"), null,null,null,null);
        page.addView(head);
        Ui.edgeTop(this,page,head);

        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(Theme.BG);
        sc.setClipChildren(true);
        sc.setClipToPadding(true);
        sc.setVerticalFadingEdgeEnabled(false);
        sc.setLayoutDirection(Theme.layoutDir());
        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setLayoutDirection(Theme.layoutDir());
        int p = Ui.dp(this, 12);
        body.setPadding(p, Ui.dp(this, 10), p, Ui.dp(this, 24));
        sc.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        Nav.attach(this, page, "nav.dashboard");

        setContentView(Ui.constrain(this, page));
        fill();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (body != null) fill();
    }

    private void fill() {
        body.removeAllViews();
        state = new State(this);
        areas = Site.apply(Content.areas(this), state);
        final Command.Result r = Command.build(areas, state, Sessions.snapshots(this), Command.today(),
                Capa.counts(this, Command.today()));

        // the one action that starts the work, before anything else
        TextView go = Ui.text(this, r.open == 0 ? Strings.t("l10n.commandactivity.5fbaa64fe") : Strings.t("l10n.commandactivity.b1aa768cf") + Ui.number(r.open) + Strings.t("l10n.commandactivity.cd6eae415"),
                14, 0xFFFFFFFF, true);
        go.setGravity(Gravity.CENTER);
        go.setMinHeight(Ui.dp(this, Theme.TOUCH));
        go.setPadding(Ui.dp(this,14),0,Ui.dp(this,14),0);
        go.setTextColor(Theme.HERO_BG);
        go.setBackground(Ui.round(this, Theme.HERO_FILL, Theme.R_BTN, 0, 0));
        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(CommandActivity.this, MainActivity.class));
            }
        });
        // Coverage is the single hero. Compliance still has its own card and denominator.
        Command.Kpi coverage = null;
        for (Command.Kpi k : r.kpis) if ("coverage".equals(k.key)) coverage = k;
        if (coverage != null) {
            LinearLayout hero = kpiCard(coverage, true, r.checked, r.items);
            LinearLayout.LayoutParams glp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            glp.topMargin = Ui.dp(this, 12);
            hero.addView(go, glp);
            body.addView(hero);
        } else {
            go.setTextColor(Theme.INK);
            go.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
            body.addView(go);
        }
        LinearLayout kpiPair = null;
        int secondary = 0;
        for (Command.Kpi k : r.kpis) if (k != coverage) {
            if (secondary++ % 2 == 0) {
                kpiPair = new LinearLayout(this);
                kpiPair.setLayoutDirection(Theme.layoutDir());
                body.addView(kpiPair);
            }
            LinearLayout.LayoutParams tile = new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
            tile.setMarginEnd(Ui.dp(this, secondary % 2 == 1 ? 8 : 0)); tile.bottomMargin=Ui.dp(this,8);
            kpiPair.addView(kpiCard(k,false,0,0),tile);
        }

        LinearLayout act = card(Strings.t("l10n.commandactivity.7a81ecb63"), Command.fact());
        if (r.activity.isEmpty()) act.addView(small(Strings.t("l10n.commandactivity.8f7802324")));
        for (Command.Activity a : r.activity) {
            String scoped = a.scopeUnknown || a.scoped == 0 ? Strings.f("design.scopeUnknown",Ui.number(a.checked))
                    : a.estimated ? Strings.f("design.scopeEstimate",Ui.number(a.checked),Ui.number(a.scoped)) : Strings.f("design.scopeExact",Ui.number(a.checked),Ui.number(a.scoped));
            String q = a.scopeUnknown || a.scoped==0 ? scoped : Strings.f("design.sessionCoverage",
                    a.checked>0 && a.coverage==0 ? "<"+Ui.percent(1) : Ui.percent(a.coverage),scoped);
            String caption = q + " · " + Command.findingCount(a.finds,false)
                    + Strings.t("l10n.commandactivity.cb591f278") + (a.inspected == 0 ? Strings.t("kpi.noSample") : Ui.percent(a.compliance));
            addDoor(act,a.title,caption,R.drawable.ic_module_clock,3,
                    new Intent(this,ArchiveActivity.class).putExtra("id",a.sessionId));
        }
        more(act,new Intent(this,SessionsActivity.class).putExtra(Command.DRILL,"inspections"));
        body.addView(act);

        LinearLayout finds = card(Strings.t("l10n.commandactivity.de6330378"), Command.fact());
        if (r.sessionFinds == 0) finds.addView(small(Strings.t("l10n.commandactivity.19695b0d3")));
        int listing = 0;
        for (Command.AreaLine a : r.areas) {
            if (a.finds == 0 || listing++ >= 3) continue;
            addDoor(finds,a.name,Command.findingCount(a.finds,true),R.drawable.ic_nav_log,0,detail("livefindings",a.code));
        }
        addDoor(finds,Command.findingCount(r.sessionFinds,false),null,R.drawable.ic_module_document,3,detail("livefindings",""));
        body.addView(finds);

        LinearLayout rep = card(Strings.t("l10n.commandactivity.3facef995"), Command.fact());
        if (r.sessionsClosed < 2) rep.addView(small(Strings.t("l10n.commandactivity.9bd73ed22") + Ui.number(r.sessionsClosed) + "."));
        else if (r.repeats.isEmpty()) rep.addView(small(Strings.t("l10n.commandactivity.26f2d9a91")));
        for (int j=0;j<Math.min(3,r.repeats.size());j++) {
            Command.Repeat repeated=r.repeats.get(j);
            addDoor(rep,repeated.id+" · "+repeated.areaName,
                    Strings.t("l10n.commandactivity.a7acbcb31")+Ui.number(repeated.sessions)+Strings.t("l10n.commandactivity.2ae7c92b9")+Ui.sevAr(repeated.lastSev),
                    R.drawable.ic_module_arrowflow,1,new Intent(this,RecurrenceActivity.class).putExtra(RecurrenceActivity.ITEM,repeated.id)
                            .putExtra(RecurrenceActivity.AREA,repeated.code));
        }
        more(rep, new Intent(this,RecurrenceActivity.class));
        body.addView(rep);

        LinearLayout perf = card(Strings.t("l10n.commandactivity.4a13a18fb"), Command.fact());
        ArrayList<Command.AreaPerf> touched = new ArrayList<Command.AreaPerf>();
        for(Command.AreaPerf a:r.perf) if(a.checked>0) touched.add(a);
        touched.sort((a,b) -> a.openFinds!=b.openFinds ? Integer.compare(b.openFinds,a.openFinds) : Integer.compare(a.compliance,b.compliance));
        if (touched.isEmpty()) perf.addView(small(Strings.t("l10n.commandactivity.a459386a1")));
        for(int j=0;j<Math.min(4,touched.size());j++) {
            Command.AreaPerf a=touched.get(j);
            addDoor(perf,a.code+" · "+a.name,Command.fraction(a.checked,a.total)+Strings.t("l10n.commandactivity.cb591f278")
                    +Command.ratio(a.oks,a.oks+a.finds)+" · "+Command.findingCount(a.openFinds,true),
                    R.drawable.ic_module_building,3,detail("coverage",a.code));
        }
        more(perf,detail("coverage",""));
        body.addView(perf);

        LinearLayout risk = card(Strings.t("l10n.commandactivity.69d4c7df1"), Command.inference());
        int riskRows=0;
        for(Command.AreaLine area:r.areas) {
            if(area.score<=0 || riskRows++>=3) break;
            addDoor(risk,area.code+" · "+area.name,Strings.t("l10n.commandactivity.df18bc0f1")+Ui.number(area.score),
                    R.drawable.ic_module_shield,3,detail("risk",area.code));
        }
        if(riskRows==0) risk.addView(small(Strings.t("l10n.commandactivity.ac753ac68")));
        more(risk,detail("risk",""));
        body.addView(risk);

        LinearLayout focus = card(Strings.t("l10n.commandactivity.685a24a44"), Command.suggestion());
        if(r.focusCode.isEmpty()) focus.addView(small(Strings.t("l10n.commandactivity.ad046e86b")));
        else addDoor(focus,r.focusCode+" · "+r.focusName,r.focusWhy,R.drawable.ic_module_measure,2,
                detail(Command.RULE_RISK.equals(r.focusRule)?"risk":"priority",r.focusCode));
        more(focus,detail(r.focusCode.isEmpty()?"coverage":Command.RULE_RISK.equals(r.focusRule)?"risk":"priority",r.focusCode));
        body.addView(focus);

        LinearLayout cond = card(Strings.t("l10n.commandactivity.9b4f9e2bf"), Command.fact());
        addDoor(cond,Strings.t("kpi.trigger.items"),r.triggersOn==0 ? Strings.t("l10n.commandactivity.84b1d8d1f")
                : Ui.number(r.triggersOn)+Strings.t("l10n.commandactivity.e616f4568")+Ui.number(r.triggerItems)+Strings.t("l10n.commandactivity.b403943f4"),
                R.drawable.ic_module_controls,2,detail("triggers",""));
        body.addView(cond);

        int[] refs = Content.referenceCounts(Content.areas(this));
        LinearLayout references = card(Strings.t("references.scope"), Command.fact());
        addDoor(references,Strings.t("references.specific"),Ui.number(refs[Content.REF_SPECIFIC]),R.drawable.ic_module_document,3,
                detail("references", "").putExtra("ref_class",Content.REF_SPECIFIC));
        addDoor(references,Strings.t("references.whole"),Ui.number(refs[Content.REF_WHOLE]),R.drawable.ic_module_document,2,
                detail("references", "").putExtra("ref_class",Content.REF_WHOLE));
        addDoor(references,Strings.t("references.none"),Ui.number(refs[Content.REF_NONE]),R.drawable.ic_module_document,1,
                detail("references", "").putExtra("ref_class",Content.REF_NONE));
        more(references,detail("references",""));
        body.addView(references);

        // the rest of the app, one tap away
        LinearLayout links = new LinearLayout(this);
        links.setOrientation(LinearLayout.HORIZONTAL);
        links.setLayoutDirection(Theme.layoutDir());
        links.addView(link(Strings.t("l10n.commandactivity.b172fc1d3"), FindingsActivity.class,
                R.drawable.ic_nav_log, 0), weight());
        links.addView(link(Strings.t("l10n.commandactivity.ba3add142"), SearchActivity.class,
                R.drawable.ic_module_search, 3), weight());
        LinearLayout links2 = new LinearLayout(this);
        links2.setOrientation(LinearLayout.HORIZONTAL);
        links2.setLayoutDirection(Theme.layoutDir());
        links2.addView(link(Strings.t("l10n.commandactivity.e2609473b"), AnalyticsActivity.class,
                R.drawable.ic_nav_analytics, 2), weight());
        links2.addView(link(Strings.t("l10n.commandactivity.3b26a7a74"), SessionsActivity.class,
                R.drawable.ic_module_clock, 1), weight());
        LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(this, 4);
        body.addView(links, llp);
        LinearLayout.LayoutParams l2 = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        l2.topMargin = Ui.dp(this, 8);
        body.addView(links2, l2);
    }

    private Intent detail(String type,String area) {
        return new Intent(this,FindingsActivity.class).putExtra(Command.DRILL,type).putExtra(Command.DRILL_AREA,area);
    }

    private void addDoor(LinearLayout parent,String title,String note,int icon,int swatch,Intent target) {
        LinearLayout.LayoutParams row = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        row.topMargin=Ui.dp(this,6);
        parent.addView(VisualUi.actionRow(this,icon,swatch,title,note,v->startActivity(target)),row);
    }

    private void more(LinearLayout parent,Intent target) {
        TextView action = Ui.text(this,Strings.t("kpi.open")+(Theme.rtl()?"  ‹":"  ›"),12,Theme.ACCENT,true);
        action.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        action.setMinHeight(Ui.dp(this,Theme.TOUCH));
        action.setOnClickListener(v->startActivity(target));
        parent.addView(action);
        parent.setOnClickListener(v->startActivity(target));
    }

    private void openKpi(String key) {
        Class<?> screen;
        switch (key) {
            case "inspections": screen = SessionsActivity.class; break;
            case "repeats": screen = RecurrenceActivity.class; break;
            case "opencapa": screen = CapaActivity.class; break;
            case "openfindings": case "overdue": case "coverage": case "compliance":
                screen = FindingsActivity.class; break;
            default: return;
        }
        startActivity(new Intent(this, screen).putExtra(Command.DRILL, key));
    }

    /** One KPI: the number, what it means, and the calculation, source and period behind a tap. */
    private LinearLayout kpiCard(final Command.Kpi k, boolean hero, int checked, int total) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        int pad = Ui.dp(this, hero ? 20 : 14);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(hero ? Ui.gradient(this,Theme.HERO_BG,Theme.HERO_END,Theme.R_HERO)
                : Ui.round(this,Theme.CARD,Theme.R_CARD,Theme.LINE,1));
        card.setElevation(Ui.dp(this, hero ? Theme.ELEV_CARD + 2 : Theme.ELEV_CARD));
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, hero ? 18 : 12);
        card.setLayoutParams(lp);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(Theme.layoutDir());
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(ModuleIcons.forKpi(this, k.key));
        TextView label = Ui.text(this,k.title,hero ? 17f : 13f,hero ? Theme.HERO_INK : Theme.INK,true);
        if (hero) head.addView(label,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        else head.addView(new View(this),new LinearLayout.LayoutParams(0,1,1f));

        TextView value = Ui.text(this, k.value, hero ? 33 : 24, hero ? Theme.HERO_INK : Theme.INK, true);
        head.addView(value);
        card.addView(head);
        if (!hero) { label.setMinHeight(Ui.dp(this,42)); label.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);card.addView(label); }
        if (hero && total > 0) {
            LinearLayout bar = Ui.progress(this, checked, total, Theme.HERO_TRACK, Theme.HERO_FILL);
            LinearLayout.LayoutParams barLp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 7));
            barLp.topMargin = Ui.dp(this, 12);
            barLp.bottomMargin = Ui.dp(this, 8);
            card.addView(bar, barLp);
        }

        if (hero && k.note.length() > 0) {
            TextView note = Ui.text(this, k.note, 10.5f, hero ? Theme.HERO_MUTED : Theme.FAINT, false);
            note.setGravity(Theme.gravityStart());
            card.addView(note);
        }

        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> openKpi(k.key));
        card.setContentDescription(k.title + ": " + k.value + ". " + Strings.t("kpi.open"));
        LinearLayout buttons = new LinearLayout(this);
        buttons.setGravity(Gravity.CENTER_VERTICAL);
        TextView drill = Ui.text(this, Strings.t("kpi.open") + (Theme.rtl() ? "  ‹" : "  ›"), 11.5f,
                hero ? Theme.HERO_INK : Theme.ACCENT, true);
        drill.setMinHeight(Ui.dp(this, Theme.TOUCH));
        drill.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        drill.setOnClickListener(v -> openKpi(k.key));
        buttons.addView(drill,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        TextView info = Ui.text(this, "ⓘ", 18, hero ? Theme.HERO_INK : Theme.ACCENT, true);
        info.setContentDescription(Strings.t("l10n.commandactivity.260c80da4"));
        info.setMinHeight(Ui.dp(this,Theme.TOUCH)); info.setMinWidth(Ui.dp(this,Theme.TOUCH));
        info.setGravity(Gravity.CENTER);
        info.setOnClickListener(v -> showKpiInfo(k));
        buttons.addView(info);
        card.addView(buttons);
        return card;
    }

    private void showKpiInfo(Command.Kpi k) {
        String text = (k.note.isEmpty() ? "" : k.note + "\n\n") + Strings.t("kpi.definition") + ": " + k.def + "\n\n"
                + Strings.t("l10n.commandactivity.0fd1ce3ab") + ": " + k.calc + "\n\n"
                + Strings.t("l10n.commandactivity.7a466b92d") + ": " + k.source + "\n\n"
                + Strings.t("l10n.commandactivity.42cd7d146") + ": " + k.period;
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this).setTitle(k.title)
                .setMessage(text).setPositiveButton(Strings.t("l10n.commandactivity.d0890c1c1"),null).create();
        dialog.show();
        if (dialog.getWindow()!=null) dialog.getWindow().getDecorView().setLayoutDirection(Theme.layoutDir());
    }

    private LinearLayout.LayoutParams weight() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = Ui.dp(this, 3);
        lp.rightMargin = Ui.dp(this, 3);
        return lp;
    }

    private View link(String label, final Class<?> target, int icon, int swatch) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.HORIZONTAL);
        tile.setGravity(Gravity.CENTER_VERTICAL);
        tile.setPadding(Ui.dp(this, 8), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 6));
        tile.setMinimumHeight(Ui.dp(this, Theme.TOUCH));
        tile.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        tile.addView(ModuleIcons.tile(this, icon, swatch));
        tile.addView(Ui.text(this, label, 12.5f, Theme.INK, true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        tile.setContentDescription(label);
        tile.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(CommandActivity.this, target));
            }
        });
        return tile;
    }

    /** One block: a title, its label on the same line, and the body under it. */
    private LinearLayout card(String title, String label) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        card.setPadding(Ui.dp(this, 12), Ui.dp(this, 11), Ui.dp(this, 12), Ui.dp(this, 12));
        card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 10);
        card.setLayoutParams(lp);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(Theme.layoutDir());
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(Ui.text(this, title, 13.5f, Theme.INK, true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tag = Ui.text(this, label, 9.5f, 0xFFFFFFFF, true);
        tag.setPadding(Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 2));
        tag.setBackground(Ui.round(this, labelColor(label), Theme.R_BADGE, 0, 0));
        head.addView(tag);
        card.addView(head);
        return card;
    }

    private int labelColor(String label) {
        if (Command.suggestion().equals(label)) return Theme.ACCENT;
        if (Command.inference().equals(label)) return Theme.OBS;
        return Theme.PRIMARY;
    }

    private TextView small(String s) {
        TextView t = Ui.text(this, s, 11, Theme.MUTED, false);
        t.setLineSpacing(0f, 1.4f);
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 6);
        t.setLayoutParams(lp);
        return t;
    }

    private View line(String left, String right) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 7);
        row.setLayoutParams(lp);
        row.addView(Ui.text(this, left, 12, Theme.INK, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView r = Ui.text(this, right, 11.5f, Theme.MUTED, false);
        r.setGravity(Gravity.END);
        row.addView(r);
        return row;
    }
}
