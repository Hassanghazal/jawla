package com.hassan.jawla;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;

/**
 * «التحليلات»: what the closed sessions on this phone actually say, read out as numbers.
 *
 * Everything here is computed from Sessions.Snapshot. Nothing is stored except his own verdict on a
 * pair of similar notes, which lives in State under its own key. There is no trend line and no
 * chart for its own sake: each figure is printed, and the bars are a row of blocks next to it.
 */
public class Analytics {

    /** Below this many closed sessions there is nothing honest to say, so the screen says that. */
    public static final int MIN_SESSIONS = 3;

    /** How similar two notes must be before they are offered as a pair. */
    public static final double SIMILAR_AT = 0.5;

    public static class Repeated {
        public String code = "", id = "", text = "", areaName = "";
        public int sessions;
        /** The last three dates it was found, newest first. */
        public ArrayList<Long> dates = new ArrayList<Long>();
        public int criticals;
        public boolean persistent;
    }

    public static class Rate {
        public String name = "";
        public int findings, repeats, pct;
    }

    public static class Deteriorating {
        public String code = "", name = "";
        public int first, last, drop;
        public ArrayList<Integer> steps = new ArrayList<Integer>();
    }

    public static class TrendPoint {
        public String sessionId="";
        public long at;
        public String name = "";
        public int crit, maj, min, obs;
    }

    public static class Pair {
        public String codeA = "", idA = "", noteA = "", codeB = "", idB = "", noteB = "";
        public int score;
    }

    public static class Report {
        public int sessions;
        public boolean enough;
        public ArrayList<Repeated> repeated = new ArrayList<Repeated>();
        public Rate overall = new Rate();
        public ArrayList<Rate> byArea = new ArrayList<Rate>();
        public ArrayList<Repeated> repeatCriticals = new ArrayList<Repeated>();
        public ArrayList<Deteriorating> deteriorating = new ArrayList<Deteriorating>();
        public ArrayList<TrendPoint> trend = new ArrayList<TrendPoint>();
        public Rate effectiveness = new Rate();
        public ArrayList<Pair> similar = new ArrayList<Pair>();
        public int itemsWithFindings, itemsRepeated;
    }

    /**
     * What one or two closed sessions do hold: the plain counts, no rate and no trend.
     *
     * The full report refuses to compute below three sessions, which is right, but a screen that then
     * shows nothing is wrong too. This walks the same snapshots and counts what is actually there, so
     * the screen can say «جلسة واحدة، وفيها كذا» instead of inventing a trend from one point.
     */
    public static class Basics {
        public int sessions, findings, crit, maj, min, obs, itemsWithFindings, areasTouched, oks, na;
    }

    public static Basics basics(ArrayList<Sessions.Snapshot> snapshots, State state,
                                ArrayList<Content.Area> content) {
        Basics b = new Basics();
        if (snapshots == null) return b;
        b.sessions = snapshots.size();
        java.util.HashSet<String> items = new java.util.HashSet<String>();
        java.util.HashSet<String> areas = new java.util.HashSet<String>();
        for (Sessions.Snapshot sn : snapshots) {
            JSONObject all = sn == null || sn.json == null ? null : sn.json.optJSONObject("areas");
            if (all == null) continue;
            for (java.util.Iterator<String> ic = all.keys(); ic.hasNext(); ) {
                String code = ic.next();
                JSONObject one = all.optJSONObject(code);
                if (one == null) continue;
                boolean touched = false;
                for (java.util.Iterator<String> ii = one.keys(); ii.hasNext(); ) {
                    String id = ii.next();
                    JSONObject e = one.optJSONObject(id);
                    if (e == null) continue;
                    String sev = e.optString("sev", "");
                    boolean ok = e.optBoolean("ok", false);
                    boolean na = e.optBoolean("na", false);
                    if (sev.length() == 0 && !ok && !na) continue;
                    touched = true;
                    if (na) {
                        b.na++;
                        continue;
                    }
                    if (sev.length() == 0) {
                        b.oks++;
                        continue;
                    }
                    b.findings++;
                    items.add(code + "/" + id);
                    String k = Model.sevKey(sev);
                    if ("Critical".equals(k)) b.crit++;
                    else if ("Major".equals(k)) b.maj++;
                    else if ("Minor".equals(k)) b.min++;
                    else b.obs++;
                }
                if (touched) areas.add(code);
            }
        }
        b.itemsWithFindings = items.size();
        b.areasTouched = areas.size();
        return b;
    }

    /** The one line that says how the recurrence rate is worked out, printed on the screen. */
    public static String formula(boolean en) {
        if (en) {
            return "Recurrence rate = findings that had already appeared in an earlier closed session for the same item "
                    + "÷ all findings in the sessions after the first. The first session cannot be a repeat of anything.";
        }
        return Strings.t("l10n.analytics.2482aac07")
                + Strings.t("l10n.analytics.8da227d3a");
    }

    /** The line under the effectiveness figure, saying what it measures and what it is not. */
    public static String effectivenessNote(boolean en) {
        if (en) {
            return "Share of items that came back as a finding after the first time they were recorded. "
                    + "It measures recurrence only; it is not a corrective-action tracker and says nothing about why.";
        }
        return Strings.t("l10n.analytics.319eefbcb")
                + Strings.t("l10n.analytics.7bd8d8785");
    }

    // ---------------------------------------------------------------- reading the closed sessions

    private static int complianceOf(JSONObject area) {
        int oks = 0, finds = 0;
        for (java.util.Iterator<String> it = area.keys(); it.hasNext(); ) {
            JSONObject e = area.optJSONObject(it.next());
            if (e == null) continue;
            if (e.optString("sev", "").length() > 0) finds++;
            else if (e.optBoolean("ok", false)) oks++;
        }
        if (oks + finds == 0) return -1;   // the area was not inspected in this session
        return oks * 100 / (oks + finds);
    }

    private static JSONObject areasOf(Sessions.Snapshot s) {
        return s == null || s.json == null ? null : s.json.optJSONObject("areas");
    }

    public static Report run(ArrayList<Sessions.Snapshot> snapshots, State state, ArrayList<Content.Area> content) {
        HashMap<String, String> codeNames = new HashMap<String, String>();
        if (content != null) {
            for (Content.Area a : content) if (a != null && a.code != null) codeNames.put(a.code, a.name);
        }
        Report r = new Report();
        r.sessions = snapshots == null ? 0 : snapshots.size();
        r.enough = r.sessions >= MIN_SESSIONS;
        if (!r.enough) return r;

        // oldest first, so "an earlier session" means what it says
        ArrayList<Sessions.Snapshot> old = new ArrayList<Sessions.Snapshot>(snapshots);
        java.util.Collections.sort(old, new java.util.Comparator<Sessions.Snapshot>() {
            public int compare(Sessions.Snapshot a, Sessions.Snapshot b) {
                return a.start == b.start ? 0 : (a.start < b.start ? -1 : 1);
            }
        });

        // every finding, in order, with the sessions that carried it
        HashMap<String, ArrayList<long[]>> seen = new HashMap<String, ArrayList<long[]>>();  // key -> {start, sevIsCrit}
        HashMap<String, String> itemArea = new HashMap<String, String>();
        HashMap<String, String> areaNames = new HashMap<String, String>();
        int allFindings = 0, repeatFindings = 0, laterFindings = 0;
        LinkedHashMap<String, int[]> perArea = new LinkedHashMap<String, int[]>();  // name -> {findings, repeats}

        for (int si = 0; si < old.size(); si++) {
            Sessions.Snapshot sn = old.get(si);
            JSONObject areas = areasOf(sn);
            if (areas == null) continue;
            TrendPoint tp = new TrendPoint();
            tp.at = sn.end > 0 ? sn.end : sn.start;
            tp.sessionId=sn.id;
            tp.name = sn.title();
            for (java.util.Iterator<String> ic = areas.keys(); ic.hasNext(); ) {
                String code = ic.next();
                JSONObject area = areas.optJSONObject(code);
                if (area == null) continue;
                String areaName = codeNames.containsKey(code) ? codeNames.get(code) : code;
                areaNames.put(code, areaName);
                for (java.util.Iterator<String> ii = area.keys(); ii.hasNext(); ) {
                    String id = ii.next();
                    JSONObject e = area.optJSONObject(id);
                    if (e == null) continue;
                    String sev = e.optString("sev", "");
                    if (sev.length() == 0) continue;
                    String k = Model.sevKey(sev);
                    if ("Critical".equals(k)) tp.crit++;
                    else if ("Major".equals(k)) tp.maj++;
                    else if ("Minor".equals(k)) tp.min++;
                    else tp.obs++;

                    allFindings++;
                    String key = code + "/" + id;
                    itemArea.put(key, code);
                    ArrayList<long[]> list = seen.get(key);
                    if (list == null) {
                        list = new ArrayList<long[]>();
                        seen.put(key, list);
                    }
                    boolean crit = "Critical".equals(k);
                    if (si > 0) laterFindings++;   // every finding after the first session is in the denominator
                    if (!list.isEmpty()) {
                        repeatFindings++;
                        int[] pa = perArea.get(areaName);
                        if (pa == null) {
                            pa = new int[2];
                            perArea.put(areaName, pa);
                        }
                        pa[1]++;
                    }
                    if (si > 0) {
                        int[] pa = perArea.get(areaName);
                        if (pa == null) {
                            pa = new int[2];
                            perArea.put(areaName, pa);
                        }
                        pa[0]++;
                    }
                    list.add(new long[]{tp.at, crit ? 1 : 0});
                }
            }
            r.trend.add(tp);
        }

        r.overall.findings = allFindings;
        r.overall.repeats = repeatFindings;
        r.overall.name = Strings.t("l10n.analytics.11fdef2dc");
        r.overall.pct = laterFindings == 0 ? 0 : repeatFindings * 100 / laterFindings;
        for (java.util.Map.Entry<String, int[]> e : perArea.entrySet()) {
            Rate rate = new Rate();
            rate.name = e.getKey();
            rate.findings = e.getValue()[0];
            rate.repeats = e.getValue()[1];
            rate.pct = rate.findings == 0 ? 0 : rate.repeats * 100 / rate.findings;
            r.byArea.add(rate);
        }
        java.util.Collections.sort(r.byArea, new java.util.Comparator<Rate>() {
            public int compare(Rate a, Rate b) {
                return a.pct == b.pct ? 0 : (a.pct > b.pct ? -1 : 1);
            }
        });

        // the repeated items, the persistent criticals and the effectiveness figure
        for (java.util.Map.Entry<String, ArrayList<long[]>> e : seen.entrySet()) {
            ArrayList<long[]> list = e.getValue();
            if (list.size() < 2) continue;
            String code = itemArea.get(e.getKey());
            String id = e.getKey().substring(e.getKey().indexOf('/') + 1);
            Repeated rep = new Repeated();
            rep.code = code;
            rep.id = id;
            rep.areaName = areaNames.containsKey(code) ? areaNames.get(code) : code;
            rep.sessions = list.size();
            for (int i = list.size() - 1; i >= 0 && rep.dates.size() < 3; i--) rep.dates.add(list.get(i)[0]);
            int crit = 0;
            for (long[] one : list) if (one[1] == 1) crit++;
            rep.criticals = crit;
            rep.persistent = isConsecutive(seen, e.getKey(), code, id, old);
            r.repeated.add(rep);
            if (crit >= 2) r.repeatCriticals.add(rep);
            r.itemsRepeated++;
        }
        r.itemsWithFindings = seen.size();
        r.effectiveness.findings = seen.size();
        r.effectiveness.repeats = r.itemsRepeated;
        r.effectiveness.pct = seen.isEmpty() ? 0 : r.itemsRepeated * 100 / seen.size();
        java.util.Collections.sort(r.repeated, new java.util.Comparator<Repeated>() {
            public int compare(Repeated a, Repeated b) {
                if (a.sessions != b.sessions) return b.sessions - a.sessions;
                long da = a.dates.isEmpty() ? 0 : a.dates.get(0);
                long db = b.dates.isEmpty() ? 0 : b.dates.get(0);
                return da == db ? 0 : (da > db ? -1 : 1);
            }
        });
        while (r.repeated.size() > 10) r.repeated.remove(r.repeated.size() - 1);
        java.util.Collections.sort(r.repeatCriticals, new java.util.Comparator<Repeated>() {
            public int compare(Repeated a, Repeated b) {
                return b.sessions - a.sessions;
            }
        });

        // the areas that got worse across the last three sessions they were inspected in
        LinkedHashMap<String, ArrayList<Integer>> history = new LinkedHashMap<String, ArrayList<Integer>>();
        for (Sessions.Snapshot sn : old) {
            JSONObject areas = areasOf(sn);
            if (areas == null) continue;
            for (java.util.Iterator<String> ic = areas.keys(); ic.hasNext(); ) {
                String code = ic.next();
                JSONObject area = areas.optJSONObject(code);
                if (area == null) continue;
                int c = complianceOf(area);
                if (c < 0) continue;
                ArrayList<Integer> h = history.get(code);
                if (h == null) {
                    h = new ArrayList<Integer>();
                    history.put(code, h);
                }
                h.add(c);
            }
        }
        for (java.util.Map.Entry<String, ArrayList<Integer>> e : history.entrySet()) {
            ArrayList<Integer> h = e.getValue();
            if (h.size() < 3) continue;
            int a = h.get(h.size() - 3), b = h.get(h.size() - 2), c = h.get(h.size() - 1);
            if (b >= a || c >= b) continue;   // it has to fall at every step, not just end lower
            Deteriorating d = new Deteriorating();
            d.code = e.getKey();
            d.name = areaNames.containsKey(d.code) ? areaNames.get(d.code) : d.code;
            d.first = a;
            d.last = c;
            d.drop = a - c;
            d.steps.add(a);
            d.steps.add(b);
            d.steps.add(c);
            r.deteriorating.add(d);
        }
        java.util.Collections.sort(r.deteriorating, new java.util.Comparator<Deteriorating>() {
            public int compare(Deteriorating a, Deteriorating b) {
                return b.drop - a.drop;
            }
        });

        r.similar = similarPairs(old, state);
        return r;
    }

    /** True when the item had a finding in three sessions in a row, counting only sessions where its area was opened. */
    private static boolean isConsecutive(HashMap<String, ArrayList<long[]>> seen, String key, String code,
                                         String id, ArrayList<Sessions.Snapshot> old) {
        int run = 0, best = 0;
        ArrayList<Long> at = new ArrayList<Long>();
        for (long[] one : seen.get(key)) at.add(one[0]);
        for (Sessions.Snapshot sn : old) {
            long t = sn.end > 0 ? sn.end : sn.start;
            JSONObject areas = areasOf(sn);
            if (areas == null) continue;
            JSONObject area = areas.optJSONObject(code);
            if (area == null) continue;
            boolean here = false;
            for (Long a : at) if (a == t) here = true;
            if (here) {
                run++;
                best = Math.max(best, run);
            } else {
                run = 0;
            }
        }
        return best >= 3;
    }

    // ---------------------------------------------------------------- similar notes under different items

    /** Strips what makes two Arabic notes look different when they are not: marks, tatweel, punctuation. */
    public static String normalise(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0x064B && c <= 0x065F) continue;   // tashkeel
            if (c == 0x0640) continue;                   // tatweel
            if (c >= 0x0610 && c <= 0x061A) continue;
            if (c == 'أ' || c == 'إ' || c == 'آ' || c == 'ٱ') c = 'ا';
            if (c == 'ى') c = 'ي';
            if (c == 'ة') c = 'ه';
            if (c == 'ؤ') c = 'و';
            if (c == 'ئ') c = 'ي';
            if (c == 'ء') continue;
            boolean punct = (c >= '!' && c <= '/') || (c >= ':' && c <= '@') || (c >= '[' && c <= '`')
                    || (c >= '{' && c <= '~') || c == '،' || c == '؛' || c == '؟' || c == '«' || c == '»'
                    || c == '…' || c == 'ـ';
            if (punct) {
                b.append(' ');
                continue;
            }
            b.append(c);
        }
        return b.toString().replaceAll("\\s+", " ").trim();
    }

    /** Token overlap: shared distinct words over the larger of the two sets, in tenths of a percent. */
    public static int similarity(String a, String b) {
        String na = normalise(a), nb = normalise(b);
        if (na.length() == 0 || nb.length() == 0) return 0;
        HashSet<String> ta = new HashSet<String>(java.util.Arrays.asList(na.split(" ")));
        HashSet<String> tb = new HashSet<String>(java.util.Arrays.asList(nb.split(" ")));
        ta.remove("");
        tb.remove("");
        if (ta.isEmpty() || tb.isEmpty()) return 0;
        int shared = 0;
        for (String w : ta) if (tb.contains(w)) shared++;
        int bigger = Math.max(ta.size(), tb.size());
        return shared * 100 / bigger;
    }

    /** The pairs worth showing him: two different items, similar notes, and not one he already judged. */
    private static ArrayList<Pair> similarPairs(ArrayList<Sessions.Snapshot> old, State state) {
        ArrayList<String[]> notes = new ArrayList<String[]>();   // {code, id, note}
        HashSet<String> done = new HashSet<String>();
        for (Sessions.Snapshot sn : old) {
            JSONObject areas = areasOf(sn);
            if (areas == null) continue;
            for (java.util.Iterator<String> ic = areas.keys(); ic.hasNext(); ) {
                String code = ic.next();
                JSONObject area = areas.optJSONObject(code);
                if (area == null) continue;
                for (java.util.Iterator<String> ii = area.keys(); ii.hasNext(); ) {
                    String id = ii.next();
                    JSONObject e = area.optJSONObject(id);
                    if (e == null) continue;
                    String note = e.optString("note", "");
                    if (note.trim().length() < 12) continue;
                    String key = code + "/" + id;
                    if (done.contains(key)) continue;
                    done.add(key);
                    notes.add(new String[]{code, id, note});
                }
            }
        }
        ArrayList<Pair> out = new ArrayList<Pair>();
        for (int i = 0; i < notes.size(); i++) {
            for (int j = i + 1; j < notes.size(); j++) {
                String[] a = notes.get(i), b = notes.get(j);
                if (a[0].equals(b[0]) && a[1].equals(b[1])) continue;
                int score = similarity(a[2], b[2]);
                if (score < (int) (SIMILAR_AT * 100)) continue;
                String pairKey = a[0] + "/" + a[1] + "|" + b[0] + "/" + b[1];
                if (state != null && state.pairVerdict(pairKey).length() > 0) continue;
                Pair p = new Pair();
                p.codeA = a[0];
                p.idA = a[1];
                p.noteA = a[2];
                p.codeB = b[0];
                p.idB = b[1];
                p.noteB = b[2];
                p.score = score;
                out.add(p);
                if (out.size() >= 8) return out;
            }
        }
        return out;
    }

    public static String pairKey(Pair p) {
        return p.codeA + "/" + p.idA + "|" + p.codeB + "/" + p.idB;
    }
}
