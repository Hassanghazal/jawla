package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * One item, as this site has it: the text, the good condition, the severity, the reference, the core
 * flag and the triggers, with its history under the form.
 *
 * The history is written, never rewritten. Undoing a change records a new version that points back at
 * the old values, so the record shows both the change and the undo, and «مستخدم في N جولة» reads the
 * closed sessions on this phone, showing each one's text as it was at the time. A session closed
 * before the text was kept has none, and says so instead of borrowing today's text.
 */
public class EditorItemActivity extends Activity {

    private State state;
    private String code = "", id = "";
    private Content.Item shipped;
    private LinearLayout body;
    private EditText textIn, goodIn, refIn;
    private ArrayList<String> triggers = new ArrayList<String>();
    private boolean core = false;
    private String sev = "Major";
    private LinearLayout sevRow, triggerRow;
    private TextView coreChip;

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
        id = getIntent() == null ? "" : getIntent().getStringExtra("id");
        if (code == null) code = "";
        if (id == null) id = "";
        Content.Area a = Site.byCode(Site.apply(Content.areas(this), state), code);
        if (a != null) for (Content.Item it : a.items) if (it.id.equals(id)) shipped = it;

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        LinearLayout header = Ui.header(this, Strings.t("l10n.editoritemactivity.69c86923c"), shipped == null ? id : id,
                shipped == null ? Strings.t("l10n.editoritemactivity.cad3cbeac") : code + " · " + Ui.sevAr(shipped.sev),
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
        build();
    }

    private void build() {
        body.removeAllViews();
        if (shipped == null) {
            body.addView(Ui.text(this, Strings.t("l10n.editoritemactivity.43150c8aa"),
                    13, Theme.INK, false));
            history();
            return;
        }

        textIn = field(Strings.t("l10n.editoritemactivity.9c75fec18"), shipped.text, 4);
        goodIn = field(Strings.t("l10n.editoritemactivity.ca8493126"), shipped.good, 3);
        refIn = field(Strings.t("l10n.editoritemactivity.848712fed"), shipped.ref, 1);

        body.addView(label(Strings.t("l10n.editoritemactivity.47e444525")));
        sevRow = new LinearLayout(this);
        sevRow.setOrientation(LinearLayout.HORIZONTAL);
        sevRow.setLayoutDirection(Theme.layoutDir());
        for (final String one : Overlay.SEVS) {
            TextView c = Ui.chip(this, Ui.sevAr(one), one.equals(sev));
            c.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    sev = one;
                    paintSev();
                }
            });
            LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.leftMargin = Ui.dp(this, 5);
            sevRow.addView(c, clp);
        }
        body.addView(sevRow);

        body.addView(label(Strings.t("l10n.editoritemactivity.8368c7bb2")));
        coreChip = Ui.chip(this, core ? Strings.t("l10n.editoritemactivity.10e883d69") : Strings.t("l10n.editoritemactivity.36d9ecd8d"), core);
        coreChip.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                core = !core;
                Ui.chipOn(coreChip, core);
                coreChip.setText(core ? Strings.t("l10n.editoritemactivity.10e883d69") : Strings.t("l10n.editoritemactivity.36d9ecd8d"));
            }
        });
        body.addView(coreChip);

        body.addView(label(Strings.t("l10n.editoritemactivity.223f8ed57")));
        triggerRow = new LinearLayout(this);
        triggerRow.setOrientation(LinearLayout.HORIZONTAL);
        triggerRow.setLayoutDirection(Theme.layoutDir());
        for (final String key : Model.TRIGGER_KEYS) {
            final TextView c = Ui.chip(this, Model.triggerName(key), triggers.contains(key));
            c.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (triggers.contains(key)) triggers.remove(key);
                    else triggers.add(key);
                    Ui.chipOn(c, triggers.contains(key));
                }
            });
            LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.leftMargin = Ui.dp(this, 5);
            triggerRow.addView(c, clp);
        }
        body.addView(triggerRow);
        TextView trNote = Ui.text(this, Strings.t("l10n.editoritemactivity.24ec3d058"),
                10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams tnlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tnlp.topMargin = Ui.dp(this, 5);
        body.addView(trNote, tnlp);

        TextView save = button(Strings.t("l10n.editoritemactivity.861cd3594"), true);
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { save(); }
        });
        LinearLayout.LayoutParams slp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(this, 16);
        body.addView(save, slp);

        TextView del = button(Overlay.deleted(state, code, id) ? Strings.t("l10n.editoritemactivity.6389296fc") : Strings.t("l10n.editoritemactivity.998117979"), false);
        del.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { toggleDelete(); }
        });
        LinearLayout.LayoutParams dlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = Ui.dp(this, 8);
        body.addView(del, dlp);

        TextView dn = Ui.text(this, Strings.t("l10n.editoritemactivity.0be24a499"),
                10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams dnlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dnlp.topMargin = Ui.dp(this, 5);
        body.addView(dn, dnlp);

        final boolean na = Overlay.siteNa(state, code, id);
        TextView naBtn = button(na ? Strings.t("l10n.editoritemactivity.97dc96bfe") : Strings.t("l10n.editoritemactivity.7ad6dd311"), false);
        naBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { toggleNa(); }
        });
        LinearLayout.LayoutParams nalp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nalp.topMargin = Ui.dp(this, 8);
        body.addView(naBtn, nalp);
        String why = Overlay.siteNaWhy(state, code, id);
        if (na && why.length() > 0) {
            TextView w = Ui.text(this, Strings.t("l10n.editoritemactivity.abdc76408") + why, 10.5f, Theme.OBS, false);
            LinearLayout.LayoutParams wlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wlp.topMargin = Ui.dp(this, 5);
            body.addView(w, wlp);
        }

        history();
    }

    private void paintSev() {
        if (sevRow == null) return;
        for (int i = 0; i < sevRow.getChildCount(); i++) {
            TextView c = (TextView) sevRow.getChildAt(i);
            Ui.chipOn(c, Overlay.SEVS[i].equals(sev));
        }
    }

    private void save() {
        JSONObject change = new JSONObject();
        try {
            change.put("text", textIn.getText().toString().trim());
            change.put("good", goodIn.getText().toString().trim());
            change.put("ref", refIn.getText().toString().trim());
            change.put("sev", sev);
            change.put("core", core);
            JSONArray t = new JSONArray();
            for (String k : triggers) t.put(k);
            change.put("triggers", t);
        } catch (Throwable t) {
        }
        String bad = Overlay.edit(state, code, id, change, approver());
        if (bad.length() > 0) {
            Toast.makeText(this, bad, Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, Strings.t("l10n.editoritemactivity.5ee692c71"), Toast.LENGTH_SHORT).show();
        // reread what the site now sees, so the form and the history agree with what was written
        Content.Area a = Site.byCode(Site.apply(Content.areas(this), state), code);
        shipped = null;
        if (a != null) for (Content.Item it : a.items) if (it.id.equals(id)) shipped = it;
        build();
    }

    private void toggleDelete() {
        final boolean gone = Overlay.deleted(state, code, id);
        new AlertDialog.Builder(this)
                .setTitle(gone ? Strings.t("l10n.editoritemactivity.d4ec2bc7c") : Strings.t("l10n.editoritemactivity.b15fa9e1c"))
                .setMessage(gone
                        ? Strings.t("l10n.editoritemactivity.062265891")
                        : Strings.t("l10n.editoritemactivity.a36ca1979"))
                .setPositiveButton(gone ? Strings.t("l10n.editoritemactivity.43962462d") : Strings.t("l10n.editoritemactivity.65c02c5e5"), new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface d, int w) {
                        String bad = gone
                                ? Overlay.undelete(state, code, id, approver())
                                : Overlay.deleteForSite(state, code, id, approver());
                        if (bad.length() > 0) Toast.makeText(EditorItemActivity.this, bad, Toast.LENGTH_LONG).show();
                        finish();
                    }
                })
                .setNegativeButton(Strings.t("l10n.editoritemactivity.e776b0209"), null)
                .show();
    }

    private void toggleNa() {
        if (Overlay.siteNa(state, code, id)) {
            new AlertDialog.Builder(this)
                    .setTitle(Strings.t("l10n.editoritemactivity.4d8213de1"))
                    .setMessage(Strings.t("l10n.editoritemactivity.218f3f1dd"))
                    .setPositiveButton(Strings.t("l10n.editoritemactivity.43962462d"), new android.content.DialogInterface.OnClickListener() {
                        public void onClick(android.content.DialogInterface d, int w) {
                            String bad = Overlay.clearSiteNa(state, code, id, approver());
                            if (bad.length() > 0) Toast.makeText(EditorItemActivity.this, bad, Toast.LENGTH_LONG).show();
                            else rebuild();
                        }
                    })
                    .setNegativeButton(Strings.t("l10n.editoritemactivity.e776b0209"), null)
                    .show();
            return;
        }
        final EditText why = new EditText(this);
        why.setLayoutDirection(Theme.layoutDir());
        why.setHint(Strings.t("l10n.editoritemactivity.080f09e18"));
        why.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        why.setMinLines(2);
        int p = Ui.dp(this, 10);
        why.setPadding(p, p, p, p);
        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.editoritemactivity.e9e395024"))
                .setMessage(Strings.t("l10n.editoritemactivity.16aae9273"))
                .setView(why)
                .setPositiveButton(Strings.t("l10n.editoritemactivity.ca12a2e95"), new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface d, int w) {
                        String bad = Overlay.markSiteNa(state, code, id, why.getText().toString(), approver());
                        if (bad.length() > 0) Toast.makeText(EditorItemActivity.this, bad, Toast.LENGTH_LONG).show();
                        else rebuild();
                    }
                })
                .setNegativeButton(Strings.t("l10n.editoritemactivity.e776b0209"), null)
                .show();
    }

    /** Rereads the item from what the site now holds, so the screen and the store never disagree. */
    private void rebuild() {
        Content.Area a = Site.byCode(Site.apply(Content.areas(this), state), code);
        shipped = null;
        if (a != null) for (Content.Item it : a.items) if (it.id.equals(id)) shipped = it;
        if (shipped == null) {
            Toast.makeText(this, Strings.t("l10n.editoritemactivity.f3cda02b5"), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        sev = shipped.sev == null ? "Major" : shipped.sev;
        core = shipped.core;
        triggers = new ArrayList<String>(shipped.triggers);
        build();
    }

    // ------------------------------------------------------------------ history

    private void history() {
        body.addView(section(Strings.t("l10n.editoritemactivity.e94c905bb"), Strings.t("l10n.editoritemactivity.9deb617e4")));

        JSONArray vs = Overlay.versions(state, code, id);
        if (vs.length() == 0) {
            TextView none = Ui.text(this, Strings.t("l10n.editoritemactivity.2b149a8ce"),
                    11.5f, Theme.MUTED, false);
            body.addView(none);
        }
        for (int i = 0; i < vs.length(); i++) {
            final int index = i;
            JSONObject v = vs.optJSONObject(i);
            if (v == null) continue;
            LinearLayout card = card();
            card.addView(Ui.text(this, changeSummary(v.optJSONObject("after")), 11.5f, Theme.INK, false));
            String by = v.optString("by", "");
            TextView meta = Ui.text(this, (by.length() > 0 ? by : Strings.t("l10n.editoritemactivity.4093b51f6")) + " · " + Ui.when(v.optLong("at", 0)),
                    10, Theme.FAINT, false);
            LinearLayout.LayoutParams mlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            mlp.topMargin = Ui.dp(this, 3);
            card.addView(meta, mlp);

            TextView back = Ui.text(this, Strings.t("l10n.editoritemactivity.e727976b8"), 11, Theme.ACCENT, true);
            back.setPadding(0, Ui.dp(this, 7), 0, 0);
            back.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    String bad = Overlay.restoreVersion(state, code, id, index, approver());
                    if (bad.length() > 0) Toast.makeText(EditorItemActivity.this, bad, Toast.LENGTH_LONG).show();
                    else {
                        Content.Area a = Site.byCode(Site.apply(Content.areas(EditorItemActivity.this), state), code);
                        shipped = null;
                        if (a != null) for (Content.Item it : a.items) if (it.id.equals(id)) shipped = it;
                        build();
                    }
                }
            });
            card.addView(back);
            body.addView(card);
        }

        sessions();
    }

    private void sessions() {
        body.addView(section(Strings.t("l10n.editoritemactivity.2d25068fe"), Strings.t("l10n.editoritemactivity.6dea68450")));
        ArrayList<Sessions.Snapshot> snaps = Sessions.snapshots(this);
        int n = 0;
        boolean anyText = false;
        for (Sessions.Snapshot sn : snaps) {
            JSONObject area = sn.areaJson(code);
            JSONObject e = area == null ? null : area.optJSONObject(id);
            if (e == null) continue;
            if (!e.optBoolean("ok", false) && !e.optBoolean("na", false)
                    && e.optString("sev", "").length() == 0) continue;
            n++;
            String t = Sessions.textAt(sn.json, code, id);
            if (t.length() > 0) anyText = true;

            LinearLayout card = card();
            card.addView(Ui.text(this, sn.title() + " · " + Ui.when(sn.end > 0 ? sn.end : sn.start), 11, Theme.INK, true));
            String st = e.optBoolean("ok", false) ? Strings.t("l10n.editoritemactivity.c6820967d")
                    : (e.optBoolean("na", false) ? Strings.t("l10n.editoritemactivity.7ad7133b5") : Strings.t("l10n.editoritemactivity.2255cd0e7") + Ui.sevAr(e.optString("sev", "")));
            card.addView(Ui.text(this, st, 10.5f, Theme.MUTED, false));
            if (t.length() > 0) {
                card.addView(Ui.text(this, Strings.t("l10n.editoritemactivity.cd0942ee2") + t, 10.5f, Theme.FAINT, false));
            } else {
                card.addView(Ui.text(this, Strings.t("l10n.editoritemactivity.6c7620ed3"), 10.5f, Theme.FAINT, false));
            }
            body.addView(card);
        }
        if (n == 0) {
            body.addView(Ui.text(this, Strings.t("l10n.editoritemactivity.5e982773f"), 11.5f, Theme.MUTED, false));
        } else if (!anyText) {
            TextView note = Ui.text(this, Strings.t("l10n.editoritemactivity.10b451c12")
                    + Strings.t("l10n.editoritemactivity.8eb17efb4"),
                    10.5f, Theme.MUTED, false);
            LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = Ui.dp(this, 6);
            body.addView(note, nlp);
        }
    }

    private String changeSummary(JSONObject after) {
        if (after == null) return Strings.t("l10n.editoritemactivity.b4f76c3aa");
        StringBuilder b = new StringBuilder();
        if (after.has("text")) b.append(Strings.t("l10n.editoritemactivity.3a1c08d41"));
        if (after.has("good")) b.append(Strings.t("l10n.editoritemactivity.e1d559c7f"));
        if (after.has("sev")) b.append(Strings.t("l10n.editoritemactivity.e6265a004"));
        if (after.has("ref")) b.append(Strings.t("l10n.editoritemactivity.fda4280ae"));
        if (after.has("core")) b.append(Strings.t("l10n.editoritemactivity.444518e3b"));
        if (after.has("triggers")) b.append(Strings.t("l10n.editoritemactivity.aeac7c446"));
        if (after.has("deleted")) b.append(after.optBoolean("deleted", false) ? Strings.t("l10n.editoritemactivity.c4359da21") : Strings.t("l10n.editoritemactivity.412dcdb23"));
        if (after.has("name") || after.has("sop") || after.has("rev")
                || after.has("reviewed") || after.has("approver")) b.append(Strings.t("l10n.editoritemactivity.b3dae3ba3"));
        if (b.length() == 0) return Strings.t("l10n.editoritemactivity.b4f76c3aa");
        return Strings.t("l10n.editoritemactivity.e2c205cbd") + b.toString().trim();
    }

    // ------------------------------------------------------------------ small pieces

    private String approver() {
        String who = Overlay.site(state).optString("approver", "");
        return who.length() > 0 ? who : Strings.t("l10n.editoritemactivity.2f0c8afc4");
    }

    private EditText field(String title, String value, int lines) {
        body.addView(label(title));
        EditText e = new EditText(this);
        e.setLayoutDirection(Theme.layoutDir());
        e.setText(value == null ? "" : value);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        e.setMinLines(lines);
        e.setGravity(Gravity.TOP | Gravity.RIGHT);
        int p = Ui.dp(this, 10);
        e.setPadding(p, p, p, p);
        e.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, 1));
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 5);
        lp.bottomMargin = Ui.dp(this, 10);
        body.addView(e, lp);
        return e;
    }

    private TextView label(String s) {
        TextView t = Ui.text(this, s, 11, Theme.MUTED, true);
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 10);
        t.setLayoutParams(lp);
        return t;
    }

    private View section(String title, String meta) {
        LinearLayout s = new LinearLayout(this);
        s.setOrientation(LinearLayout.VERTICAL);
        s.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 18);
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
        c.setPadding(Ui.dp(this, 11), Ui.dp(this, 9), Ui.dp(this, 11), Ui.dp(this, 9));
        c.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, 1));
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 7);
        c.setLayoutParams(lp);
        return c;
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
