package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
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

public class BackupActivity extends Activity {

    private static final int REQ_PICK = 91;
    private State state;
    private LinearLayout list;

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

        LinearLayout header = Ui.header(this, Strings.t("l10n.backupactivity.69c86923c"), Strings.t("l10n.backupactivity.94837638a"),
                Strings.t("l10n.backupactivity.7f3ceb98a"), new View.OnClickListener() {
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

        // the plain truth about photos, before he presses anything
        // what the last backup or restore did, and when the newest copy on the phone was written
        ArrayList<java.io.File> localsNow = Backup.locals(this);
        String lastAuto = localsNow.isEmpty() ? "" : Ui.when(localsNow.get(0).lastModified());
        String lastOp = Backup.lastOp(this);
        LinearLayout status = new LinearLayout(this);
        status.setOrientation(LinearLayout.VERTICAL);
        status.setLayoutDirection(Theme.layoutDir());
        status.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        status.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, 1));
        status.addView(Ui.text(this, Strings.t("l10n.backupactivity.a9782a090"), 10, Theme.FAINT, true));
        status.addView(Ui.text(this, lastOp.length() > 0 ? lastOp : Strings.t("l10n.backupactivity.4694c12aa"),
                11.5f, Theme.INK, false));
        TextView autoLine = Ui.text(this, lastAuto.length() > 0
                ? Strings.t("l10n.backupactivity.7c1e62ce0") + lastAuto
                : Strings.t("l10n.backupactivity.9a7188981"), 11, Theme.MUTED, false);
        LinearLayout.LayoutParams allp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        allp.topMargin = Ui.dp(this, 4);
        status.addView(autoLine, allp);
        root.addView(status, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout photoNote = new LinearLayout(this);
        photoNote.setOrientation(LinearLayout.VERTICAL);
        photoNote.setLayoutDirection(Theme.layoutDir());
        photoNote.setPadding(Ui.dp(this, 12), Ui.dp(this, 11), Ui.dp(this, 12), Ui.dp(this, 11));
        photoNote.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.OBS, 1));
        photoNote.addView(Ui.text(this, Strings.t("l10n.backupactivity.1204d1452"), 12, Theme.OBS, true));
        TextView pn = Ui.text(this, Strings.t("l10n.backupactivity.424f1c1d1")
                + Strings.t("l10n.backupactivity.4475511e9")
                + Strings.t("l10n.backupactivity.25f1ea469"),
                11, Theme.MUTED, false);
        LinearLayout.LayoutParams pnlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pnlp.topMargin = Ui.dp(this, 4);
        photoNote.addView(pn, pnlp);
        root.addView(photoNote, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView saveZip = Ui.text(this, Strings.t("l10n.backupactivity.b39615473"), 13, 0xFFFFFFFF, true);
        saveZip.setGravity(Gravity.CENTER);
        saveZip.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 14));
        saveZip.setBackground(Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0));
        saveZip.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Backup.share(BackupActivity.this, true); }
        });
        LinearLayout.LayoutParams zlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        zlp.topMargin = Ui.dp(this, 12);
        root.addView(saveZip, zlp);

        TextView saveJson = Ui.text(this, Strings.t("l10n.backupactivity.45c294ebf"), 12.5f, Theme.INK, true);
        saveJson.setGravity(Gravity.CENTER);
        saveJson.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        saveJson.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        saveJson.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Backup.share(BackupActivity.this, false); }
        });
        LinearLayout.LayoutParams jlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        jlp.topMargin = Ui.dp(this, 8);
        root.addView(saveJson, jlp);

        TextView saveNote = Ui.text(this, Strings.t("l10n.backupactivity.a9c9323e0")
                + Strings.t("l10n.backupactivity.31211c17c"), 10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams snlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        snlp.topMargin = Ui.dp(this, 7);
        root.addView(saveNote, snlp);

        TextView pick = Ui.text(this, Strings.t("l10n.backupactivity.82b4a29bf"), 13, Theme.INK, true);
        pick.setGravity(Gravity.CENTER);
        pick.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 14));
        pick.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        pick.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                try {
                    startActivityForResult(i, REQ_PICK);
                } catch (Throwable t) {
                    Toast.makeText(BackupActivity.this, Strings.t("l10n.backupactivity.7e615b8e0"), Toast.LENGTH_LONG).show();
                }
            }
        });
        LinearLayout.LayoutParams plp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.topMargin = Ui.dp(this, 10);
        root.addView(pick, plp);

        TextView sec = Ui.text(this, Strings.t("l10n.backupactivity.d5e531e95"), 10.5f, Theme.FAINT, true);
        LinearLayout.LayoutParams slp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(this, 20);
        slp.bottomMargin = Ui.dp(this, 6);
        root.addView(sec, slp);

        TextView secNote = Ui.text(this, Strings.t("l10n.backupactivity.6178f4bdc"),
                10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams sn2 = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sn2.bottomMargin = Ui.dp(this, 8);
        root.addView(secNote, sn2);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setLayoutDirection(Theme.layoutDir());
        root.addView(list, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));


        setContentView(Ui.constrain(this, page));
        fill();
    }

    private void fill() {
        list.removeAllViews();
        ArrayList<File> fs = Backup.locals(this);
        if (fs.isEmpty()) {
            list.addView(Ui.text(this, Strings.t("l10n.backupactivity.e8c770eb0"), 12, Theme.MUTED, false));
            return;
        }
        for (final File f : fs) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutDirection(Theme.layoutDir());
            card.setPadding(Ui.dp(this, 12), Ui.dp(this, 11), Ui.dp(this, 12), Ui.dp(this, 11));
            card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));

            String name = f.getName().equals("auto.json") ? Strings.t("l10n.backupactivity.0a486c2bd")
                    : f.getName().startsWith("pre-restore-")
                    ? Strings.t("l10n.backupactivity.294bfac28") + f.getName().replace("pre-restore-", "").replace(".json", "")
                    : Strings.t("l10n.backupactivity.3f417fbd7") + f.getName().replace("day-", "").replace(".json", "");
            card.addView(Ui.text(this, name, 12.5f, Theme.INK, true));
            TextView d = Ui.text(this, Backup.describe(f), 10.5f, Theme.MUTED, false);
            LinearLayout.LayoutParams dlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dlp.topMargin = Ui.dp(this, 3);
            card.addView(d, dlp);

            TextView act = Ui.text(this, Strings.t("l10n.backupactivity.b4051a9b5"), 11, Theme.INK, true);
            act.setGravity(Gravity.CENTER);
            act.setPadding(Ui.dp(this, 12), Ui.dp(this, 6), Ui.dp(this, 12), Ui.dp(this, 6));
            act.setBackground(Ui.round(this, Theme.CARD, 6, Theme.LINE, 1));
            act.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Backup.Bundle b = new Backup.Bundle();
                    b.json = Backup.read(f);
                    if (b.json == null) b.problem = Strings.t("l10n.backupactivity.653587044");
                    showPreview(b, f.getName());
                }
            });
            LinearLayout.LayoutParams alp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alp.topMargin = Ui.dp(this, 8);
            card.addView(act, alp);

            LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = Ui.dp(this, 7);
            list.addView(card, clp);
        }
    }

    /**
     * What the file carries, counted before anything changes, then the swap. A file that is not a
     * whole backup is refused here and the phone is left exactly as it was.
     */
    private void showPreview(final Backup.Bundle b, String name) {
        if (b == null || b.json == null) {
            String why = b == null || b.problem.length() == 0 ? Strings.t("l10n.backupactivity.a2d530bb8") : b.problem;
            new AlertDialog.Builder(this)
                    .setTitle(Strings.t("l10n.backupactivity.653587044"))
                    .setMessage(why + Strings.t("l10n.backupactivity.c49a55103"))
                    .setPositiveButton(Strings.t("l10n.backupactivity.11a3826e6"), null)
                    .show();
            return;
        }
        final Backup.Preview p = Backup.preview(this, b.json);
        if (!p.valid) {
            new AlertDialog.Builder(this)
                    .setTitle(Strings.t("l10n.backupactivity.a51c687be") + name)
                    .setMessage(Strings.t("l10n.backupactivity.3cae4ef11") + p.problem + Strings.t("l10n.backupactivity.1c625af9c"))
                    .setPositiveButton(Strings.t("l10n.backupactivity.11a3826e6"), null)
                    .show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.backupactivity.480b5ce2b") + name + Strings.t("l10n.backupactivity.d14862b0b"))
                .setMessage(Backup.previewText(p))
                .setPositiveButton(Strings.t("l10n.backupactivity.fd19710d5"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        String err = Backup.restore(BackupActivity.this, b);
                        if (err.length() == 0) {
                            Toast.makeText(BackupActivity.this,
                                    Strings.t("l10n.backupactivity.b1c745a98"), Toast.LENGTH_LONG).show();
                            fill();
                        } else {
                            new AlertDialog.Builder(BackupActivity.this)
                                    .setTitle(Strings.t("l10n.backupactivity.e43999402"))
                                    .setMessage(err)
                                    .setPositiveButton(Strings.t("l10n.backupactivity.11a3826e6"), null)
                                    .show();
                        }
                    }
                })
                .setNegativeButton(Strings.t("l10n.backupactivity.e776b0209"), null)
                .show();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != REQ_PICK || res != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        showPreview(Backup.readBundle(this, uri), Strings.t("l10n.backupactivity.e4bfaee0b"));
    }
}
