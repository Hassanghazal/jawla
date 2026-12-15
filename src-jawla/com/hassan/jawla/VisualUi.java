package com.hassan.jawla;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import static com.hassan.jawla.Ui.*;

final class VisualUi {
    private VisualUi() { }

    static LinearLayout actionRow(Context c, int glyph, int swatch, String title, String note, View.OnClickListener run) {
        LinearLayout row = new LinearLayout(c);
        row.setLayoutDirection(Theme.layoutDir()); row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(c, 12), dp(c, 10), dp(c, 12), dp(c, 10));
        row.setBackground(round(c, Theme.CARD, Theme.R_CARD, Theme.LINE, 1));
        row.setMinimumHeight(dp(c, Theme.TOUCH));
        row.addView(ModuleIcons.tile(c, glyph, swatch));
        LinearLayout body = new LinearLayout(c); body.setOrientation(LinearLayout.VERTICAL);
        body.addView(text(c, title, 14, Theme.INK, true));
        if (note != null && !note.isEmpty()) body.addView(text(c, note, 12, Theme.MUTED, false));
        row.addView(body, new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        TextView chevron = text(c, Theme.rtl() ? "‹" : "›", 19, Theme.ACCENT, true);
        chevron.setPadding(dp(c, 5),0,dp(c,5),0);
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(chevron);
        row.setOnClickListener(run);
        return row;
    }

    static LinearLayout statusCards(Context c, String[] labels, int[] counts, int selected,
                                    java.util.function.IntConsumer clicked) {
        LinearLayout grid = new LinearLayout(c); grid.setOrientation(LinearLayout.VERTICAL);
        int[] icons = {R.drawable.ic_module_clock, R.drawable.ic_module_shield,
                R.drawable.ic_module_document, R.drawable.ic_module_carton};
        int[] swatches = {1,2,3,0};
        for (int i = 0; i < labels.length;) {
            LinearLayout row = new LinearLayout(c); row.setLayoutDirection(Theme.layoutDir());
            for (int col = 0; col < 2 && i < labels.length; col++,i++) {
                final int index = i;
                boolean on = i == selected;
                LinearLayout tile = new LinearLayout(c); tile.setOrientation(LinearLayout.VERTICAL);
                tile.setLayoutDirection(Theme.layoutDir());
                tile.setPadding(dp(c, 12),dp(c,10),dp(c,12),dp(c,10));
                tile.setBackground(round(c, on ? Theme.ACCENT_SOFT : Theme.CARD, Theme.R_CARD, on ? Theme.ACCENT : Theme.LINE, on ? 2 : 1));
                tile.setSelected(on);
                LinearLayout top = new LinearLayout(c); top.setGravity(Gravity.CENTER_VERTICAL);
                top.addView(ModuleIcons.tile(c,icons[i%icons.length],swatches[i%swatches.length]));
                top.addView(text(c,number(counts[i]),25,Theme.INK,true));
                tile.addView(top);
                TextView title = text(c,labels[i],12,Theme.INK,true);
                title.setPadding(0,dp(c,6),0,0); tile.addView(title);
                tile.setOnClickListener(v -> clicked.accept(index));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
                lp.setMarginEnd(dp(c,col==0 ? 8 : 0)); row.addView(tile,lp);
            }
            LinearLayout.LayoutParams lp = lp(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin=dp(c,8); grid.addView(row,lp);
        }
        return grid;
    }

}
