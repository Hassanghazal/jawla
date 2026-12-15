package com.hassan.jawla;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * The CAPA register: every corrective and preventive action with its investigation behind it.
 *
 * The list shows what he has to act on: the open ones first, the late ones carrying their date, and a
 * CAPA whose effectiveness check failed saying so on its face, because that one is open again whether
 * or not anyone remembered to reopen it.
 */
public class CapaActivity extends Activity {

    private LinearLayout list;
    private String mode = "open";
    private boolean kpi;
    private LinearLayout status;
    private boolean expandedStatus;
    private final String[] buckets = {"open","closed","all","archived"};

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        Migrate.run(this);
        kpi = "opencapa".equals(getIntent().getStringExtra(Command.DRILL));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        LinearLayout head = Ui.topBar(this, kpi ? Strings.t("l10n.command.866c14332") : Strings.t("l10n.capaactivity.9d4ed5c6d"), Strings.t("l10n.capaactivity.69c86923c"),
                v -> finish(), null, null);
        page.addView(head);
        Ui.edgeTop(this,page,head);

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

        status = new LinearLayout(this);
        status.setOrientation(LinearLayout.VERTICAL);
        if (!kpi) root.addView(status);
        root.addView(VisualUi.actionRow(this,R.drawable.ic_module_investigate,3,Strings.t("l10n.capaactivity.4fb2db0a6"),
                Strings.t("design.capa.next"), v -> startActivity(new Intent(this,CapaEditActivity.class))));
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(this, 12);
        root.addView(list, llp);

        Nav.attach(this, page, "nav.capa");
        setContentView(Ui.constrain(this, page));
        fill();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (list != null) fill();
    }

    private String counts() {
        int[] c = Capa.counts(this, Command.today());
        String s = Ui.number(c[0]) + Strings.t("l10n.capaactivity.b2dbd9383") + Ui.number(c[1]) + Strings.t("l10n.capaactivity.0081612ef");
        if (c[2] > 0) s = s + " · " + Ui.number(c[2]) + Strings.t("l10n.capaactivity.069820c03");
        if (c[3] > 0) s = s + " · " + Ui.number(c[3]) + Strings.t("l10n.capaactivity.6fd953e96");
        return s;
    }

    private void fill() {
        list.removeAllViews();
        ArrayList<Capa.Rec> all = Capa.all(this);
        ArrayList<Capa.Rec> shown = "late".equals(mode) ? Capa.overdue(all,Command.today())
                : "failed".equals(mode) ? Capa.failed(all) : Capa.filter(all, mode);
        if (!kpi) {
            status.removeAllViews();
            String[] labels = {Strings.t("l10n.capaactivity.a036c9dfe"), Strings.t("l10n.capaactivity.1e746a8b9"),
                    Strings.t("l10n.capaactivity.11fdef2dc"), Strings.t("l10n.capaactivity.09783f75b")};
            int[] counts = new int[buckets.length]; int selected=-1;
            for (int i=0;i<buckets.length;i++) { counts[i]=Capa.filter(all,buckets[i]).size(); if (mode.equals(buckets[i])) selected=i; }
            TextView summary = Ui.text(this,Strings.t("design.status") + " · " + counts(),11.5f,Theme.MUTED,true);
            summary.setPadding(0,0,0,Ui.dp(this,9));
            summary.setOnClickListener(v->{expandedStatus=!expandedStatus;fill();});status.addView(summary);
            status.addView(VisualUi.statusCards(this,labels,counts,selected,i -> { mode=buckets[i]; fill(); }));
            TextView deleted=RecordUi.action(this,Strings.t("record.deleted")+" · "+Ui.number(Capa.filter(all,"deleted").size()),
                    Theme.INK,v->{mode="deleted";fill();});
            deleted.setBackground(Ui.round(this,"deleted".equals(mode)?Theme.ACCENT_SOFT:Theme.CARD,
                    Theme.R_BTN,"deleted".equals(mode)?Theme.ACCENT:Theme.LINE,1));
            status.addView(deleted);
            TextView stages=Ui.text(this,Strings.t("design.stages")+(expandedStatus?"  ▴":"  ▾"),12,Theme.ACCENT,true);
            stages.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);stages.setMinHeight(Ui.dp(this,Theme.TOUCH));
            stages.setOnClickListener(v->{expandedStatus=!expandedStatus;fill();});status.addView(stages);
            if(expandedStatus) {
                ArrayList<String> stageNames=new ArrayList<String>();
                int[] stageCounts=new int[Capa.STATUS.length+2]; int selectedStage=-1;
                for(int j=0;j<Capa.STATUS.length;j++) {
                    String key=Capa.STATUS[j];stageNames.add(Capa.statusAr(key));
                    stageCounts[j]=Capa.filter(all,"status:"+key).size();
                    if (mode.equals("status:"+key)) selectedStage=j;
                }
                stageNames.add(Strings.t("design.late"));
                stageCounts[Capa.STATUS.length]=Capa.overdue(all,Command.today()).size();
                stageNames.add(Strings.t("design.failed"));
                stageCounts[Capa.STATUS.length+1]=Capa.failed(all).size();
                if (mode.equals("late")) selectedStage=Capa.STATUS.length;
                if (mode.equals("failed")) selectedStage=Capa.STATUS.length+1;
                status.addView(VisualUi.statusCards(this,stageNames.toArray(new String[0]),stageCounts,selectedStage,j->{
                    mode=j==Capa.STATUS.length?"late":j>Capa.STATUS.length?"failed":"status:"+Capa.STATUS[j];fill();
                }));
            }
        } else {
            list.addView(Ui.text(this, Command.rowCount(shown.size()), 11, Theme.MUTED, true));
        }
        if("deleted".equals(mode) && !shown.isEmpty()) {
            java.util.Set<String> ids=Capa.deletedIds(shown);
            list.addView(RecordUi.action(this,Strings.t("record.emptyTrash"),Theme.CRIT_INK,v->
                    RecordUi.emptyTrash(this,ids.size(),()->{
                        int n=Capa.emptyTrash(this,ids);
                        RecordUi.notice(this,n<0?"record.trashChanged":"record.trashEmptied");fill();
                    })));
        }
        if (shown.isEmpty()) {
            if ("open".equals(mode)) {
                list.addView(Ui.text(this,Strings.t("l10n.capaactivity.49ff9d8a2"),14,Theme.INK,true));
                TextView note = Ui.text(this,Strings.t("l10n.capaactivity.c572a3521"),12,Theme.MUTED,false);
                note.setPadding(0,Ui.dp(this,5),0,0); list.addView(note);
            } else {
                list.addView(Ui.text(this,Strings.t("l10n.capaactivity.444ae1d04"),13,Theme.MUTED,false));
            }
            return;
        }
        String today = Command.today();
        for (Capa.Rec r : shown) list.addView(card(r, today));
    }

    private LinearLayout card(final Capa.Rec r, String today) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        card.setPadding(Ui.dp(this, 12), Ui.dp(this, 11), Ui.dp(this, 12), Ui.dp(this, 11));
        card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
        card.setElevation(Theme.ELEV_CARD);
        LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Ui.dp(this, 8);
        card.setLayoutParams(clp);
        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent it = new Intent(CapaActivity.this, CapaEditActivity.class);
                it.putExtra("id", r.id);
                startActivity(it);
            }
        });

        LinearLayout hr = new LinearLayout(this);
        hr.setOrientation(LinearLayout.HORIZONTAL);
        hr.setLayoutDirection(Theme.layoutDir());
        hr.setGravity(Gravity.CENTER_VERTICAL);

        TextView st = Ui.text(this, Capa.statusAr(r.status), 9.5f, 0xFFFFFFFF, true);
        st.setPadding(Ui.dp(this, 7), Ui.dp(this, 2), Ui.dp(this, 7), Ui.dp(this, 2));
        st.setBackground(Ui.round(this, statusColor(r.status), Theme.R_BADGE, 0, 0));
        hr.addView(st);

        TextView idv = Ui.text(this, r.id, 9.5f, Theme.FAINT, true);
        idv.setPadding(Ui.dp(this, 8), 0, 0, 0);
        hr.addView(idv);

        int score = Capa.riskScore(r.riskSev, r.riskLik);
        String band = Capa.riskBand(score);
        TextView risk = Ui.text(this, Strings.t("l10n.capaactivity.42f4230f3") + Capa.riskBandAr(band) + " " + Ui.number(score), 9.5f, riskColor(band), true);
        risk.setPadding(Ui.dp(this, 8), 0, 0, 0);
        hr.addView(risk);

        if (r.open() && r.due != null && r.due.length() >= 10 && r.due.compareTo(today) < 0) {
            TextView late = Ui.text(this, Strings.t("l10n.capaactivity.80ec57326"), 9.5f, 0xFFFFFFFF, true);
            late.setPadding(Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 2));
            late.setBackground(Ui.round(this, Theme.CRIT, Theme.R_BADGE, 0, 0));
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.leftMargin = Ui.dp(this, 6);
            hr.addView(late, llp);
        }
        card.addView(hr);

        TextView t = Ui.text(this, r.problem.length() > 0 ? r.problem : Strings.t("l10n.capaactivity.0db42f1fe"), 13.5f, Theme.INK, true);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(this, 7);
        card.addView(t, tlp);

        TextView src = Ui.text(this, Strings.t("l10n.capaactivity.2c29888b3") + Capa.sourceLabel(this, r), 11, Theme.MUTED, false);
        LinearLayout.LayoutParams slp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(this, 5);
        card.addView(src, slp);

        // the root cause says what it is: a hypothesis until the investigation is complete
        if (r.rootCause != null && r.rootCause.length() > 0) {
            TextView rc = Ui.text(this, Capa.rootCauseLabel(r) + ": " + r.rootCause,
                    Capa.rootCauseIsFact(r) ? 11.5f : 11f,
                    Capa.rootCauseIsFact(r) ? Theme.INK : Theme.MAJ_INK, false);
            LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = Ui.dp(this, 5);
            card.addView(rc, rlp);
        }

        if (Capa.EFF_FAILED.equals(r.effResult)) {
            TextView f = Ui.text(this, Strings.t("l10n.capaactivity.53dd331c0"), 10.5f, Theme.CRIT_INK, true);
            LinearLayout.LayoutParams flp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.topMargin = Ui.dp(this, 5);
            card.addView(f, flp);
        }

        String foot = Ui.number(r.log.length()) + Strings.t("l10n.capaactivity.163c2959e");
        if (r.due != null && r.due.length() >= 10) foot = foot + Strings.t("l10n.capaactivity.6b36aa566") + r.due;
        if (r.responsible != null && r.responsible.length() > 0) foot = foot + " · " + r.responsible;
        TextView f2 = Ui.text(this, foot, 10, Theme.FAINT, false);
        LinearLayout.LayoutParams flp2 = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp2.topMargin = Ui.dp(this, 6);
        card.addView(f2, flp2);
        LinearLayout actions=new LinearLayout(this);actions.setLayoutDirection(Theme.layoutDir());
        if(r.deleted() || "archived".equals(r.status)) {
            actions.addView(RecordUi.action(this,Strings.t("record.restore"),Theme.ACCENT,v->{
                boolean ok=r.deleted()?Capa.restore(this,r.id):Capa.unarchive(this,r.id);
                if(ok){RecordUi.notice(this,r.deleted()?"record.restoreDone":"record.reopenDone");fill();}
            }));
        }
        if(!r.deleted()) actions.addView(RecordUi.action(this,Strings.t("record.delete"),Theme.CRIT_INK,v->
                RecordUi.delete(this,r.id,r.problem,()->{
                    if(Capa.delete(this,r.id)){RecordUi.notice(this,"record.deleteDone");fill();}
                })));
        card.addView(actions);
        return card;
    }

    static int statusColor(String s) {
        if ("deleted".equals(s)) return Theme.MUTED;
        if ("closed".equals(s)) return Theme.OK;
        if ("reopened".equals(s)) return Theme.CRIT;
        if ("verification".equals(s)) return Theme.TEAL;
        if ("draft".equals(s)) return Theme.MUTED;
        if ("investigation".equals(s)) return Theme.MAJ;
        return Theme.ACCENT;
    }

    static int riskColor(String band) {
        if ("critical".equals(band)) return Theme.CRIT_INK;
        if ("high".equals(band)) return Theme.MAJ_INK;
        if ("medium".equals(band)) return Theme.MIN_INK;
        return Theme.OBS_INK;
    }
}
