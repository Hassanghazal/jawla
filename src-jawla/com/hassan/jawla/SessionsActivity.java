package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;

/** Every closed session, newest first. Tap one to open it read-only. */
public class SessionsActivity extends Activity {

    private LinearLayout list;
    private TextView meta;
    private boolean kpi;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        kpi = "inspections".equals(getIntent().getStringExtra(Command.DRILL));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        LinearLayout header = Ui.header(this, Strings.t("l10n.sessionsactivity.69c86923c"), kpi ? Strings.t("l10n.command.cec853c42") : Strings.t("l10n.sessionsactivity.7aed36ccf"), null, new View.OnClickListener() {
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

        meta = Ui.text(this, "", 11, Theme.MUTED, false);
        root.addView(meta);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(this, 10);
        root.addView(list, llp);


        setContentView(Ui.constrain(this, page));
        fill();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (list != null) fill();
    }

    private void fill() {
        ArrayList<Sessions.Info> all = Sessions.list(this);
        if (kpi) {
            State state = new State(this);
            Model.Totals totals = Model.totals(Site.apply(Content.areas(this), state), state);
            all = Command.inspectionRows(all, state.session(), totals.checked, totals.finds, totals.covered);
        }
        list.removeAllViews();
        meta.setText(all.isEmpty() ? "" : kpi ? Command.rowCount(all.size()) : all.size()==1
                ? Strings.t("design.closedSessionOne") : Ui.number(all.size())+Strings.t("l10n.sessionsactivity.8a3433982"));

        if (all.isEmpty()) {
            TextView e = Ui.text(this, kpi ? Strings.t("kpi.empty.inspections") : Strings.t("l10n.sessionsactivity.0f77029fa"),
                    13, Theme.MUTED, false);
            e.setPadding(0, Ui.dp(this, 20), 0, 0);
            list.addView(e);
            return;
        }

        for (Sessions.Info i : all) list.addView(card(i));
    }

    private View card(final Sessions.Info i) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        card.setPadding(Ui.dp(this, 12), Ui.dp(this, 11), Ui.dp(this, 12), Ui.dp(this, 11));
        card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setLayoutDirection(Theme.layoutDir());
        top.setGravity(Gravity.CENTER_VERTICAL);

        boolean draft = i.id.isEmpty();
        TextView name = Ui.text(this, draft ? Strings.t("kpi.draft") : i.title(), 14, Theme.INK, true);
        top.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(top);

        TextView when = Ui.text(this, Strings.t("l10n.sessionsactivity.70078c505") + Ui.dayTime(i.start) + (draft ? "" : Strings.t("l10n.sessionsactivity.ca3030d06") + Ui.dayTime(i.end)),
                11, Theme.MUTED, false);
        LinearLayout.LayoutParams wlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.topMargin = Ui.dp(this, 5);
        card.addView(when, wlp);

        TextView nums = Ui.text(this, Ui.number(i.checked) + Strings.t("l10n.sessionsactivity.e922ea310") + Command.findingCount(i.finds,false) + " · "
                + Ui.number(i.areas) + Strings.t("l10n.sessionsactivity.529877322") + (i.locked > 0 ? " · " + Ui.number(i.locked) + Strings.t("l10n.sessionsactivity.0081612ef") : ""),
                12, i.finds > 0 ? Theme.CRIT : Theme.MUTED, false);
        LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(this, 7);
        card.addView(nums, nlp);

        TextView rename = Ui.text(this, i.named() ? Strings.t("l10n.sessionsactivity.060ba0b0b") : Strings.t("l10n.sessionsactivity.a7ff667c9"), 10.5f, Theme.FAINT, false);
        rename.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 2));
        rename.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                rename(i);
            }
        });
        if (!draft) card.addView(rename);

        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (draft) {
                    startActivity(new Intent(SessionsActivity.this, SessionActivity.class));
                    return;
                }
                Intent it = new Intent(SessionsActivity.this, ArchiveActivity.class);
                it.putExtra("id", i.id);
                startActivity(it);
            }
        });

        LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Ui.dp(this, 7);
        card.setLayoutParams(clp);
        return card;
    }

    private void rename(final Sessions.Info i) {
        final EditText in = new EditText(this);
        in.setText(i.name);
        in.setHint(Strings.t("l10n.sessionsactivity.498021ac4"));
        in.setTextSize(15);
        in.setGravity(Gravity.RIGHT);
        in.setLayoutDirection(Theme.layoutDir());
        in.setTextDirection(Theme.textDir());
        in.setInputType(InputType.TYPE_CLASS_TEXT);
        int p = Ui.dp(this, 16);
        in.setPadding(p, Ui.dp(this, 10), p, Ui.dp(this, 10));

        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.sessionsactivity.498021ac4"))
                .setMessage(Strings.t("l10n.sessionsactivity.7bad0215f"))
                .setView(in)
                .setPositiveButton(Strings.t("l10n.sessionsactivity.56ee6e0d2"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        Sessions.setName(SessionsActivity.this, i.id, in.getText().toString());
                        fill();
                    }
                })
                .setNegativeButton(Strings.t("l10n.sessionsactivity.e776b0209"), null)
                .setNeutralButton(Strings.t("l10n.sessionsactivity.fe56b735b"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        Sessions.setName(SessionsActivity.this, i.id, "");
                        fill();
                    }
                })
                .show();
    }
}
