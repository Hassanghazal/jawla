package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class AreaActivity extends Activity {

    private static final int MODE_BRIEF = 0;
    private static final int MODE_LIST = 1;

    private State state;
    private Content.Area area;
    private ArrayList<Content.Item> shown = new ArrayList<Content.Item>();
    /** What he typed in the filter panel; empty means the whole list. */
    private String query = "";
    /** What the list draws: a Model.Section header, or a Content.Item under it. */
    private ArrayList<Object> rows = new ArrayList<Object>();
    private LinearLayout tourBar, triggerRow;
    private TextView modeQuick, modeFull, ordDefault, ordCrit, triggerHint, hiddenLine, optionsChip,
            coreChip, critChip;
    private int tourMode = Model.MODE_FULL, order = Model.ORDER_DEFAULT;
    /** The item auto-advance already moved him off, so coming back to it never moves him twice. */
    private String advancedFor = "";
    private Adapter adapter;
    private TextView headMeta, cBrief, cList;
    private LinearLayout filterBar, footer, jumpBar, undoBar;
    private final android.os.Handler undoHandler = new android.os.Handler();
    private TextView jumpNext, jumpCrit, jumpBack;
    private LinearLayout fAll, fCore, fSev, fRest, fFind, fFollow;
    private ScrollView briefBox;
    private ListView listView;
    private FrameLayout content;
    private int filter = 0;
    private int mode = MODE_BRIEF;
    private boolean locked;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);
        state = new State(this);
        String code = getIntent().getStringExtra("code");
        area = Site.byCode(Site.apply(Content.areas(this), state), code);
        state.setLastArea(code);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        // ---- header ----
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setLayoutDirection(Theme.layoutDir());
        int hp = Ui.dp(this, 10);
        header.setPadding(hp, Ui.dp(this, Theme.BAR_TOP), hp, Ui.dp(this, Theme.BAR_BOT));
        header.setBackgroundColor(Theme.HEAD);

        // the name and its numbers on one line: the name never becomes a headline that eats the screen,
        // and a long name is cut with an ellipsis rather than wrapped over three lines
        // ---- the app bar: Arabic name as the title, English as secondary, the code, the menu, progress ----
        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setLayoutDirection(Theme.layoutDir());
        nameRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = Ui.text(this, "‹", 22, Theme.HEAD_INK, true);
        back.setGravity(Gravity.CENTER);
        back.setMinWidth(Ui.dp(this, Theme.TOUCH));
        back.setMinHeight(Ui.dp(this, Theme.TOUCH));
        back.setContentDescription(Strings.t("l10n.areaactivity.5034ed668"));
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        LinearLayout.LayoutParams blp2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, Theme.TOUCH));
        blp2.leftMargin = Ui.dp(this, 2);
        nameRow.addView(back, blp2);

        TextView h = Ui.text(this, area == null ? Strings.t("l10n.areaactivity.482d0a583") : (Strings.en() ? Ui.areaName(area) : Model.shortAreaName(area.name)),
                Theme.T_NAME, Theme.HEAD_INK, true);
        h.setSingleLine(true);
        h.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        hlp.topMargin = Ui.dp(this, 2);
        nameRow.addView(h, hlp);

        if (area != null) {
            TextView codeChip = Ui.text(this, area.code, 9.5f, Theme.HEAD_INK, true);
            codeChip.setPadding(Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 2));
            codeChip.setBackground(Ui.round(this, 0, Theme.R_BADGE, Theme.HEAD_LINE, 1));
            LinearLayout.LayoutParams cclp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cclp.leftMargin = Ui.dp(this, 6);
            cclp.topMargin = Ui.dp(this, 2);
            nameRow.addView(codeChip, cclp);
        }
        TextView more = Ui.text(this, "⋮", 18, Theme.HEAD_INK, true);
        more.setGravity(Gravity.CENTER);
        more.setMinWidth(Ui.dp(this, Theme.TOUCH));
        more.setMinHeight(Ui.dp(this, Theme.TOUCH));
        more.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { openOptions(); }
        });
        nameRow.addView(more);
        header.addView(nameRow);

        // English secondary text: only where the content carries it, never invented
        String english = area == null || area.nameEn == null ? "" : area.nameEn.trim();
        if (english.length() > 0) {
            TextView en = Ui.text(this, english, 10.5f, Theme.HEAD_SUB, false);
            en.setSingleLine(true);
            en.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams enlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            enlp.topMargin = Ui.dp(this, 1);
            header.addView(en, enlp);
        }

        // the compact progress: one thin bar and the two numbers that matter, nothing else up here
        LinearLayout progRow = new LinearLayout(this);
        progRow.setOrientation(LinearLayout.HORIZONTAL);
        progRow.setLayoutDirection(Theme.layoutDir());
        progRow.setGravity(Gravity.CENTER_VERTICAL);
        headMeta = Ui.text(this, "", 10.5f, Theme.HEAD_SUB, false);
        headMeta.setSingleLine(true);
        progRow.addView(headMeta, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        header.addView(progRow);
        if (Scope.active(state.focus())) {
            int inside = Scope.count(state.focus(), area);
            TextView scopeNote = Ui.text(this, Strings.f("focus.banner", Ui.number(inside), Ui.number(1)),
                    10.5f, Theme.HEAD_SUB, false);
            LinearLayout.LayoutParams snlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            snlp.topMargin = Ui.dp(this, 4);
            header.addView(scopeNote, snlp);
        }
        page.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // ---- mode tabs ----
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setLayoutDirection(Theme.layoutDir());
        tabs.setBackgroundColor(Theme.CARD);
        cBrief = Ui.segment(this, Strings.t("l10n.areaactivity.e19a36875"), true);
        cList = Ui.segment(this, Strings.t("l10n.areaactivity.94cb2ab28"), false);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tabs.addView(cBrief, tp);
        tabs.addView(cList, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        page.addView(tabs, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        cBrief.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { setMode(MODE_BRIEF); }
        });
        cList.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { setMode(MODE_LIST); }
        });

        // ---- the tour bar: how this area is walked, and what is true today ----
        tourBar = new LinearLayout(this);
        tourBar.setOrientation(LinearLayout.VERTICAL);
        tourBar.setLayoutDirection(Theme.layoutDir());
        tourBar.setBackgroundColor(Theme.BG);
        tourBar.setPadding(Ui.dp(this, 8), Ui.dp(this, Theme.CHIP_PAD_Y), Ui.dp(this, 8), Ui.dp(this, 2));

        LinearLayout modeRow = new LinearLayout(this);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        modeRow.setLayoutDirection(Theme.layoutDir());
        modeQuick = tourChip();
        modeFull = tourChip();
        LinearLayout.LayoutParams tmlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tmlp.leftMargin = Ui.dp(this, 3);
        tmlp.rightMargin = Ui.dp(this, 3);
        modeRow.addView(modeQuick, tmlp);
        modeRow.addView(modeFull, tmlp);
        // core/all and the critical filter, then one panel for search and everything advanced
        coreChip = tourChip();
        coreChip.setText(Strings.t("l10n.areaactivity.10e883d69"));
        coreChip.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                filter = filter == 1 ? 0 : 1;
                apply();
            }
        });
        LinearLayout.LayoutParams cclp2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cclp2.leftMargin = Ui.dp(this, 3);
        modeRow.addView(coreChip, cclp2);

        critChip = tourChip();
        critChip.setText(Strings.t("l10n.areaactivity.578fc664c"));
        critChip.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                filter = filter == 2 ? 0 : 2;
                apply();
            }
        });
        modeRow.addView(critChip, cclp2);

        optionsChip = tourChip();
        optionsChip.setText(Strings.t("l10n.areaactivity.6a545461f"));
        optionsChip.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { openOptions(); }
        });
        modeRow.addView(optionsChip, cclp2);
        modeQuick.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { setTourMode(Model.MODE_QUICK); }
        });
        modeFull.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { setTourMode(Model.MODE_FULL); }
        });
        tourBar.addView(modeRow);

        LinearLayout ordRow = new LinearLayout(this);
        ordRow.setOrientation(LinearLayout.HORIZONTAL);
        ordRow.setLayoutDirection(Theme.layoutDir());
        ordDefault = tourChip();
        ordCrit = tourChip();
        ordRow.addView(ordDefault, tmlp);
        ordRow.addView(ordCrit, tmlp);
        LinearLayout.LayoutParams orlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        orlp.topMargin = Ui.dp(this, 5);
        tourBar.addView(ordRow, orlp);
        ordRow.setVisibility(View.GONE);   // reached from «خيارات» now, still one tap away
        ordDefault.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { setTourOrder(Model.ORDER_DEFAULT); }
        });
        ordCrit.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { setTourOrder(Model.ORDER_CRIT_FIRST); }
        });

        triggerRow = new LinearLayout(this);
        triggerRow.setOrientation(LinearLayout.HORIZONTAL);
        triggerRow.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams trlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trlp.topMargin = Ui.dp(this, 5);
        tourBar.addView(triggerRow, trlp);

        triggerHint = Ui.text(this, "", 10f, Theme.MUTED, false);
        LinearLayout.LayoutParams thlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        thlp.topMargin = Ui.dp(this, 5);
        tourBar.addView(triggerHint, thlp);

        hiddenLine = Ui.text(this, "", 10f, Theme.OBS, true);
        LinearLayout.LayoutParams hdlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hdlp.topMargin = Ui.dp(this, 3);
        tourBar.addView(hiddenLine, hdlp);
        page.addView(tourBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // ---- filter bar (list mode only) ----
        filterBar = new LinearLayout(this);
        filterBar.setOrientation(LinearLayout.HORIZONTAL);
        filterBar.setLayoutDirection(Theme.layoutDir());
        filterBar.setBackgroundColor(Theme.CARD);
        filterBar.setVisibility(View.GONE);
        fAll = filterCell(Strings.t("l10n.areaactivity.11fdef2dc"), Strings.t("l10n.areaactivity.23f810bed"), true);
        fCore = filterCell(Strings.t("l10n.areaactivity.10e883d69"), Strings.t("l10n.areaactivity.23f810bed"), false);
        fSev = filterCell(Strings.t("l10n.areaactivity.6d79bb02b"), Strings.t("l10n.areaactivity.23f810bed"), false);
        fRest = filterCell(Strings.t("l10n.areaactivity.80ae1d08f"), Strings.t("l10n.areaactivity.23f810bed"), false);
        fFind = filterCell(Strings.t("l10n.areaactivity.480656340"), Strings.t("l10n.areaactivity.23f810bed"), false);
        fFollow = filterCell(Strings.t("l10n.areaactivity.b1f6bc266"), Strings.t("l10n.areaactivity.23f810bed"), false);
        LinearLayout[] cells = {fAll, fCore, fSev, fRest, fFind, fFollow};
        for (int i = 0; i < cells.length; i++) {
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            filterBar.addView(cells[i], clp);
            if (i < cells.length - 1) {
                View div = new View(this);
                div.setBackgroundColor(Theme.LINE);
                filterBar.addView(div, new LinearLayout.LayoutParams(Ui.dp(this, 1),
                        ViewGroup.LayoutParams.MATCH_PARENT));
            }
        }
        page.addView(filterBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        fAll.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { filter = 0; apply(); }
        });
        fCore.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { filter = 1; apply(); }
        });
        fSev.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { filter = 2; apply(); }
        });
        fRest.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { filter = 3; apply(); }
        });
        fFind.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { filter = 4; apply(); }
        });
        fFollow.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { filter = 5; apply(); }
        });

        // ---- the undo strip: hidden until a swipe happens, one second to take it back ----
        undoBar = new LinearLayout(this);
        undoBar.setOrientation(LinearLayout.VERTICAL);
        undoBar.setLayoutDirection(Theme.layoutDir());
        undoBar.setPadding(Ui.dp(this, 10), Ui.dp(this, 0), Ui.dp(this, 10), Ui.dp(this, 6));
        undoBar.setVisibility(View.GONE);
        page.addView(undoBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // ---- the field bar: jump to the next open item without scrolling the list ----
        jumpBar = new LinearLayout(this);
        jumpBar.setOrientation(LinearLayout.HORIZONTAL);
        jumpBar.setLayoutDirection(Theme.layoutDir());
        jumpBar.setPadding(Ui.dp(this, 8), Ui.dp(this, Theme.JUMP_PAD_Y), Ui.dp(this, 8), Ui.dp(this, Theme.JUMP_PAD_Y));
        jumpBar.setBackgroundColor(Theme.BG);
        jumpNext = jumpButton();
        jumpCrit = jumpButton();
        jumpBack = jumpButton();
        LinearLayout.LayoutParams jlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        jlp.leftMargin = Ui.dp(this, 2);
        jlp.rightMargin = Ui.dp(this, 2);
        jumpBar.addView(jumpNext, jlp);
        jumpBar.addView(jumpCrit, jlp);
        jumpBar.addView(jumpBack, jlp);
        content = new FrameLayout(this);
        page.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        briefBox = new ScrollView(this);
        briefBox.setBackgroundColor(Theme.BG);
        briefBox.setLayoutDirection(Theme.layoutDir());
        content.addView(briefBox, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        listView = new ListView(this);
        listView.setDivider(null);
        listView.setDividerHeight(0);
        listView.setPadding(Ui.dp(this, 10), Ui.dp(this, Theme.LIST_PAD_Y), Ui.dp(this, 10), Ui.dp(this, 24));
        listView.setClipToPadding(false);
        listView.setBackgroundColor(Theme.BG);
        listView.setVisibility(View.GONE);

        footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setLayoutDirection(Theme.layoutDir());
        footer.setPadding(Ui.dp(this, 2), Ui.dp(this, 14), Ui.dp(this, 2), Ui.dp(this, 8));
        listView.addFooterView(footer, null, false);

        adapter = new Adapter();
        listView.setAdapter(adapter);

        // The card is the control: drag it right for سليم, left for a finding. The listener watches
        // the list's touch stream without consuming it, so a drag that is more vertical than
        // horizontal still scrolls the list and marks nothing.
        final int slop = Ui.dp(this, 24);
        final int commit = Ui.dp(this, 96);
        listView.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY;
            int pos = -1;
            View card;
            FrameLayout ground;
            boolean horizontal, decided;
            TextView hint;

            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = e.getX();
                        downY = e.getY();
                        decided = false;
                        horizontal = false;
                        pos = listView.pointToPosition((int) e.getX(), (int) e.getY());
                        card = pos < 0 ? null : listView.getChildAt(pos - listView.getFirstVisiblePosition());
                        ground = null;
                        if (card != null && card.getParent() instanceof FrameLayout
                                && "ground".equals(((FrameLayout) card.getParent()).getTag())) {
                            ground = (FrameLayout) card.getParent();
                        }
                        return false;
                    case MotionEvent.ACTION_MOVE: {
                        if (card == null || locked) return false;
                        float dx = e.getX() - downX;
                        float dy = e.getY() - downY;
                        if (!decided) {
                            if (Math.abs(dx) < slop && Math.abs(dy) < slop) return false;
                            // the first decision is the only one: more vertical means the list scrolls
                            decided = true;
                            horizontal = Math.abs(dx) > Math.abs(dy) * 1.2f;
                            if (horizontal) {
                                listView.requestDisallowInterceptTouchEvent(true);
                                if (ground != null) {
                                    ground.setBackgroundColor(dx > 0 ? Theme.OK : Theme.CRIT);
                                    hint = dragHint(ground, dx > 0);
                                }
                            }
                        }
                        if (!horizontal) return false;
                        card.setTranslationX(dx);
                        // the word only once the revealed ground can hold it whole; the icon always
                        if (hint != null) {
                            boolean wide = Math.abs(dx) >= Ui.dp(AreaActivity.this, 104);
                            hint.setText(wide ? (dx > 0 ? Strings.t("l10n.areaactivity.cd6f8df31") : Strings.t("l10n.areaactivity.421f80e52")) : (dx > 0 ? "✓" : "⚠"));
                        }
                        return false;
                    }
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL: {
                        if (card == null || !horizontal) { decided = false; return false; }
                        float dx = e.getX() - downX;
                        final Object row = listView.getItemAtPosition(pos);
                        listView.requestDisallowInterceptTouchEvent(false);
                        card.animate().translationX(0f).setDuration(120).start();
                        removeDragHint(ground);
                        if (ground != null) ground.setBackgroundColor(0x00000000);
                        horizontal = false;
                        decided = false;
                        if (Math.abs(dx) < commit || !(row instanceof Content.Item)) return false;
                        final Content.Item item = (Content.Item) row;
                        final String code = area.code;
                        if (locked) return false;
                        // the undo record: what it was before, so تراجع can put it back
                        final String wasSev = state.findingSev(code, item.id);
                        final boolean wasOk = state.isOk(code, item.id);
                        final String wasNa = state.naReason(code, item.id);
                        if (dx > 0) {
                            state.clearFinding(code, item.id);
                            state.setOk(code, item.id, true);
                        } else {
                            state.setOk(code, item.id, false);
                            state.setFinding(code, item.id, state.findingSev(code, item.id) != null
                                    ? state.findingSev(code, item.id) : item.sev, "");
                        }
                        apply();
                        showUndo(code, item.id, wasSev, wasOk, wasNa, dx > 0 ? Strings.t("l10n.areaactivity.c6820967d") : Strings.t("l10n.areaactivity.8fca520bb"));
                        return false;
                    }
                }
                return false;
            }
        });

        content.addView(listView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // the jump row sits below the list, in reach of a thumb, instead of above it
        page.addView(jumpBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(Ui.constrain(this, page));

        if (area != null && area.error != null) headMeta.setText(area.error);
        buildBrief();
        setMode(MODE_BRIEF);
        apply();
    }

    /**
     * One sheet for the order and the six filters, so neither takes a row above the list. Every count
     * is still on screen, in the same numbers the filter bar used to print.
     */
    private void openOptions() {
        if (area == null) return;
        final String[] filterNames = {Strings.t("l10n.areaactivity.11fdef2dc"), Strings.t("l10n.areaactivity.10e883d69"), Strings.t("l10n.areaactivity.6d79bb02b"), Strings.t("l10n.areaactivity.80ae1d08f"), Strings.t("l10n.areaactivity.480656340"), Strings.t("l10n.areaactivity.b1f6bc266")};
        LinearLayout[] cells = {fAll, fCore, fSev, fRest, fFind, fFollow};
        String[] counts = new String[cells.length];
        for (int i = 0; i < cells.length; i++) {
            String label = Strings.t("l10n.areaactivity.23f810bed");
            LinearLayout cell = cells[i];
            if (cell != null) {
                for (int k = 0; k < cell.getChildCount(); k++) {
                    View v = cell.getChildAt(k);
                    if (v instanceof TextView) {
                        CharSequence tx = ((TextView) v).getText();
                        if (tx != null && tx.length() > 0 && Character.isDigit(tx.charAt(0))) label = tx.toString();
                    }
                }
            }
            counts[i] = label;
        }

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(Theme.layoutDir());
        int p = Ui.dp(this, 14);
        box.setPadding(p, Ui.dp(this, 6), p, Ui.dp(this, 6));

        // search, in the panel where the spec puts it
        final android.widget.EditText find = new android.widget.EditText(this);
        find.setLayoutDirection(Theme.layoutDir());
        find.setTextDirection(Theme.textDir());
        find.setHint(Strings.t("l10n.areaactivity.76f216cca"));
        find.setTextSize(12.5f);
        find.setSingleLine(true);
        find.setText(query);
        find.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        find.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        box.addView(find);

        final ArrayList<TextView> chips = new ArrayList<TextView>();
        String[] orderNames = {Strings.t("l10n.areaactivity.067aa2b49"), Strings.t("l10n.areaactivity.20475badb")};
        for (int i = 0; i < 2; i++) {
            final int which = i == 0 ? Model.ORDER_DEFAULT : Model.ORDER_CRIT_FIRST;
            TextView c = Ui.chip(this, Strings.t("l10n.areaactivity.b1352bd03") + orderNames[i], order == which);
            c.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    order = which;
                    state.setOrder(area.code, which);
                    apply();
                    for (int k = 0; k < chips.size(); k++) Ui.chipOn(chips.get(k), k < 2 ? (order == (k == 0 ? Model.ORDER_DEFAULT : Model.ORDER_CRIT_FIRST)) : (filter == k - 2));
                }
            });
            chips.add(c);
        }
        for (int i = 0; i < filterNames.length; i++) {
            final int which = i;
            TextView c = Ui.chip(this, filterNames[i] + " " + counts[i], filter == i);
            c.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    filter = which;
                    apply();
                    for (int k = 0; k < chips.size(); k++) Ui.chipOn(chips.get(k), k < 2 ? (order == (k == 0 ? Model.ORDER_DEFAULT : Model.ORDER_CRIT_FIRST)) : (filter == k - 2));
                }
            });
            chips.add(c);
        }
        for (TextView c : chips) {
            LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.topMargin = Ui.dp(this, 6);
            box.addView(c, clp);
        }

        // the contextual conditions, in their own section: only when this area has any
        if (Model.withTriggers(area) > 0) {
            TextView head = Ui.text(this, Strings.t("l10n.areaactivity.2df8a6a69") + Ui.number(Model.hiddenByTrigger(area, state, tourMode)) + Strings.t("l10n.areaactivity.cd6eae415"),
                    11, Theme.MUTED, true);
            LinearLayout.LayoutParams hlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hlp.topMargin = Ui.dp(this, 14);
            box.addView(head, hlp);
            for (final String key : Model.TRIGGER_KEYS) {
                final TextView c = Ui.chip(this, Model.triggerName(key), state.trigger(area.code, key));
                c.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        state.setTrigger(area.code, key, !state.trigger(area.code, key));
                        Ui.chipOn(c, state.trigger(area.code, key));
                        apply();
                    }
                });
                LinearLayout.LayoutParams clp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.topMargin = Ui.dp(this, 6);
                box.addView(c, clp);
            }
        }

        final android.app.AlertDialog dlg = new android.app.AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.areaactivity.98286bc24"))
                .setView(box)
                .setPositiveButton(Strings.t("l10n.areaactivity.11a3826e6"), new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface d, int w) {
                        query = find.getText().toString().trim();
                        apply();
                    }
                })
                .setNegativeButton(Strings.t("l10n.areaactivity.2d8ed6101"), new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface d, int w) {
                        query = "";
                        apply();
                    }
                })
                .create();
        dlg.show();
    }

    /**
     * The mark, drawn inside the revealed ground so it can only appear where the ground is, on the
     * card's own centre line in both directions and on every row of the list.
     */
    private TextView dragHint(FrameLayout ground, boolean right) {
        TextView t = Ui.text(this, right ? "✓" : "⚠", 13, 0xFFFFFFFF, true);
        t.setGravity(Gravity.CENTER);
        // the ground is uncovered on the side the card moved away from, so the mark sits on that edge;
        // LTR on the right drag keeps the icon on the outer side of the word
        t.setLayoutDirection(right ? View.LAYOUT_DIRECTION_LTR : Theme.layoutDir());
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = (right ? Gravity.END : Gravity.RIGHT) | Gravity.CENTER_VERTICAL;
        lp.leftMargin = Ui.dp(this, 12);
        lp.rightMargin = Ui.dp(this, 12);
        t.setTag("dragHint");
        // behind the card: the moving card is what hides the part of the ground still covered
        ground.addView(t, 0, lp);
        return t;
    }

    private void removeDragHint(FrameLayout ground) {
        if (ground == null) return;
        for (int i = ground.getChildCount() - 1; i >= 0; i--) {
            View c = ground.getChildAt(i);
            if ("dragHint".equals(c.getTag())) ground.removeViewAt(i);
        }
    }

    /** One second to take it back: a slipped thumb must not be able to corrupt the record. */
    private void showUndo(final String code, final String id, final String wasSev,
                          final boolean wasOk, final String wasNa, String what) {
        if (undoBar == null) return;
        undoBar.removeAllViews();
        undoBar.setVisibility(View.VISIBLE);
        TextView t = Ui.text(this, Strings.t("l10n.areaactivity.4989b2b9e") + what + Strings.t("l10n.areaactivity.43dd94235"), 12, 0xFFFFFFFF, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        t.setBackground(Ui.round(this, Theme.INK, Theme.R_BTN, 0, 0));
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                state.setOk(code, id, wasOk);
                if (wasSev == null) state.clearFinding(code, id);
                else state.setFinding(code, id, wasSev, state.findingNote(code, id));
                if (wasNa == null) state.clearNa(code, id);
                undoBar.setVisibility(View.GONE);
                apply();
            }
        });
        undoBar.addView(t, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        undoHandler.removeCallbacksAndMessages(null);
        undoHandler.postDelayed(new android.os.Handler.Callback() {
            public boolean handleMessage(android.os.Message m) {
                undoBar.setVisibility(View.GONE);
                return true;
            }
        } == null ? null : new Runnable() {
            public void run() { undoBar.setVisibility(View.GONE); }
        }, 1400);
    }

    /**
     * A status control's pill: drawn 32dp tall inside the view's 48dp touch height, so the control
     * reads smaller without ever shrinking the target a thumb has to hit.
     */
    private android.graphics.drawable.Drawable pill(int fill, int stroke) {
        android.graphics.drawable.Drawable d = Ui.round(this, fill, Theme.R_BTN, stroke, stroke == 0 ? 0 : 1);
        int inset = Ui.dp(this, 8);
        return new android.graphics.drawable.InsetDrawable(d, 0, inset, 0, inset);
    }

    /** N/A from the list, with the same rule as the finding screen: it is not recorded without a reason. */
    private void askNa(final String code, final String id) {
        if (state.naReason(code, id) != null) {
            state.clearNa(code, id);
            apply();
            return;
        }
        final android.widget.EditText in = new android.widget.EditText(this);
        in.setLayoutDirection(Theme.layoutDir());
        in.setTextDirection(Theme.textDir());
        in.setHint(Strings.t("l10n.areaactivity.78f15f430"));
        in.setMinLines(2);
        int p = Ui.dp(this, 10);
        in.setPadding(p, p, p, p);
        new android.app.AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.areaactivity.7ad7133b5"))
                .setMessage(Strings.t("l10n.areaactivity.c93d7f340"))
                .setView(in)
                .setPositiveButton(Strings.t("l10n.areaactivity.56ee6e0d2"), new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface d, int w) {
                        if (!state.setNa(code, id, in.getText().toString())) {
                            Toast.makeText(AreaActivity.this, Strings.t("l10n.areaactivity.4440d58c8"), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        apply();
                    }
                })
                .setNegativeButton(Strings.t("l10n.areaactivity.e776b0209"), null)
                .show();
    }

    private TextView tourChip() {
        TextView t = Ui.text(this, "", 11.5f, Theme.INK, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Ui.dp(this, 6), Ui.dp(this, 9), Ui.dp(this, 6), Ui.dp(this, 9));
        t.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        return t;
    }

    private void setTourMode(int m) {
        if (area == null) return;
        state.setMode(area.code, m);
        tourMode = m;
        apply();
    }

    private void setTourOrder(int o) {
        if (area == null) return;
        state.setOrder(area.code, o);
        order = o;
        apply();
    }

    /**
     * The tour bar: which mode, which order, and which conditions are true today. The trigger row
     * only appears when this area actually has an item tied to a condition, so it is never a dead row.
     */
    private void paintTour() {
        if (tourBar == null) return;
        if (area == null || area.error != null) {
            tourBar.setVisibility(View.GONE);
            return;
        }
        tourBar.setVisibility(View.VISIBLE);
        int quick = Model.tourList(area, state, Model.MODE_QUICK, filter, order).size();
        int full = Model.tourList(area, state, Model.MODE_FULL, filter, order).size();
        modeQuick.setText(Strings.t("l10n.areaactivity.a8e5abcc4") + Ui.number(quick) + Strings.t("l10n.areaactivity.6b8731603"));
        modeFull.setText(Strings.t("l10n.areaactivity.d72850d28") + Ui.number(full));
        chipOn(modeQuick, tourMode == Model.MODE_QUICK, Theme.ACCENT);
        chipOn(modeFull, tourMode == Model.MODE_FULL, Theme.ACCENT);
        ordDefault.setText(Strings.t("l10n.areaactivity.067aa2b49"));
        ordCrit.setText(Strings.t("l10n.areaactivity.20475badb"));
        chipOn(ordDefault, order == Model.ORDER_DEFAULT, Theme.CRIT);
        chipOn(ordCrit, order == Model.ORDER_CRIT_FIRST, Theme.CRIT);

        triggerRow.removeAllViews();
        boolean live = Model.withTriggers(area) > 0;
        triggerRow.setVisibility(View.GONE);   // the chips are in the filter panel now
        if (!live) {
            triggerHint.setVisibility(View.VISIBLE);
            triggerHint.setText(Strings.t("l10n.areaactivity.7cc1146b6"));
        } else {
            triggerHint.setVisibility(View.GONE);
            for (final String key : Model.TRIGGER_KEYS) {
                final TextView t = tourChip();
                t.setText(Model.triggerName(key));
                chipOn(t, state.trigger(area.code, key), Theme.OBS);
                t.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        state.setTrigger(area.code, key, !state.trigger(area.code, key));
                        apply();
                    }
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.leftMargin = Ui.dp(this, 3);
                lp.rightMargin = Ui.dp(this, 3);
                triggerRow.addView(t, lp);
            }
        }
        int hidden = Model.hiddenByTrigger(area, state, tourMode);
        hiddenLine.setVisibility(hidden > 0 ? View.VISIBLE : View.GONE);
        hiddenLine.setText(Ui.number(hidden) + Strings.t("l10n.areaactivity.4b0e3a6b2"));
    }

    private void chipOn(TextView t, boolean on, int accent) {
        t.setTextColor(on ? 0xFFFFFFFF : Theme.INK);
        t.setBackground(Ui.round(this, on ? accent : Theme.CARD, Theme.R_BTN, on ? 0 : Theme.LINE, on ? 0 : 1));
    }

    /** After a mark, walk to the next open item when the tour is set to do that. */
    private void maybeAdvance(String fromId) {
        if (area == null || !state.autoAdvanceOn(area.code)) return;
        String next = Model.nextOpenId(area, state, shown, fromId, false);
        advancedFor = fromId;
        if (next != null && !next.equals(fromId)) openFinding(area.code, next);
    }

    private TextView jumpButton() {
        TextView t = Ui.text(this, "", 11.5f, Theme.INK, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Ui.dp(this, 6), Ui.dp(this, 10), Ui.dp(this, 6), Ui.dp(this, 10));
        t.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN, Theme.LINE, 1));
        return t;
    }

    /**
     * The two jumps and the way back. «البند اللي بعده» walks the list the filter is showing, so a
     * jump can never land on an item the filter hides, and it starts after the last item he opened.
     */
    private void paintJump() {
        if (jumpBar == null) return;
        if (area == null || area.error != null || locked) {
            jumpBar.setVisibility(View.GONE);
            return;
        }
        jumpBar.setVisibility(View.VISIBLE);
        final String last = state.lastItem(area.code);
        final String next = Model.nextOpenId(area, state, shown, last, false);
        final String nextCrit = Model.nextOpenId(area, state, shown, last, true);
        int open = Model.openCount(area, shown, state, false);
        int openCrit = Model.openCount(area, shown, state, true);

        jumpNext.setText(open == 0 ? Strings.t("l10n.areaactivity.25eb286dd") : Strings.t("l10n.areaactivity.d11fc04e6") + Ui.number(open));
        jumpNext.setTextColor(open == 0 ? Theme.FAINT : 0xFFFFFFFF);
        jumpNext.setBackground(Ui.round(this, open == 0 ? Theme.CARD : Theme.ACCENT, Theme.R_BTN,
                open == 0 ? Theme.LINE : 0, open == 0 ? 1 : 0));
        jumpNext.setOnClickListener(next == null ? null : new View.OnClickListener() {
            public void onClick(View v) { openFinding(area.code, next); }
        });

        jumpCrit.setText(openCrit == 0 ? Strings.t("l10n.areaactivity.ae2451255") : Strings.t("l10n.areaactivity.6e44a7856") + Ui.number(openCrit));
        jumpCrit.setTextColor(openCrit == 0 ? Theme.FAINT : Theme.CRIT);
        jumpCrit.setBackground(Ui.round(this, Theme.CARD, Theme.R_BTN,
                openCrit == 0 ? Theme.LINE : Theme.CRIT, 1));
        jumpCrit.setOnClickListener(nextCrit == null ? null : new View.OnClickListener() {
            public void onClick(View v) { openFinding(area.code, nextCrit); }
        });

        boolean back = last.length() > 0 && hasItem(last);
        jumpBack.setVisibility(back ? View.VISIBLE : View.GONE);
        if (back) {
            jumpBack.setText(Strings.t("l10n.areaactivity.42bb2b89b") + last);
            jumpBack.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { openFinding(area.code, last); }
            });
        }
    }

    private boolean hasItem(String id) {
        if (area == null) return false;
        for (Content.Item it : area.items) if (it.id.equals(id)) return true;
        return false;
    }

    private LinearLayout filterCell(String label, String count, boolean on) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER);
        cell.setPadding(0, Ui.dp(this, 9), 0, Ui.dp(this, 9));
        TextView l = Ui.text(this, label, 11.5f, on ? Theme.INK : Theme.MUTED, true);
        l.setGravity(Gravity.CENTER);
        l.setTag("label");
        cell.addView(l);
        TextView c = Ui.text(this, count, 9.5f, Theme.FAINT, false);
        c.setGravity(Gravity.CENTER);
        c.setTag("count");
        cell.addView(c);
        paintCell(cell, on);
        return cell;
    }

    private void paintCell(LinearLayout cell, boolean on) {
        cell.setBackgroundColor(on ? Theme.ACCENT_SOFT : Theme.CARD);
        TextView l = (TextView) cell.findViewWithTag("label");
        if (l != null) l.setTextColor(on ? Theme.INK : Theme.MUTED);
    }

    private void setCellCount(LinearLayout cell, String v) {
        TextView c = (TextView) cell.findViewWithTag("count");
        if (c != null) c.setText(v);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (area == null) return;
        buildBrief();
        apply();
        // he marked the item he was on and came back: walk on, once per item, never onto a hidden one
        String last = state.lastItem(area.code);
        if (last.length() == 0 || last.equals(advancedFor)) return;
        if (Model.itemState(area.code, last, state) == Model.OPEN) return;
        maybeAdvance(last);
    }

    private void setMode(int m) {
        mode = m;
        boolean brief = m == MODE_BRIEF;
        cBrief.setTextColor(brief ? Theme.HEAD_INK : Theme.MUTED);
        cBrief.setBackgroundColor(brief ? Theme.ACCENT : Theme.CARD);
        cList.setTextColor(brief ? Theme.MUTED : Theme.HEAD_INK);
        cList.setBackgroundColor(brief ? Theme.CARD : Theme.ACCENT);
        briefBox.setVisibility(brief ? View.VISIBLE : View.GONE);
        listView.setVisibility(brief ? View.GONE : View.VISIBLE);
        // the six counts moved into «خيارات»: the bar itself never takes space above the list
        filterBar.setVisibility(View.GONE);
    }

    private void buildBrief() {
        if (briefBox == null || area == null) return;
        briefBox.removeAllViews();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(Theme.layoutDir());
        int p = Ui.dp(this, 14);
        box.setPadding(p, Ui.dp(this, 12), p, Ui.dp(this, 24));
        briefBox.addView(box, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (area.error != null) {
            box.addView(Ui.text(this, area.error, 13, Theme.CRIT, false));
            return;
        }

        TextView tag = Ui.text(this, Strings.t("l10n.areaactivity.6828bf1cc") + Ui.number(area.top10.size()) + Strings.t("l10n.areaactivity.d142dcfd3"), 11, Theme.MUTED, true);
        LinearLayout.LayoutParams tlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.bottomMargin = Ui.dp(this, 6);
        box.addView(tag, tlp);

        if (area.top10.isEmpty()) {
            TextView none = Ui.text(this, Strings.t("l10n.areaactivity.408e2b683"), 13, Theme.MUTED, false);
            none.setPadding(0, Ui.dp(this, 16), 0, Ui.dp(this, 8));
            box.addView(none);
        }

        // A's calmer rhythm: roomy lines, hairlines only between them, no boxes.
        for (int i = 0; i < area.top10.size(); i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(Theme.layoutDir());
            row.setGravity(Gravity.TOP);
            row.setPadding(Ui.dp(this, 2), Ui.dp(this, 15), Ui.dp(this, 2), Ui.dp(this, 15));
            if (i > 0) row.setBackground(Ui.round(this, Theme.CARD, 0, Theme.LINE, 0));

            TextView n = Ui.text(this, Ui.number(i + 1), 12.5f, Theme.ACCENT, true);
            n.setGravity(Gravity.CENTER);
            n.setWidth(Ui.dp(this, 24));
            n.setPadding(0, Ui.dp(this, 3), 0, 0);
            row.addView(n);

            TextView t = Ui.text(this, area.top10.get(i), Theme.T_BRIEF, Theme.INK, false);
            t.setLineSpacing(Ui.dp(this, 5), 1f);
            LinearLayout.LayoutParams tlp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tlp2.rightMargin = Ui.dp(this, 8);
            row.addView(t, tlp2);

            box.addView(row);
        }

        TextView go = Ui.text(this, Strings.t("l10n.areaactivity.39b1aacb6") + Ui.number(area.items.size()) + Strings.t("l10n.areaactivity.b403943f4"), 13, 0xFFFFFFFF, true);
        go.setGravity(Gravity.CENTER);
        go.setPadding(0, Ui.dp(this, 15), 0, Ui.dp(this, 15));
        go.setBackground(Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0));
        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { setMode(MODE_LIST); }
        });
        LinearLayout.LayoutParams glp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.topMargin = Ui.dp(this, 18);
        box.addView(go, glp);

        TextView hint = Ui.text(this, Strings.t("l10n.areaactivity.0274c1a0c"), 10.5f, Theme.FAINT, false);
        LinearLayout.LayoutParams hlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = Ui.dp(this, 8);
        box.addView(hint, hlp);
    }

    /** The quick filter: the same four states the counters and the guard use, plus core, grade and follow. */
    private void apply() {
        if (area == null) return;
        locked = state.done(area.code);
        tourMode = state.mode(area.code);
        order = state.order(area.code);
        shown.clear();
        rows.clear();
        if (area.error == null) {
            // one composition for the list, the jump and auto-advance: mode, triggers, filter, order
            shown.addAll(Model.tourList(area, state, tourMode, filter, order));
            if (query.length() > 0) {
                String q = query.toLowerCase();
                ArrayList<Content.Item> keep = new ArrayList<Content.Item>();
                for (Content.Item it : shown) {
                    String hay = ((it.id == null ? "" : it.id) + " " + (it.text == null ? "" : it.text)
                            + " " + (it.good == null ? "" : it.good) + " " + it.displayText() + " " + it.displayGood() + " " + (it.ref == null ? "" : it.ref)).toLowerCase();
                    if (hay.contains(q)) keep.add(it);
                }
                shown.clear();
                shown.addAll(keep);
            }
            for (Model.Section sec : Model.sections(area, state, shown)) {
                rows.add(sec);
                if (!state.collapsed(area.code, sec.tag)) rows.addAll(sec.items);
            }
        }
        Model.AreaStat st = area.error != null ? new Model.AreaStat() : Model.areaStat(area, state);
        Model.Filters f = area.error != null ? new Model.Filters() : Model.filters(area, state);
        if (area.error == null) {
            // the same three numbers the filter bar and the summary box use
            int draftsHere = 0;
            for (Content.Item one : area.items) if (state.draft(area.code, one.id).trim().length() > 0) draftsHere++;
            int openCrit = Model.openCount(area, shown, state, true);
            headMeta.setText(Ui.number(st.checked) + "/" + Ui.number(st.total) + " · " + Ui.number(st.remaining)
                    + Strings.t("l10n.areaactivity.a6190246a") + Ui.number(openCrit) + Strings.t("l10n.areaactivity.8fa436fa2")
                    + (draftsHere > 0 ? " · " + Ui.number(draftsHere) + Strings.t("l10n.areaactivity.018b798a8") : ""));
            headMeta.setOnClickListener(draftsHere > 0 ? new View.OnClickListener() {
                public void onClick(View v) {
                    startActivity(new android.content.Intent(AreaActivity.this, DraftsActivity.class));
                }
            } : null);
        }
        if (coreChip != null) chipOn(coreChip, filter == 1, Theme.TEAL);
        if (critChip != null) chipOn(critChip, filter == 2, Theme.CRIT);
        setCellCount(fAll, Ui.number(f.all));
        setCellCount(fCore, Ui.number(f.core));
        setCellCount(fSev, Ui.number(f.heavy));
        setCellCount(fRest, Ui.number(f.rest));
        setCellCount(fFind, Ui.number(f.notes));
        setCellCount(fFollow, Ui.number(f.follow));
        paintCell(fAll, filter == 0);
        paintCell(fCore, filter == 1);
        paintCell(fSev, filter == 2);
        paintCell(fRest, filter == 3);
        paintCell(fFind, filter == 4);
        paintCell(fFollow, filter == 5);
        buildFooter();
        paintJump();
        paintTour();
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private void buildFooter() {
        if (footer == null || area == null || area.error != null) {
            if (footer != null) footer.removeAllViews();
            return;
        }
        footer.removeAllViews();
        final String code = area.code;
        Model.Count c = Model.count(area, state);
        int crit = c.crit;
        int maj = c.maj;
        int min = c.min;
        int obs = c.obs;

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(Theme.layoutDir());
        card.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
        card.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));

        card.addView(Ui.text(this, Strings.t("l10n.areaactivity.b16556ce2") + Ui.areaName(area), 10.5f, Theme.MUTED, true));
        TextView sevHead = Ui.text(this, Strings.t("l10n.areaactivity.2824673c0"), 10f, Theme.FAINT, true);
        LinearLayout.LayoutParams shlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        shlp.topMargin = Ui.dp(this, 8);
        card.addView(sevHead, shlp);

        LinearLayout sevRow = new LinearLayout(this);
        sevRow.setOrientation(LinearLayout.HORIZONTAL);
        sevRow.setLayoutDirection(Theme.layoutDir());
        LinearLayout.LayoutParams srlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srlp.topMargin = Ui.dp(this, 9);
        sevRow.setLayoutParams(srlp);

        int[] vals = {crit, maj, min, obs};
        String[] names = {Strings.t("l10n.areaactivity.578fc664c"), Strings.t("l10n.areaactivity.ee77c6c70"), Strings.t("l10n.areaactivity.c78e43427"), Strings.t("l10n.areaactivity.8fca520bb")};
        String[] keys = {"Critical", "Major", "Minor", "Observation"};
        for (int i = 0; i < 4; i++) {
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER);
            box.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
            box.setBackground(Ui.round(this, Theme.BG, 6, Theme.LINE, Theme.BORDER ? 1 : 0));
            TextView n = Ui.text(this, Ui.number(vals[i]), 17, vals[i] > 0 ? Ui.sevColor(keys[i]) : Theme.FAINT, true);
            n.setGravity(Gravity.CENTER);
            box.addView(n);
            TextView l = Ui.text(this, names[i], 10, Theme.MUTED, false);
            l.setGravity(Gravity.CENTER);
            box.addView(l);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            blp.leftMargin = Ui.dp(this, 3);
            blp.rightMargin = Ui.dp(this, 3);
            sevRow.addView(box, blp);
        }
        card.addView(sevRow);

        Model.AreaStat st = Model.areaStat(area, state);
        TextView cntHead = Ui.text(this, Strings.t("l10n.areaactivity.450501f49"), 10f, Theme.FAINT, true);
        LinearLayout.LayoutParams chlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chlp.topMargin = Ui.dp(this, 12);
        card.addView(cntHead, chlp);
        LinearLayout four = Ui.counters(this, st.ok, st.finds, st.na, st.remaining);
        LinearLayout.LayoutParams flp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = Ui.dp(this, 10);
        card.addView(four, flp);

        TextView left = Ui.text(this, st.remaining == 0
                        ? Strings.t("l10n.areaactivity.bad17c5a1")
                        : Strings.t("l10n.areaactivity.5fb4cc044") + Ui.number(st.remaining) + Strings.t("l10n.areaactivity.85dba8e67"),
                11.5f, st.remaining == 0 ? Theme.OK : Theme.MUTED, false);
        LinearLayout.LayoutParams llp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = Ui.dp(this, 9);
        card.addView(left, llp);

        if (!locked) {
            TextView add = Ui.text(this, Strings.t("l10n.areaactivity.4e138dd78"), 12, Theme.INK, true);
            add.setGravity(Gravity.CENTER);
            add.setPadding(0, Ui.dp(this, 11), 0, Ui.dp(this, 11));
            add.setBackground(Ui.round(this, Theme.CARD, 6, Theme.LINE, 1));
            add.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { askAddItem(); }
            });
            LinearLayout.LayoutParams alpp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alpp.topMargin = Ui.dp(this, 9);
            card.addView(add, alpp);
        }

        final boolean isLocked = locked;
        TextView act = Ui.text(this, isLocked ? Strings.t("l10n.areaactivity.0f577a451") + Ui.clock(state.doneAt(code)) : Strings.t("l10n.areaactivity.f10ae9330"),
                13.5f, isLocked ? Theme.OK : 0xFFFFFFFF, true);
        act.setGravity(Gravity.CENTER);
        act.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 14));
        act.setBackground(isLocked
                ? Ui.round(this, Theme.OK_SOFT, Theme.R_BTN, Theme.OK, 1)
                : Ui.round(this, Theme.ACCENT, Theme.R_BTN, 0, 0));
        act.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (isLocked) {
                    state.setDone(code, false);
                    apply();
                } else {
                    confirmDone();
                }
            }
        });
        LinearLayout.LayoutParams alp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = Ui.dp(this, 10);
        card.addView(act, alp);

        footer.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void confirmDone() {
        if (area == null) return;
        Model.AreaStat st = Model.areaStat(area, state);
        String msg = Strings.t("l10n.areaactivity.358598183") + Ui.number(st.ok) + Strings.t("l10n.areaactivity.be5547ad3") + Ui.number(st.finds) + Strings.t("l10n.areaactivity.187ae03b0") + Ui.number(st.na)
                + Strings.t("l10n.areaactivity.8f746b868") + Ui.number(st.remaining)
                + Strings.t("l10n.areaactivity.a0bfd4a73") + Ui.number(st.crit) + Strings.t("l10n.areaactivity.d976ae3e7") + Ui.number(st.maj) + Strings.t("l10n.areaactivity.7784e582d") + Ui.number(st.min)
                + Strings.t("l10n.areaactivity.be5547ad3") + Ui.number(st.obs);
        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.areaactivity.5a11f06c5") + Ui.areaName(area) + Strings.t("l10n.areaactivity.d14862b0b"))
                .setMessage(msg + Strings.t("l10n.areaactivity.40265583f"))
                .setPositiveButton(Strings.t("l10n.areaactivity.cb11eb63c"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        state.setDone(area.code, true);
                        apply();
                    }
                })
                .setNegativeButton(Strings.t("l10n.areaactivity.36a02563d"), null)
                .show();
    }

    /** One section header: its Arabic name, its own progress, and a thin bar that fills as he works. */
    private View sectionView(final Model.Section sec) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(Theme.layoutDir());
        box.setPadding(Ui.dp(this, 12), Ui.dp(this, 9), Ui.dp(this, 12), Ui.dp(this, 9));
        box.setBackground(Ui.round(this, sec.complete() ? Theme.OK_SOFT : Theme.CARD, Theme.R_CARD,
                sec.complete() ? Theme.OK : Theme.LINE, Theme.BORDER ? 1 : 0));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setLayoutDirection(Theme.layoutDir());
        top.setGravity(Gravity.CENTER_VERTICAL);
        boolean folded = state.collapsed(area.code, sec.tag);
        TextView name = Ui.text(this, (folded ? "▸ " : "▾ ") + Content.sectionHeading(sec.name), 13, Theme.INK, true);
        top.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView prog = Ui.text(this, sec.progress(), 11.5f, sec.complete() ? Theme.OK : Theme.MUTED, true);
        top.addView(prog);
        box.addView(top);

        View track = new View(this);
        track.setBackground(Ui.round(this, Theme.TRACK, 2, 0, 0));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Ui.dp(this, 3));
        tlp.topMargin = Ui.dp(this, 5);
        box.addView(track, tlp);
        View fill = new View(this);
        fill.setBackground(Ui.round(this, sec.complete() ? Theme.OK : Theme.ACCENT, 2, 0, 0));
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(0, Ui.dp(this, 3));
        flp.weight = sec.total == 0 ? 0f : (float) sec.done / (float) sec.total;
        box.addView(fill, flp);

        box.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                state.setCollapsed(area.code, sec.tag, !state.collapsed(area.code, sec.tag));
                apply();
            }
        });
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setPadding(0, Ui.dp(this, 5), 0, Ui.dp(this, 1));
        outer.addView(box, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return outer;
    }

    private class Adapter extends BaseAdapter {
        public int getCount() { return rows.size(); }

        public Object getItem(int i) { return rows.get(i); }

        public long getItemId(int i) { return i; }

        public View getView(int pos, View reuse, ViewGroup parent) {
            Object row = rows.get(pos);
            if (row instanceof Model.Section) return sectionView((Model.Section) row);
            final Content.Item it = (Content.Item) row;
            final String code = area.code;
            final boolean lock = locked;

            final String naReason = state.naReason(code, it.id);
            final boolean ok = naReason == null && state.isOk(code, it.id);
            final String sev = naReason == null ? state.findingSev(code, it.id) : null;

            LinearLayout wrap = new LinearLayout(AreaActivity.this);
            wrap.setOrientation(LinearLayout.HORIZONTAL);
            wrap.setLayoutDirection(Theme.layoutDir());
            wrap.setBackground(Ui.round(AreaActivity.this,
                    sev != null ? 0xFFFDF4F2 : (ok ? Theme.OK_SOFT : Theme.CARD),
                    Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));

            View bar = new View(AreaActivity.this);
            bar.setBackgroundColor(sev != null ? Ui.sevColor(sev) : (ok ? Theme.OK : Theme.TRACK));
            wrap.addView(bar, new LinearLayout.LayoutParams(Ui.dp(AreaActivity.this, 3),
                    ViewGroup.LayoutParams.MATCH_PARENT));

            LinearLayout body = new LinearLayout(AreaActivity.this);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setLayoutDirection(Theme.layoutDir());
            body.setPadding(Ui.dp(AreaActivity.this, 10), Ui.dp(AreaActivity.this, Theme.ROW_PAD),
                    Ui.dp(AreaActivity.this, 10), Ui.dp(AreaActivity.this, Theme.ROW_PAD));

            LinearLayout top = new LinearLayout(AreaActivity.this);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setLayoutDirection(Theme.layoutDir());
            top.setGravity(Gravity.TOP);

            final TextView ring = new TextView(AreaActivity.this);
            ring.setGravity(Gravity.CENTER);
            ring.setTextSize(13);
            ring.setWidth(Ui.dp(AreaActivity.this, Theme.RING));
            ring.setHeight(Ui.dp(AreaActivity.this, Theme.RING));
            if (sev != null) {
                ring.setText("!");
                ring.setTextColor(0xFFFFFFFF);
                ring.setTypeface(Typeface.DEFAULT_BOLD);
                ring.setBackground(Ui.round(AreaActivity.this, Ui.sevColor(sev), Theme.RING / 2, 0, 0));
            } else if (ok) {
                ring.setText("✓");
                ring.setTextColor(0xFFFFFFFF);
                ring.setTypeface(Typeface.DEFAULT_BOLD);
                ring.setBackground(Ui.round(AreaActivity.this, Theme.OK, Theme.RING / 2, 0, 0));
            } else {
                ring.setText("");
                ring.setBackground(Ui.round(AreaActivity.this, 0x00000000, Theme.RING / 2, 0xFFCBD1CB, 1.5f));
            }
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(Ui.dp(AreaActivity.this, Theme.RING),
                    Ui.dp(AreaActivity.this, Theme.RING));
            rlp.leftMargin = Ui.dp(AreaActivity.this, 8);
            top.addView(ring, rlp);

            LinearLayout col = new LinearLayout(AreaActivity.this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setLayoutDirection(Theme.layoutDir());

            if (it.custom) {
                TextView mine = Ui.text(AreaActivity.this, Strings.t("l10n.areaactivity.a938de7e4"), 9.5f, 0xFFFFFFFF, true);
                mine.setPadding(Ui.dp(AreaActivity.this, 5), Ui.dp(AreaActivity.this, 1),
                        Ui.dp(AreaActivity.this, 5), Ui.dp(AreaActivity.this, 1));
                mine.setBackground(Ui.round(AreaActivity.this, Theme.OBS, Theme.R_BADGE, 0, 0));
                LinearLayout.LayoutParams mlp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                mlp.bottomMargin = Ui.dp(AreaActivity.this, 4);
                col.addView(mine, mlp);
            }
            if (it.core) {
                TextView badge = Ui.text(AreaActivity.this, Strings.t("l10n.areaactivity.10e883d69"), 9.5f, 0xFFFFFFFF, true);
                badge.setPadding(Ui.dp(AreaActivity.this, 5), Ui.dp(AreaActivity.this, 1),
                        Ui.dp(AreaActivity.this, 5), Ui.dp(AreaActivity.this, 1));
                badge.setBackground(Ui.round(AreaActivity.this, Theme.ACCENT, Theme.R_BADGE, 0, 0));
                LinearLayout.LayoutParams blp = Ui.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                blp.bottomMargin = Ui.dp(AreaActivity.this, 4);
                col.addView(badge, blp);
            }

            TextView instruction = Ui.text(AreaActivity.this, it.displayText(), Theme.T_ITEM, Theme.INK, false);
            if (Strings.en() && (!Theme.englishItems() || !it.hasEnglish()) && !it.custom)
                instruction.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG_RTL);
            col.addView(instruction);
            boolean bilingual = Theme.englishItems() && it.hasEnglish();
            TextView good = Ui.text(AreaActivity.this, Strings.t("l10n.areaactivity.d0218396e") + it.displayGood(), Theme.T_GOOD, Theme.MUTED, false);
            good.setLineSpacing(0f, 1.15f);
            if (bilingual) col.addView(good);
            Ui.translationContext(AreaActivity.this, col, it, true);

            // id, clause, and the mark when the clause is one this audit suggested. The position in the
            // list used to ride on this line and it was what pushed it onto a second line in the areas
            // with long references; the header progress still shows how far in the tour he is.
            String meta = it.id + " · " + it.ref + (it.refSuggested ? Strings.t("l10n.areaactivity.70b71936f") : "");
            TextView ref = Ui.text(AreaActivity.this, meta, Theme.T_REF, Theme.FAINT, false);
            LinearLayout.LayoutParams rflp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rflp.topMargin = Ui.dp(AreaActivity.this, 3);
            col.addView(ref, rflp);

            // the item's tags, in the Arabic the sections use, so a tag is never a bare English key
            if (!it.tags.isEmpty()) {
                StringBuilder tb = new StringBuilder();
                for (String tag : it.tags) {
                    if (tb.length() > 0) tb.append(" · ");
                    tb.append(Content.sectionHeading(Model.sectionName(tag)));
                }
                TextView tags = Ui.text(AreaActivity.this, tb.toString(), Theme.T_REF, Theme.MUTED, false);
                LinearLayout.LayoutParams tglp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                tglp.topMargin = Ui.dp(AreaActivity.this, 2);
                col.addView(tags, tglp);
            }

            if (sev != null) {
                String note = state.findingNote(code, it.id);
                String photo = state.photo(code, it.id);
                String extra = (note.length() > 0 ? " · " + note : "") + (photo.length() > 0 ? " · 📷" : "");
                TextView f = Ui.text(AreaActivity.this, Ui.sevAr(sev) + extra, Theme.T_GOOD, Ui.sevColor(sev), true);
                LinearLayout.LayoutParams flp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                flp.topMargin = Ui.dp(AreaActivity.this, 5);
                col.addView(f, flp);
            }

            top.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            body.addView(top);

            LinearLayout act = new LinearLayout(AreaActivity.this);
            act.setOrientation(LinearLayout.HORIZONTAL);
            act.setLayoutDirection(Theme.layoutDir());
            act.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams alp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alp.topMargin = Ui.dp(AreaActivity.this, 6);
            act.setLayoutParams(alp);

            String stateText = (state.follow(code, it.id) ? "★ " : "")
                    + (naReason != null ? "N/A" : (sev != null ? "! finding" : (ok ? Strings.t("l10n.areaactivity.cd6f8df31") : Strings.t("l10n.areaactivity.36a02563d"))));
            int stateCol = sev != null ? Theme.CRIT : (ok ? Theme.OK : Theme.FAINT);
            TextView st = Ui.text(AreaActivity.this, stateText, 10, stateCol, true);
            st.setPadding(Ui.dp(AreaActivity.this, 7), Ui.dp(AreaActivity.this, 3),
                    Ui.dp(AreaActivity.this, 7), Ui.dp(AreaActivity.this, 3));
            st.setBackground(Ui.round(AreaActivity.this, 0x00000000, Theme.R_BADGE, stateCol, 1));
            LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            stlp.leftMargin = Ui.dp(AreaActivity.this, 8);
            act.addView(st, stlp);
            if (state.draft(code, it.id).trim().length() > 0) {
                TextView dr = Ui.text(AreaActivity.this, Strings.t("l10n.areaactivity.b41c2947f"), 10, Theme.MAJ, true);
                dr.setPadding(Ui.dp(AreaActivity.this, 7), Ui.dp(AreaActivity.this, 3),
                        Ui.dp(AreaActivity.this, 7), Ui.dp(AreaActivity.this, 3));
                dr.setBackground(Ui.round(AreaActivity.this, 0x00000000, Theme.R_BADGE, Theme.MAJ, 1));
                LinearLayout.LayoutParams drlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                drlp.leftMargin = Ui.dp(AreaActivity.this, 6);
                act.addView(dr, drlp);
            }

            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            glp.rightMargin = Ui.dp(AreaActivity.this, 8);
            if (!bilingual) act.addView(good, glp);

            // no answer buttons any more: the card itself is the control. What is left is a thin
            // state line that says where the card stands, and one small N/A control in the corner,
            // because a third state cannot be a third gesture without fighting the scroll.
            String markText;
            int markColor;
            if (naReason != null) {
                markText = Strings.t("l10n.areaactivity.554e819fd") + naReason;
                markColor = Theme.OBS;
            } else if (sev != null) {
                markText = Strings.t("l10n.areaactivity.475f4c44b") + Ui.sevAr(sev);
                markColor = Ui.sevColor(sev);
            } else if (ok) {
                markText = Strings.t("l10n.areaactivity.cd6f8df31");
                markColor = Theme.OK;
            } else {
                markText = Strings.t("l10n.areaactivity.4ed70d910");
                markColor = Theme.FAINT;
            }
            TextView mark = Ui.text(AreaActivity.this, markText, 11, markColor, sev != null || ok || naReason != null);
            LinearLayout.LayoutParams mk = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            act.addView(mark, mk);

            TextView naBtn = Ui.text(AreaActivity.this, "N/A", 10.5f, naReason != null ? 0xFFFFFFFF : Theme.MUTED, true);
            naBtn.setGravity(Gravity.CENTER);
            naBtn.setMinHeight(Ui.dp(AreaActivity.this, Theme.TOUCH));
            naBtn.setPadding(Ui.dp(AreaActivity.this, 9), 0, Ui.dp(AreaActivity.this, 9), 0);
            naBtn.setBackground(pill(naReason != null ? Theme.OBS : Theme.CARD, naReason != null ? 0 : Theme.LINE));
            if (!lock) {
                naBtn.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) { askNa(code, it.id); }
                });
            }
            act.addView(naBtn);

            body.addView(act);

            if (!lock) {
                View.OnClickListener tap = new View.OnClickListener() {
                    public void onClick(View v) {
                        if (state.findingSev(code, it.id) != null) {
                            openFinding(code, it.id);
                        } else {
                            state.setOk(code, it.id, !ok);
                            apply();
                            maybeAdvance(it.id);
                        }
                    }
                };
                ring.setOnClickListener(tap);
            }

            wrap.addView(body, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (it.custom && !lock) {
                wrap.setOnLongClickListener(new View.OnLongClickListener() {
                    public boolean onLongClick(View v) {
                        confirmRemoveMine(it.id, it.text);
                        return true;
                    }
                });
            }

            // the ground the card slides off: green to the right, red to the left, painted only
            // while a drag is live, so the mark and the colour arrive together
            FrameLayout ground = new FrameLayout(AreaActivity.this);
            ground.setTag("ground");
            ground.setBackgroundColor(0x00000000);
            ground.addView(wrap, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout outer = new LinearLayout(AreaActivity.this);
            outer.setOrientation(LinearLayout.VERTICAL);
            outer.setLayoutDirection(Theme.layoutDir());
            outer.setPadding(0, Ui.dp(AreaActivity.this, 4), 0, Ui.dp(AreaActivity.this, 4));
            outer.addView(ground, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            if (lock) outer.setAlpha(0.62f);
            return outer;
        }
    }

    /** A new item of his own: text, the good condition, and a grade. It never touches the shipped files. */
    private void askAddItem() {
        final LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(Theme.layoutDir());
        int p = Ui.dp(this, 16);
        box.setPadding(p, Ui.dp(this, 8), p, Ui.dp(this, 8));

        box.addView(Ui.text(this, Strings.t("l10n.areaactivity.81cf467c4"), 10.5f, Theme.MUTED, true));
        final android.widget.EditText text = new android.widget.EditText(this);
        text.setHint(Strings.t("l10n.areaactivity.518ce0334"));
        text.setTextSize(Ui.sp(14));
        text.setGravity(Gravity.RIGHT | Gravity.TOP);
        text.setLayoutDirection(Theme.layoutDir());
        text.setTextDirection(Theme.textDir());
        text.setMinLines(2);
        box.addView(text);

        box.addView(Ui.text(this, Strings.t("l10n.areaactivity.ca8493126"), 10.5f, Theme.MUTED, true));
        final android.widget.EditText good = new android.widget.EditText(this);
        good.setHint(Strings.t("l10n.areaactivity.7c0ee323f"));
        good.setTextSize(Ui.sp(14));
        good.setGravity(Gravity.RIGHT | Gravity.TOP);
        good.setLayoutDirection(Theme.layoutDir());
        good.setTextDirection(Theme.textDir());
        good.setMinLines(2);
        box.addView(good);

        box.addView(Ui.text(this, Strings.t("l10n.areaactivity.47e444525"), 10.5f, Theme.MUTED, true));
        final String[] sev = {"Major"};
        final String[] keys = Model.SEV_KEYS;
        final LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(Theme.layoutDir());
        final TextView[] chips = new TextView[keys.length];
        for (int i = 0; i < keys.length; i++) {
            final String k = keys[i];
            chips[i] = Ui.chip(this, Ui.sevAr(k), k.equals(sev[0]));
            chips[i].setTextSize(11.5f);
            chips[i].setGravity(Gravity.CENTER);
            chips[i].setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    sev[0] = k;
                    for (int j = 0; j < keys.length; j++) {
                        Ui.chipOn(chips[j], keys[j].equals(sev[0]));
                    }
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 38), 1f);
            lp.leftMargin = Ui.dp(this, 3);
            lp.rightMargin = Ui.dp(this, 3);
            row.addView(chips[i], lp);
        }
        LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(this, 6);
        box.addView(row, rlp);

        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.areaactivity.2be5ea039") + Ui.areaName(area))
                .setView(box)
                .setPositiveButton(Strings.t("l10n.areaactivity.a472463fb"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        if (!state.addCustom(area.code, text.getText().toString(), good.getText().toString(), sev[0])) {
                            Toast.makeText(AreaActivity.this, Strings.t("l10n.areaactivity.7a69fc18b"), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        reload();
                    }
                })
                .setNegativeButton(Strings.t("l10n.areaactivity.e776b0209"), null)
                .show();
    }

    private void confirmRemoveMine(final String id, String text) {
        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.areaactivity.bc15f6841"))
                .setMessage(text + Strings.t("l10n.areaactivity.724254e5b"))
                .setPositiveButton(Strings.t("l10n.areaactivity.98ce83707"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        state.removeCustom(area.code, id);
                        reload();
                    }
                })
                .setNegativeButton(Strings.t("l10n.areaactivity.9aed8b647"), null)
                .show();
    }

    /** Re-reads the area from the site profile after his items changed. */
    private void reload() {
        area = Site.byCode(Site.apply(Content.areas(this), state), area.code);
        buildBrief();
        apply();
    }

    private void openFinding(String code, String id) {
        state.setLastItem(code, id);
        Intent i = new Intent(AreaActivity.this, FindingActivity.class);
        i.putExtra("code", code);
        i.putExtra("id", id);
        startActivity(i);
    }
}
