package com.hassan.jawla;

import android.app.Activity;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * A destination that is not built yet. It says what will live there and which sprint brings it, in
 * the app's own words, and it never shows a number or a panel it cannot back. This is a deliberate
 * screen, not an empty one.
 */
public class SoonActivity extends Activity {

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);

        String which = getIntent() == null ? "" : getIntent().getStringExtra("soon");
        if (which == null) which = "";

        String titleKey, bodyKey, sprintKey, here;
        if ("capa".equals(which)) {
            titleKey = "soon.capa"; bodyKey = "soon.capa.body"; sprintKey = "soon.capa.sprint"; here = "nav.capa";
        } else if ("reports".equals(which)) {
            titleKey = "soon.reports"; bodyKey = "soon.reports.body"; sprintKey = "soon.reports.sprint"; here = "nav.reports";
        } else {
            titleKey = "soon.qualitylog"; bodyKey = "soon.qualitylog.body"; sprintKey = "soon.qualitylog.sprint"; here = "nav.qualitylog";
        }

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        page.addView(Ui.header(this, Strings.t("app.tagline"), Strings.t(titleKey),
                        Strings.t("soon.title"), null),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(Theme.BG);
        sc.setLayoutDirection(Theme.layoutDir());
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setLayoutDirection(Theme.layoutDir());
        int p = Ui.dp(this, 14);
        body.setPadding(p, Ui.dp(this, 16), p, Ui.dp(this, 24));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        card.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
        card.setElevation(Ui.dp(this, Theme.ELEV_CARD));

        android.widget.ImageView glyph = new android.widget.ImageView(this);
        glyph.setImageResource(here.equals("nav.capa") ? R.drawable.ic_nav_capa
                : (here.equals("nav.reports") ? R.drawable.ic_nav_reports : R.drawable.ic_nav_log));
        glyph.setColorFilter(Theme.PRIMARY);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(Ui.dp(this, 34), Ui.dp(this, 34));
        glp.bottomMargin = Ui.dp(this, 10);
        card.addView(glyph, glp);

        TextView sprint = Ui.text(this, Strings.t(sprintKey), 10.5f, 0xFFFFFFFF, true);
        sprint.setPadding(Ui.dp(this, 8), Ui.dp(this, 3), Ui.dp(this, 8), Ui.dp(this, 3));
        sprint.setBackground(Ui.round(this, Theme.PRIMARY, Theme.R_BADGE, 0, 0));
        LinearLayout.LayoutParams slp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.bottomMargin = Ui.dp(this, 10);
        card.addView(sprint, slp);

        TextView text = Ui.text(this, Strings.t(bodyKey), 13.5f, Theme.INK, false);
        text.setLineSpacing(0f, 1.5f);
        card.addView(text);

        TextView back = Ui.text(this, Strings.t("soon.back"), 13, Theme.ACCENT, true);
        back.setGravity(Gravity.CENTER);
        back.setMinHeight(Ui.dp(this, 48));
        back.setBackground(Ui.round(this, Theme.ACCENT_SOFT, Theme.R_BTN, 0, 0));
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(SoonActivity.this, CommandActivity.class));
                finish();
            }
        });
        LinearLayout.LayoutParams blp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = Ui.dp(this, 14);
        card.addView(back, blp);

        body.addView(card);
        sc.addView(body, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Nav.attach(this, page, here);
        setContentView(Ui.constrain(this, page));
    }
}
