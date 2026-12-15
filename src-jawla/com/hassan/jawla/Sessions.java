package com.hassan.jawla;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;

/**
 * Closed sessions. Closing saves a copy of the marks, the locks and the counts, then opens a new
 * session. A saved session is read through State(c, json, true), so every screen reads it the same
 * way it reads the live one, and writes to it are dropped.
 */
public class Sessions {

    private static final String P = "jawla";
    private static final String PFX = "s_";

    public static class Info {
        public String id = "", name = "";
        public long start, end;
        public int checked, finds, locked, areas;

        public boolean named() {
            return name.length() > 0;
        }

        /** The name he gave it, or the date it started. */
        public String title() {
            return name.length() > 0 ? name : Ui.dayTime(start);
        }
    }

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences(P, Context.MODE_PRIVATE);
    }

    /**
     * Saves the running session and starts a fresh one.
     * Returns the saved id, or "" when the session had nothing recorded on it.
     */
    public static String close(Context c) {
        State s = new State(c);
        ArrayList<Content.Area> areas = Site.apply(Content.areas(c), s);
        Model.Totals t = Model.totals(areas, s);
        if (t.checked == 0 && t.locked == 0) {
            s.startSession();
            return "";
        }
        JSONObject snap = s.dump();
        JSONObject one = new JSONObject();
        try {
            one.put("app", "jawla");
            one.put("v", 1);
            one.put("start", s.session());
            one.put("end", System.currentTimeMillis());
            one.put("name", "");
            one.put("checked", t.checked);
            one.put("finds", t.finds);
            one.put("locked", t.locked);
            one.put("areaCount", t.covered);
            JSONObject a = snap.optJSONObject("areas");
            if (a != null) one.put("areas", a);
            JSONObject d = snap.optJSONObject("done");
            if (d != null) one.put("done", d);
            String note = s.sessionNote();
            if (note.length() > 0) one.put("sessionNote", note);
            one.put("texts", textsOf(areas, a));
            // Scope is the eligible checklist in each area touched or explicitly locked at closure.
            JSONObject scope = new JSONObject();
            for (Content.Area area : areas) {
                if (area.error != null) continue;
                Model.AreaStat part = Model.areaStat(area,s);
                if (part.checked > 0 || part.done) scope.put(area.code, new JSONObject().put("total", part.total)
                        .put("checked",part.checked).put("oks",part.ok).put("finds",part.finds));
            }
            one.put("areaScope",scope);
            JSONObject focus = s.focus();
            if (Scope.active(focus)) {
                one.put("focus", focus);
                one.put("scoped", true);
                one.put("scopeTotal", Scope.total(focus, areas));
                one.put("scopeAreas", Scope.areas(focus, areas));
            }
        } catch (Throwable th) {
        }
        String id = "s" + System.currentTimeMillis();
        int n = 1;
        while (sp(c).contains(PFX + id)) {
            id = "s" + System.currentTimeMillis() + "-" + (n++);
        }
        synchronized (State.LOCK) {
            sp(c).edit().putString(PFX + id, one.toString()).apply();
        }
        s.startSession();
        return id;
    }

    /**
     * The text of every item this session touched, as it read at the time.
     *
     * Only the items with a mark on them, because the whole content would be megabytes per session on
     * a phone. A session closed before this existed has no block at all, and the screens say so rather
     * than filling it in from today's text.
     */
    private static JSONObject textsOf(ArrayList<Content.Area> areas, JSONObject marks) {
        JSONObject out = new JSONObject();
        if (areas == null || marks == null) return out;
        for (Content.Area a : areas) {
            JSONObject done = marks.optJSONObject(a.code);
            if (done == null) continue;
            JSONObject mine = new JSONObject();
            for (Content.Item it : a.items) {
                JSONObject e = done.optJSONObject(it.id);
                if (e == null) continue;
                if (!e.optBoolean("ok", false) && !e.optBoolean("na", false)
                        && e.optString("sev", "").length() == 0) continue;
                try {
                    JSONObject t = new JSONObject();
                    t.put("text", it.text == null ? "" : it.text);
                    t.put("good", it.good == null ? "" : it.good);
                    t.put("sev", it.sev == null ? "" : it.sev);
                    t.put("ref", it.ref == null ? "" : it.ref);
                    mine.put(it.id, t);
                } catch (Throwable th) {
                }
            }
            if (mine.length() > 0) {
                try {
                    out.put(a.code, mine);
                } catch (Throwable th) {
                }
            }
        }
        return out;
    }

    /** True when this closed session carries the text of what it recorded. Older ones do not. */
    public static boolean hasTexts(JSONObject snap) {
        return snap != null && snap.optJSONObject("texts") != null;
    }

    /**
     * The item's text as that session saw it, or "" when the session predates the snapshot or the
     * item was not touched in it. Never filled from today's content.
     */
    public static String textAt(JSONObject snap, String code, String id) {
        JSONObject t = snap == null ? null : snap.optJSONObject("texts");
        JSONObject area = t == null ? null : t.optJSONObject(code);
        JSONObject e = area == null ? null : area.optJSONObject(id);
        return e == null ? "" : e.optString("text", "");
    }

    /** Closed sessions, newest first. */
    public static ArrayList<Info> list(Context c) {
        ArrayList<Info> out = new ArrayList<Info>();
        for (Map.Entry<String, ?> e : snapshotOf(c).entrySet()) {
            String k = e.getKey();
            if (!k.startsWith(PFX)) continue;
            JSONObject o = parse(String.valueOf(e.getValue()));
            if (o == null) continue;
            Info i = new Info();
            i.id = k.substring(PFX.length());
            i.start = o.optLong("start", 0);
            i.end = o.optLong("end", 0);
            i.name = o.optString("name", "");
            i.checked = o.optInt("checked", 0);
            i.finds = o.optInt("finds", 0);
            i.locked = o.optInt("locked", 0);
            i.areas = o.optInt("areaCount", 0);
            out.add(i);
        }
        Collections.sort(out, new Comparator<Info>() {
            public int compare(Info a, Info b) {
                if (b.start != a.start) return b.start > a.start ? 1 : -1;
                return b.id.compareTo(a.id);
            }
        });
        return out;
    }

    /** Cheap count for the home screen: no parsing, just the keys. */
    public static int count(Context c) {
        int n = 0;
        for (String k : snapshotOf(c).keySet()) {
            if (k.startsWith(PFX)) n++;
        }
        return n;
    }

    /** Every stored preference, read under the shared lock so a restore cannot race the read. */
    private static Map<String, ?> snapshotOf(Context c) {
        synchronized (State.LOCK) {
            return sp(c).getAll();
        }
    }

    /**
     * In how many closed sessions this item came back as a finding. The item detail shows it as
     * as a recurrence count; one closed session is not a repeat, so it is reported as 0.
     */
    public static int repeatCount(Context c, String code, String id) {
        int n = 0;
        for (Info i : list(c)) {
            JSONObject o = get(c, i.id);
            if (o == null) continue;
            JSONObject areas = o.optJSONObject("areas");
            JSONObject a = areas == null ? null : areas.optJSONObject(code);
            JSONObject e = a == null ? null : a.optJSONObject(id);
            if (e == null) continue;
            if (e.optString("sev", "").length() > 0) n++;
        }
        return n;
    }

    public static JSONObject get(Context c, String id) {
        if (id == null || id.length() == 0) return null;
        return parse(sp(c).getString(PFX + id, ""));
    }

    public static Info info(Context c, String id) {
        for (Info i : list(c)) {
            if (i.id.equals(id)) return i;
        }
        return null;
    }

    public static void setName(Context c, String id, String name) {
        JSONObject o = get(c, id);
        if (o == null) return;
        try {
            o.put("name", name == null ? "" : name.trim());
        } catch (Throwable t) {
        }
        synchronized (State.LOCK) {
            sp(c).edit().putString(PFX + id, o.toString()).apply();
        }
    }

    static class Part {
        String code = "";
        int checked, oks, finds, total;
        boolean estimated, unknown;
    }

    static ArrayList<Part> parts(ArrayList<Content.Area> catalogue, Snapshot sn) {
        ArrayList<Part> out = new ArrayList<Part>();
        if (sn == null || sn.json == null) return out;
        JSONObject scopes = sn.json.optJSONObject("areaScope"), marks = sn.json.optJSONObject("areas");
        JSONObject done = sn.json.optJSONObject("done");
        java.util.TreeSet<String> codes = new java.util.TreeSet<String>();
        if (scopes != null) {
            for (java.util.Iterator<String> it=scopes.keys();it.hasNext();) codes.add(it.next());
        } else {
            if (marks != null) for (java.util.Iterator<String> it=marks.keys();it.hasNext();) codes.add(it.next());
            if (done != null) for (java.util.Iterator<String> it=done.keys();it.hasNext();) codes.add(it.next());
        }
        for (String code : codes) {
            Part p = new Part(); p.code=code;
            JSONObject a = marks == null ? null : marks.optJSONObject(code);
            if (a != null) for (java.util.Iterator<String> it=a.keys();it.hasNext();) {
                JSONObject e=a.optJSONObject(it.next()); if (e==null) continue;
                if (e.optBoolean("na",false) || !e.optString("nar", "").isEmpty()) p.checked++;
                else if (!e.optString("sev","").isEmpty()) { p.checked++;p.finds++; }
                else if (e.optBoolean("ok", false)) { p.checked++; p.oks++; }
            }
            if (scopes == null && p.checked == 0 && (done == null || !done.optBoolean(code,false))) continue;
            if (scopes != null) {
                JSONObject persisted = scopes.optJSONObject(code);
                if (persisted != null) {
                    p.total=persisted.optInt("total",0);
                    p.checked=persisted.optInt("checked",0);
                    p.oks=persisted.optInt("oks",0);
                    p.finds=persisted.optInt("finds",0);
                } else p.total=scopes.optInt(code,0);
            }
            else {
                Content.Area known = Site.byCode(catalogue,code);
                p.total = known == null || known.error != null ? 0 : known.items.size();
                p.estimated = p.total > 0;
            }
            if (p.total < p.checked || p.total == 0) { p.total=0; p.unknown=true; }
            out.add(p);
        }
        return out;
    }

    /** One closed session, parsed, for the code that compares sessions without a Context. */
    public static class Snapshot {
        public String id = "", name = "";
        public long start, end;
        public JSONObject json;

        public String title() {
            return name.length() > 0 ? name : Ui.dayTime(start);
        }

        public JSONObject areaJson(String code) {
            JSONObject all = json == null ? null : json.optJSONObject("areas");
            return all == null ? null : all.optJSONObject(code);
        }
    }

    /** Every closed session, newest first. */
    public static ArrayList<Snapshot> snapshots(Context c) {
        ArrayList<Snapshot> out = new ArrayList<Snapshot>();
        for (Info i : list(c)) {
            Snapshot s = new Snapshot();
            s.id = i.id;
            s.name = i.name;
            s.start = i.start;
            s.end = i.end;
            s.json = get(c, i.id);
            if (s.json != null) out.add(s);
        }
        return out;
    }

    /** A finding recorded on the same item in a closed session: the problem came back. */
    public static class Prev {
        public String sessionId = "", sessionName = "", sev = "", note = "";
        public long at;
    }

    /** The latest finding on this item among the closed sessions, or null when there is none. */
    public static Prev previous(Context c, String code, String id) {
        Prev best = null;
        for (Info i : list(c)) {
            JSONObject o = get(c, i.id);
            if (o == null) continue;
            JSONObject areas = o.optJSONObject("areas");
            JSONObject a = areas == null ? null : areas.optJSONObject(code);
            JSONObject e = a == null ? null : a.optJSONObject(id);
            if (e == null) continue;
            String sev = e.optString("sev", "");
            if (sev.length() == 0) continue;
            long at = e.optLong("at", 0);
            if (best == null || at > best.at) {
                best = new Prev();
                best.at = at;
                best.sev = sev;
                best.note = e.optString("note", "");
                best.sessionId = i.id;
                best.sessionName = i.title();
            }
        }
        return best;
    }

    private static JSONObject parse(String raw) {
        if (raw == null || raw.length() == 0) return null;
        try {
            return new JSONObject(raw);
        } catch (Throwable t) {
            return null;
        }
    }
}
