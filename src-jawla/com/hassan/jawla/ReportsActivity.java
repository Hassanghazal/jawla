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
import android.widget.Toast;

import java.util.ArrayList;

/**
 * The two documents of his Phase 8 list.
 *
 * The quality summary is built here from the same board the analytics screen draws, so the report and
 * the screen cannot disagree, and its recommendations carry the word «توصية» inside the document. The
 * inspection report comes from a closed session, where the inspection itself lives.
 */
public class ReportsActivity extends Activity {

    private Summary.Doc doc;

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

        page.addView(Ui.header(this, Strings.t("l10n.reportsactivity.69c86923c"), Strings.t("l10n.reportsactivity.92fec7ad5"),
                Strings.t("l10n.reportsactivity.54a42f129"),
                new View.OnClickListener() {
                    public void onClick(View v) { finish(); }
                }), new LinearLayout.LayoutParams(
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

        doc = buildDoc();

        root.addView(title(Strings.t("l10n.reportsactivity.f56c7519e"), "Quality Summary Report"));
        root.addView(scopeCard());
        for (Summary.Block bl : doc.blocks) root.addView(blockCard(bl));
        root.addView(shareRow());

        root.addView(title(Strings.t("l10n.reportsactivity.627a09143"), "Inspection Report"));
        root.addView(inspectionCard());


        Nav.attach(this, page, "nav.reports");
        setContentView(Ui.constrain(this, page));
    }

    private Summary.Doc buildDoc() {
        Intel.Board board = Intel.build(Issues.all(this), Capa.all(this), Sessions.snapshots(this),
                Site.apply(Content.areas(this), new State(this)), Issues.categories(this),
                new Intel.Filter(), Command.today());
        return Summary.build(board, new State(this).siteName(), new State(this).inspector(), Command.today());
    }

    private LinearLayout title(String ar, String en) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 10);
        TextView t = Ui.text(this, ar, 15, Theme.INK, true);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(t);
        TextView s = Ui.text(this, en, 9.5f, Theme.FAINT, false);
        box.addView(s);
        box.setLayoutParams(lp);
        return box;
    }

    private LinearLayout scopeCard() {
        LinearLayout card = card();
        card.addView(Ui.text(this, Strings.t("l10n.reportsactivity.51f040999") + doc.filter, 11.5f, Theme.INK, false),
                Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView n = Ui.text(this, Strings.t("l10n.reportsactivity.10ec47149") + doc.today
                + (doc.site.length() > 0 ? " · " + doc.site : "")
                + (doc.inspector.length() > 0 ? " · " + doc.inspector : ""), 10, Theme.MUTED, false);
        LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(this, 4);
        card.addView(n, nlp);
        return card;
    }

    private LinearLayout blockCard(Summary.Block bl) {
        LinearLayout card = card();
        if (bl.recommendation) {
            card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.MAJ, 2));
        }
        LinearLayout hr = new LinearLayout(this);
        hr.setOrientation(LinearLayout.HORIZONTAL);
        hr.setLayoutDirection(Theme.layoutDir());
        hr.setGravity(Gravity.CENTER_VERTICAL);

        TextView h = Ui.text(this, bl.heading, 12.5f, bl.recommendation ? Theme.MAJ_INK : Theme.INK, true);
        h.setTypeface(Typeface.DEFAULT_BOLD);
        hr.addView(h, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (bl.recommendation) {
            TextView badge = Ui.text(this, Strings.t("l10n.reportsactivity.839e08f8c"), 9, 0xFFFFFFFF, true);
            badge.setPadding(Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 2));
            badge.setBackground(Ui.round(this, Theme.MAJ, Theme.R_BADGE, 0, 0));
            hr.addView(badge);
        }
        card.addView(hr);

        TextView body = Ui.text(this, bl.body, 11.5f, Theme.INK, false);
        LinearLayout.LayoutParams blp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = Ui.dp(this, 6);
        card.addView(body, blp);

        if (bl.denominator.length() > 0) {
            TextView dn = Ui.text(this, Strings.t("l10n.reportsactivity.4c527613e") + bl.denominator, 9.5f, Theme.FAINT, false);
            LinearLayout.LayoutParams dlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dlp.topMargin = Ui.dp(this, 5);
            card.addView(dn, dlp);
        }
        if (bl.period.length() > 0) {
            TextView pd = Ui.text(this, Strings.t("l10n.reportsactivity.c58d553ab") + bl.period, 9.5f, Theme.FAINT, false);
            card.addView(pd, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        return card;
    }

    private LinearLayout shareRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(this, 12);

        TextView pdf = Ui.text(this, Strings.t("l10n.reportsactivity.ade8c5120"), 13, 0xFFFFFFFF, true);
        pdf.setGravity(Gravity.CENTER);
        pdf.setPadding(0, Ui.dp(this, 13), 0, Ui.dp(this, 13));
        pdf.setBackground(Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0));
        pdf.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Summary.Doc export = Strings.inLanguage(new State(ReportsActivity.this).reportEnglish(),
                        () -> buildDoc());
                ArrayList<Report.Page> pages = Summary.pages(export);
                PdfReport.sharePages(ReportsActivity.this, "jawla-summary-" + Command.today() + ".pdf",
                        Strings.t("l10n.reportsactivity.4bb3a3610") + export.today, pages, export.en);
            }
        });
        row.addView(pdf, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView txt = Ui.text(this, Strings.t("l10n.reportsactivity.0a65a2006"), 13, Theme.INK, true);
        txt.setGravity(Gravity.CENTER);
        txt.setPadding(0, Ui.dp(this, 13), 0, Ui.dp(this, 13));
        txt.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, Theme.BORDER ? 1 : 0));
        txt.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_SUBJECT, Strings.t("l10n.reportsactivity.4bb3a3610") + doc.today);
                i.putExtra(Intent.EXTRA_TEXT, doc.text());
                try {
                    startActivity(Intent.createChooser(i, Strings.t("l10n.reportsactivity.c8fe58f83")));
                } catch (Throwable t) {
                    Toast.makeText(ReportsActivity.this, Strings.t("l10n.reportsactivity.80087a211"), Toast.LENGTH_SHORT).show();
                }
            }
        });
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.rightMargin = Ui.dp(this, 8);
        row.addView(txt, tlp);
        row.setLayoutParams(rlp);
        return row;
    }

    private LinearLayout inspectionCard() {
        LinearLayout card = card();
        card.addView(Ui.text(this, Strings.t("l10n.reportsactivity.0a1f9d4bf")
                + Strings.t("l10n.reportsactivity.6a025f309")
                + Strings.t("l10n.reportsactivity.94d79441d"), 11.5f, Theme.INK, false),
                Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView open = Ui.text(this, Strings.t("l10n.reportsactivity.62be6e00d"), 13, Theme.ACCENT, true);
        open.setGravity(Gravity.CENTER);
        open.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        open.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, Theme.BORDER ? 1 : 0));
        open.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(ReportsActivity.this, SessionsActivity.class));
            }
        });
        LinearLayout.LayoutParams olp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        olp.topMargin = Ui.dp(this, 10);
        card.addView(open, olp);
        return card;
    }

    private LinearLayout card() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        card.setPadding(Ui.dp(this, 12), Ui.dp(this, 11), Ui.dp(this, 12), Ui.dp(this, 11));
        card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
        card.setElevation(Theme.ELEV_CARD);
        LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = Ui.dp(this, 8);
        card.setLayoutParams(clp);
        return card;
    }
}
