package com.hassan.jawla;

/**
 * The seven destinations, as data: the string key of each, and the name of the screen that is not
 * built yet behind it (null when the screen exists). Kept apart from the bar itself so the harness can
 * check the shape of the navigation without compiling Android screens.
 */
public final class Dests {

    /** The order he reads them in, right to left. */
    public static final String[] KEYS = {
            "nav.dashboard", "nav.inspections", "nav.qualitylog", "nav.capa",
            "nav.analytics", "nav.reports", "nav.settings",
    };

    /** The soon-screen id for a destination that is not built yet, or null. */
    public static final String[] SOON = {
            null, null, null, null, null, null, null,
    };

    public static int count() {
        return KEYS.length;
    }

    /** How many destinations are still a "not built yet" screen. */
    public static int soonCount() {
        int n = 0;
        for (String s : SOON) if (s != null) n++;
        return n;
    }

    public static String keyAt(int i) {
        return KEYS[i];
    }

    public static String soonAt(int i) {
        return SOON[i];
    }

    /** The position of a key in the bar, or -1. */
    public static int indexOf(String key) {
        for (int i = 0; i < KEYS.length; i++) if (KEYS[i].equals(key)) return i;
        return -1;
    }
}
