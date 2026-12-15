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
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Locale;

/** Items whose finding came back in more than one closed session. */
public class RecurrenceActivity extends Activity {
    static final String ITEM = "recurrence_item", AREA = "recurrence_area";

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        ArrayList<Content.Area> areas = Site.apply(Content.areas(this), new State(this));
        ArrayList<Sessions.Snapshot> snaps = Sessions.snapshots(this);
        Recur.Result res = Recur.run(areas, snaps);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        LinearLayout header = Ui.header(this, Strings.t("l10n.recurrenceactivity.69c86923c"), Strings.t("l10n.recurrenceactivity.bf735259d"),
                res.items.isEmpty() ? Strings.t("l10n.recurrenceactivity.0bb0df225") : Ui.number(res.items.size()) + Strings.t("l10n.recurrenceactivity.dab1ad222"),
                new View.OnClickListener() {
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

        String requestedItem = getIntent().getStringExtra(ITEM);
        String requestedArea = getIntent().getStringExtra(AREA);
        if (requestedItem != null) {
            Recur.Item selected = null;
            for (Recur.Item it : res.items) if (it.id.equals(requestedItem) && it.code.equals(requestedArea)) selected=it;
            if (selected == null) root.addView(Ui.text(this,Strings.t("kpi.archive.missing"),13,Theme.MUTED,false));
            else {
                root.addView(Ui.text(this,selected.id + " · " + Ui.areaName(selected.code,selected.areaName),15,Theme.INK,true));
                root.addView(Ui.text(this,selected.text,14,Theme.INK,false));
                root.addView(Ui.text(this,Command.rowCount(selected.sessions),12,Theme.MUTED,true));
                for (int i=selected.sessionIds.size()-1;i>=0;i--) {
                    final String snapId=selected.sessionIds.get(i), code=selected.code, iid=selected.id;
                    Sessions.Info info=Sessions.info(this,snapId);
                    String title=info == null ? Ui.dayTime(selected.dates.get(i)) : info.title();
                    LinearLayout row=VisualUi.actionRow(this,R.drawable.ic_module_clock,3,title,Ui.sevAr(selected.sevs.get(i)),v ->
                            startActivity(new Intent(this,FindingActivity.class).putExtra("archive_session",snapId).putExtra("code",code).putExtra("id",iid)));
                    LinearLayout.LayoutParams lp=Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.topMargin=Ui.dp(this,8);root.addView(row,lp);
                }
            }
            setContentView(Ui.constrain(this,page));
            return;
        }
        if (res.items.isEmpty()) {
            TextView e = Ui.text(this, snaps.size() < 2 ? Strings.t("kpi.empty.repeats.sample") : Strings.t("l10n.recurrenceactivity.8a5554764"),
                    13, Theme.MUTED, false);
            e.setPadding(0, Ui.dp(this, 18), 0, 0);
            root.addView(e);
        } else {
            if (res.topAreaName.length() > 0) {
                LinearLayout top = new LinearLayout(this);
                top.setOrientation(LinearLayout.VERTICAL);
                top.setLayoutDirection(Theme.layoutDir());
                top.setPadding(Ui.dp(this, 12), Ui.dp(this, 11), Ui.dp(this, 12), Ui.dp(this, 11));
                top.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.CRIT, 1));
                top.addView(Ui.text(this, Strings.t("l10n.recurrenceactivity.164869fdb"), 10, Theme.MUTED, true));
                top.addView(Ui.text(this, res.topAreaName, 14, Theme.INK, true));
                TextView n = Ui.text(this, Ui.number(res.topAreaCount) + Strings.t("l10n.recurrenceactivity.dc23b2046"), 11.5f, Theme.CRIT, true);
                LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                nlp.topMargin = Ui.dp(this, 3);
                top.addView(n, nlp);
                LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                tlp.bottomMargin = Ui.dp(this, 12);
                root.addView(top, tlp);
            }
            for (Recur.Item it : res.items) root.addView(card(it));
        }


        setContentView(Ui.constrain(this, page));
    }

    private View card(final Recur.Item it) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        card.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setLayoutDirection(Theme.layoutDir());
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView area = Ui.text(this, Ui.areaName(it.code, it.areaName), 10.5f, Theme.FAINT, true);
        top.addView(area, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView times = Ui.text(this, Ui.number(it.sessions) + Strings.t("l10n.recurrenceactivity.3ef931cd8"), 10, 0xFFFFFFFF, true);
        times.setPadding(Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 2));
        times.setBackground(Ui.round(this, Theme.CRIT, Theme.R_BADGE, 0, 0));
        top.addView(times);
        card.addView(top);

        TextView t = Ui.text(this, it.text, 13, Theme.INK, true);
        LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(this, 6);
        card.addView(t, tlp);

        StringBuilder dates = new StringBuilder();
        for (int i = 0; i < it.dates.size(); i++) {
            if (i > 0) dates.append(" · ");
            dates.append(new SimpleDateFormat("d MMM", Strings.en() ? Locale.US : new Locale("ar", "EG")).format(new Date(it.dates.get(i).longValue())));
            dates.append(" (").append(Ui.sevAr(it.sevs.get(i))).append(")");
        }
        TextView dl = Ui.text(this, dates.toString(), 10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams dlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = Ui.dp(this, 5);
        card.addView(dl, dlp);

        TextView idv = Ui.text(this, it.id, 9.5f, Theme.FAINT, true);
        LinearLayout.LayoutParams ilp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ilp.topMargin = Ui.dp(this, 4);
        card.addView(idv, ilp);

        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(RecurrenceActivity.this, RecurrenceActivity.class)
                        .putExtra(AREA,it.code).putExtra(ITEM,it.id);
                startActivity(i);
            }
        });

        LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Ui.dp(this, 7);
        card.setLayoutParams(clp);
        return card;
    }
}
