package com.hassan.jawla;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * The Quality Log: quality issues recorded on the line, each with its own stable ID and its own
 * history.
 *
 * Two rules from his own spec hold here:
 *   - A status change is not evidence that the problem was solved. The status is a position in a
 *     workflow, and every move keeps its time, where it came from and where it went.
 *   - Nothing is deleted silently: an issue is archived, and the archive is still in the file.
 *
 * Storage is one JSON array under ql_issues plus the category list under ql_cats, both carried by the
 * backup and the restore like every other record in the app.
 */
public class Issues {

    static final String K_ISSUES = "ql_issues";
    static final String K_CATS = "ql_cats";
    static final String K_SEQ = "ql_seq";

    /** His eight states, in the order the work moves through them. */
    public static final String[] STATUS = {"new", "assess", "contained", "investigating",
            "action", "verify", "closed", "reopened"};
    static String[] statusLabels() { return new String[] {Strings.t("l10n.issues.76f6f159e"), Strings.t("l10n.issues.b5e68881a"), Strings.t("l10n.issues.f878dfe4c"), Strings.t("l10n.issues.492d30100"),
            Strings.t("l10n.issues.135607639"), Strings.t("l10n.issues.683ecd9d7"), Strings.t("l10n.issues.1e746a8b9"), Strings.t("l10n.issues.ecfdb59ce")}; }

    public static final String[] SEV = {"Critical", "Major", "Minor", "Observation"};

    /** His twelve categories as defaults. He can add and rename; these are a starting point. */
    static final String[][] DEFAULT_CATS = {
            {"equipment", Strings.t("l10n.issues.4f3821fc6", false)},
            {"process", Strings.t("l10n.issues.4b2bb07aa", false)},
            {"packaging", Strings.t("l10n.issues.45b2b6ff8", false)},
            {"documentation", Strings.t("l10n.issues.18f06814f", false)},
            {"clearance", Strings.t("l10n.issues.044a9e1da", false)},
            {"material", Strings.t("l10n.issues.8b087439b", false)},
            {"personnel", Strings.t("l10n.issues.19f8ecfe4", false)},
            {"ipc", Strings.t("l10n.issues.d40df0304", false)},
            {"dataintegrity", Strings.t("l10n.issues.121b3cf04", false)},
            {"cleaning", Strings.t("l10n.issues.b7c961751", false)},
            {"environment", Strings.t("l10n.issues.6d54e22b3", false)},
            {"other", Strings.t("l10n.issues.83b4b55ad", false)},
    };

    /** One issue. Every field he listed, and nothing invented. */
    public static class Issue {
        public String id = "";
        public long at;
        public String areaCode = "", areaName = "";
        public String line = "", equipment = "", product = "", batch = "";
        public String category = "", title = "", desc = "";
        public String sev = "Major";
        public String containment = "", correction = "", corrective = "", impact = "", notes = "";
        public String photo = "", reportedBy = "", owner = "", due = "";
        public String status = "new", deletedFrom = "";
        /** Field-level history: {at, field, from, to, by}. Bounded by Audit.MAX. */
        public JSONArray audit = new JSONArray();
        /** How many older field entries were dropped to keep the record a sane size. */
        public int auditDropped;
        public String inspection = "", capa = "";
        /** The status history: each entry is {at, from, to}. */
        public JSONArray log = new JSONArray();

        public JSONObject toJson() {
            JSONObject o = new JSONObject();
            try {
                o.put("id", id);
                o.put("at", at);
                o.put("area", areaCode);
                o.put("areaName", areaName);
                o.put("line", line);
                o.put("equipment", equipment);
                o.put("product", product);
                o.put("batch", batch);
                o.put("category", category);
                o.put("title", title);
                o.put("desc", desc);
                o.put("sev", sev);
                o.put("containment", containment);
                o.put("correction", correction);
                o.put("impact", impact);
                o.put("corrective",corrective);
                o.put("notes",notes);
                o.put("deletedFrom",deletedFrom);
                o.put("audit",audit);
                o.put("auditDropped",auditDropped);
                o.put("photo", photo);
                o.put("reportedBy", reportedBy);
                o.put("owner", owner);
                o.put("due", due);
                o.put("status", status);
                o.put("inspection", inspection);
                o.put("capa", capa);
                o.put("log", log);
            } catch (Throwable t) {
            }
            return o;
        }

        public static Issue from(JSONObject o) {
            Issue i = new Issue();
            i.id = o.optString("id", "");
            i.at = o.optLong("at", 0);
            i.areaCode = o.optString("area", "");
            i.areaName = o.optString("areaName", "");
            i.line = o.optString("line", "");
            i.equipment = o.optString("equipment", "");
            i.product = o.optString("product", "");
            i.batch = o.optString("batch", "");
            i.category = o.optString("category", "");
            i.title = o.optString("title", "");
            i.desc = o.optString("desc", "");
            i.sev = o.optString("sev", "Major");
            i.containment = o.optString("containment", "");
            i.correction = o.optString("correction", "");
            i.impact = o.optString("impact", "");
            i.corrective=o.optString("corrective", "");
            i.notes=o.optString("notes", "");
            i.deletedFrom=o.optString("deletedFrom", "");
            JSONArray au=o.optJSONArray("audit");
            i.audit=au==null?new JSONArray():au;
            i.auditDropped=o.optInt("auditDropped",0);
            i.photo = o.optString("photo", "");
            i.reportedBy = o.optString("reportedBy", "");
            i.owner = o.optString("owner", "");
            i.due = o.optString("due", "");
            i.status = o.optString("status", "new");
            i.inspection = o.optString("inspection", "");
            i.capa = o.optString("capa", "");
            JSONArray l = o.optJSONArray("log");
            i.log = l == null ? new JSONArray() : l;
            return i;
        }

        /**
         * Open means anywhere in the workflow before closed: a reopened issue is open again.
         * Archived is not a place in the workflow, it is where a record is kept, so an archived issue
         * is neither open nor closed and never lands in either count.
         */
        public boolean deleted() { return "deleted".equals(status); }
        public boolean active() { return !deleted() && !"archived".equals(status); }
        public boolean open() {
            return !"closed".equals(status) && active();
        }
    }

    static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences("jawla", Context.MODE_PRIVATE);
    }

    public static ArrayList<Issue> all(Context c) {
        ArrayList<Issue> out = new ArrayList<Issue>();
        String raw = sp(c).getString(K_ISSUES, "");
        if (raw == null || raw.length() == 0) return out;
        try {
            JSONArray a = new JSONArray(raw);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o != null) out.add(Issue.from(o));
            }
        } catch (Throwable t) {
        }
        Collections.sort(out, new Comparator<Issue>() {
            public int compare(Issue a, Issue b) {
                return a.at > b.at ? -1 : (a.at == b.at ? 0 : 1);   // newest first
            }
        });
        return out;
    }

    /**
     * The part of the log a filter shows. Archived records leave every list except their own, and an
     * issue that is not closed counts as open, a reopened one included.
     */
    public static ArrayList<Issue> filter(ArrayList<Issue> all, String mode) {
        ArrayList<Issue> out = new ArrayList<Issue>();
        for (Issue i : all) {
            if ("deleted".equals(mode)) { if (i.deleted()) out.add(i); continue; }
            if (i.deleted()) continue;
            if (mode != null && mode.startsWith("status:")) {
                if (mode.substring(7).equals(i.status)) out.add(i);
                continue;
            }
            boolean archived = "archived".equals(i.status);
            if ("archived".equals(mode)) {
                if (archived) out.add(i);
                continue;
            }
            if (archived) continue;
            if ("open".equals(mode)) {
                if (i.open()) out.add(i);
            } else if ("closed".equals(mode)) {
                if (!i.open()) out.add(i);
            } else {
                out.add(i);
            }
        }
        return out;
    }

    public static Issue get(Context c, String id) {
        for (Issue i : all(c)) if (i.id.equals(id)) return i;
        return null;
    }

    private static void save(Context c, ArrayList<Issue> list) {
        JSONArray a = new JSONArray();
        for (Issue i : list) a.put(i.toJson());
        sp(c).edit().putString(K_ISSUES, a.toString()).apply();
    }

    /** The next stable id: QL-001, QL-002. The counter only ever moves forward. */
    static String nextId(Context c) {
        int n = sp(c).getInt(K_SEQ, 0) + 1;
        sp(c).edit().putInt(K_SEQ, n).apply();
        return String.format(java.util.Locale.US, "QL-%03d", n);
    }

    /**
     * Records a new issue. It starts at «جديدة» and the log records that it was opened, so the first
     * state is in the history like every later one.
     */
    public static Issue create(Context c, Issue i) {
        ArrayList<Issue> list = all(c);
        i.id = nextId(c);
        if (i.at == 0) i.at = System.currentTimeMillis();
        i.status = "new";
        JSONArray log = new JSONArray();
        try {
            JSONObject row = new JSONObject();
            row.put("at", i.at);
            row.put("from", "");
            row.put("to", "new");
            log.put(row);
        } catch (Throwable t) {
        }
        i.log = log;
        list.add(i);
        save(c, list);
        return i;
    }

    /**
     * The workflow, in the one place every screen has to go through. Forward means the next step only;
     * closing is reachable from «تحقق» alone; backward moves are allowed because a record can be
     * returned to an earlier step, and «أعيد فتحها» is the way back from closed. A move that would skip
     * steps is refused and the skipped steps are named, so a refusal says what to do next.
     */
    public static ArrayList<String> blockedBy(String from, String to) {
        ArrayList<String> out = new ArrayList<String>();
        int a = indexOfStatus(from), b = indexOfStatus(to);
        if (b < 0 || a < 0 || a == b) return out;
        if ("reopened".equals(to)) {
            if (!"closed".equals(from)) out.add(statusAr("closed"));
            return out;
        }
        if ("closed".equals(to)) {
            if ("verify".equals(from)) return out;
            for (int i = a + 1; i < indexOfStatus("closed"); i++) out.add(statusAr(STATUS[i]));
            return out;
        }
        if ("new".equals(to)) return out;                       // a record can be sent back to the start
        if (b < a) return out;                                  // a step back is a return, not a skip
        for (int i = a + 1; i < b; i++) out.add(statusAr(STATUS[i]));
        return out;
    }

    public static boolean canMove(String from, String to) {
        return blockedBy(from, to).isEmpty();
    }

    /** Saves the editable fields. The status moves only through setStatus, so it cannot skip the log. */
    public static void update(Context c, Issue edited) {
        ArrayList<Issue> list = all(c);
        for (int k = 0; k < list.size(); k++) {
            Issue i = list.get(k);
            if (!i.id.equals(edited.id)) continue;
            if (!i.active()) return;
            edited.at = i.at;
            edited.status = i.status;
            edited.deletedFrom=i.deletedFrom;
            edited.log = i.log;
            edited.audit=i.audit;
            edited.auditDropped=i.auditDropped;
            Audit.diff(edited,i,new State(c).inspector());
            recordMove(i,edited);
            list.set(k, edited);
            save(c, list);
            return;
        }
    }

    /**
     * Moves an issue to another state and keeps the move. A no-op move records nothing, and a move
     * that skips mandatory steps is refused: the caller gets the names of the steps to pass first.
     */
    public static ArrayList<String> setStatus(Context c, String id, String to) {
        ArrayList<String> blocked = new ArrayList<String>();
        if (indexOfStatus(to) < 0) return blocked;
        ArrayList<Issue> list = all(c);
        for (Issue i : list) {
            if (!i.id.equals(id)) continue;
            if (!i.active() || to.equals(i.status)) return blocked;
            blocked = blockedBy(i.status, to);
            if (!blocked.isEmpty()) return blocked;
            JSONObject row = new JSONObject();
            try {
                row.put("at", System.currentTimeMillis());
                row.put("from", i.status);
                row.put("to", to);
            } catch (Throwable t) {
            }
            i.log.put(row);
            i.status = to;
            save(c, list);
            return blocked;
        }
        return blocked;
    }

    /** Soft removal keeps identity, content, links, photos and event history. */
    public static void archive(Context c, String id) { transition(c,id,"archive"); }
    public static boolean delete(Context c,String id) { return transition(c,id,"delete"); }
    public static boolean restore(Context c,String id) { return transition(c,id,"restore"); }
    public static boolean unarchive(Context c,String id) { return transition(c,id,"unarchive"); }
    private static boolean transition(Context c,String id,String action) {
        synchronized(State.LOCK) {
            ArrayList<Issue> all=all(c);
            for(Issue row:all) if(row.id.equals(id)) {
                String from=row.status,to;
                switch(action) {
                    case "archive": if(!row.active()) return false; to="archived"; break;
                    case "delete": if(row.deleted()) return false; row.deletedFrom=from;to="deleted";break;
                    case "restore":
                        if(!row.deleted()) return false;
                        to="archived".equals(row.deletedFrom)||indexOfStatus(row.deletedFrom)>=0?row.deletedFrom:"reopened";
                        row.deletedFrom="";break;
                    case "unarchive": if(!"archived".equals(from)) return false;to="reopened";break;
                    default:return false;
                }
                event(row.log,action,from,to,null,null);
                row.status=to;save(c,all);return true;
            }
            return false;
        }
    }

    static void event(JSONArray log,String action,String from,String to,JSONObject old,JSONObject now) {
        JSONObject row=new JSONObject();
        try {
            row.put("at",System.currentTimeMillis()).put("action",action).put("from",from).put("to",to);
            if(old!=null) row.put("oldLocation",old);
            if(now!=null) row.put("newLocation",now);
            log.put(row);
        } catch (Exception ignored) { }
    }

    static JSONObject placement(Issue i) {
        JSONObject row=new JSONObject();
        try { row.put("area",i.areaCode).put("areaName",i.areaName).put("category",i.category)
                    .put("line",i.line).put("equipment",i.equipment); } catch(Exception ignored) { }
        return row;
    }

    private static boolean recordMove(Issue before,Issue after) {
        JSONObject old=placement(before),now=placement(after);
        if(old.toString().equals(now.toString())) return false;
        event(after.log,"move",before.status,after.status,old,now);
        return true;
    }

    public static boolean relocate(Context c,String id,String code,String name,String category,String line,String equipment) {
        synchronized(State.LOCK) {
            ArrayList<Issue> all=all(c);
            for(int k=0;k<all.size();k++) {
                Issue before=all.get(k);
                if(!before.id.equals(id) || !before.active()) continue;
                Issue after=Issue.from(before.toJson());
                after.areaCode=code;after.areaName=name;after.category=category;after.line=line;after.equipment=equipment;
                if(!recordMove(before,after)) return false;
                Audit.diff(after,before,new State(c).inspector());
                all.set(k,after);save(c,all);return true;
            }
            return false;
        }
    }

    static String[] essentials() { return new String[]{"title","area","category","severity","desc","correction","owner","due"}; }
    static String[] extras() { return new String[]{"line","equipment","product","batch","containment","corrective","impact","reportedBy","inspection","capa","photo","notes","history"}; }
    static int additionalCount(Issue i,boolean linked) {
        int n=0;
        for(String v:new String[]{i.line,i.equipment,i.product,i.batch,i.containment,i.corrective,i.impact,
                i.reportedBy,i.inspection,i.photo,i.notes}) if(v!=null&&!v.trim().isEmpty()) n++;
        if(linked || !i.capa.trim().isEmpty()) n++;
        if(i.log.length()>0) n++;
        return n;
    }
    static boolean expanded(Context c,String id) { return sp(c).getBoolean("ql_detail_"+id,false); }
    static void setExpanded(Context c,String id,boolean on) { sp(c).edit().putBoolean("ql_detail_"+id,on).apply(); }

    static java.util.Set<String> deletedIds(ArrayList<Issue> records) {
        java.util.Set<String> ids=new java.util.HashSet<>();
        for(Issue row:records) if(row.deleted()) ids.add(row.id);
        return ids;
    }

    /** Permanently removes only the exact deleted set previewed in the confirmation. */
    static int emptyTrash(Context c,java.util.Set<String> confirmed) {
        synchronized(State.LOCK) {
            ArrayList<Issue> all=all(c);
            if(confirmed==null || !confirmed.equals(deletedIds(all))) return -1;
            if(confirmed.isEmpty()) return 0;
            java.util.HashSet<String> photos=new java.util.HashSet<>();
            for(Issue row:all) if(row.deleted() && !row.photo.isEmpty()) photos.add(row.photo);
            all.removeIf(row -> row.deleted() && confirmed.contains(row.id));
            save(c,all);
            Photos.removeTrashPhotos(c,photos);
            return confirmed.size();
        }
    }

    public static int indexOfStatus(String key) {
        for (int i = 0; i < STATUS.length; i++) if (STATUS[i].equals(key)) return i;
        return -1;
    }

    public static String statusAr(String key) {
        int i = indexOfStatus(key);
        if ("deleted".equals(key)) return Strings.t("record.deleted");
        if ("archived".equals(key)) return Strings.t("issues.archived");
        return i < 0 ? key : statusLabels()[i];
    }

    // ---- categories: his twelve to start with, and he can add and rename

    public static ArrayList<String[]> categories(Context c) {
        ArrayList<String[]> out = new ArrayList<String[]>();
        String raw = sp(c).getString(K_CATS, "");
        if (raw == null || raw.length() == 0) {
            for (String[] row : DEFAULT_CATS) out.add(new String[]{row[0], row[1]});
            return out;
        }
        try {
            JSONArray a = new JSONArray(raw);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o != null) out.add(new String[]{o.optString("id"), o.optString("name")});
            }
        } catch (Throwable t) {
        }
        return out;
    }

    /** Stores the category list as it now stands. Used by the manager and by the migration. */
    public static void saveCategories(Context c, ArrayList<String[]> cats) {
        JSONArray a = new JSONArray();
        for (String[] row : cats) {
            JSONObject o = new JSONObject();
            try {
                o.put("id", row[0]);
                o.put("name", row[1]);
            } catch (Throwable t) {
            }
            a.put(o);
        }
        sp(c).edit().putString(K_CATS, a.toString()).apply();
    }

    public static String addCategory(Context c, String name) {
        if (name == null || name.trim().length() == 0) return "";
        ArrayList<String[]> cats = categories(c);
        String id = "c" + (cats.size() + 1);
        cats.add(new String[]{id, name.trim()});
        saveCategories(c, cats);
        return id;
    }

    public static void renameCategory(Context c, String id, String name) {
        ArrayList<String[]> cats = categories(c);
        for (String[] row : cats) if (row[0].equals(id)) row[1] = name == null ? row[1] : name.trim();
        saveCategories(c, cats);
    }

    static String displayCategory(String id, String stored) {
        if (!Strings.en()) return stored;
        for (int i = 0; i < DEFAULT_CATS.length; i++) {
            String[] row = DEFAULT_CATS[i];
            if (row[0].equals(id) && row[1].equals(stored)) {
                switch (i) {
                    case 0: return Strings.t("l10n.issues.4f3821fc6");
                    case 1: return Strings.t("l10n.issues.4b2bb07aa");
                    case 2: return Strings.t("l10n.issues.45b2b6ff8");
                    case 3: return Strings.t("l10n.issues.18f06814f");
                    case 4: return Strings.t("l10n.issues.044a9e1da");
                    case 5: return Strings.t("l10n.issues.8b087439b");
                    case 6: return Strings.t("l10n.issues.19f8ecfe4");
                    case 7: return Strings.t("l10n.issues.d40df0304");
                    case 8: return Strings.t("l10n.issues.121b3cf04");
                    case 9: return Strings.t("l10n.issues.b7c961751");
                    case 10: return Strings.t("l10n.issues.6d54e22b3");
                    case 11: return Strings.t("l10n.issues.83b4b55ad");
                }
            }
        }
        return stored;
    }

    public static String categoryName(Context c, String id) {
        for (String[] row : categories(c)) if (row[0].equals(id)) return displayCategory(row[0], row[1]);
        return id;
    }

    public static ArrayList<Issue> overdue(ArrayList<Issue> all,String today) {
        ArrayList<Issue> out=filter(all,"open");
        out.removeIf(i -> !Command.isOverdue(i.due,today));
        return out;
    }

    /** How many issues are open, and how many are late. Late needs a due date, or it is unknown. */
    public static int[] counts(Context c, String today) {
        int open = 0, closed = 0, anyDue = 0;
        ArrayList<Issue> rows=all(c);
        for (Issue i : rows) {
            if (!i.active()) continue;   // inactive is kept, not counted
            if (i.open()) open++;
            else closed++;
            if (i.due != null && i.due.length() >= 10) {
                anyDue++;
            }
        }
        return new int[]{open, closed, overdue(rows,today).size(), anyDue};
    }
}
