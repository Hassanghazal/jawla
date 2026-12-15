package com.hassan.jawla;

/** Lengths as a listener reads them: 0:07, 1:42. Plain digits, so no language reorders them. */
public final class Clock {
    private Clock() { }

    public static String of(long ms) {
        if (ms <= 0) return "0:00";
        long total = Math.round(ms / 1000.0);
        long m = total / 60, s = total % 60;
        return m + ":" + (s < 10 ? "0" + s : String.valueOf(s));
    }
}
