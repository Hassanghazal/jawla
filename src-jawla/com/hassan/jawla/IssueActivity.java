package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import org.json.JSONObject;
import java.util.Locale;

/**
 * One quality issue: every field he listed, its status, and its history.
 *
 * The status is not a field on this form. It moves through its own control so that every move lands in
 * the history with its time and where it came from; typing a new status over the old one is exactly
 * how a log loses the fact that the problem was never actually fixed.
 */
public class IssueActivity extends Activity {

    private Issues.Issue issue;
    private String id = "";
    private LinearLayout page,body,details,history;
    private TextView expander, filled;
    private boolean expanded;
    private final LinkedHashMap<String,TextView> detailLabels=new LinkedHashMap<>();
    private final LinkedHashMap<String, EditText> f = new LinkedHashMap<String, EditText>();
    private TextView areaBtn, catBtn, dueBtn, statusChip, metaView;
    private final TextView[] sevChips = new TextView[4];

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        id = getIntent() == null ? "" : getIntent().getStringExtra("id");
        if (id == null) id = "";
        issue = id.length() == 0 ? new Issues.Issue() : Issues.get(this, id);
        if (issue == null) {
            Toast.makeText(this, Strings.t("l10n.issueactivity.dc7875ce8"), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        String title = id.length() == 0 ? Strings.t("l10n.issueactivity.e3ace24c4") : id;
        LinearLayout header=Ui.header(this, Strings.t("l10n.issueactivity.4ea1dfd81"), title, subtitle(), v->finish());
        if(!id.isEmpty()) {
            TextView menu=RecordUi.action(this,"⋮",Theme.HEAD_INK,this::menu);
            menu.setTextSize(22);menu.setContentDescription(Strings.t("record.more"));
            header.addView(menu);
        }
        page.addView(header,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(Theme.BG);
        sc.setLayoutDirection(Theme.layoutDir());
        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setLayoutDirection(Theme.layoutDir());
        int p = Ui.dp(this, 12);
        body.setPadding(p, Ui.dp(this, 12), p, Ui.dp(this, 28));
        sc.addView(body, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(sc, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        expanded=Issues.expanded(this,id);
        section(Strings.t("l10n.issueactivity.b2959a337"));
        for(String key:Issues.essentials()) editorField(key);
        LinearLayout toggle=new LinearLayout(this);
        toggle.setOrientation(LinearLayout.VERTICAL);toggle.setLayoutDirection(Theme.layoutDir());
        toggle.setPadding(Ui.dp(this,10),0,Ui.dp(this,10),Ui.dp(this,6));
        toggle.setBackground(Ui.round(this,Theme.ACCENT_SOFT,Theme.R_CARD,Theme.LINE,1));
        expander=RecordUi.action(this,Strings.t("record.extra"),Theme.INK,v->toggleDetails());
        toggle.addView(expander);
        filled=Ui.text(this,"",11,Theme.MUTED,true); toggle.addView(filled);
        LinearLayout.LayoutParams toggleLp=Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleLp.topMargin=Ui.dp(this,16);body.addView(toggle,toggleLp);
        details=new LinearLayout(this);details.setOrientation(LinearLayout.VERTICAL);details.setLayoutDirection(Theme.layoutDir());
        body.addView(details);
        LinearLayout form=body; body=details;
        for(String key:Issues.extras()) editorField(key);
        body=form;
        if(issue.active()) body.addView(saveButton());
        else {
            body.addView(Ui.text(this,Strings.t("record.inactive"),12,Theme.MUTED,false));
            body.addView(RecordUi.action(this,issue.deleted()?Strings.t("record.restore"):Strings.t("record.reopen"),Theme.ACCENT,v->restore()));
            for(EditText field:f.values()) field.setEnabled(false);
            areaBtn.setEnabled(false);catBtn.setEnabled(false);dueBtn.setEnabled(false);
            for(TextView chip:sevChips) chip.setEnabled(false);
        }
        paintDetails();

        setContentView(Ui.constrain(this, page));
    }

    private String subtitle() {
        if (id.length() == 0) return Strings.t("l10n.issueactivity.fbcb34482");
        return Strings.t("l10n.issueactivity.4e4433bf3") + QualityLogActivity.stamp(issue.at) + " · " + Issues.statusAr(issue.status);
    }

    // ---- the status and its history

    private LinearLayout statusCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        card.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
        card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
        card.setElevation(Theme.ELEV_CARD);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        row.setGravity(Gravity.CENTER_VERTICAL);

        statusChip = Ui.text(this, Issues.statusAr(issue.status), 11, 0xFFFFFFFF, true);
        statusChip.setPadding(Ui.dp(this, 9), Ui.dp(this, 4), Ui.dp(this, 9), Ui.dp(this, 4));
        statusChip.setBackground(Ui.round(this, QualityLogActivity.statusColor(issue.status), Theme.R_BADGE, 0, 0));
        row.addView(statusChip);

        TextView move = Ui.text(this, Strings.t("l10n.issueactivity.693c0b83f"), 12.5f, Theme.ACCENT, true);
        move.setGravity(Gravity.END);
        move.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickStatus(); }
        });
        if(issue.active()) row.addView(move, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(row);

        TextView note = Ui.text(this, Strings.t("l10n.issueactivity.bf8dc78b1"),
                10.5f, Theme.MUTED, false);
        LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(this, 8);
        card.addView(note, nlp);

        TextView hl = Ui.text(this, Strings.t("l10n.issueactivity.082eaf202"), 10.5f, Theme.FAINT, true);
        LinearLayout.LayoutParams hlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = Ui.dp(this, 12);
        card.addView(hl, hlp);

        for (int k = issue.log.length() - 1; k >= 0; k--) {
            org.json.JSONObject row2 = issue.log.optJSONObject(k);
            if (row2 == null) continue;
            String from = row2.optString("from", "");
            String to = row2.optString("to", "");
            long at = row2.optLong("at", 0);
            String line = RecordUi.event(this,row2,false);
            if(line.isEmpty()) line = from.length() == 0
                    ? Strings.t("l10n.issueactivity.7a48b72cd") + Issues.statusAr(to)
                    : Issues.statusAr(from) + " ← " + Issues.statusAr(to);
            TextView r = Ui.text(this, line + " · " + QualityLogActivity.stamp(at), 11, Theme.MUTED, false);
            LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = Ui.dp(this, 4);
            card.addView(r, rlp);
        }

        LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Ui.dp(this, 12);
        card.setLayoutParams(clp);
        return card;
    }

    private void pickStatus() {
        final String[] labels = new String[Issues.STATUS.length];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = Issues.statusAr(Issues.STATUS[i]) + (Issues.STATUS[i].equals(issue.status) ? Strings.t("l10n.issueactivity.3401f669a") : "");
        }
        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.issueactivity.abf61d8ce"))
                .setItems(labels, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        java.util.ArrayList<String> blocked=Issues.setStatus(IssueActivity.this, issue.id, Issues.STATUS[which]);
                        if(!blocked.isEmpty()) {
                            StringBuilder sb=new StringBuilder();
                            for(int k=0;k<blocked.size();k++){if(k>0)sb.append(" · ");sb.append(blocked.get(k));}
                            RecordUi.show(new AlertDialog.Builder(IssueActivity.this)
                                    .setTitle(Strings.t("issues.moveTitle"))
                                    .setMessage(Strings.f("issues.blocked",Issues.statusAr(Issues.STATUS[which]),sb.toString()))
                                    .setPositiveButton(Strings.t("l10n.issueactivity.e776b0209"),null));
                            return;
                        }
                        Issues.Issue saved=Issues.get(IssueActivity.this,issue.id);
                        if(saved!=null){issue.status=saved.status;issue.log=saved.log;refreshHistory();paintDetails();}
                    }
                })
                .setNegativeButton(Strings.t("l10n.issueactivity.e776b0209"), null)
                .show();
    }

    // ---- the fields

    private void editorField(String key) {
        switch(key) {
            case "title": f.put(key,field(Strings.t("l10n.issueactivity.baffa49c7"),issue.title,false)); break;
            case "area": areaBtn=picker(Strings.t("l10n.issueactivity.89b68742c"),areaLabel(),v->pickArea());break;
            case "category": catBtn=picker(Strings.t("l10n.issueactivity.59de6a8f1"),categoryLabel(),v->pickCategory());break;
            case "severity":severityRow();break;
            case "desc":f.put(key,field(Strings.t("l10n.issueactivity.a9965b94a"),issue.desc,true));break;
            case "correction":f.put(key,field(Strings.t("l10n.issueactivity.e6a7cd1ea"),issue.correction,true));break;
            case "owner":f.put(key,field(Strings.t("l10n.issueactivity.e4641409a"),issue.owner,false));break;
            case "due":dueBtn=picker(Strings.t("l10n.issueactivity.05f003132"),issue.due.length()>=10?issue.due:Strings.t("l10n.issueactivity.b8db6e489"),v->pickDue());break;
            case "line":extra(key,Strings.t("l10n.issueactivity.bbe1ca8b1"),issue.line,false);break;
            case "equipment":extra(key,Strings.t("l10n.issueactivity.da020d509"),issue.equipment,false);break;
            case "product":extra(key,Strings.t("l10n.issueactivity.e91b56f11"),issue.product,false);break;
            case "batch":extra(key,Strings.t("l10n.issueactivity.540309812"),issue.batch,false);break;
            case "containment":section(Strings.t("l10n.issueactivity.eca3daa5a"));extra(key,Strings.t("l10n.issueactivity.ed6e312bb"),issue.containment,true);break;
            case "corrective":extra(key,Strings.t("record.corrective"),issue.corrective,true);break;
            case "impact":extra(key,Strings.t("l10n.issueactivity.b66e84d04"),issue.impact,true);break;
            case "reportedBy":section(Strings.t("l10n.issueactivity.34fefd8a1"));extra(key,Strings.t("l10n.issueactivity.f4d57ddbc"),issue.reportedBy,false);break;
            case "inspection":extra(key,Strings.t("l10n.issueactivity.5a790af17"),issue.inspection,true);break;
            case "capa":extra(key,Strings.t("l10n.issueactivity.5a4baa3f5"),issue.capa,true);if(!id.isEmpty())capaBox();break;
            case "photo":
                picker(mark(Strings.t("record.photo"),!issue.photo.isEmpty()), issue.photo.isEmpty()?Strings.t("record.photo.missing"):Strings.t("record.photo.view"),v->viewPhoto()).setEnabled(!issue.photo.isEmpty());break;
            case "notes":extra(key,Strings.t("record.notes"),issue.notes,true);break;
            case "history":
                if(!id.isEmpty()) {
                    history=new LinearLayout(this);history.setOrientation(LinearLayout.VERTICAL);
                    body.addView(history);refreshHistory();
                }break;
            default:throw new IllegalArgumentException(key);
        }
    }

    private String areaLabel() {return issue.areaName.isEmpty()?Strings.t("l10n.issueactivity.c9b3aac6c"):Ui.areaName(issue.areaCode,issue.areaName);}
    private String categoryLabel() {return issue.category.isEmpty()?Strings.t("l10n.issueactivity.1b747dc50"):Issues.categoryName(this,issue.category);}
    private String mark(String label,boolean has) {return has?label+"  • "+Strings.t("record.filled"):label;}
    private boolean linked() {return !id.isEmpty() && Capa.linkedIssue(this,id)!=null;}
    private void extra(String key,String label,String current,boolean multi) {
        EditText input=field(mark(label,!current.trim().isEmpty()),current,multi);
        TextView marker=(TextView)body.getChildAt(body.getChildCount()-2);
        detailLabels.put(key,marker);f.put(key,input);
        input.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after) { }
            public void onTextChanged(CharSequence s,int start,int before,int count) {
                marker.setText(mark(label,!s.toString().trim().isEmpty()));paintDetails();
            }
            public void afterTextChanged(android.text.Editable e) { }
        });
    }

    private void paintDetails() {
        if(details==null||filled==null) return;
        details.setVisibility(expanded?View.VISIBLE:View.GONE);
        expander.setText(Strings.t("record.extra")+(expanded?"  ▴":"  ▾"));
        int n=0;
        for(String key:Issues.extras()) {
            if("history".equals(key)) {if(issue.log.length()>0)n++;}
            else if("photo".equals(key)) {if(!issue.photo.isEmpty())n++;}
            else if("capa".equals(key)) {if(linked() || !text(key).trim().isEmpty())n++;}
            else if(!text(key).trim().isEmpty()) n++;
        }
        filled.setText(n==1?Strings.t("record.extraOne"):n==2?Strings.t("record.extraTwo"):Strings.f("record.extraFilled",Ui.number(n)));
        filled.setVisibility(n==0?View.GONE:View.VISIBLE);
    }
    private void toggleDetails() {expanded=!expanded;Issues.setExpanded(this,id,expanded);paintDetails();}
    private void refreshHistory() {
        if(history==null) return;
        history.removeAllViews();
        history.addView(statusCard());
        if(issue.audit.length()==0) return;
        history.addView(Ui.text(this,Strings.t("audit.title"),10.5f,Theme.FAINT,true));
        for(int k=issue.audit.length()-1;k>=0;k--) {
            JSONObject row=issue.audit.optJSONObject(k);
            if(row==null) continue;
            history.addView(Ui.text(this,Audit.line(row)+" · "+QualityLogActivity.stamp(row.optLong("at",0)),11,Theme.MUTED,false));
        }
        if(issue.auditDropped>0)
            history.addView(Ui.text(this,Strings.f("audit.dropped",Ui.number(issue.auditDropped)),10,Theme.FAINT,false));
    }
    private void viewPhoto() {
        try { startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(Photos.uriFor(issue.photo),"image/*")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)); }
        catch(Exception e){RecordUi.notice(this,"record.photo.unavailable");}
    }

    /**
     * The link to CAPA, read from the CAPA records themselves. The issue side holds no copy of it, so a
     * CAPA edited or closed on its own screen shows up here as it now is, and a CAPA created from here
     * keeps the link when the issue is renamed.
     */
    private void capaBox() {
        TextView head = Ui.text(this, "CAPA", 10.5f, Theme.FAINT, true);
        LinearLayout.LayoutParams hlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = Ui.dp(this, 16);
        hlp.bottomMargin = Ui.dp(this, 6);
        body.addView(head, hlp);

        final Capa.Rec linked = Capa.linkedIssue(this, issue.id);
        String label = linked == null
                ? Strings.t("l10n.issueactivity.4eedf13c1")
                : linked.id + " · " + Capa.statusAr(linked.status) + Strings.t("l10n.issueactivity.8339dc1a2");
        TextView t = Ui.text(this, label, 12.5f, linked == null ? 0xFFFFFFFF : Theme.ACCENT, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12));
        t.setBackground(linked == null ? Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0)
                : Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, Theme.BORDER ? 1 : 0));
        if(issue.active() && (linked==null || linked.active())) t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent it = new Intent(IssueActivity.this, CapaEditActivity.class);
                if (linked != null) {
                    it.putExtra("id", linked.id);
                } else {
                    it.putExtra("srcType", "issue");
                    it.putExtra("srcId", issue.id);
                }
                startActivity(it);
            }
        });
        body.addView(t, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if(linked!=null&&!linked.active()) body.addView(Ui.text(this,Strings.t("record.relatedInactive"),11,Theme.MUTED,false));
        if (linked != null) {
            TextView note = Ui.text(this, Strings.t("l10n.issueactivity.380b9fc3d")
                    + Strings.t("l10n.issueactivity.cbdb98fb0"), 10, Theme.FAINT, false);
            LinearLayout.LayoutParams nlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = Ui.dp(this, 5);
            body.addView(note, nlp);
        }
    }

    private void section(String label) {
        TextView t = Ui.text(this, label, 10.5f, Theme.FAINT, true);
        LinearLayout.LayoutParams lp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 16);
        lp.bottomMargin = Ui.dp(this, 6);
        body.addView(t, lp);
    }

    private EditText field(String label, String value, boolean multi) {
        TextView l = Ui.text(this, label, 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(this, 8);
        body.addView(l, llp);

        EditText e = new EditText(this);
        e.setText(value == null ? "" : value);
        e.setTextSize(13);
        e.setTextColor(Theme.INK);
        e.setHintTextColor(Theme.FAINT);
        e.setLayoutDirection(Theme.layoutDir());
        e.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        e.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        e.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        e.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, Theme.BORDER ? 1 : 0));
        e.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
        if (multi) {
            e.setMinLines(2);
            e.setGravity(Gravity.TOP | Gravity.START);
            e.setSingleLine(false);
        } else {
            e.setSingleLine(true);
        }
        LinearLayout.LayoutParams elp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        elp.topMargin = Ui.dp(this, 3);
        body.addView(e, elp);
        return e;
    }

    private TextView picker(String label, String value, View.OnClickListener click) {
        TextView l = Ui.text(this, label, 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(this, 8);
        body.addView(l, llp);

        TextView t = Ui.text(this, value, 13, Theme.INK, false);
        t.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        t.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, Theme.BORDER ? 1 : 0));
        t.setOnClickListener(click);
        LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(this, 3);
        body.addView(t, tlp);
        return t;
    }

    private void severityRow() {
        TextView l = Ui.text(this, Strings.t("l10n.issueactivity.43db29b39"), 10.5f, Theme.MUTED, true);
        LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(this, 8);
        body.addView(l, llp);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(this, 3);
        for (int i = 0; i < Issues.SEV.length; i++) {
            final String s = Issues.SEV[i];
            TextView c = Ui.chip(this, Ui.sevAr(s), s.equals(issue.sev));
            c.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    issue.sev = s;
                    for (int k = 0; k < Issues.SEV.length; k++) {
                        Ui.chipOn(sevChips[k], Issues.SEV[k].equals(s));
                    }
                }
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) clp.rightMargin = Ui.dp(this, 4);
            if (i < Issues.SEV.length - 1) clp.leftMargin = Ui.dp(this, 4);
            row.addView(c, clp);
            sevChips[i] = c;
        }
        body.addView(row, rlp);
    }

    private void pickArea() {
        final ArrayList<Content.Area> areas = Content.areas(this);
        String[] names = new String[areas.size() + 1];
        names[0] = Strings.t("l10n.issueactivity.270661760");
        for (int i = 0; i < areas.size(); i++) names[i + 1] = Ui.areaName(areas.get(i));
        new AlertDialog.Builder(this).setTitle(Strings.t("l10n.issueactivity.89b68742c")).setItems(names, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, int which) {
                if (which == 0) {
                    issue.areaCode = "";
                    issue.areaName = "";
                    areaBtn.setText(Strings.t("l10n.issueactivity.c9b3aac6c"));
                } else {
                    Content.Area a = areas.get(which - 1);
                    issue.areaCode = a.code;
                    issue.areaName = a.name;
                    areaBtn.setText(Ui.areaName(a));
                }
            }
        }).show();
    }

    private void pickCategory() {
        final ArrayList<String[]> cats = Issues.categories(this);
        String[] names = new String[cats.size()];
        for (int i = 0; i < cats.size(); i++) names[i] = Issues.displayCategory(cats.get(i)[0], cats.get(i)[1]);
        new AlertDialog.Builder(this).setTitle(Strings.t("l10n.issueactivity.59de6a8f1")).setItems(names, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, int which) {
                issue.category = cats.get(which)[0];
                catBtn.setText(Issues.displayCategory(cats.get(which)[0], cats.get(which)[1]));
            }
        }).show();
    }

    private void pickDue() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            public void onDateSet(DatePicker v, int y, int m, int d) {
                issue.due = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
                dueBtn.setText(issue.due);
            }
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    // ---- saving, and archiving

    private LinearLayout saveButton() {
        TextView save = Ui.text(this, Strings.t("l10n.issueactivity.56ee6e0d2"), 14, 0xFFFFFFFF, true);
        save.setGravity(Gravity.CENTER);
        save.setPadding(0, Ui.dp(this, 15), 0, Ui.dp(this, 15));
        save.setBackground(Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0));
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { save(); }
        });
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams wlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.topMargin = Ui.dp(this, 20);
        wrap.addView(save, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        wrap.setLayoutParams(wlp);
        return wrap;
    }

    private void save() {
        String title = text("title");
        if (title.length() == 0) {
            Toast.makeText(this, Strings.t("l10n.issueactivity.73bb2c376"), Toast.LENGTH_LONG).show();
            f.get("title").requestFocus();
            return;
        }
        issue.title = title;
        issue.desc = text("desc");
        issue.line = text("line");
        issue.equipment = text("equipment");
        issue.product = text("product");
        issue.batch = text("batch");
        issue.containment = text("containment");
        issue.correction = text("correction");
        issue.corrective = text("corrective");
        issue.notes = text("notes");
        issue.impact = text("impact");
        issue.reportedBy = text("reportedBy");
        issue.owner = text("owner");
        issue.inspection = text("inspection");
        issue.capa = text("capa");

        if (id.length() == 0) {
            Issues.Issue made = Issues.create(this, issue);
            Issues.setExpanded(this,made.id,expanded);
            Toast.makeText(this, Strings.t("l10n.issueactivity.fc8e71840") + made.id, Toast.LENGTH_SHORT).show();
        } else {
            Issues.update(this, issue);
            Toast.makeText(this, Strings.t("l10n.issueactivity.30fca362b"), Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private String text(String key) {
        EditText e = f.get(key);
        return e == null || e.getText() == null ? "" : e.getText().toString().trim();
    }

    private void restore() {
        boolean ok=issue.deleted()?Issues.restore(this,id):Issues.unarchive(this,id);
        if(ok) {RecordUi.notice(this,issue.deleted()?"record.restoreDone":"record.reopenDone");recreate();}
    }

    private void menu(View view) {
        android.widget.PopupMenu m=new android.widget.PopupMenu(this,view);
        if(!issue.active()) m.getMenu().add(0,1,0,Strings.t(issue.deleted()?"record.restore":"record.reopen"));
        if(issue.active()) {
            m.getMenu().add(0,2,0,Strings.t("record.move"));
            m.getMenu().add(0,3,0,Strings.t("l10n.issueactivity.b42d1d08a"));
        }
        if(!issue.deleted()) m.getMenu().add(0,4,0,Strings.t("record.delete"));
        m.setOnMenuItemClickListener(it->{
            if(it.getItemId()==1) restore();
            if(it.getItemId()==2) relocate();
            if(it.getItemId()==3) archive();
            if(it.getItemId()==4) RecordUi.delete(this,id,issue.title,()->{
                if(Issues.delete(this,id)){RecordUi.notice(this,"record.deleteDone");finish();}
            });
            return true;
        });m.show();
    }

    private void archive() {
        RecordUi.show(new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.issueactivity.bdc133905")+issue.id+Strings.t("l10n.issueactivity.d14862b0b"))
                .setMessage(Strings.t("l10n.issueactivity.549eb1b31"))
                .setNegativeButton(Strings.t("l10n.issueactivity.e776b0209"),null)
                .setPositiveButton(Strings.t("l10n.issueactivity.b42d1d08a"),(d,w)->{Issues.archive(this,id);finish();}));
    }

    private android.widget.Spinner choose(LinearLayout target,String label,ArrayList<String> values,int selected) {
        target.addView(Ui.text(this,label,12,Theme.MUTED,true));
        android.widget.Spinner spinner=new android.widget.Spinner(this);
        android.widget.ArrayAdapter<String> options=new android.widget.ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values);
        spinner.setAdapter(options);spinner.setSelection(selected);spinner.setContentDescription(label);target.addView(spinner);return spinner;
    }

    private EditText typed(LinearLayout target,String label,String text) {
        target.addView(Ui.text(this,label,12,Theme.MUTED,true));
        EditText field=new EditText(this);field.setText(text);field.setSingleLine(true);
        field.setLayoutDirection(Theme.layoutDir());field.setTextAlignment(Ui.headerAnchor());target.addView(field);return field;
    }

    private void relocate() {
        Issues.Issue saved=Issues.get(this,id);
        if(saved==null||!saved.active()) return;
        ScrollView sc=new ScrollView(this);
        LinearLayout shell=new LinearLayout(this);shell.setOrientation(LinearLayout.VERTICAL);shell.setLayoutDirection(Theme.layoutDir());
        int pad=Ui.dp(this,18);shell.setPadding(pad,0,pad,0);sc.addView(shell);
        ArrayList<Content.Area> areas=Content.areas(this);
        ArrayList<String> keys=new ArrayList<>(), names=new ArrayList<>(), labels=new ArrayList<>();
        keys.add("");names.add("");labels.add(Strings.t("record.notSet"));
        for(Content.Area a:areas) if(a.error==null) {keys.add(a.code);names.add(a.name);labels.add(Ui.areaName(a));}
        if(!keys.contains(saved.areaCode)) {keys.add(saved.areaCode);names.add(saved.areaName);labels.add(saved.areaName);}
        android.widget.Spinner area=choose(shell,Strings.t("l10n.issueactivity.89b68742c"),labels,keys.indexOf(saved.areaCode));
        ArrayList<String> cats=new ArrayList<>(), catLabels=new ArrayList<>();
        cats.add("");catLabels.add(Strings.t("record.notSet"));
        for(String[] c:Issues.categories(this)){cats.add(c[0]);catLabels.add(Issues.displayCategory(c[0],c[1]));}
        if(!cats.contains(saved.category)){cats.add(saved.category);catLabels.add(saved.category);}
        android.widget.Spinner cat=choose(shell,Strings.t("l10n.issueactivity.59de6a8f1"),catLabels,cats.indexOf(saved.category));
        EditText line=typed(shell,Strings.t("l10n.issueactivity.bbe1ca8b1"),saved.line);
        EditText equip=typed(shell,Strings.t("l10n.issueactivity.da020d509"),saved.equipment);
        RecordUi.show(new AlertDialog.Builder(this).setTitle(Strings.f("record.moveTitle",id)).setMessage(Strings.t("record.moveNote")).setView(sc)
                .setNegativeButton(Strings.t("settings.cancel"),null).setPositiveButton(Strings.t("record.move"),(d,w)->{
                    int a=area.getSelectedItemPosition(),b=cat.getSelectedItemPosition();
                    if(a<0||b<0)return;
                    String l=line.getText().toString().trim(),e=equip.getText().toString().trim();
                    if(!Issues.relocate(this,id,keys.get(a),names.get(a),cats.get(b),l,e)){RecordUi.notice(this,"record.noChanges");return;}
                    issue.areaCode=keys.get(a);issue.areaName=names.get(a);issue.category=cats.get(b);
                    areaBtn.setText(areaLabel());catBtn.setText(categoryLabel());
                    f.get("line").setText(l);f.get("equipment").setText(e);
                    Issues.Issue changed=Issues.get(this,id);if(changed!=null)issue.log=changed.log;
                    refreshHistory();paintDetails();RecordUi.notice(this,"record.moveSaved");
                }));
    }
}
