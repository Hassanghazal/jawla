package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

/**
 * The issue categories. Twelve ship with the app as a starting point; the list is his to change, so
 * adding and renaming are on the screen and not behind a future build.
 *
 * Renaming keeps the category's id, so issues already filed under it stay filed under it.
 */
public class CategoriesActivity extends Activity {

    private LinearLayout list;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Theme.localized(base));
    }

    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        Theme.apply(this);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(Theme.layoutDir());
        page.setBackgroundColor(Theme.BG);
        page.setFitsSystemWindows(true);

        int n = Issues.categories(this).size();
        page.addView(Ui.header(this, Strings.t("l10n.categoriesactivity.4ea1dfd81"), Strings.t("l10n.categoriesactivity.c20cfabda"),
                Ui.number(n) + Strings.t("l10n.categoriesactivity.4b6441743"),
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

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setLayoutDirection(Theme.layoutDir());
        root.addView(list, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams alp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin=Ui.dp(this,8);
        root.addView(VisualUi.actionRow(this,R.drawable.ic_module_controls,2,Strings.t("l10n.categoriesactivity.171fce6bb"),"",v->add()),alp);

        setContentView(Ui.constrain(this, page));
        fill();
    }

    private void fill() {
        list.removeAllViews();
        ArrayList<String[]> cats = Issues.categories(this);
        for (int i = 0; i < cats.size(); i++) {
            final String cid = cats.get(i)[0];
            final String name = cats.get(i)[1];
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(Theme.layoutDir());
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
            row.setBackground(Ui.round(this, Theme.CARD, Theme.R_CARD, Theme.LINE, Theme.BORDER ? 1 : 0));
            LinearLayout.LayoutParams rlp = Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = Ui.dp(this, 6);
            row.setLayoutParams(rlp);

            row.addView(ModuleIcons.forCategory(this, cid));
            TextView t = Ui.text(this, Issues.displayCategory(cid, name), 13.5f, Theme.INK, false);
            row.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView edit = Ui.text(this, Strings.t("l10n.categoriesactivity.8c18c1ca7"), 11.5f, Theme.ACCENT, true);
            edit.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { rename(cid, name); }
            });
            row.addView(edit);

            list.addView(row);
        }
    }

    private void add() {
        final EditText e = new EditText(this);
        e.setHint(Strings.t("l10n.categoriesactivity.ebc76efbd"));
        e.setLayoutDirection(Theme.layoutDir());
        e.setTextDirection(Theme.textDir());
        LinearLayout wrap = new LinearLayout(this);
        int p = Ui.dp(this, 12);
        wrap.setPadding(p, Ui.dp(this, 4), p, 0);
        wrap.addView(e, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.categoriesactivity.945f14b61"))
                .setView(wrap)
                .setPositiveButton(Strings.t("l10n.categoriesactivity.5e3a3fdfc"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        String name = e.getText() == null ? "" : e.getText().toString().trim();
                        if (name.length() == 0) {
                            Toast.makeText(CategoriesActivity.this, Strings.t("l10n.categoriesactivity.645639db0"), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Issues.addCategory(CategoriesActivity.this, name);
                        fill();
                    }
                })
                .setNegativeButton(Strings.t("l10n.categoriesactivity.e776b0209"), null)
                .show();
    }

    private void rename(final String cid, String old) {
        final EditText e = new EditText(this);
        e.setText(old);
        e.setLayoutDirection(Theme.layoutDir());
        e.setTextDirection(Theme.textDir());
        LinearLayout wrap = new LinearLayout(this);
        int p = Ui.dp(this, 12);
        wrap.setPadding(p, Ui.dp(this, 4), p, 0);
        wrap.addView(e, Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        new AlertDialog.Builder(this)
                .setTitle(Strings.t("l10n.categoriesactivity.ebc76efbd"))
                .setView(wrap)
                .setPositiveButton(Strings.t("l10n.categoriesactivity.56ee6e0d2"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        String name = e.getText() == null ? "" : e.getText().toString().trim();
                        if (name.length() == 0) return;
                        Issues.renameCategory(CategoriesActivity.this, cid, name);
                        fill();
                    }
                })
                .setNegativeButton(Strings.t("l10n.categoriesactivity.e776b0209"), null)
                .show();
    }
}
