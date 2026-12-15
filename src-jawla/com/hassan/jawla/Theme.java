package com.hassan.jawla;

import android.content.Context;

/**
 * The design system, in one place: navy, white and teal, a light and a dark palette, one set of
 * colours and two densities.
 *
 * Two rules hold this together:
 *   - A colour used as a FILL that carries white text is dark enough for that text (>= 4.5:1).
 *   - A colour used as TEXT on a card has its own token (the *_INK family) that is readable on the
 *     card of whichever mode is on. That is why a severity has two tokens: the fill and the ink.
 * The harness computes the contrast of every pair below, in both modes, so a palette change that
 * breaks readability fails the gate instead of shipping.
 */
final class Theme {

    /** Density, not colour: the comfortable layout and the older, tighter one. Remembered. */
    static final int B = 0;
    static final int A = 1;

    static int dir = A;
    static boolean night = false;
    static float scale = 1f;
    /** The three content modes. Interface direction follows the primary language. */
    static final String AR = "ar", EN = "en_all", MIXED = "en_ui";
    static String lang = AR;

    static String normalizeLanguage(String code) {
        if (EN.equals(code)) return EN;
        if (MIXED.equals(code) || "en".equals(code)) return MIXED;
        return AR;
    }

    static boolean englishItems() {
        return EN.equals(lang);
    }

    static int BG, CARD, INK, MUTED, FAINT, LINE, ACCENT, ACCENT_SOFT, OK, OK_SOFT, TRACK;
    static int HEAD, HEAD_INK, HEAD_SUB, HEAD_LINE;
    static int R_CARD, R_BTN, R_CHIP, R_BADGE;
    static final int R_ICON = 11, R_HERO = 24;
    static int HERO_BG, HERO_END, HERO_INK, HERO_MUTED, HERO_TRACK, HERO_FILL;
    private static final int[] TILE_LIGHT = {0xFFFFE9E6, 0xFFFFF2D6, 0xFFE5F3E7, 0xFFE7EFFC};
    private static final int[] TILE_LIGHT_INK = {0xFF873E47, 0xFF735117, 0xFF245B43, 0xFF2E4D82};
    private static final int[] TILE_DARK = {0xFF38232D, 0xFF392E20, 0xFF173328, 0xFF1C2E47};
    private static final int[] TILE_DARK_INK = {0xFFF3B6B8, 0xFFF5C777, 0xFF9BD9AB, 0xFFABC8F7};

    private static final int[] TILE_LIGHT_END = {0xFFF6CFCF,0xFFF7DFAC,0xFFCBE5DA,0xFFD0E1F8};
    private static final int[] TILE_DARK_END = {0xFF512D3B,0xFF4B3A24,0xFF1D4A3C,0xFF263B5E};
    static int tileEnd(int i) { return (night ? TILE_DARK_END : TILE_LIGHT_END)[i]; }
    static int layered(int ink,int base) {
        int value=0xff000000;
        for(int shift=0;shift<=16;shift+=8) {
            int v=Math.round(((ink>>shift)&255)*.94f+((base>>shift)&255)*.06f);
            value |= v<<shift;
        }
        return value;
    }

    static int tileFill(int i) { return (night ? TILE_DARK : TILE_LIGHT)[i]; }
    static int tileInk(int i) { return (night ? TILE_DARK_INK : TILE_LIGHT_INK)[i]; }

    static int PAD_CARD, GAP_CARD, ROW_PAD, RING;
    /** How far a card sits above the ground. One value, used everywhere a card is raised. */
    static int ELEV_CARD = 2;
    /** Chrome heights: the bars and rows that are not the item text. Density moves these, not the type. */
    static int BAR_TOP, BAR_BOT, CHIP_PAD_Y, JUMP_PAD_Y, LIST_PAD_Y;
    static float T_H1, T_NAME, T_ITEM, T_GOOD, T_REF, T_BRIEF, T_META;
    static boolean BORDER;
    /** Fills: the colour of a badge or a bar. White text on any of these is readable in both modes. */
    static int CRIT, MAJ, MIN, OBS;
    /** Inks: the same four severities as text on a card, which is a different requirement. */
    static int CRIT_INK, MAJ_INK, MIN_INK, OBS_INK, OK_INK;
    /** The navy brand and the teal that means "touch this". */
    static int PRIMARY, PRIMARY_SOFT, TEAL, TEAL_SOFT;
    /** Spacing is a scale, not a habit: every gap in the app is one of these. */
    static final int SP4 = 4, SP8 = 8, SP12 = 12, SP16 = 16, SP24 = 24;
    /** Nothing in the field is set smaller than this, whatever the screen asked for. */
    static final float MIN_TEXT = 11f;
    /** A row a thumb can hit without looking. */
    static final int TOUCH = 48;

    static {
        use(A);
    }

    /** Applies a density and the palette for the current mode. Colour never depends on the density. */
    static void use(int d) {
        dir = d;
        palette();
        if (d == A) {
            R_CARD = 18; R_BTN = 13; R_CHIP = 10; R_BADGE = 8;
            PAD_CARD = 16; GAP_CARD = 12; ROW_PAD = 14; RING = 30;
            BAR_TOP = 6; BAR_BOT = 6; CHIP_PAD_Y = 6; JUMP_PAD_Y = 4; LIST_PAD_Y = 8;
            BORDER = false;
        } else {
            R_CARD = 12; R_BTN = 10; R_CHIP = 6; R_BADGE = 4;
            PAD_CARD = 10; GAP_CARD = 6; ROW_PAD = 9; RING = 30;
            BAR_TOP = 2; BAR_BOT = 2; CHIP_PAD_Y = 2; JUMP_PAD_Y = 2; LIST_PAD_Y = 4;
            BORDER = true;
        }
        // the type sizes are the same in both densities: what he complained about was headings eating
        // the screen, not the words being too big, so density must never shrink the text he reads
        T_H1 = 26; T_NAME = 20; T_ITEM = 16; T_GOOD = 13.5f; T_REF = 12; T_BRIEF = 17; T_META = 12.5f;
    }

    /**
     * The one palette. Navy is the brand and the top bar, white and a cool off-white are the surfaces,
     * teal is anything he touches, and the four severities keep their own colours because an inspector
     * reads them before he reads the words.
     */
    private static void palette() {
        HERO_BG = night ? 0xFF153855 : 0xFF0B2A4A;
        HERO_END = night ? 0xFF173343 : 0xFF104047;
        HERO_INK = 0xFFFFFFFF;
        HERO_MUTED = 0xFFC7D9E9;
        HERO_TRACK = 0xFF748EA3;
        HERO_FILL = 0xFFE5FEFB;
        if (!night) {
            BG = 0xFFF5F8FA;
            CARD = 0xFFFFFFFF;
            INK = 0xFF0E2136;
            MUTED = 0xFF46586B;
            FAINT = 0xFF5C7085;
            LINE = 0xFFDBE3EA;
            PRIMARY = 0xFF0B2A4A;
            PRIMARY_SOFT = 0xFFE6EEF6;
            TEAL = 0xFF0B7C77;
            TEAL_SOFT = 0xFFE1F1F0;
            ACCENT = TEAL;
            ACCENT_SOFT = TEAL_SOFT;
            OK = 0xFF177A52;
            OK_SOFT = 0xFFE4F2EA;
            TRACK = 0xFFE6ECF2;
            HEAD = 0xFF0B2A4A;
            HEAD_INK = 0xFFFFFFFF;
            HEAD_SUB = 0xFFA9BED2;
            HEAD_LINE = 0xFF1D3F63;
            CRIT = 0xFFC0392B; MAJ = 0xFF96601A; MIN = 0xFF7A6A1E; OBS = 0xFF40699B;
            CRIT_INK = CRIT; MAJ_INK = MAJ; MIN_INK = MIN; OBS_INK = OBS; OK_INK = OK;
        } else {
            BG = 0xFF0A121B;
            CARD = 0xFF121D28;
            INK = 0xFFEAF1F7;
            MUTED = 0xFFA3B4C4;
            FAINT = 0xFF8FA1B2;
            LINE = 0xFF1F2D3B;
            PRIMARY = 0xFF2E6FA8;
            PRIMARY_SOFT = 0xFF14253A;
            TEAL = 0xFF3FC3B6;
            TEAL_SOFT = 0xFF0F2E2C;
            ACCENT = TEAL;
            ACCENT_SOFT = TEAL_SOFT;
            OK = 0xFF177A52;
            OK_SOFT = 0xFF0E2A20;
            TRACK = 0xFF1B2734;
            HEAD = 0xFF060D15;
            HEAD_INK = 0xFFF3F7FA;
            HEAD_SUB = 0xFF9AAEBF;
            HEAD_LINE = 0xFF1F2D3B;
            // the fills stay dark enough to carry white text; the inks are the readable tints
            CRIT = 0xFFC0392B; MAJ = 0xFF96601A; MIN = 0xFF7A6A1E; OBS = 0xFF40699B;
            CRIT_INK = 0xFFF08A80; MAJ_INK = 0xFFE0A94F; MIN_INK = 0xFFD5C46A; OBS_INK = 0xFF93B7DC;
            OK_INK = 0xFF4BC38D;
        }
    }

    /** Reads the comfort settings and applies them. Every screen calls this before it builds. */
    static void apply(Context c) {
        android.content.SharedPreferences sp = c.getApplicationContext()
                .getSharedPreferences("jawla", Context.MODE_PRIVATE);
        scale = sp.getFloat("ui_scale", 1f);
        if (scale < 0.85f) scale = 0.85f;
        if (scale > 1.45f) scale = 1.45f;
        night = sp.getBoolean("night", false);
        lang = normalizeLanguage(sp.getString("ui_lang", AR));
        dir = sp.getInt("ui_dir", A);
        if (dir != A && dir != B) dir = A;
        Strings.load(AR.equals(lang) ? "ar" : "en");
        use(dir);
        if (c instanceof android.app.Activity) {
            android.view.Window window = ((android.app.Activity)c).getWindow();
            window.setStatusBarColor(HEAD);
            android.view.View decor = window.getDecorView();
            decor.setSystemUiVisibility(decor.getSystemUiVisibility() & ~android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
    }

    /** Locale for native date pickers and dialog controls on screens that opt in. */
    static Context localized(Context base) {
        String language = base.getSharedPreferences("jawla", Context.MODE_PRIVATE).getString("ui_lang", "ar");
        java.util.Locale locale = !AR.equals(normalizeLanguage(language)) ? java.util.Locale.US : new java.util.Locale("ar", "EG");
        android.content.res.Configuration c = new android.content.res.Configuration(base.getResources().getConfiguration());
        c.setLocale(locale);
        return base.createConfigurationContext(c);
    }

    static boolean rtl() {
        return AR.equals(normalizeLanguage(lang));
    }

    /** The layout direction every container asks for, so a language switch is one setting, not a rewrite. */
    static int layoutDir() {
        return rtl() ? android.view.View.LAYOUT_DIRECTION_RTL : android.view.View.LAYOUT_DIRECTION_LTR;
    }

    static int textDir() {
        return rtl() ? android.view.View.TEXT_DIRECTION_RTL : android.view.View.TEXT_DIRECTION_LTR;
    }

    static int gravityStart() {
        return rtl() ? android.view.Gravity.RIGHT : android.view.Gravity.LEFT;
    }

    static void setScale(Context c, float v) {
        c.getApplicationContext().getSharedPreferences("jawla", Context.MODE_PRIVATE)
                .edit().putFloat("ui_scale", v).apply();
        apply(c);
    }

    /** The density: A is the comfortable layout, B the tighter one. Remembered. */
    static void setDir(Context c, int d) {
        c.getApplicationContext().getSharedPreferences("jawla", Context.MODE_PRIVATE)
                .edit().putInt("ui_dir", d).apply();
        apply(c);
    }

    static void setNight(Context c, boolean v) {
        c.getApplicationContext().getSharedPreferences("jawla", Context.MODE_PRIVATE)
                .edit().putBoolean("night", v).apply();
        apply(c);
    }

    static void setLang(Context c, String code) {
        c.getApplicationContext().getSharedPreferences("jawla", Context.MODE_PRIVATE)
                .edit().putString("ui_lang", normalizeLanguage(code)).apply();
        apply(c);
    }

    /** WCAG 2.1 relative luminance of a colour. */
    static double luminance(int color) {
        double[] c = new double[3];
        int[] raw = {(color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF};
        for (int i = 0; i < 3; i++) {
            double v = raw[i] / 255.0;
            c[i] = v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
        }
        return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2];
    }

    /** WCAG 2.1 contrast ratio between two opaque colours, 1.0 to 21.0. */
    static double contrast(int a, int b) {
        double la = luminance(a), lb = luminance(b);
        double hi = Math.max(la, lb), lo = Math.min(la, lb);
        return (hi + 0.05) / (lo + 0.05);
    }
}
