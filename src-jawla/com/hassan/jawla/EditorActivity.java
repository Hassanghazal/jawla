package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.ArrayList;

/**
 * «محرر المحتوى وملف الموقع».
 *
 * Two things live here. The site profile (name, SOP number, revision, review date, approver) that the
 * report cover prints, and the edits this plant made to the shipped content, one item at a time.
 * Nothing here writes to the content itself: every edit is a record on top of it, so a content drop
 * changes the text underneath and the site's own changes still point at the item they were made for.
 *
 * With no `code` extra it shows the profile, the area list and the orphaned records. With a `code`
 * extra it shows that area's items, ready to edit.
 */
public class EditorActivity extends Activity {

    private static final int REQ_PICK = 4701;

    private State state;
    private LinearLayout body;
    private String code = "";

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        state = new State(this);
        code = getIntent() == null ? "" : getIntent().getStringExtra("code");
        if (code == null) code = "";

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        LinearLayout header = Ui.header(this, Strings.t("l10n.editoractivity.69c86923c"), code.length() == 0 ? Strings.t("l10n.editoractivity.139f92469") : Strings.t("l10n.editoractivity.d406e4e61"),
                code.length() == 0
                        ? Strings.t("l10n.editoractivity.9fb331433")
                        : Strings.t("l10n.editoractivity.6226805a9"),
                new View.OnClickListener() {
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

        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setLayoutDirection(Theme.layoutDir());
        root.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));


        setContentView(Ui.constrain(this, page));
        fill();
    }

    @Override
    protected void onResume() {
        super.onResume();
        fill();
    }

    private void fill() {
        if (body == null) return;
        body.removeAllViews();
        if (code.length() == 0) index();
        else items();
    }

    // ------------------------------------------------------------------ the index: profile, areas, orphans

    private void index() {
        JSONObject site = Overlay.site(state);

        body.addView(section(Strings.t("l10n.editoractivity.247a9c37d"), Strings.t("l10n.editoractivity.139826f84")));
        LinearLayout card = card();
        row(card, Strings.t("l10n.editoractivity.6882fa0fd"), site.optString("name", ""), "name");
        row(card, Strings.t("l10n.editoractivity.f83082718"), site.optString("sop", ""), "sop");
        row(card, Strings.t("l10n.editoractivity.f44538c97"), site.optString("rev", ""), "rev");
        row(card, Strings.t("l10n.editoractivity.7bc9bde47"), site.optString("reviewed", ""), "reviewed");
        row(card, Strings.t("l10n.editoractivity.eaee39f58"), site.optString("approver", ""), "approver");
        body.addView(card);

        TextView profNote = Ui.text(this, Strings.t("l10n.editoractivity.d10399995")
                + Strings.t("l10n.editoractivity.535a98415"), 10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams pnlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pnlp.topMargin = Ui.dp(this, 6);
        body.addView(profNote, pnlp);

        body.addView(section(Strings.t("l10n.editoractivity.247a9c37d"), Strings.t("l10n.editoractivity.6c0613bf3")));

        TextView exp = button(Strings.t("l10n.editoractivity.0a2d04d84"), true);
        exp.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { exportFile(); }
        });
        LinearLayout.LayoutParams elp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        elp.topMargin = Ui.dp(this, 6);
        body.addView(exp, elp);

        TextView imp = button(Strings.t("l10n.editoractivity.8ca862532"), false);
        imp.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                try {
                    startActivityForResult(i, REQ_PICK);
                } catch (Throwable t) {
                    Toast.makeText(EditorActivity.this, Strings.t("l10n.editoractivity.7e615b8e0"), Toast.LENGTH_LONG).show();
                }
            }
        });
        LinearLayout.LayoutParams ilp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ilp.topMargin = Ui.dp(this, 8);
        body.addView(imp, ilp);

        ArrayList<Content.Area> areas = Site.apply(Content.areas(this), state);
        // counted on the shipped content: an item this site hid still carries its edit
        int edits = 0;
        for (Content.Area a : Content.areas(this)) {
            for (Content.Item it : a.items) if (Overlay.differs(state, a.code, it.id)) edits++;
        }

        body.addView(section(Strings.t("l10n.editoractivity.bdf7c5e39"),
                edits == 0 ? Strings.t("l10n.editoractivity.b9cca7ea1")
                        : Ui.number(edits) + Strings.t("l10n.editoractivity.af28fbe98")));

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setLayoutDirection(Theme.layoutDir());
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            int n = 0;
            Content.Area ship = Content.byCode(this, a.code);
            for (Content.Item it : ship == null ? a.items : ship.items) {
                if (Overlay.differs(state, a.code, it.id)) n++;
            }
            list.addView(areaRow(a, n));
        }
        body.addView(list);

        ArrayList<String> orphans = Overlay.orphans(state, Content.areas(this));
        if (!orphans.isEmpty()) {
            body.addView(section(Strings.t("l10n.editoractivity.7adec004d"), Strings.t("l10n.editoractivity.822b52580")));
            LinearLayout oc = card();
            for (String k : orphans) {
                oc.addView(Ui.text(this, k, 11, Theme.OBS, false));
            }
            body.addView(oc);
            TextView on = Ui.text(this, Strings.t("l10n.editoractivity.182f8ed8f"),
                    10.5f, Theme.MUTED, false);
            LinearLayout.LayoutParams onlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            onlp.topMargin = Ui.dp(this, 6);
            body.addView(on, onlp);
        }
    }

    private View areaRow(final Content.Area a, int edits) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setLayoutDirection(Theme.layoutDir());
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
        r.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, 1));
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 6);
        r.setLayoutParams(lp);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutDirection(Theme.layoutDir());
        col.addView(Ui.text(this, Ui.areaName(a) + " · " + a.code, 12.5f, Theme.INK, true));
        col.addView(Ui.text(this, Ui.number(a.items.size()) + Strings.t("l10n.editoractivity.b403943f4") + (edits > 0 ? " · " + Ui.number(edits) + Strings.t("l10n.editoractivity.0c3bfc0e7") : ""),
                10.5f, edits > 0 ? Theme.ACCENT : Theme.MUTED, false));
        r.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        r.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(EditorActivity.this, EditorActivity.class);
                i.putExtra("code", a.code);
                startActivity(i);
            }
        });
        return r;
    }

    // ------------------------------------------------------------------ one area's items

    private void items() {
        Content.Area a = Site.byCode(Site.apply(Content.areas(this), state), code);
        if (a == null) {
            body.addView(Ui.text(this, Strings.t("l10n.editoractivity.e6453fe18") + code + Strings.t("l10n.editoractivity.6943c0541"), 13, Theme.INK, true));
            return;
        }
        int edits = 0;
        Content.Area shippedArea = Content.byCode(this, a.code);
        for (Content.Item it : shippedArea == null ? a.items : shippedArea.items) {
            if (Overlay.differs(state, a.code, it.id)) edits++;
        }
        body.addView(section(Ui.areaName(a), Ui.number(a.items.size()) + Strings.t("l10n.editoractivity.3a1d1759c")
                + (edits == 0 ? Strings.t("l10n.editoractivity.9aaccbb0a") : Ui.number(edits) + Strings.t("l10n.editoractivity.0c3bfc0e7"))));

        for (Content.Item it : a.items) {
            final Content.Item item = it;
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.VERTICAL);
            r.setLayoutDirection(Theme.layoutDir());
            r.setPadding(Ui.dp(this, 12), Ui.dp(this, 11), Ui.dp(this, 12), Ui.dp(this, 11));
            r.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD,
                    Overlay.differs(state, a.code, it.id) ? Theme.ACCENT : Theme.LINE, 1));
            LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Ui.dp(this, 7);
            r.setLayoutParams(lp);

            LinearLayout top = new LinearLayout(this);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setLayoutDirection(Theme.layoutDir());
            top.setGravity(Gravity.CENTER_VERTICAL);
            top.addView(Ui.text(this, it.id, 10, Theme.FAINT, false),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (Overlay.differs(state, a.code, it.id)) {
                TextView b = Ui.text(this, Strings.t("l10n.editoractivity.00b2825a8"), 9.5f, Theme.ACCENT, true);
                b.setPadding(Ui.dp(this, 7), Ui.dp(this, 2), Ui.dp(this, 7), Ui.dp(this, 2));
                b.setBackground(Ui.round(this, Theme.ACCENT_SOFT, Theme.R_BADGE, 0, 0));
                top.addView(b);
            }
            if (it.core) {
                TextView b = Ui.text(this, Strings.t("l10n.editoractivity.10e883d69"), 9.5f, Theme.OK, true);
                b.setPadding(Ui.dp(this, 7), Ui.dp(this, 2), Ui.dp(this, 7), Ui.dp(this, 2));
                LinearLayout.LayoutParams blp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                blp.rightMargin = Ui.dp(this, 5);
                top.addView(b, blp);
            }
            r.addView(top);

            r.addView(Ui.text(this, it.text, 12.5f, Theme.INK, false));
            if (it.good != null && it.good.length() > 0) {
                TextView g = Ui.text(this, Strings.t("l10n.editoractivity.d0218396e") + it.good, 11, Theme.MUTED, false);
                LinearLayout.LayoutParams glp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                glp.topMargin = Ui.dp(this, 4);
                r.addView(g, glp);
            }
            TextView sev = Ui.text(this, Ui.sevAr(it.sev) + " · " + (it.ref == null ? "" : it.ref),
                    10.5f, Theme.FAINT, false);
            LinearLayout.LayoutParams slp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = Ui.dp(this, 3);
            r.addView(sev, slp);

            TextView edit = Ui.text(this, Strings.t("l10n.editoractivity.56f13772d"), 11.5f, Theme.ACCENT, true);
            edit.setPadding(0, Ui.dp(this, 9), 0, 0);
            edit.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i = new Intent(EditorActivity.this, EditorItemActivity.class);
                    i.putExtra("code", code);
                    i.putExtra("id", item.id);
                    startActivity(i);
                }
            });
            r.addView(edit);
            body.addView(r);
        }
    }

    // ------------------------------------------------------------------ the site file in and out

    private void exportFile() {
        JSONObject f = Overlay.export(state);
        JSONObject items = f.optJSONObject("items");
        int n = items == null ? 0 : items.length();
        String name = "jawla-site-" + Backup.stamp() + ".json";
        try {
            java.io.File d = new java.io.File(getFilesDir(), "exports");
            if (!d.exists()) d.mkdirs();
            java.io.File out = new java.io.File(d, name);
            java.io.FileOutputStream fo = new java.io.FileOutputStream(out);
            fo.write(f.toString().getBytes("UTF-8"));
            fo.close();
            Uri uri = Photos.exportUri(name);
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("application/json");
            i.putExtra(Intent.EXTRA_SUBJECT, name);
            i.putExtra(Intent.EXTRA_TEXT, Strings.t("l10n.editoractivity.6222f68c8") + Ui.number(n) + Strings.t("l10n.editoractivity.2cb3fff87"));
            if (uri != null) {
                i.putExtra(Intent.EXTRA_STREAM, uri);
                i.setClipData(android.content.ClipData.newUri(getContentResolver(), name, uri));
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }
            startActivity(Intent.createChooser(i, Strings.t("l10n.editoractivity.dba8be473")));
        } catch (Throwable t) {
            Toast.makeText(this, Strings.t("l10n.editoractivity.397014841"), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != REQ_PICK || res != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        JSONObject file = Backup.readUri(this, uri);
        Overlay.Preview p = Overlay.previewImport(state, file, Content.areas(this));
        if (!p.valid) {
            new AlertDialog.Builder(this)
                    .setTitle(Strings.t("l10n.editoractivity.653587044"))
                    .setMessage(p.problem)
                    .setPositiveButton(Strings.t("l10n.editoractivity.11a3826e6"), null)
                    .show();
            return;
        }
        String msg = Strings.t("l10n.editoractivity.8dfdd6de6") + Ui.number(p.added) + "\n"
                + Strings.t("l10n.editoractivity.e5d70c13b") + Ui.number(p.updated) + "\n"
                + Strings.t("l10n.editoractivity.54f7aeb64") + Ui.number(p.unchanged) + "\n"
                + Strings.t("l10n.editoractivity.41a3477a1") + Ui.number(p.orphaned);
        if (p.invalid > 0) {
            msg += Strings.t("l10n.editoractivity.9ecc9aa6e") + Ui.number(p.invalid) + Strings.t("l10n.editoractivity.bb684771d");
            for (String s : p.problems) msg += "\n· " + s;
        }
        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.editoractivity.73d699c3c"))
                .setMessage(msg)
                .setPositiveButton(Strings.t("l10n.editoractivity.ff37609f6"), new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface d, int w) {
                        int n = Overlay.applyImport(state, file, approver());
                        Toast.makeText(EditorActivity.this, Strings.t("l10n.editoractivity.c7eabc79e") + Ui.number(n) + Strings.t("l10n.editoractivity.2cb3fff87"), Toast.LENGTH_LONG).show();
                        fill();
                    }
                })
                .setNegativeButton(Strings.t("l10n.editoractivity.e776b0209"), null)
                .show();
    }

    private String approver() {
        JSONObject site = Overlay.site(state);
        String who = site.optString("approver", "");
        return who.length() > 0 ? who : Strings.t("l10n.editoractivity.2f0c8afc4");
    }

    // ------------------------------------------------------------------ small pieces

    private View section(String title, String meta) {
        LinearLayout s = new LinearLayout(this);
        s.setOrientation(LinearLayout.VERTICAL);
        s.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 16);
        lp.bottomMargin = Ui.dp(this, 7);
        s.setLayoutParams(lp);
        s.addView(Ui.text(this, title, 12, Theme.INK, true));
        if (meta != null) {
            TextView m = Ui.text(this, meta, 10.5f, Theme.MUTED, false);
            LinearLayout.LayoutParams mlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            mlp.topMargin = Ui.dp(this, 2);
            s.addView(m, mlp);
        }
        return s;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setLayoutDirection(Theme.layoutDir());
        c.setPadding(Ui.dp(this, 12), Ui.dp(this, 4), Ui.dp(this, 12), Ui.dp(this, 4));
        c.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, 1));
        return c;
    }

    /** One editable profile line: label on one side, the value or «مش متسجل» on the other. */
    private void row(LinearLayout card, String label, String value, final String field) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setLayoutDirection(Theme.layoutDir());
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
        r.addView(Ui.text(this, label, 11.5f, Theme.MUTED, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        r.addView(Ui.text(this, value.length() == 0 ? Strings.t("l10n.editoractivity.59cc48ea4") : value, 11.5f,
                value.length() == 0 ? Theme.FAINT : Theme.INK, value.length() > 0));
        r.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { editField(field); }
        });
        card.addView(r);
    }

    private void editField(final String field) {
        final EditText in = new EditText(this);
        in.setLayoutDirection(Theme.layoutDir());
        in.setText(Overlay.site(state).optString(field, ""));
        in.setSingleLine(true);
        in.setInputType(InputType.TYPE_CLASS_TEXT);
        int p = Ui.dp(this, 12);
        in.setPadding(p, p, p, p);

        new AlertDialog.Builder(this)
                .setTitle(fieldTitle(field))
                .setView(in)
                .setPositiveButton(Strings.t("l10n.editoractivity.56ee6e0d2"), new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface d, int w) {
                        JSONObject change = new JSONObject();
                        try {
                            change.put(field, in.getText().toString().trim());
                        } catch (Throwable t) {
                        }
                        String bad = Overlay.setSite(state, change, approver());
                        if (bad.length() > 0) {
                            Toast.makeText(EditorActivity.this, bad, Toast.LENGTH_LONG).show();
                            return;
                        }
                        fill();
                    }
                })
                .setNegativeButton(Strings.t("l10n.editoractivity.e776b0209"), null)
                .show();
    }

    private String fieldTitle(String field) {
        if ("name".equals(field)) return Strings.t("l10n.editoractivity.6882fa0fd");
        if ("sop".equals(field)) return Strings.t("l10n.editoractivity.f83082718");
        if ("rev".equals(field)) return Strings.t("l10n.editoractivity.f44538c97");
        if ("reviewed".equals(field)) return Strings.t("l10n.editoractivity.75e4cc97d");
        if ("approver".equals(field)) return Strings.t("l10n.editoractivity.eaee39f58");
        return field;
    }

    private TextView button(String label, boolean primary) {
        TextView t = Ui.text(this, label, 12.5f, primary ? 0xFFFFFFFF : Theme.INK, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        t.setBackground(primary
                ? Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0)
                : Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        return t;
    }
}
