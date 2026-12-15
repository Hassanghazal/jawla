package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;

/**
 * The recovery screen: what is damaged, what is intact, and the automatic copies to restore from.
 *
 * It is a report, not a repair. Nothing on the phone is touched until he presses a restore, and a
 * restore goes through the same preview-and-swap path the backup screen uses.
 */
public class RecoveryActivity extends Activity {

    private State state;
    private LinearLayout body;
    private TextView summary;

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

        LinearLayout header = Ui.header(this, Strings.t("l10n.recoveryactivity.69c86923c"), Strings.t("l10n.recoveryactivity.6e2734224"),
                Strings.t("l10n.recoveryactivity.694e21465"), new View.OnClickListener() {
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

        summary = Ui.text(this, "", 12, Theme.INK, true);
        root.addView(summary);

        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams blp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = Ui.dp(this, 12);
        root.addView(body, blp);


        setContentView(Ui.constrain(this, page));
        fill();
    }

    private void fill() {
        if (body == null) return;
        body.removeAllViews();
        Recovery.Report r = Recovery.scan(this);
        if (r.damaged.isEmpty()) {
            summary.setText(Strings.t("l10n.recoveryactivity.f1b649a56") + Ui.number(r.areasOk) + Strings.t("l10n.recoveryactivity.fa54bb0c3") + Ui.number(r.sessionsOk)
                    + Strings.t("l10n.recoveryactivity.dba5772cd"));
        } else {
            summary.setText(Ui.number(r.damaged.size()) + Strings.t("l10n.recoveryactivity.6f2a11dd1")
                    + Ui.number(r.areasOk) + Strings.t("l10n.recoveryactivity.fa54bb0c3") + Ui.number(r.sessionsOk) + Strings.t("l10n.recoveryactivity.a557418b9")
                    + Strings.t("l10n.recoveryactivity.0881ce642"));
            summary.setTextColor(Theme.CRIT);
        }

        for (Recovery.Damage d : r.damaged) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutDirection(Theme.layoutDir());
            card.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
            card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.CRIT, 1));
            card.addView(Ui.text(this, Recovery.kindAr(d.kind) + " · " + d.name, 12, Theme.CRIT, true));
            TextView det = Ui.text(this, d.detail, 11, Theme.MUTED, false);
            LinearLayout.LayoutParams dlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dlp.topMargin = Ui.dp(this, 4);
            card.addView(det, dlp);
            LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = Ui.dp(this, 7);
            body.addView(card, clp);
        }

        TextView head = Ui.text(this, Strings.t("l10n.recoveryactivity.e97bbc74e"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams hlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = Ui.dp(this, 16);
        hlp.bottomMargin = Ui.dp(this, 6);
        body.addView(head, hlp);
        if (r.backups.isEmpty()) {
            body.addView(Ui.text(this, Strings.t("l10n.recoveryactivity.d2f5cd7a2"), 11, Theme.MUTED, false));
        }
        for (final File f : r.backups) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutDirection(Theme.layoutDir());
            card.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
            card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
            card.addView(Ui.text(this, f.getName().equals("auto.json") ? Strings.t("l10n.recoveryactivity.0a486c2bd") : f.getName(), 12, Theme.INK, true));
            TextView when = Ui.text(this, Backup.describe(f), 10.5f, Theme.MUTED, false);
            LinearLayout.LayoutParams wlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wlp.topMargin = Ui.dp(this, 3);
            card.addView(when, wlp);
            TextView act = Ui.text(this, Strings.t("l10n.recoveryactivity.2a2ba3503"), 11, Theme.INK, true);
            act.setGravity(Gravity.CENTER);
            act.setPadding(Ui.dp(this, 12), Ui.dp(this, 6), Ui.dp(this, 12), Ui.dp(this, 6));
            act.setBackground(Ui.round(this, Theme.CARD, 6, Theme.LINE, 1));
            act.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    confirmRestore(f);
                }
            });
            LinearLayout.LayoutParams alp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alp.topMargin = Ui.dp(this, 8);
            card.addView(act, alp);
            LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = Ui.dp(this, 7);
            body.addView(card, clp);
        }
    }

    private void confirmRestore(final File f) {
        final JSONObject o = Backup.read(f);
        if (o == null) {
            Toast.makeText(this, Strings.t("l10n.recoveryactivity.3f409a0e5"), Toast.LENGTH_LONG).show();
            return;
        }
        final Backup.Preview p = Backup.preview(this, o);
        if (!p.valid) {
            new AlertDialog.Builder(this)
                    .setTitle(Strings.t("l10n.recoveryactivity.6bc8be6a1"))
                    .setMessage(Strings.t("l10n.recoveryactivity.3cae4ef11") + p.problem + Strings.t("l10n.recoveryactivity.c49a55103"))
                    .setPositiveButton(Strings.t("l10n.recoveryactivity.11a3826e6"), null)
                    .show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.recoveryactivity.480b5ce2b") + f.getName() + Strings.t("l10n.recoveryactivity.d14862b0b"))
                .setMessage(Backup.previewText(p))
                .setPositiveButton(Strings.t("l10n.recoveryactivity.fd19710d5"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        Backup.Bundle b = new Backup.Bundle();
                        b.json = o;
                        String err = Backup.restore(RecoveryActivity.this, b);
                        if (err.length() == 0) {
                            Toast.makeText(RecoveryActivity.this, Strings.t("l10n.recoveryactivity.dcac1951b"), Toast.LENGTH_LONG).show();
                            fill();
                        } else {
                            new AlertDialog.Builder(RecoveryActivity.this)
                                    .setTitle(Strings.t("l10n.recoveryactivity.e43999402")).setMessage(err)
                                    .setPositiveButton(Strings.t("l10n.recoveryactivity.11a3826e6"), null).show();
                        }
                    }
                })
                .setNegativeButton(Strings.t("l10n.recoveryactivity.e776b0209"), null)
                .show();
    }
}
