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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * The Quality Log: every issue recorded on the line, with its own ID, its own status and its own
 * history.
 *
 * The list is the entry point and it never hides work: the open ones come first, the late ones carry
 * their date, and the closed ones stay reachable. An issue is archived, never deleted, so the counts
 * here can always be traced back to the records behind them.
 */
public class QualityLogActivity extends Activity {

    private LinearLayout list, root;
    private TextView meta;
    private String mode = "open";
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

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        meta = Ui.text(this, "", 11, Theme.HEAD_SUB, false);
        LinearLayout head = Ui.topBar(this, Strings.t("l10n.qualitylogactivity.75d5e202c"), Strings.t("l10n.qualitylogactivity.69c86923c"),
                v -> finish(), null, null);
        page.addView(head);
        Ui.edgeTop(this,page,head);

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

        status = new LinearLayout(this);
        status.setOrientation(LinearLayout.VERTICAL);
        root.addView(status);
        root.addView(VisualUi.actionRow(this,R.drawable.ic_module_logwork,3,Strings.t("l10n.qualitylogactivity.4431750a4"),
                Strings.t("design.issue.next"), v -> startActivity(new Intent(this,IssueActivity.class))));
        LinearLayout.LayoutParams catsLp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        catsLp.topMargin = Ui.dp(this,7);
        root.addView(VisualUi.actionRow(this,R.drawable.ic_module_controls,2,Strings.t("l10n.qualitylogactivity.c20cfabda"),
                Strings.t("design.category.next"), v -> startActivity(new Intent(this,CategoriesActivity.class))), catsLp);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(this, 12);
        root.addView(list, llp);

        Nav.attach(this, page, "nav.qualitylog");
        setContentView(Ui.constrain(this, page));
        fill();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (list != null) fill();   // a saved issue, or a status moved, shows when he comes back
    }

    /** The counts line, from the records themselves: no number here is typed. */
    private String counts() {
        int[] c = Issues.counts(this, today());
        ArrayList<Issues.Issue> all = Issues.all(this);
        int archived = 0;
        for (Issues.Issue i : all) if ("archived".equals(i.status)) archived++;
        String s = Ui.number(c[0]) + Strings.t("l10n.qualitylogactivity.b2dbd9383") + Ui.number(c[1]) + Strings.t("l10n.qualitylogactivity.0081612ef");
        if (c[2] > 0) s = s + " · " + Ui.number(c[2]) + Strings.t("l10n.qualitylogactivity.069820c03");
        if (c[3] == 0 && c[0] > 0) s = s + Strings.t("l10n.qualitylogactivity.380be1a85");
        if (archived > 0) s = s + " · " + Ui.number(archived) + Strings.t("l10n.qualitylogactivity.f57909682");
        return s;
    }

    static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private void fill() {
        list.removeAllViews();
        ArrayList<Issues.Issue> all = Issues.all(this);
        ArrayList<Issues.Issue> shown = "late".equals(mode) ? Issues.overdue(all,Command.today()) : Issues.filter(all, mode);
        {
            status.removeAllViews();
            String[] labels = {Strings.t("l10n.qualitylogactivity.a036c9dfe"), Strings.t("l10n.qualitylogactivity.1e746a8b9"),
                    Strings.t("l10n.qualitylogactivity.11fdef2dc"), Strings.t("l10n.qualitylogactivity.09783f75b")};
            int[] counts = new int[buckets.length]; int selected=-1;
            for (int i=0;i<buckets.length;i++) { counts[i]=Issues.filter(all,buckets[i]).size(); if (mode.equals(buckets[i])) selected=i; }
            TextView summary = Ui.text(this,Strings.t("design.status") + " · " + counts(),11.5f,Theme.MUTED,true);
            summary.setPadding(0,0,0,Ui.dp(this,9));
            summary.setOnClickListener(v->{expandedStatus=!expandedStatus;fill();});status.addView(summary);
            status.addView(VisualUi.statusCards(this,labels,counts,selected,i -> { mode=buckets[i]; fill(); }));
            TextView deleted=RecordUi.action(this,Strings.t("record.deleted")+" · "+Ui.number(Issues.filter(all,"deleted").size()),
                    Theme.INK,v->{mode="deleted";fill();});
            deleted.setBackground(Ui.round(this,"deleted".equals(mode)?Theme.ACCENT_SOFT:Theme.CARD,
                    Theme.R_BTN,"deleted".equals(mode)?Theme.ACCENT:Theme.LINE,1));
            status.addView(deleted);
            TextView stages=Ui.text(this,Strings.t("design.stages")+(expandedStatus?"  ▴":"  ▾"),12,Theme.ACCENT,true);
            stages.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);stages.setMinHeight(Ui.dp(this,Theme.TOUCH));
            stages.setOnClickListener(v->{expandedStatus=!expandedStatus;fill();});status.addView(stages);
            if(expandedStatus) {
                ArrayList<String> stageNames=new ArrayList<String>();
                int[] stageCounts=new int[Issues.STATUS.length+1]; int selectedStage=-1;
                for(int j=0;j<Issues.STATUS.length;j++) {
                    String key=Issues.STATUS[j];stageNames.add(Issues.statusAr(key));
                    stageCounts[j]=Issues.filter(all,"status:"+key).size();
                    if (mode.equals("status:"+key)) selectedStage=j;
                }
                stageNames.add(Strings.t("design.late"));
                stageCounts[stageCounts.length-1]=Issues.counts(this,Command.today())[2];
                if (mode.equals("late")) selectedStage=stageCounts.length-1;
                status.addView(VisualUi.statusCards(this,stageNames.toArray(new String[0]),stageCounts,selectedStage,j->{
                    mode=j==Issues.STATUS.length?"late":"status:"+Issues.STATUS[j];fill();
                }));
            }
        }
        list.addView(Ui.text(this,Command.rowCount(shown.size()),11,Theme.MUTED,true));
        if("deleted".equals(mode) && !shown.isEmpty()) {
            java.util.Set<String> ids=Issues.deletedIds(shown);
            list.addView(RecordUi.action(this,Strings.t("record.emptyTrash"),Theme.CRIT_INK,v->
                    RecordUi.emptyTrash(this,ids.size(),()->{
                        int n=Issues.emptyTrash(this,ids);
                        RecordUi.notice(this,n<0?"record.trashChanged":"record.trashEmptied");fill();
                    })));
        }
        if (shown.isEmpty()) {
            if ("open".equals(mode)) {
                list.addView(Ui.text(this,Strings.t("l10n.qualitylogactivity.0567b3eb7"),14,Theme.INK,true));
                TextView note = Ui.text(this,Strings.t("l10n.qualitylogactivity.703133d1d"),12,Theme.MUTED,false);
                note.setPadding(0,Ui.dp(this,5),0,0); list.addView(note);
            } else {
                list.addView(Ui.text(this,Strings.t("l10n.qualitylogactivity.444ae1d04"),13,Theme.MUTED,false));
            }
            return;
        }

        String today = today();
        for (Issues.Issue i : shown) {
            list.addView(card(i, today));
        }
    }

    private LinearLayout card(final Issues.Issue i, String today) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        card.setPadding(Ui.dp(this, 12), Ui.dp(this, 11), Ui.dp(this, 12), Ui.dp(this, 11));
        card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
        card.setElevation(Ui.dp(this, Theme.ELEV_CARD));
        LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Ui.dp(this, 8);
        card.setLayoutParams(clp);
        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent it = new Intent(QualityLogActivity.this, IssueActivity.class);
                it.putExtra("id", i.id);
                startActivity(it);
            }
        });

        LinearLayout hr = new LinearLayout(this);
        hr.setOrientation(LinearLayout.HORIZONTAL);
        hr.setLayoutDirection(Theme.layoutDir());
        hr.setGravity(Gravity.CENTER_VERTICAL);

        TextView st = Ui.text(this, Issues.statusAr(i.status), 9.5f, 0xFFFFFFFF, true);
        st.setPadding(Ui.dp(this, 7), Ui.dp(this, 2), Ui.dp(this, 7), Ui.dp(this, 2));
        st.setBackground(Ui.round(this, statusColor(i.status), Theme.R_BADGE, 0, 0));
        hr.addView(st);

        TextView idv = Ui.text(this, i.id, 9.5f, Theme.FAINT, true);
        idv.setPadding(Ui.dp(this, 8), 0, 0, 0);
        hr.addView(idv);

        TextView sev = Ui.text(this, Ui.sevAr(i.sev), 9.5f, Ui.sevColor(i.sev), true);
        sev.setPadding(Ui.dp(this, 8), 0, 0, 0);
        hr.addView(sev);

        // late is a fact with a date behind it, or it is not shown at all
        if (i.open() && i.due != null && i.due.length() >= 10 && i.due.compareTo(today) < 0) {
            TextView late = Ui.text(this, Strings.t("l10n.qualitylogactivity.80ec57326"), 9.5f, 0xFFFFFFFF, true);
            late.setPadding(Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 2));
            late.setBackground(Ui.round(this, Theme.CRIT, Theme.R_BADGE, 0, 0));
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.leftMargin = Ui.dp(this, 6);
            hr.addView(late, llp);
        }
        if (i.category != null && !i.category.isEmpty()) {
            LinearLayout category = new LinearLayout(this);
            category.setOrientation(LinearLayout.HORIZONTAL);
            category.setGravity(Gravity.CENTER_VERTICAL);
            category.addView(ModuleIcons.forCategory(this, i.category));
            category.addView(Ui.text(this, Issues.categoryName(this, i.category), 11.5f, Theme.MUTED, true));
            card.addView(category);
        }
        card.addView(hr);

        TextView t = Ui.text(this, i.title.length() > 0 ? i.title : Strings.t("l10n.qualitylogactivity.5e6570604"), 13.5f, Theme.INK, true);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(this, 7);
        card.addView(t, tlp);

        String where = where(i);
        if (where.length() > 0) {
            TextView w = Ui.text(this, where, 11.5f, Theme.MUTED, false);
            LinearLayout.LayoutParams wlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wlp.topMargin = Ui.dp(this, 5);
            card.addView(w, wlp);
        }

        String foot = stamp(i.at) + " · " + Ui.number(i.log.length()) + Strings.t("l10n.qualitylogactivity.163c2959e");
        if (i.due != null && i.due.length() >= 10) foot = foot + Strings.t("l10n.qualitylogactivity.6b36aa566") + i.due;
        TextView f = Ui.text(this, foot, 10, Theme.FAINT, false);
        LinearLayout.LayoutParams flp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = Ui.dp(this, 6);
        card.addView(f, flp);
        LinearLayout actions=new LinearLayout(this);actions.setLayoutDirection(Theme.layoutDir());
        if(i.deleted() || "archived".equals(i.status)) {
            actions.addView(RecordUi.action(this,Strings.t("record.restore"),Theme.ACCENT,v->{
                boolean ok=i.deleted()?Issues.restore(this,i.id):Issues.unarchive(this,i.id);
                if(ok){RecordUi.notice(this,i.deleted()?"record.restoreDone":"record.reopenDone");fill();}
            }));
        }
        if(!i.deleted()) actions.addView(RecordUi.action(this,Strings.t("record.delete"),Theme.CRIT_INK,v->
                RecordUi.delete(this,i.id,i.title,()->{
                    if(Issues.delete(this,i.id)){RecordUi.notice(this,"record.deleteDone");fill();}
                })));
        card.addView(actions);
        return card;
    }

    /** Where the issue was seen: the area, the line and the equipment it names, and nothing else. */
    static String where(Issues.Issue i) {
        ArrayList<String> parts = new ArrayList<String>();
        if (i.areaName != null && i.areaName.length() > 0) parts.add(Ui.areaName(i.areaCode, i.areaName));
        if (i.line != null && i.line.length() > 0) parts.add(Strings.t("l10n.qualitylogactivity.28ef754de") + i.line);
        if (i.equipment != null && i.equipment.length() > 0) parts.add(i.equipment);
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < parts.size(); k++) {
            if (k > 0) sb.append(" · ");
            sb.append(parts.get(k));
        }
        return sb.toString();
    }

    static int statusColor(String s) {
        if ("deleted".equals(s)) return Theme.MUTED;
        if ("closed".equals(s)) return Theme.OK;
        if ("reopened".equals(s)) return Theme.CRIT;
        if ("verify".equals(s)) return Theme.TEAL;
        if ("new".equals(s)) return Theme.ACCENT;
        return Theme.MAJ;
    }

    static String stamp(long ts) {
        return new SimpleDateFormat("d MMM · h:mm a", Strings.en() ? Locale.US : new Locale("ar", "EG")).format(new Date(ts));
    }
}
