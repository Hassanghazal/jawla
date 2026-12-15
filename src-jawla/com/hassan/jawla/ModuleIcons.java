package com.hassan.jawla;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

/** Stable glyphs for area and category groups. Colours have no severity meaning. */
final class ModuleIcons {
    private ModuleIcons() { }

    private static final int CORAL = 0, AMBER = 1, GREEN = 2, BLUE = 3;

    static View tile(Context c, int icon, int swatch) { return tile(c,icon,swatch,36,8); }

    static View tile(Context c, int icon, int swatch, int dpSize, int spacing) {
        ImageView image = new ImageView(c);
        image.setImageResource(icon);
        image.setColorFilter(Theme.tileInk(swatch));
        image.setImageAlpha(240);
        image.setBackground(Ui.gradient(c,Theme.tileFill(swatch),Theme.tileEnd(swatch),Theme.R_ICON));
        int p = Ui.dp(c, dpSize < 34 ? 5 : 7), size = Ui.dp(c, dpSize);
        image.setPadding(p, p, p, p);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.setMarginEnd(Ui.dp(c, spacing));
        image.setLayoutParams(lp);
        return image;
    }

    static View forArea(Context c, String code) {
        if (code == null) code = "";
        switch (code) {
            case "BL": case "COMP": case "WG": case "MILL": case "COAT": case "FBD":
                return tile(c, R.drawable.ic_module_machine, BLUE);
            case "BLIS": case "PACK": case "STG": case "WH": case "MAT":
                return tile(c, R.drawable.ic_module_carton, AMBER);
            case "DISP": case "IPC": case "PRESS":
                return tile(c, R.drawable.ic_module_measure, BLUE);
            case "CLEAN": case "WASH": case "WASTE": case "PEST":
                return tile(c, R.drawable.ic_module_clean, GREEN);
            case "PPL": case "GOWN": case "PAL":
                return tile(c, R.drawable.ic_module_people, CORAL);
            case "FLOW": case "MAL":
                return tile(c, R.drawable.ic_module_arrowflow, AMBER);
            case "DOC": case "SYS":
                return tile(c, R.drawable.ic_module_document, BLUE);
            case "MAINT": case "UTIL":
                return tile(c, R.drawable.ic_module_controls, AMBER);
            case "SAFE": return tile(c, R.drawable.ic_module_shield, CORAL);
            default: return tile(c, R.drawable.ic_module_building, BLUE);
        }
    }

    static View forCategory(Context c, String category) {
        if (category == null) category = "";
        switch (category) {
            case "equipment": return tile(c, R.drawable.ic_module_machine, BLUE);
            case "process": return tile(c, R.drawable.ic_module_controls, BLUE);
            case "packaging": case "material": return tile(c, R.drawable.ic_module_carton, AMBER);
            case "documentation": return tile(c, R.drawable.ic_module_document, BLUE);
            case "clearance": return tile(c, R.drawable.ic_module_arrowflow, AMBER);
            case "personnel": return tile(c, R.drawable.ic_module_people, CORAL);
            case "ipc": return tile(c, R.drawable.ic_module_measure, BLUE);
            case "dataintegrity": return tile(c, R.drawable.ic_module_shield, BLUE);
            case "cleaning": return tile(c, R.drawable.ic_module_clean, GREEN);
            case "environment": return tile(c, R.drawable.ic_module_environment, GREEN);
            default: return tile(c, R.drawable.ic_nav_log, CORAL);
        }
    }

    static View forKpi(Context c, String key) {
        switch (key) {
            case "coverage": return tile(c, R.drawable.ic_nav_inspections, BLUE);
            case "compliance": return tile(c, R.drawable.ic_module_shield, GREEN);
            case "openfindings": return tile(c, R.drawable.ic_nav_log, CORAL);
            case "inspections": return tile(c,R.drawable.ic_nav_inspections,BLUE);
            case "opencapa": return tile(c, R.drawable.ic_nav_capa, BLUE);
            case "repeats": return tile(c, R.drawable.ic_module_arrowflow, AMBER);
            case "overdue": return tile(c, R.drawable.ic_module_clock, AMBER);
            default: return tile(c, R.drawable.ic_nav_inspections, BLUE);
        }
    }
}
