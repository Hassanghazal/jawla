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
 * Every draft he left open, in one place: which area, which item, the first line of what he typed,
 * and when he last touched it. From here he opens one to finish it, or deletes it.
 *
 * The list is State.drafts(), the same list the close guard refuses on, so the screen and the guard
 * can never disagree about how many drafts are open.
 */
public class DraftsActivity extends Activity {

    private State state;
    private LinearLayout list;
    private TextView countLine;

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

        LinearLayout header = Ui.header(this, Strings.t("l10n.draftsactivity.69c86923c"), Strings.t("l10n.draftsactivity.e586760ad"),
                Strings.t("l10n.draftsactivity.e78115e7a"), new View.OnClickListener() {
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

        countLine = Ui.text(this, "", 11.5f, Theme.MUTED, false);
        root.addView(countLine);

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
        fill();
    }

    private void fill() {
        if (list == null) return;
        list.removeAllViews();
        ArrayList<State.Draft> drafts = state.drafts();
        countLine.setText(drafts.isEmpty()
                ? Strings.t("l10n.draftsactivity.11fdbb20c")
                : Ui.number(drafts.size()) + Strings.t("l10n.draftsactivity.2fb839478"));
        if (drafts.isEmpty()) return;

        for (final State.Draft d : drafts) {
            String areaName = d.code;
            String itemText = "";
            Content.Area a = Content.byCode(this, d.code);
            if (a != null) {
                if (a.name != null && a.name.length() > 0) areaName = a.name;
                for (Content.Item it : a.items) {
                    if (it.id.equals(d.id)) {
                        itemText = it.displayText();
                        break;
                    }
                }
            }

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutDirection(Theme.layoutDir());
            card.setPadding(Ui.dp(this, 12), Ui.dp(this, 11), Ui.dp(this, 12), Ui.dp(this, 11));
            card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));

            TextView head = Ui.text(this, d.id + " · " + areaName, 12, Theme.INK, true);
            card.addView(head);
            if (itemText.length() > 0) {
                TextView t = Ui.text(this, itemText, 11.5f, Theme.MUTED, false);
                LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                tlp.topMargin = Ui.dp(this, 4);
                card.addView(t, tlp);
            }
            TextView first = Ui.text(this, d.firstLine(), 12, Theme.INK, false);
            LinearLayout.LayoutParams flp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.topMargin = Ui.dp(this, 6);
            card.addView(first, flp);
            TextView when = Ui.text(this, d.at > 0 ? Strings.t("l10n.draftsactivity.86a7147da") + Ui.dayTime(d.at) : "", 10, Theme.FAINT, false);
            LinearLayout.LayoutParams wlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wlp.topMargin = Ui.dp(this, 5);
            card.addView(when, wlp);

            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setLayoutDirection(Theme.layoutDir());
            TextView open = Ui.text(this, Strings.t("l10n.draftsactivity.3f32aad88"), 11.5f, 0xFFFFFFFF, true);
            open.setGravity(Gravity.CENTER);
            open.setPadding(0, Ui.dp(this, 9), 0, Ui.dp(this, 9));
            open.setBackground(Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0));
            open.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i = new Intent(DraftsActivity.this, FindingActivity.class);
                    i.putExtra("code", d.code);
                    i.putExtra("id", d.id);
                    startActivity(i);
                }
            });
            TextView del = Ui.text(this, Strings.t("l10n.draftsactivity.aed0b7f27"), 11.5f, Theme.CRIT, true);
            del.setGravity(Gravity.CENTER);
            del.setPadding(0, Ui.dp(this, 9), 0, Ui.dp(this, 9));
            del.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.CRIT, 1));
            del.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    new android.app.AlertDialog.Builder(DraftsActivity.this)
                            .setTitle(Strings.t("l10n.draftsactivity.13913c232"))
                            .setMessage(d.firstLine() + Strings.t("l10n.draftsactivity.2a434ffaf"))
                            .setPositiveButton(Strings.t("l10n.draftsactivity.6fe2adaeb"), new android.content.DialogInterface.OnClickListener() {
                                public void onClick(android.content.DialogInterface dlg, int w) {
                                    state.clearDraft(d.code, d.id);
                                    fill();
                                }
                            })
                            .setNegativeButton(Strings.t("l10n.draftsactivity.9aed8b647"), null)
                            .show();
                }
            });
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            alp.leftMargin = Ui.dp(this, 3);
            alp.rightMargin = Ui.dp(this, 3);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            blp.leftMargin = Ui.dp(this, 3);
            blp.rightMargin = Ui.dp(this, 3);
            actions.addView(open, alp);
            actions.addView(del, blp);
            LinearLayout.LayoutParams alp2 = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alp2.topMargin = Ui.dp(this, 9);
            card.addView(actions, alp2);

            LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = Ui.dp(this, 7);
            list.addView(card, clp);
        }
    }
}
