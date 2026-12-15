package com.hassan.jawla;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;

/**
 * CAPA and investigation.
 *
 * Three rules from his own spec are built into the data, not into a screen's wording:
 *   - A root cause is a hypothesis until the investigation is marked complete. The record keeps that
 *     switch, so a screen cannot present a guess as a fact.
 *   - Correction, corrective action and preventive action are three separate fields. They are stored
 *     apart and never merged into one box.
 *   - A closed CAPA carries evidence of closure. Effectiveness has a criterion, a result and a date,
 *     and a failed effectiveness check reopens the CAPA instead of closing it.
 *
 * The link to the Quality Log and to a finding is stored once, here, on the CAPA. The issue screen
 * derives its own "linked CAPA" from these records, so the two sides cannot drift apart when either
 * one is edited.
 */
public class Capa {

    static final String K_LIST = "capa_list";
    static final String K_SEQ = "capa_seq";

    /** The workflow. Closed is a position, and it needs evidence to be reached. */
    public static final String[] STATUS = {"draft", "investigation", "action", "verification", "closed", "reopened"};
    static String[] statusLabels() { return new String[] {Strings.t("l10n.capa.b41c2947f"), Strings.t("l10n.capa.492d30100"), Strings.t("l10n.capa.8edfb81a3"), Strings.t("l10n.capa.7b50d70d2"), Strings.t("l10n.capa.1e746a8b9"), Strings.t("l10n.capa.ecfdb59ce")}; }

    /** The root-cause categories: the six M, which is what a fishbone is drawn from. */
    public static final String[] RCA = {"man", "machine", "material", "method", "measurement", "environment"};
    static String[] rcaLabels() { return new String[] {Strings.t("l10n.capa.ff4dfb290"), Strings.t("l10n.capa.57bb32108"), Strings.t("l10n.capa.8b087439b"), Strings.t("l10n.capa.ba3fa031b"), Strings.t("l10n.capa.c4622d410"), Strings.t("l10n.capa.6d54e22b3")}; }

    public static final String[] SEV = {"1", "2", "3", "4", "5"};
    static String[] severityLabels() { return new String[] {Strings.t("l10n.capa.00e98dbe4"), Strings.t("l10n.capa.61d815708"), Strings.t("l10n.capa.ef67cd354"), Strings.t("l10n.capa.9734595da"), Strings.t("l10n.capa.6b6dafa27")}; }

    /** The effectiveness result. An empty result means it has not been checked yet. */
    public static final String EFF_NONE = "", EFF_MET = "met", EFF_FAILED = "failed";

    public static class Action {
        public String text = "", owner = "", due = "";

        public JSONObject toJson() {
            JSONObject o = new JSONObject();
            try {
                o.put("text", text);
                o.put("owner", owner);
                o.put("due", due);
            } catch (Throwable t) {
            }
            return o;
        }

        public static Action from(JSONObject o) {
            Action a = new Action();
            a.text = o.optString("text", "");
            a.owner = o.optString("owner", "");
            a.due = o.optString("due", "");
            return a;
        }
    }

    public static class Why {
        public int n;
        public String q = "", a = "";

        public JSONObject toJson() {
            JSONObject o = new JSONObject();
            try {
                o.put("n", n);
                o.put("q", q);
                o.put("a", a);
            } catch (Throwable t) {
            }
            return o;
        }

        public static Why from(JSONObject o) {
            Why w = new Why();
            w.n = o.optInt("n", 0);
            w.q = o.optString("q", "");
            w.a = o.optString("a", "");
            return w;
        }
    }

    /** One CAPA, with every field on his Phase 6 list. */
    public static class Rec {
        public String id = "";
        public long at;
        /** issue, finding or none: what this CAPA came from. */
        public String srcType = "none", srcId = "";
        public String problem = "";
        public int riskSev = 3, riskLik = 3;
        public String riskNote = "";
        public String correction = "", containment = "";
        public String investigation = "";
        public boolean investigationDone;
        public ArrayList<Why> whys = new ArrayList<Why>();
        /** {cat, cause} pairs: the fishbone, one row per cause. */
        public ArrayList<String[]> fishbone = new ArrayList<String[]>();
        public String rootCause = "";
        public ArrayList<Action> corrective = new ArrayList<Action>();
        public ArrayList<Action> preventive = new ArrayList<Action>();
        public String responsible = "", due = "";
        public String evidence = "", verification = "";
        /** The evidence attachment: a photo name in the app's own photo store. */
        public String photo = "";
        public String effCriteria = "", effResult = EFF_NONE, effDate = "";
        public String reviewedBy = "", closedAt = "", closureNotes = "";
        public String status = "draft", deletedFrom = "";
        /** Field-level history: {at, field, from, to, by}. Bounded by Audit.MAX. */
        public JSONArray audit = new JSONArray();
        /** How many older field entries were dropped to keep the record a sane size. */
        public int auditDropped;
        public JSONArray log = new JSONArray();

        public JSONObject toJson() {
            JSONObject o = new JSONObject();
            try {
                o.put("id", id);
                o.put("at", at);
                o.put("srcType", srcType);
                o.put("srcId", srcId);
                o.put("problem", problem);
                o.put("riskSev", riskSev);
                o.put("riskLik", riskLik);
                o.put("riskNote", riskNote);
                o.put("correction", correction);
                o.put("containment", containment);
                o.put("investigation", investigation);
                o.put("investigationDone", investigationDone);
                JSONArray w = new JSONArray();
                for (Why x : whys) w.put(x.toJson());
                o.put("whys", w);
                JSONArray fb = new JSONArray();
                for (String[] x : fishbone) {
                    JSONObject e = new JSONObject();
                    e.put("cat", x[0]);
                    e.put("cause", x[1]);
                    fb.put(e);
                }
                o.put("fishbone", fb);
                o.put("rootCause", rootCause);
                JSONArray ca = new JSONArray();
                for (Action a : corrective) ca.put(a.toJson());
                o.put("corrective", ca);
                JSONArray pa = new JSONArray();
                for (Action a : preventive) pa.put(a.toJson());
                o.put("preventive", pa);
                o.put("responsible", responsible);
                o.put("due", due);
                o.put("evidence", evidence);
                o.put("photo", photo);
                o.put("verification", verification);
                o.put("effCriteria", effCriteria);
                o.put("effResult", effResult);
                o.put("effDate", effDate);
                o.put("reviewedBy", reviewedBy);
                o.put("closedAt", closedAt);
                o.put("closureNotes", closureNotes);
                o.put("status", status);
                o.put("deletedFrom",deletedFrom);
                o.put("audit",audit);
                o.put("auditDropped",auditDropped);
                o.put("log", log);
            } catch (Throwable t) {
            }
            return o;
        }

        public static Rec from(JSONObject o) {
            Rec c = new Rec();
            c.id = o.optString("id", "");
            c.at = o.optLong("at", 0);
            c.srcType = o.optString("srcType", "none");
            c.srcId = o.optString("srcId", "");
            c.problem = o.optString("problem", "");
            c.riskSev = o.optInt("riskSev", 3);
            c.riskLik = o.optInt("riskLik", 3);
            c.riskNote = o.optString("riskNote", "");
            c.correction = o.optString("correction", "");
            c.containment = o.optString("containment", "");
            c.investigation = o.optString("investigation", "");
            c.investigationDone = o.optBoolean("investigationDone", false);
            JSONArray w = o.optJSONArray("whys");
            if (w != null) for (int i = 0; i < w.length(); i++) {
                JSONObject e = w.optJSONObject(i);
                if (e != null) c.whys.add(Why.from(e));
            }
            JSONArray fb = o.optJSONArray("fishbone");
            if (fb != null) for (int i = 0; i < fb.length(); i++) {
                JSONObject e = fb.optJSONObject(i);
                if (e != null) c.fishbone.add(new String[]{e.optString("cat", ""), e.optString("cause", "")});
            }
            c.rootCause = o.optString("rootCause", "");
            JSONArray ca = o.optJSONArray("corrective");
            if (ca != null) for (int i = 0; i < ca.length(); i++) {
                JSONObject e = ca.optJSONObject(i);
                if (e != null) c.corrective.add(Action.from(e));
            }
            JSONArray pa = o.optJSONArray("preventive");
            if (pa != null) for (int i = 0; i < pa.length(); i++) {
                JSONObject e = pa.optJSONObject(i);
                if (e != null) c.preventive.add(Action.from(e));
            }
            c.responsible = o.optString("responsible", "");
            c.due = o.optString("due", "");
            c.evidence = o.optString("evidence", "");
            c.photo = o.optString("photo", "");
            c.verification = o.optString("verification", "");
            c.effCriteria = o.optString("effCriteria", "");
            c.effResult = o.optString("effResult", EFF_NONE);
            c.effDate = o.optString("effDate", "");
            c.reviewedBy = o.optString("reviewedBy", "");
            c.closedAt = o.optString("closedAt", "");
            c.closureNotes = o.optString("closureNotes", "");
            c.status = o.optString("status", "draft");
            c.deletedFrom=o.optString("deletedFrom", "");
            JSONArray au=o.optJSONArray("audit");
            c.audit=au==null?new JSONArray():au;
            c.auditDropped=o.optInt("auditDropped",0);
            JSONArray l = o.optJSONArray("log");
            c.log = l == null ? new JSONArray() : l;
            return c;
        }

        public boolean deleted() { return "deleted".equals(status); }
        public boolean active() { return !deleted() && !"archived".equals(status); }
        public boolean open() {
            return active() && !"closed".equals(status);
        }
    }

    // ---- storage

    static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences("jawla", Context.MODE_PRIVATE);
    }

    public static ArrayList<Rec> all(Context c) {
        ArrayList<Rec> out = new ArrayList<Rec>();
        String raw = sp(c).getString(K_LIST, "");
        if (raw == null || raw.length() == 0) return out;
        try {
            JSONArray a = new JSONArray(raw);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o != null) out.add(Rec.from(o));
            }
        } catch (Throwable t) {
        }
        Collections.sort(out, new Comparator<Rec>() {
            public int compare(Rec a, Rec b) {
                return a.at > b.at ? -1 : (a.at == b.at ? 0 : 1);
            }
        });
        return out;
    }

    private static void save(Context c, ArrayList<Rec> list) {
        JSONArray a = new JSONArray();
        for (Rec r : list) a.put(r.toJson());
        sp(c).edit().putString(K_LIST, a.toString()).apply();
    }

    public static Rec get(Context c, String id) {
        for (Rec r : all(c)) if (r.id.equals(id)) return r;
        return null;
    }

    static String nextId(Context c) {
        int n = sp(c).getInt(K_SEQ, 0) + 1;
        sp(c).edit().putInt(K_SEQ, n).apply();
        return String.format(Locale.US, "CAPA-%03d", n);
    }

    public static Rec create(Context c, Rec r) {
        ArrayList<Rec> list = all(c);
        r.id = nextId(c);
        if (r.at == 0) r.at = System.currentTimeMillis();
        r.status = "draft";
        r.log = new JSONArray();
        move(r, "", "draft");
        list.add(r);
        save(c, list);
        return r;
    }

    /** Saves the editable fields. The status moves only through setStatus, so it cannot skip its log. */
    public static void update(Context c, Rec edited) {
        ArrayList<Rec> list = all(c);
        for (int k = 0; k < list.size(); k++) {
            Rec r = list.get(k);
            if (!r.id.equals(edited.id)) continue;
            if (!r.active()) return;
            edited.at = r.at;
            edited.deletedFrom=r.deletedFrom;
            edited.status = r.status;
            edited.log = r.log;
            edited.audit = r.audit;
            edited.auditDropped = r.auditDropped;
            Audit.diff(edited, r, new State(c).inspector());
            list.set(k, edited);
            save(c, list);
            return;
        }
    }

    private static void move(Rec r, String from, String to) {
        JSONObject row = new JSONObject();
        try {
            row.put("at", System.currentTimeMillis());
            row.put("from", from);
            row.put("to", to);
        } catch (Throwable t) {
        }
        r.log.put(row);
    }

    /**
     * The workflow, enforced here rather than on a screen: "closed" is not a status anyone sets, it is
     * the result of close(), which checks the evidence. A caller that asks for it is refused.
     */
    public static boolean closedOnlyThroughClose(String to) {
        return "closed".equals(to);
    }

    public static void setStatus(Context c, String id, String to) {
        if (indexOfStatus(to) < 0) return;
        if (closedOnlyThroughClose(to)) return;
        ArrayList<Rec> list = all(c);
        for (Rec r : list) {
            if (!r.id.equals(id)) continue;
            if (!r.active() || to.equals(r.status)) return;
            move(r, r.status, to);
            r.status = to;
            save(c, list);
            return;
        }
    }

    public static void archive(Context c,String id) { transition(c,id,"archive"); }
    public static boolean delete(Context c,String id) { return transition(c,id,"delete"); }
    public static boolean restore(Context c,String id) { return transition(c,id,"restore"); }
    public static boolean unarchive(Context c,String id) { return transition(c,id,"unarchive"); }
    private static boolean transition(Context c,String id,String action) {
        synchronized(State.LOCK) {
            ArrayList<Rec> all=all(c);
            for(Rec row:all) if(row.id.equals(id)) {
                String from=row.status,to;
                switch(action) {
                    case "archive": if(!row.active()) return false;to="archived";break;
                    case "delete": if(row.deleted()) return false;row.deletedFrom=from;to="deleted";break;
                    case "restore":
                        if(!row.deleted()) return false;
                        to="archived".equals(row.deletedFrom)||indexOfStatus(row.deletedFrom)>=0?row.deletedFrom:"reopened";
                        row.deletedFrom="";break;
                    case "unarchive":
                        if(!"archived".equals(from)) return false;
                        to="reopened"; row.closedAt="";break;
                    default:return false;
                }
                Issues.event(row.log,action,from,to,null,null);
                row.status=to;save(c,all);return true;
            }
            return false;
        }
    }

    static java.util.Set<String> deletedIds(ArrayList<Rec> records) {
        java.util.Set<String> ids=new java.util.HashSet<>();
        for(Rec row:records) if(row.deleted()) ids.add(row.id);
        return ids;
    }

    /** Permanently removes only the exact deleted set previewed in the confirmation. */
    static int emptyTrash(Context c,java.util.Set<String> confirmed) {
        synchronized(State.LOCK) {
            ArrayList<Rec> all=all(c);
            if(confirmed==null || !confirmed.equals(deletedIds(all))) return -1;
            if(confirmed.isEmpty()) return 0;
            java.util.HashSet<String> photos=new java.util.HashSet<>();
            for(Rec row:all) if(row.deleted() && !row.photo.isEmpty()) photos.add(row.photo);
            all.removeIf(row -> row.deleted() && confirmed.contains(row.id));
            save(c,all);
            Photos.removeTrashPhotos(c,photos);
            return confirmed.size();
        }
    }

    /**
     * Brings records written by an older build in line with the rule: a closed CAPA always carries a
     * met effectiveness check. The status changes and the reason is written into the record's history;
     * nothing else on the record is touched. Returns how many records were reopened.
     */
    public static int normaliseClosed(Context c) {
        synchronized (State.LOCK) {
            ArrayList<Rec> list = all(c);
            int n = 0;
            for (Rec r : list) {
                if (!"closed".equals(r.status)) continue;
                if (EFF_MET.equals(r.effResult)) continue;
                move(r, r.status, "reopened");
                r.status = "reopened";
                r.closedAt = "";
                try {
                    JSONObject note = new JSONObject();
                    note.put("at", System.currentTimeMillis());
                    note.put("field", "status");
                    note.put("from", "closed");
                    note.put("to", "reopened");
                    note.put("reason", "effNotMet");
                    r.audit.put(note);
                } catch (Throwable t) {
                }
                n++;
            }
            if (n > 0) save(c, list);
            return n;
        }
    }

    public static int indexOfStatus(String key) {
        for (int i = 0; i < STATUS.length; i++) if (STATUS[i].equals(key)) return i;
        return -1;
    }

    public static String statusAr(String key) {
        if ("deleted".equals(key)) return Strings.t("record.deleted");
        if ("archived".equals(key)) return Strings.t("l10n.capa.09783f75b");
        int i = indexOfStatus(key);
        return i < 0 ? key : statusLabels()[i];
    }

    // ---- the risk matrix

    /** Severity times likelihood: 1..25, with the band he can act on. */
    public static int riskScore(int sev, int lik) {
        return clamp(sev) * clamp(lik);
    }

    static int clamp(int v) {
        return v < 1 ? 1 : (v > 5 ? 5 : v);
    }

    /** critical 15+, high 10+, medium 5+, low below. */
    public static String riskBand(int score) {
        if (score >= 15) return "critical";
        if (score >= 10) return "high";
        if (score >= 5) return "medium";
        return "low";
    }

    public static String riskBandAr(String band) {
        if ("critical".equals(band)) return Strings.t("l10n.capa.578fc664c");
        if ("high".equals(band)) return Strings.t("l10n.capa.034d871b2");
        if ("medium".equals(band)) return Strings.t("l10n.capa.91fa23bdc");
        return Strings.t("l10n.capa.15b8dd472");
    }

    // ---- the investigation, and the root cause it is allowed to claim

    /**
     * Whether the root cause may be presented as a fact. It is the investigator's own declaration that
     * the investigation is complete, not a count of answers: a form that filled itself in would be the
     * app deciding a root cause.
     */
    public static boolean rootCauseIsFact(Rec r) {
        return r.investigationDone && r.rootCause != null && r.rootCause.trim().length() > 0;
    }

    /** How the root cause must be labelled right now. */
    public static String rootCauseLabel(Rec r) {
        if (r.rootCause == null || r.rootCause.trim().length() == 0) return Strings.t("l10n.capa.ff942a77d");
        return rootCauseIsFact(r) ? Strings.t("l10n.capa.f2e9217ea") : Strings.t("l10n.capa.22977f051");
    }

    /** The answered whys, in order, so the screen and the report read the same chain. */
    public static ArrayList<Why> answeredWhys(Rec r) {
        ArrayList<Why> out = new ArrayList<Why>();
        for (Why w : r.whys) if (w.a != null && w.a.trim().length() > 0) out.add(w);
        return out;
    }

    /** The fishbone grouped by category, for the screen that draws it. */
    public static ArrayList<String[]> causesOf(Rec r, String cat) {
        ArrayList<String[]> out = new ArrayList<String[]>();
        for (String[] row : r.fishbone) if (row[0].equals(cat) && row[1].trim().length() > 0) out.add(row);
        return out;
    }

    // ---- closure: evidence, not a status

    /**
     * What is still missing before this CAPA can be closed, in the order the screen should say it.
     * An empty list means it can close.
     */
    public static ArrayList<String> closureGaps(Rec r) {
        ArrayList<String> out = new ArrayList<String>();
        if (!rootCauseIsFact(r)) out.add(Strings.t("l10n.capa.4e1782b7a"));
        if (r.corrective.isEmpty()) out.add(Strings.t("l10n.capa.fbcbba619"));
        if (r.evidence == null || r.evidence.trim().length() == 0) out.add(Strings.t("l10n.capa.243ccc947"));
        if (r.effCriteria == null || r.effCriteria.trim().length() == 0) out.add(Strings.t("l10n.capa.b6980b30c"));
        // an effectiveness check that was recorded and failed is not a closure reason, and neither is
        // a record that was never checked: both are named, because they are not the same gap
        if (r.effResult == null || r.effResult.length() == 0) out.add(Strings.t("l10n.capa.20d7d8084"));
        else if (!EFF_MET.equals(r.effResult)) out.add(Strings.t("capa.effNotMet"));
        if (r.effDate == null || r.effDate.trim().length() == 0) out.add(Strings.t("l10n.capa.1271a0704"));
        if (r.reviewedBy == null || r.reviewedBy.trim().length() == 0) out.add(Strings.t("l10n.capa.e86074640"));
        return out;
    }

    /** Closes the CAPA when it has everything, and records what it closed on. Refuses otherwise. */
    public static ArrayList<String> close(Context c, String id, String today) {
        ArrayList<String> gaps = new ArrayList<String>();
        ArrayList<Rec> list = all(c);
        for (Rec r : list) {
            if (!r.id.equals(id)) continue;
            if (!r.active()) break;
            gaps = closureGaps(r);
            if (!gaps.isEmpty()) return gaps;
            move(r, r.status, "closed");
            r.status = "closed";
            r.closedAt = today;
            save(c, list);
            return gaps;
        }
        gaps.add(Strings.t("l10n.capa.565ed7339"));
        return gaps;
    }

    /**
     * Records the effectiveness check. A failed check reopens a closed CAPA: that is the rule he wrote
     * himself, and it is here rather than on the screen so no screen can forget it.
     */
    public static void setEffectiveness(Context c, String id, String result, String date) {
        ArrayList<Rec> list = all(c);
        for (Rec r : list) {
            if (!r.id.equals(id)) continue;
            if (!r.active()) return;
            r.effResult = result == null ? EFF_NONE : result;
            if (date != null && date.length() > 0) r.effDate = date;
            if (EFF_FAILED.equals(r.effResult) && "closed".equals(r.status)) {
                move(r, r.status, "reopened");
                r.status = "reopened";
                r.closedAt = "";
            }
            save(c, list);
            return;
        }
    }

    public static void reopen(Context c, String id) {
        ArrayList<Rec> list = all(c);
        for (Rec r : list) {
            if (!r.id.equals(id)) continue;
            if (!"closed".equals(r.status)) return;
            move(r, r.status, "reopened");
            r.status = "reopened";
            r.closedAt = "";
            save(c, list);
            return;
        }
    }

    // ---- links

    /** The CAPA opened from an issue, or null. Derived, so the issue side cannot drift. */
    public static Rec forIssue(Context c, String issueId) {
        for (Rec r : all(c)) {
            if ("issue".equals(r.srcType) && issueId.equals(r.srcId) && r.active()) return r;
        }
        return null;
    }

    static Rec linkedIssue(Context c,String id) {
        Rec active=forIssue(c,id);
        if(active!=null) return active;
        for(Rec row:all(c)) if("issue".equals(row.srcType)&&id.equals(row.srcId)) return row;
        return null;
    }

    /** The CAPA opened from a finding, or null. A finding is identified by its area and its item. */
    public static Rec forFinding(Context c, String areaCode, String itemId) {
        String key = areaCode + "|" + itemId;
        for (Rec r : all(c)) {
            if ("finding".equals(r.srcType) && key.equals(r.srcId) && r.active()) return r;
        }
        return null;
    }

    /** What the source is, read at display time so a renamed issue shows its current title. */
    public static String sourceLabel(Context c, Rec r) {
        if ("issue".equals(r.srcType)) {
            Issues.Issue i = Issues.get(c, r.srcId);
            if (i == null) return r.srcId + Strings.t("l10n.capa.afb5bbaa8");
            return i.id + " · " + i.title;
        }
        if ("finding".equals(r.srcType)) {
            int bar = r.srcId.indexOf('|');
            String code = bar < 0 ? r.srcId : r.srcId.substring(0, bar);
            String item = bar < 0 ? "" : r.srcId.substring(bar + 1);
            return code + " · " + item;
        }
        return Strings.t("l10n.capa.8532497ec");
    }

    /** Filters for the list: open, closed, all, archived. */
    public static ArrayList<Rec> filter(ArrayList<Rec> all, String mode) {
        ArrayList<Rec> out = new ArrayList<Rec>();
        for (Rec r : all) {
            if ("deleted".equals(mode)) { if(r.deleted()) out.add(r);continue; }
            if(r.deleted()) continue;
            if (mode != null && mode.startsWith("status:")) {
                if (mode.substring(7).equals(r.status)) out.add(r);
                continue;
            }
            boolean archived = "archived".equals(r.status);
            if ("archived".equals(mode)) {
                if (archived) out.add(r);
                continue;
            }
            if (archived) continue;
            if ("open".equals(mode)) {
                if (r.open()) out.add(r);
            } else if ("closed".equals(mode)) {
                if (!r.open()) out.add(r);
            } else {
                out.add(r);
            }
        }
        return out;
    }

    public static ArrayList<Rec> overdue(ArrayList<Rec> all,String today) {
        ArrayList<Rec> out=filter(all,"open");
        out.removeIf(r -> !Command.isOverdue(r.due,today));
        return out;
    }

    public static ArrayList<Rec> failed(ArrayList<Rec> all) {
        ArrayList<Rec> out=filter(all,"all");
        out.removeIf(r -> !EFF_FAILED.equals(r.effResult));
        return out;
    }

    /** Open, closed, overdue, and how many failed their effectiveness check. */
    public static int[] counts(Context c, String today) {
        ArrayList<Rec> rows = all(c);
        int open = filter(rows, "open").size(), closed = 0;
        for (Rec r : rows) {
            if (!r.active()) continue;
            if (!r.open()) closed++;
        }
        return new int[]{open, closed, overdue(rows,today).size(), failed(rows).size()};
    }
}
