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
import java.util.Collections;
import java.util.Comparator;

/** Every area's compliance today against the last closed session that covered it. */
public class ComparisonActivity extends Activity {

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        State state = new State(this);
        ArrayList<Content.Area> areas = Site.apply(Content.areas(this), state);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        ArrayList<Compare.Row> rows = Compare.run(areas, state, Sessions.snapshots(this));
        int worse = Compare.worse(rows, 0).size();
        LinearLayout header = Ui.header(this, Strings.t("l10n.comparisonactivity.69c86923c"), Strings.t("l10n.comparisonactivity.762c6e772"),
                worse > 0 ? Ui.number(worse) + Strings.t("l10n.comparisonactivity.1e7a8cbb7") : Strings.t("l10n.comparisonactivity.6bdc3d0f0"), new View.OnClickListener() {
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

        if (Sessions.count(this) == 0) {
            TextView e = Ui.text(this, Strings.t("l10n.comparisonactivity.2aea789f4"),
                    13, Theme.MUTED, false);
            e.setPadding(0, Ui.dp(this, 18), 0, 0);
            root.addView(e);
        } else {
            // worse first, then the same, then better, then the areas with nothing to compare
            ArrayList<Compare.Row> sorted = new ArrayList<Compare.Row>(rows);
            Collections.sort(sorted, new Comparator<Compare.Row>() {
                public int compare(Compare.Row a, Compare.Row b) {
                    int ra = rank(a), rb = rank(b);
                    if (ra != rb) return ra - rb;
                    return a.delta - b.delta;
                }
            });
            for (Compare.Row r : sorted) root.addView(row(r));
        }


        setContentView(Ui.constrain(this, page));
    }

    private static int rank(Compare.Row r) {
        if (!r.hasPrev) return 3;
        if (r.worse()) return 0;
        if (r.better()) return 2;
        return 1;
    }

    private View row(final Compare.Row r) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        card.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD,
                r.worse() ? Theme.CRIT : Theme.LINE, r.worse() ? 1 : (Theme.BORDER ? 1 : 0)));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setLayoutDirection(Theme.layoutDir());
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView name = Ui.text(this, Ui.areaName(r.code, r.name), 13, Theme.INK, true);
        top.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        String mark;
        int col;
        if (!r.hasPrev) {
            mark = Strings.t("l10n.comparisonactivity.1fe4f23a2");
            col = Theme.FAINT;
        } else if (r.worse()) {
            mark = "↓ " + Ui.number(Math.abs(r.delta)) + Strings.t("l10n.comparisonactivity.38b3771b2");
            col = Theme.CRIT;
        } else if (r.better()) {
            mark = "↑ " + Ui.number(r.delta) + Strings.t("l10n.comparisonactivity.9e171f126");
            col = Theme.OK;
        } else {
            mark = Strings.t("l10n.comparisonactivity.e3b571dcf");
            col = Theme.MUTED;
        }
        TextView m = Ui.text(this, mark, 11, col, true);
        top.addView(m);
        card.addView(top);

        TextView nums = Ui.text(this, Strings.t("l10n.comparisonactivity.d012127e0") + Ui.number(r.now) + Strings.t("l10n.comparisonactivity.413726bf4") + Ui.number(r.prev) + "%"
                        + Strings.t("l10n.comparisonactivity.cc63b4a0f"), 11.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(this, 5);
        card.addView(nums, nlp);

        if (r.repeat > 0) {
            TextView rep = Ui.text(this, Strings.t("l10n.comparisonactivity.dc45efdc5") + Ui.number(r.repeat) + Strings.t("l10n.comparisonactivity.cd4f64736"), 10.5f, Theme.CRIT, true);
            LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = Ui.dp(this, 4);
            card.addView(rep, rlp);
        }

        if (r.hasPrev) {
            TextView from = Ui.text(this, Strings.t("l10n.comparisonactivity.f1c10ef0e") + r.sessionName + " · " + Ui.dayTime(r.sessionAt),
                    10, Theme.FAINT, false);
            LinearLayout.LayoutParams flp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.topMargin = Ui.dp(this, 3);
            card.addView(from, flp);
        }

        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(ComparisonActivity.this, AreaActivity.class);
                i.putExtra("code", r.code);
                startActivity(i);
            }
        });

        LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Ui.dp(this, 7);
        card.setLayoutParams(clp);
        return card;
    }
}
