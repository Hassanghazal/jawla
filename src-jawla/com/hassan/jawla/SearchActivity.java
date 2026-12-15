package com.hassan.jawla;

import android.app.Activity;
import android.content.Intent;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;

/** One box over every area: a word from the item, or the item's code. */
public class SearchActivity extends Activity {

    private static final int SHOW = 80;

    private State state;
    private ArrayList<Content.Area> areas;
    private EditText box;
    private LinearLayout results;
    private TextView meta;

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

        LinearLayout header = Ui.header(this, Strings.t("l10n.searchactivity.69c86923c"), Strings.t("l10n.searchactivity.ba3add142"), null, new View.OnClickListener() {
            public void onClick(View v) {
                finish();
            }
        });
        page.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setLayoutDirection(Theme.layoutDir());
        bar.setBackgroundColor(Theme.CARD);
        bar.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));

        box = new EditText(this);
        box.setHint(Strings.t("l10n.searchactivity.c88bdc443"));
        box.setTextSize(Ui.sp(14));
        box.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        box.setLayoutDirection(Theme.layoutDir());
        box.setTextDirection(Theme.textDir());
        box.setInputType(InputType.TYPE_CLASS_TEXT);
        box.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        box.setBackground(Ui.round(this, Theme.BG, Theme.R_BTN, Theme.LINE, 1));
        bar.addView(box);
        page.addView(bar, new LinearLayout.LayoutParams(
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

        results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        results.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(this, 10);
        root.addView(results, rlp);

        setContentView(Ui.constrain(this, page));

        box.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void afterTextChanged(Editable e) {
                run();
            }
        });
        run();
    }

    private void run() {
        String q = box.getText().toString();
        ArrayList<Search.Hit> all = Search.find(areas, q, 0);
        results.removeAllViews();

        if (q.trim().length() == 0) {
            meta.setText("");
            TextView hint = Ui.text(this, Strings.t("l10n.searchactivity.4ec1b7399"),
                    13, Theme.MUTED, false);
            hint.setPadding(0, Ui.dp(this, 18), 0, 0);
            results.addView(hint);
            return;
        }

        if (all.isEmpty()) {
            meta.setText("");
            results.addView(Ui.emptyArt(this, R.drawable.ic_nav_inspections,
                    Strings.t("l10n.searchactivity.1be56248f") + q.trim() + "»",
                    Strings.t("l10n.searchactivity.b975ad50b")));
            return;
        }

        meta.setText(all.size() <= SHOW
                ? Ui.number(all.size()) + Strings.t("l10n.searchactivity.65c470ace")
                : Ui.number(all.size()) + Strings.t("l10n.searchactivity.6a4d98d74") + Ui.number(SHOW));

        int n = Math.min(all.size(), SHOW);
        for (int i = 0; i < n; i++) results.addView(hitCard(all.get(i)));
    }

    private View hitCard(final Search.Hit h) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        card.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setLayoutDirection(Theme.layoutDir());
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView area = Ui.text(this, Ui.areaName(h.areaCode, h.areaName), 10.5f, Theme.FAINT, true);
        top.addView(area, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // the same four states as the counters, the list and the guard: N/A is its own state
        int itemState = Model.itemState(h.areaCode, h.id, state);
        String sev = state.findingSev(h.areaCode, h.id);
        String chip;
        int col;
        if (itemState == Model.MARK_NA) {
            chip = Strings.t("l10n.searchactivity.7ad7133b5");
            col = Theme.OBS;
        } else if (itemState == Model.MARK_FIND) {
            chip = Ui.sevAr(sev);
            col = Ui.sevColor(sev);
        } else if (itemState == Model.MARK_OK) {
            chip = Strings.t("l10n.searchactivity.c6820967d");
            col = Theme.OK;
        } else {
            chip = Strings.t("l10n.searchactivity.36a02563d");
            col = Theme.MUTED;
        }
        TextView st = Ui.text(this, chip, 9.5f, 0xFFFFFFFF, true);
        st.setPadding(Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 2));
        st.setBackground(Ui.round(this, col, Theme.R_BADGE, 0, 0));
        top.addView(st);
        card.addView(top);

        TextView t = Ui.text(this, h.text, 13.5f, Theme.INK, false);
        LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(this, 6);
        card.addView(t, tlp);
        if (h.item != null) Ui.translationContext(this, card, h.item, false);

        String line = h.id + (h.ref.length() > 0 ? " · " + h.ref : "")
                + (h.refSuggested ? Strings.t("l10n.searchactivity.70b71936f") : "");
        TextView idv = Ui.text(this, line, 10, Theme.FAINT, true);
        LinearLayout.LayoutParams ilp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ilp.topMargin = Ui.dp(this, 5);
        card.addView(idv, ilp);

        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(SearchActivity.this, FindingActivity.class);
                i.putExtra("code", h.areaCode);
                i.putExtra("id", h.id);
                startActivity(i);
            }
        });

        LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Ui.dp(this, 7);
        card.setLayoutParams(clp);
        return card;
    }
}
