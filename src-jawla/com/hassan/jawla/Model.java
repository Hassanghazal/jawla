package com.hassan.jawla;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;

/**
 * Every number a screen shows, computed in one place from stored state.
 * Pure Java on purpose: the JVM harness in test-jawla runs this exact code, so a test
 * that passes here is testing what the screens render.
 */
public class Model {

    /**
     * Counts read from the content, item by item. Reading the stored marks alone would let an id that
     * a later content drop removed keep inflating a number it can no longer be cleared from.
     */
    public static class Count {
        public int ok, finds, crit, maj, min, obs, follows, na;
    }

    public static Count count(Content.Area a, State s) {
        return count(a, s, a.items);
    }

    /** The same count over a subset of the area, so a focused tour is measured on its own items. */
    public static Count count(Content.Area a, State s, java.util.List<Content.Item> items) {
        Count c = countJson(a, s.raw(a.code), items);
        for (Content.Item it : items) {
            if (s.follow(a.code, it.id)) c.follows++;
        }
        return c;
    }

    /**
     * The same count read straight from a saved area's JSON, so a closed session can be measured
     * without a Context and by exactly the code the live screen uses.
     */
    public static Count countJson(Content.Area a, JSONObject areaJson) {
        return countJson(a, areaJson, a.items);
    }

    public static Count countJson(Content.Area a, JSONObject areaJson, java.util.List<Content.Item> items) {
        Count c = new Count();
        if (areaJson == null || items == null) return c;
        for (Content.Item it : items) {
            JSONObject e = areaJson.optJSONObject(it.id);
            if (e == null) continue;
            if (e.optBoolean("na", false)) {
                c.na++;
                continue;
            }
            String sev = e.optString("sev", "");
            if (sev.length() > 0) {
                c.finds++;
                String k = sevKey(sev);
                if ("Critical".equals(k)) c.crit++;
                else if ("Major".equals(k)) c.maj++;
                else if ("Minor".equals(k)) c.min++;
                else c.obs++;
            } else if (e.optBoolean("ok", false)) {
                c.ok++;
            }
        }
        return c;
    }

    /**
     * The four states an item can be in, and the one place that decides which one it is in.
     * Every screen, the guard, the search badge and the counters read this, so "checked" and
     * "remaining" can never disagree with each other again.
     */
    /**
     * {open, overdue} findings for the reminder: open until its status is closed, overdue once its
     * due date is before today. Read from the item findings themselves, never from a cached number.
     */
    public static int[] openAndOverdue(ArrayList<Content.Area> areas, State s, String today) {
        int open = 0, late = 0;
        for (Content.Area a : areas) {
            if (a == null || a.error != null) continue;
            for (Content.Item it : a.items) {
                if (s.findingSev(a.code, it.id) == null) continue;
                if (State.DONE.equals(s.status(a.code, it.id))) continue;
                open++;
                String due = s.due(a.code, it.id);
                if (due != null && due.length() >= 10 && today != null && due.compareTo(today) < 0) late++;
            }
        }
        return new int[]{open, late};
    }

    public static final int OPEN = 0, MARK_OK = 1, MARK_FIND = 2, MARK_NA = 3;

    /** N/A first: it is the state that removes an item from the denominator. */
    public static int itemState(String code, String id, State s) {
        if (s.naReason(code, id) != null) return MARK_NA;
        if (s.findingSev(code, id) != null) return MARK_FIND;
        if (s.isOk(code, id)) return MARK_OK;
        return OPEN;
    }

    public static int itemState(Content.Item it, Content.Area a, State s) {
        return itemState(a.code, it.id, s);
    }

    /** Checked = marked good + finding + not applicable. Remaining is the rest. One definition. */
    public static int checkedCount(Count c) {
        return c.ok + c.finds + c.na;
    }

    /** Home header and session strip totals. */
    public static class Totals {
        public int areas, totalItems, totalCore, checked, remaining, oks, finds, locked, follows, na;
        /** Areas that have at least one mark or finding. */
        public int covered;
        public int crit, maj, min, obs;
        /** Areas a focused tour narrowed, so the header can say the totals are scoped. */
        public int scopedAreas;
        public boolean scoped;
    }

    public static Totals totals(ArrayList<Content.Area> areas, State s) {
        Totals t = new Totals();
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            t.areas++;
            ArrayList<Content.Item> scoped = Scope.list(s.focus(), a);
            t.totalItems += scoped.size();
            t.totalCore += Scope.coreCount(scoped);
            Count c = count(a, s, scoped);
            t.oks += c.ok;
            t.finds += c.finds;
            t.checked += checkedCount(c);
            t.follows += c.follows;
            t.na += c.na;
            if (s.done(a.code)) t.locked++;
            if (checkedCount(c) > 0) t.covered++;
            t.scopedAreas += scoped.size() == a.items.size() ? 0 : 1;
            t.crit += c.crit;
            t.maj += c.maj;
            t.min += c.min;
            t.obs += c.obs;
        }
        t.remaining = Math.max(t.totalItems - t.checked, 0);
        t.scoped = Scope.active(s.focus());
        return t;
    }

    /**
     * The counts behind the six quick filters. Computed here, not in the screen, so the filter bar,
     * the header line and the summary box are all reading the same numbers.
     */
    public static class Filters {
        public int all, core, heavy, rest, notes, follow;
    }

    public static Filters filters(Content.Area a, State s) {
        Filters f = new Filters();
        if (a == null) return f;
        for (Content.Item it : a.items) {
            f.all++;
            if (it.core) f.core++;
            if ("Critical".equalsIgnoreCase(it.sev) || "Major".equalsIgnoreCase(it.sev)) f.heavy++;
            int st = itemState(a.code, it.id, s);
            if (st == OPEN) f.rest++;
            if (st == MARK_FIND) f.notes++;
            if (s.follow(a.code, it.id)) f.follow++;
        }
        return f;
    }

    /**
     * The next item that is still open, walking the order the screen is showing.
     *
     * The list handed in is what the filter shows, so «البند اللي بعده» can never land on an item
     * the filter is hiding. It starts after {@code fromId} (the item he was last standing on), wraps
     * once, and returns null when everything in that list is already marked.
     */
    public static String nextOpenId(Content.Area a, State s, ArrayList<Content.Item> shown,
                                    String fromId, boolean criticalOnly) {
        if (a == null || shown == null || shown.isEmpty()) return null;
        int start = -1;
        for (int i = 0; i < shown.size(); i++) {
            if (shown.get(i).id.equals(fromId)) {
                start = i;
                break;
            }
        }
        for (int k = 1; k <= shown.size(); k++) {
            Content.Item it = shown.get((start + k + shown.size()) % shown.size());
            if (itemState(a.code, it.id, s) != OPEN) continue;
            if (criticalOnly && !"Critical".equalsIgnoreCase(it.sev)) continue;
            return it.id;
        }
        return null;
    }

    /** How many items in this list are still open, so the jump button can say what it will do. */
    public static int openCount(Content.Area a, ArrayList<Content.Item> shown, State s, boolean criticalOnly) {
        int n = 0;
        if (a == null || shown == null) return 0;
        for (Content.Item it : shown) {
            if (itemState(a.code, it.id, s) != OPEN) continue;
            if (criticalOnly && !"Critical".equalsIgnoreCase(it.sev)) continue;
            n++;
        }
        return n;
    }


    // ---- the tour: mode, triggers, sections and order ----

    public static final int MODE_QUICK = 0, MODE_FULL = 1;
    public static final int ORDER_DEFAULT = 0, ORDER_CRIT_FIRST = 1;

    /** The fixed vocabulary a content item may carry in `triggers`, and its Arabic label. */
    public static final String[] TRIGGER_KEYS = {"changeover", "maintenance", "deviation", "first_batch", "rare_machine"};
    private static final String[] TRIGGER_LABELS = {"l10n.model.b9c7d77b6", "l10n.model.cf947ed2a", "l10n.model.049eba783", "l10n.model.1d0a22dd0", "l10n.model.aa0399003"};

    public static boolean validTrigger(String key) {
        if (key == null) return false;
        for (String k : TRIGGER_KEYS) if (k.equals(key)) return true;
        return false;
    }

    public static String triggerName(String key) {
        for (int i = 0; i < TRIGGER_KEYS.length; i++) if (TRIGGER_KEYS[i].equals(key)) return Strings.t(TRIGGER_LABELS[i]);
        return key == null ? "" : key;
    }

    /**
     * The area name as the compact header can carry it: the Arabic part only.
     *
     * The shipped names are bilingual, in both orders: «غرفة التحبيب الرطب - Moritz high-shear granulator
     * (Wet Granulation)» and «Robotainer (خلاط البين الدوّار)». A phone header cannot hold both, and cutting
     * the whole string at a character count lands inside a Latin parenthetical and leaves a fragment like
     * «...tion)» on screen, which reads as a bug. So the longest Arabic run wins, trimmed of brackets and
     * separators. A name with no Arabic at all is cut at a word boundary with one ellipsis, and a bracket
     * is never left open.
     */
    public static String shortAreaName(String name) {
        if (name == null) return "";
        String n = name.trim();
        if (n.length() == 0) return "";

        int bestFrom = -1, bestLen = 0;
        int i = 0;
        while (i < n.length()) {
            if (isArabic(n.charAt(i))) {
                int from = i;
                int last = i;
                while (i < n.length() && (isArabic(n.charAt(i)) || n.charAt(i) == ' ')) {
                    if (isArabic(n.charAt(i))) last = i;
                    i++;
                }
                int len = last - from + 1;
                if (len > bestLen) {
                    bestLen = len;
                    bestFrom = from;
                }
            } else {
                i++;
            }
        }
        if (bestFrom >= 0 && bestLen >= 3) {
            String ar = n.substring(bestFrom, bestFrom + bestLen).trim();
            if (ar.length() <= 30) return ar;
            String head = ar.substring(0, 30);
            int sp = head.lastIndexOf(' ');
            if (sp > 10) head = head.substring(0, sp);
            return head.trim() + "…";
        }

        // nothing Arabic in it: cut at a word boundary, one ellipsis, no open bracket
        if (n.length() <= 28) return n;
        String head = n.substring(0, 28);
        int sp = head.lastIndexOf(' ');
        if (sp > 10) head = head.substring(0, sp);
        return head.trim() + "…";
    }

    private static boolean isArabic(char ch) {
        return ch >= 0x0600 && ch <= 0x06FF;
    }

    /** True when the item is worth showing today: no triggers at all, or one of its triggers is on. */
    public static boolean showsToday(Content.Item it, State s, String code) {
        if (it == null) return false;
        if (it.triggers.isEmpty()) return true;
        for (String t : it.triggers) if (s.trigger(code, t)) return true;
        return false;
    }

    /**
     * The items the tour shows, in the order the screen draws them: the mode first (سريعة keeps the
     * core items only), then the triggers, then the quick filter, then the order option. Everything
     * downstream (the list, the jump, auto-advance) reads this one list, so nothing hidden can be
     * reached by accident.
     */
    public static ArrayList<Content.Item> tourList(Content.Area a, State s, int mode, int filter, int order) {
        ArrayList<Content.Item> out = new ArrayList<Content.Item>();
        if (a == null || a.error != null) return out;
        for (Content.Item it : a.items) {
            if (!Scope.includes(s.focus(), a.code, it.id, it.core)) continue;
            if (mode == MODE_QUICK && !it.core) continue;
            if (!showsToday(it, s, a.code)) continue;
            int st = itemState(a.code, it.id, s);
            boolean heavy = "Critical".equalsIgnoreCase(it.sev) || "Major".equalsIgnoreCase(it.sev);
            if (filter == 1) {
                if (!it.core) continue;
            } else if (filter == 2) {
                if (!heavy) continue;
            } else if (filter == 3) {
                if (st != OPEN) continue;
            } else if (filter == 4) {
                if (st != MARK_FIND) continue;
            } else if (filter == 5) {
                if (!s.follow(a.code, it.id)) continue;
            }
            out.add(it);
        }
        if (order == ORDER_CRIT_FIRST) {
            // stable: the open critical items move to the front, everything else keeps its place
            ArrayList<Content.Item> crit = new ArrayList<Content.Item>();
            ArrayList<Content.Item> rest = new ArrayList<Content.Item>();
            for (Content.Item it : out) {
                boolean openCrit = itemState(a.code, it.id, s) == OPEN
                        && "Critical".equalsIgnoreCase(it.sev);
                if (openCrit) crit.add(it);
                else rest.add(it);
            }
            crit.addAll(rest);
            return crit;
        }
        return out;
    }

    /** How many items in this area are waiting on a condition that is not on today. */
    public static int hiddenByTrigger(Content.Area a, State s, int mode) {
        int n = 0;
        if (a == null || a.error != null) return 0;
        for (Content.Item it : a.items) {
            if (mode == MODE_QUICK && !it.core) continue;
            if (!showsToday(it, s, a.code)) n++;
        }
        return n;
    }

    /** How many items in this area carry any trigger at all, so the row can say whether it is live. */
    public static int withTriggers(Content.Area a) {
        int n = 0;
        if (a == null) return 0;
        for (Content.Item it : a.items) if (!it.triggers.isEmpty()) n++;
        return n;
    }

    public static final String OTHER_SECTION = Strings.t("l10n.model.048b18bc8", false);

    /** The tags the content uses most, in the order the sections are drawn when they all appear. */
    public static final String[] TAG_KEYS = {
            "equipment", "cleaning", "documentation", "materials", "ipc", "labels", "safety", "people",
            "calibration", "pest", "gowning", "utilities", "waste", "data_integrity", "surfaces", "storage",
            "water", "sampling", "records", "housekeeping", "hvac", "monitoring", "traceability", "training",
            "security", "access", "segregation", "sop", "line-clearance", "maintenance", "glass", "lighting",
            "fire", "ppe", "weighing", "filter", "door", "drain", "walls", "ceiling", "floor", "gdp"
    };
    private static final String[] TAG_LABELS = {
            "l10n.model.79b99dc6e", "l10n.model.b7c961751", "l10n.model.4e2d0d72a", "l10n.model.93d067b7f", "l10n.model.2c36bda0f", "l10n.model.b98e51ae6", "l10n.model.808203325", "l10n.model.9f2df85bf",
            "l10n.model.934e6ab31", "l10n.model.f923f667a", "l10n.model.3ad7df794", "l10n.model.b8bed3b19", "l10n.model.a20b9b278", "l10n.model.121b3cf04", "l10n.model.e03123b8b", "l10n.model.c36dc83da",
            "l10n.model.7831ea589", "l10n.model.a56fab79f", "l10n.model.6ac3c592c", "l10n.model.4f6d12f5e", "l10n.model.7c9d9bef1", "l10n.model.b1f6bc266", "l10n.model.3e648ed5b", "l10n.model.cb5722043",
            "l10n.model.b5ae7ef3f", "l10n.model.c9cbc8b2e", "l10n.model.ac0f0373b", "l10n.model.8edfb81a3", "l10n.model.bcc0974ff", "l10n.model.cf947ed2a", "l10n.model.e1492d63c", "l10n.model.bb56f23c9",
            "l10n.model.01d6926fb", "l10n.model.b1d4ad419", "l10n.model.fd69aeb42", "l10n.model.1cd514b2e", "l10n.model.b60fc2c47", "l10n.model.efb0540fb", "l10n.model.4b4d64280", "l10n.model.4f772b5cb", "l10n.model.2583b19a0", "l10n.model.dcca4a9e1"
    };

    /** The Arabic name of a content tag, for the section headers. Unknown tags fall to the catch-all. */
    public static String sectionName(String tag) {
        if (tag == null) return OTHER_SECTION;
        // the content ships its own tag-to-section map; the built-in table is only for when it is absent
        if (!Content.sections.isEmpty()) {
            String fromFile = Content.sectionFor(tag);
            return fromFile.length() > 0 ? fromFile : OTHER_SECTION;
        }
        String k = tag.trim().toLowerCase();
        for (int i = 0; i < TAG_KEYS.length; i++) if (TAG_KEYS[i].equals(k)) return Strings.t(TAG_LABELS[i], false);
        return OTHER_SECTION;
    }

    static String fallbackHeading(String name) {
        if (OTHER_SECTION.equals(name)) return Strings.t("l10n.model.048b18bc8");
        for (String key : TAG_LABELS) if (Strings.t(key, false).equals(name)) return Strings.t(key);
        return name;
    }

    /** One collapsible group on the area screen: its name, its items and how much of it is done. */
    public static class Section {
        public String tag = "", name = "";
        public ArrayList<Content.Item> items = new ArrayList<Content.Item>();
        public int done, total;

        public boolean complete() {
            return total > 0 && done >= total;
        }

        /** «٣ / ٢٤» as the header prints it. */
        public String progress() {
            return Ui.number(done) + " / " + Ui.number(total);
        }
    }

    /**
     * The visible list grouped into sections by the item's primary tag. A tag with no Arabic name
     * lands in the catch-all section, so a 300-word tag vocabulary still gives a short list of groups.
     */
    public static ArrayList<Section> sections(Content.Area a, State s, ArrayList<Content.Item> visible) {
        ArrayList<Section> out = new ArrayList<Section>();
        if (a == null) return out;
        for (Content.Item it : visible) {
            String name = sectionName(it.tags.isEmpty() ? "" : it.tags.get(0));
            Section sec = null;
            for (Section x : out) if (x.name.equals(name)) { sec = x; break; }
            if (sec == null) {
                sec = new Section();
                sec.name = name;
                sec.tag = it.tags.isEmpty() ? "" : it.tags.get(0);
                out.add(sec);
            }
            sec.items.add(it);
        }
        for (Section sec : out) {
            sec.total = sec.items.size();
            for (Content.Item it : sec.items) {
                int st = itemState(a.code, it.id, s);
                if (st == MARK_OK || st == MARK_FIND || st == MARK_NA) sec.done++;
            }
        }
        ArrayList<Section> sorted = new ArrayList<Section>();
        if (!Content.sections.isEmpty()) {
            // the order comes from the shipped map, never from the app
            ArrayList<Section> rest = new ArrayList<Section>(out);
            java.util.Collections.sort(rest, new java.util.Comparator<Section>() {
                public int compare(Section a, Section b) {
                    int oa = Content.sectionOrder(a.name), ob = Content.sectionOrder(b.name);
                    return oa == ob ? a.name.compareTo(b.name) : (oa < ob ? -1 : 1);
                }
            });
            return rest;
        }
        for (String k : TAG_KEYS) {
            String name = sectionName(k);
            for (Section sec : out) if (sec.name.equals(name) && !sorted.contains(sec)) sorted.add(sec);
        }
        for (Section sec : out) if (!sorted.contains(sec)) sorted.add(sec);
        return sorted;
    }


    /**
     * One area card: the count, the bar and the severity mix.
     *
     * Two different percentages live here and they are never interchangeable:
     *   coverage   = how much of the area has been looked at    (checked / total)     -> the bar
     *   compliance = of what was looked at, how much was fine   (ok / (ok + finds))   -> a quality rate
     * N/A leaves both: an item that does not apply cannot be a failure and cannot be coverage.
     */
    public static class AreaStat {
        public int ok, finds, total, core, pct, fill, rest, follows, na, denom, compliance, coverage;
        /** N/A as a share of the area: the number the governance warning is about. */
        public int naPct;
        public int checked, remaining;
        public int crit, maj, min, obs;
        public boolean done;
    }

    public static AreaStat areaStat(Content.Area a, State s) {
        AreaStat st = new AreaStat();
        ArrayList<Content.Item> scoped = Scope.list(s.focus(), a);
        st.total = scoped.size();
        st.core = Scope.coreCount(scoped);
        Count c = count(a, s, scoped);
        st.ok = c.ok;
        st.finds = c.finds;
        st.follows = c.follows;
        st.done = s.done(a.code);
        st.na = c.na;
        st.checked = checkedCount(c);
        st.remaining = Math.max(st.total - st.checked, 0);
        st.denom = Math.max(st.total - st.na, 0);
        // the pass rate among what was actually inspected; N/A never enters it
        int inspected = st.ok + st.finds;
        st.compliance = inspected == 0 ? 0 : (st.ok * 100 / inspected);
        // the bar is progress through the area, not a quality rate
        st.coverage = st.total == 0 ? 0 : (st.checked * 100 / st.total);
        st.naPct = st.total == 0 ? 0 : (st.na * 100 / st.total);
        st.pct = st.coverage;
        // A bar in whole percent shows nothing at all until the second item in a big area,
        // so the first mark gets a 1% sliver instead of an empty track.
        st.fill = st.pct > 0 ? st.pct : (st.checked > 0 ? 1 : 0);
        st.rest = Math.max(100 - st.fill, 0);
        st.crit = c.crit;
        st.maj = c.maj;
        st.min = c.min;
        st.obs = c.obs;
        return st;
    }

    /** One recorded thing: a marked item or a finding. */
    public static class Row {
        /** Nonempty only for an immutable occurrence in a closed session. */
        public String sessionId = "", sessionTitle = "";
        public boolean translatedByUs;
        public String itemText() {
            return Theme.englishItems() && textEn != null && !textEn.trim().isEmpty() ? textEn : text;
        }
        public String areaName, areaNameEn = "", areaCode, id, text, textEn = "", sev, note;
        /** The finding's lifecycle: status, who owns it, the due date. */
        public String status = "", owner = "", due = "";
        public long at;
        public boolean ok;
        /** Marked not applicable, with the reason he had to give. */
        public boolean na;
        public String naReason = "";
    }

    /** Raw archive lookup keeps removed/hidden catalogue items addressable by their recorded ID. */
    static Row archiveFinding(Sessions.Snapshot sn, String code, String id) {
        JSONObject area = sn.areaJson(code);
        JSONObject e = area == null ? null : area.optJSONObject(id);
        if (e == null || e.optString("sev", "").isEmpty()) return null;
        Row r = new Row();
        r.areaCode = code; r.id = id;
        r.sessionId = sn.id; r.sessionTitle = sn.title();
        r.areaName = Ui.areaName(code, code);
        r.areaNameEn = Ui.areaName(code, code, true);
        r.text = Sessions.textAt(sn.json, code, id);
        if (r.text.isEmpty()) r.text = id;
        r.sev = e.optString("sev", ""); r.note = e.optString("note", "");
        r.status = e.optString("st", State.OPEN); r.owner = e.optString("own", "");
        r.due = e.optString("due", ""); r.at = e.optLong("at", sn.start);
        return r;
    }

    /** Exact denominator rows. Coverage includes unchecked and N/A; compliance includes neither. */
    static ArrayList<Row> metricRows(Content.Area a, State s, boolean coverage) {
        ArrayList<Row> out = new ArrayList<Row>();
        if (a == null || a.error != null) return out;
        for (Content.Item i : a.items) {
            int mark = itemState(i, a, s);
            if (!coverage && (mark == OPEN || mark == MARK_NA)) continue;
            Row r = new Row();
            r.areaCode = a.code; r.areaName = a.name; r.areaNameEn = a.nameEn;
            r.id = i.id; r.text = i.text; r.textEn = i.hasEnglish() ? i.textEn : "";
            r.translatedByUs = i.translatedByUs;
            r.ok = mark == MARK_OK; r.na = mark == MARK_NA;
            r.sev = mark == MARK_FIND ? s.findingSev(a.code, i.id) : null;
            r.note = mark == MARK_FIND ? s.findingNote(a.code, i.id) : "";
            r.naReason = r.na ? s.naReason(a.code, i.id) : "";
            r.at = r.ok ? s.okAt(a.code, i.id) : r.na ? s.naAt(a.code, i.id) : r.sev == null ? 0 : s.findingAt(a.code, i.id);
            r.status = r.sev == null ? "" : s.status(a.code,i.id);
            r.owner = r.sev == null ? "" : s.owner(a.code,i.id);
            r.due = r.sev == null ? "" : s.due(a.code,i.id);
            out.add(r);
        }
        return out;
    }

    /** Findings across every area, ordered the way the findings screen lists them. */
    public static ArrayList<Row> findings(ArrayList<Content.Area> areas, State s) {
        ArrayList<Row> out = new ArrayList<Row>();
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            for (Content.Item it : a.items) {
                String sev = s.findingSev(a.code, it.id);
                if (sev == null) continue;
                Row r = new Row();
                r.areaName = a.name;
                r.areaNameEn = a.nameEn;
                r.areaCode = a.code;
                r.id = it.id;
                r.text = it.text;
                r.textEn = it.hasEnglish() ? it.textEn : "";
                r.translatedByUs = it.translatedByUs;
                r.sev = sev;
                r.note = s.findingNote(a.code, it.id);
                r.at = s.findingAt(a.code, it.id);
                r.status = s.status(a.code, it.id);
                r.owner = s.owner(a.code, it.id);
                r.due = s.due(a.code, it.id);
                out.add(r);
            }
        }
        return out;
    }

    /**
     * Everything recorded in this state: marks and findings, grouped by area, newest first inside
     * an area. Works the same for the live session and for a closed one.
     */
    public static ArrayList<Row> recorded(ArrayList<Content.Area> areas, State s) {
        ArrayList<Row> out = new ArrayList<Row>();
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            for (Content.Item it : a.items) {
                String naReason = s.naReason(a.code, it.id);
                String sev = naReason != null ? null : s.findingSev(a.code, it.id);
                long at = naReason != null ? s.naAt(a.code, it.id) : s.findingAt(a.code, it.id);
                boolean ok = naReason == null && s.isOk(a.code, it.id);
                long okat = s.okAt(a.code, it.id);
                long ts = naReason != null ? at : (sev != null ? at : (ok ? okat : 0));
                if (ts <= 0) continue;
                Row r = new Row();
                r.areaName = a.name;
                r.areaNameEn = a.nameEn;
                r.areaCode = a.code;
                r.id = it.id;
                r.text = it.text;
                r.textEn = it.hasEnglish() ? it.textEn : "";
                r.translatedByUs = it.translatedByUs;
                r.sev = sev;
                r.note = s.findingNote(a.code, it.id);
                r.at = ts;
                r.ok = ok && sev == null;
                r.na = naReason != null;
                r.naReason = naReason == null ? "" : naReason;
                r.status = sev == null ? "" : s.status(a.code, it.id);
                r.owner = s.owner(a.code, it.id);
                r.due = s.due(a.code, it.id);
                out.add(r);
            }
        }
        Collections.sort(out, new Comparator<Row>() {
            public int compare(Row a, Row b) {
                if (!a.areaCode.equals(b.areaCode)) return a.areaCode.compareTo(b.areaCode);
                return b.at > a.at ? 1 : (b.at == a.at ? 0 : -1);
            }
        });
        return out;
    }

    /**
     * Which recorded rows a filter shows. FIND is the findings plus the N/A reasons, OK is the items
     * marked sound, ALL is the whole tour, and any other key is one severity.
     */
    public static boolean keepsRecorded(Row r, String mode) {
        if ("ALL".equals(mode)) return true;
        if ("OK".equals(mode)) return r.ok;
        if ("FIND".equals(mode) || mode == null) return !r.ok;
        return sevKey(r.sev).equals(mode);
    }

    /** The recorded rows a filter shows, in the order recorded() gave them. */
    public static ArrayList<Row> filterRecorded(ArrayList<Row> rows, String mode) {
        ArrayList<Row> out = new ArrayList<Row>();
        for (Row r : rows) if (keepsRecorded(r, mode)) out.add(r);
        return out;
    }

    /** The four severities a finding can carry, as the screens spell them. */
    public static final String[] SEV_KEYS = {"Critical", "Major", "Minor", "Observation"};

    /** Folds whatever the stored finding says into one of the four. */
    public static String sevKey(String sev) {
        if (sev == null) return "";
        String s = sev.toLowerCase();
        if (s.startsWith("crit")) return "Critical";
        if (s.startsWith("maj")) return "Major";
        if (s.startsWith("min")) return "Minor";
        return "Observation";
    }

    /** The findings list narrowed to one severity; a null key keeps everything. */
    public static ArrayList<Row> filterSev(ArrayList<Row> rows, String key) {
        ArrayList<Row> out = new ArrayList<Row>();
        for (Row r : rows) {
            if (key == null || key.equals(sevKey(r.sev))) out.add(r);
        }
        return out;
    }

    /** What the exports carry: findings, plus the items marked not applicable with their reasons. */
    public static ArrayList<Row> notable(ArrayList<Content.Area> areas, State s) {
        ArrayList<Row> out = new ArrayList<Row>();
        for (Row r : recorded(areas, s)) {
            if (r.na || r.sev != null) out.add(r);
        }
        return out;
    }

    /** Only the items marked not applicable, with their reasons. */
    public static ArrayList<Row> naRows(ArrayList<Content.Area> areas, State s) {
        ArrayList<Row> out = new ArrayList<Row>();
        for (Row r : recorded(areas, s)) {
            if (r.na) out.add(r);
        }
        return out;
    }

    /** One page of the daily log. */
    public static class Day {
        public String key, def, custom, title;
        public long start, stop;
        public int oks, finds, nas;
        public ArrayList<Row> rows = new ArrayList<Row>();
    }

    /** Everything recorded on the calendar day held by {@code day}, grouped by area, newest first inside an area. */
    public static Day day(ArrayList<Content.Area> areas, State s, Calendar day) {
        Day d = new Day();
        Calendar c = (Calendar) day.clone();
        d.key = new SimpleDateFormat("yyyyMMdd", Locale.US).format(c.getTime());
        Calendar end = (Calendar) c.clone();
        end.set(Calendar.HOUR_OF_DAY, 0);
        end.set(Calendar.MINUTE, 0);
        end.set(Calendar.SECOND, 0);
        end.set(Calendar.MILLISECOND, 0);
        d.start = end.getTimeInMillis();
        d.stop = d.start + 24L * 60 * 60 * 1000;
        d.def = new SimpleDateFormat("EEEE d MMMM", Strings.en() ? Locale.US : new Locale("ar", "EG")).format(c.getTime());
        d.custom = s.dayTitle(d.key);
        d.title = d.custom.length() > 0 ? d.custom : d.def;

        for (Row r : recorded(areas, s)) {
            if (r.at < d.start || r.at >= d.stop) continue;
            d.rows.add(r);
            if (r.na) d.nas++;
            else if (r.sev != null) d.finds++;
            else d.oks++;
        }
        return d;
    }

    /** The findings export. arabicHeader is the session summary's sheet; otherwise the findings screen's. */
    public static String csvFindings(ArrayList<Row> rows, boolean arabicHeader) {
        return csvFindings(rows, arabicHeader, false);
    }

    public static String csvFindings(ArrayList<Row> rows, boolean arabicHeader, boolean en) {
        StringBuilder sb = new StringBuilder();
        if (arabicHeader) sb.append(Strings.t("l10n.model.ae8013ede", false));
        else sb.append("area_code,area_name,item_id,severity,item,note,time\n");
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        for (Row r : rows) {
            String sev = r.na ? Strings.t("l10n.model.7ad7133b5", en) : (r.ok ? Strings.t("l10n.model.c6820967d", en) : r.sev);
            String note = r.na ? r.naReason : r.note;
            if (arabicHeader) {
                sb.append(q(r.areaName)).append(',')
                        .append(q(r.id)).append(',')
                        .append(q(r.text)).append(',')
                        .append(q(sev)).append(',')
                        .append(q(note)).append(',')
                        .append(q(r.at == 0 ? "" : fmt.format(new Date(r.at)))).append('\n');
            } else {
                sb.append(q(r.areaCode)).append(',')
                        .append(q(Ui.areaName(r.areaCode, r.areaName, en))).append(',')
                        .append(q(r.id)).append(',')
                        .append(q(sev)).append(',')
                        .append(q(en ? r.itemText() : r.text)).append(',')
                        .append(q(note)).append(',')
                        .append(q(r.at == 0 ? "" : fmt.format(new Date(r.at)))).append('\n');
            }
        }
        return sb.toString();
    }

    private static String q(String s) {
        if (s == null) return "\"\"";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
