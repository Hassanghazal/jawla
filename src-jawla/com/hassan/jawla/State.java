package com.hassan.jawla;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.ArrayList;

import java.io.File;
import java.util.HashMap;
import java.util.Iterator;

/** Session + per-item marks, findings, photos and area locks. All local. */
public class State {

    private static final String P = "jawla";
    private final SharedPreferences sp;
    private final Context ctx;
    /** Shared across every State instance in the process: one activity writes, another reads. */
    private static final HashMap<String, JSONObject> cache = new HashMap<String, JSONObject>();

    /**
     * The one lock for every read, write, clear and restore of the stored state, in State and in
     * Sessions. It is static because two activities hold two State instances: a per-instance lock
     * let one screen rewrite the shared cache and the preferences while another was reading them.
     */
    public static final Object LOCK = new Object();

    /**
     * The stored preferences that the structured sections above do not carry: per-area view choices,
     * the collapsed groups, where he left off, his repeat verdicts, the auto-advance setting and the
     * draft timestamps. They are dumped and restored as one bag, because a restore that silently drops
     * a verdict he recorded is a restore that lost his work.
     */
    private static final String[] EXTRA_PREFIXES = {"mode_", "order_", "cl_", "last_", "sim_", "ovv_",
            "nr_", "drt_", "auto_adv", "focus", "rem_"};

    private static boolean extra(String key) {
        for (String p : EXTRA_PREFIXES) if (key.startsWith(p)) return true;
        return false;
    }

    /** Non-null when this reads a closed session instead of the live one. */
    private final JSONObject archive;
    /** A closed session is read-only: writes are dropped so a saved record cannot change. */
    private final boolean readOnly;

    public State(Context c) {
        this(c, null, false);
    }

    /** Reads a closed session from its saved JSON. readOnly blocks every write. */
    public State(Context c, JSONObject archive, boolean readOnly) {
        ctx = c.getApplicationContext();
        sp = ctx.getSharedPreferences(P, Context.MODE_PRIVATE);
        this.archive = archive;
        this.readOnly = readOnly;
    }

    public boolean isArchive() {
        return archive != null;
    }

    public long session() {
        if (archive != null) return archive.optLong("start", 0);
        return sp.getLong("session", 0);
    }

    public long sessionEnd() {
        return archive == null ? 0 : archive.optLong("end", 0);
    }

    /** Starts a fresh session: the live marks and locks go, closed sessions and their photos stay. */
    public void startSession() {
        if (readOnly) return;
        synchronized (LOCK) {
            SharedPreferences.Editor ed = sp.edit().putLong("session", System.currentTimeMillis());
            for (String k : sp.getAll().keySet()) {
                if (k.startsWith("a_") || k.startsWith("done_") || k.startsWith("v_") || k.startsWith("dr_")
                        || k.startsWith("tg_") || k.startsWith("nr_") || k.equals("last_area") || k.startsWith("ov_") || k.startsWith("ovv_")
                    || k.equals("session_note") || k.equals(Scope.K)) ed.remove(k);
            }
            ed.apply();
            cache.clear();
        }
    }

    private File photoDir() {
        File d = new File(ctx.getFilesDir(), "photos");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public File photoFile(String name) {
        return new File(photoDir(), name);
    }

    /** The scope of a focused tour, or null for a normal one over the whole catalogue. */
    public JSONObject focus() {
        if (archive != null) return archive.optJSONObject(Scope.K);
        String raw = sp.getString(Scope.K, "");
        if (raw == null || raw.length() == 0) return null;
        try {
            return new JSONObject(raw);
        } catch (Throwable t) {
            return null;
        }
    }

    public void setFocus(JSONObject focus) {
        if (readOnly) return;
        synchronized (LOCK) {
            if (focus == null || !Scope.active(focus)) sp.edit().remove(Scope.K).apply();
            else sp.edit().putString(Scope.K, focus.toString()).apply();
        }
    }

    public void clearFocus() {
        setFocus(null);
    }

    private File audioDir() {
        File d = new File(ctx.getFilesDir(), "audio");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public File audioFile(String name) {
        return new File(audioDir(), name);
    }

    public String newAudioName() {
        return "v" + System.currentTimeMillis() + ".m4a";
    }

    /** The voice note recorded on this item, or "" when there is none. */
    public String audio(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        return e == null ? "" : e.optString("audio", "");
    }

    /** Its length as recorded, so a closed session keeps the figure even if the file is gone. */
    public long audioMs(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        return e == null ? 0 : e.optLong("audms", 0);
    }

    public void setAudio(String code, String id, String name, long ms) {
        if (readOnly) return;
        synchronized (LOCK) {
            JSONObject o = area(code);
            try {
                JSONObject e = entry(o, id);
                if (name == null || name.length() == 0) {
                    e.remove("audio");
                    e.remove("audms");
                } else {
                    e.put("audio", name);
                    e.put("audms", ms);
                }
            } catch (Throwable t) {
            }
            save(code, o);
        }
    }

    public String newPhotoName() {
        return "p" + System.currentTimeMillis() + ".jpg";
    }

    private void deletePhotos() {
        File d = photoDir();
        File[] fs = d.listFiles();
        if (fs == null) return;
        for (File f : fs) f.delete();
    }

    /** The stored entries for one area, for code that counts from the content rather than from State. */
    JSONObject raw(String code) {
        return area(code);
    }

    private JSONObject area(String code) {
        synchronized (LOCK) {
            return area0(code);
        }
    }

    private JSONObject area0(String code) {
        if (archive != null) {
            JSONObject all = archive.optJSONObject("areas");
            JSONObject a = all == null ? null : all.optJSONObject(code);
            return a == null ? new JSONObject() : a;
        }
        JSONObject o = cache.get(code);
        if (o != null) return o;
        try {
            o = new JSONObject(sp.getString("a_" + code, "{}"));
        } catch (Throwable t) {
            o = new JSONObject();
        }
        cache.put(code, o);
        return o;
    }

    private void save(String code, JSONObject o) {
        synchronized (LOCK) {
            save0(code, o);
        }
    }

    private void save0(String code, JSONObject o) {
        if (readOnly) return;
        if (archive != null) {
            try {
                JSONObject all = archive.optJSONObject("areas");
                if (all == null) {
                    all = new JSONObject();
                    archive.put("areas", all);
                }
                all.put(code, o);
            } catch (Throwable t) {
            }
            return;
        }
        cache.put(code, o);
        sp.edit().putString("a_" + code, o.toString()).apply();
    }

    private JSONObject entry(JSONObject o, String id) {
        JSONObject e = o.optJSONObject(id);
        if (e == null) {
            e = new JSONObject();
            try {
                o.put(id, e);
            } catch (Throwable t) {
            }
        }
        return e;
    }

    public boolean isOk(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        return e != null && e.optBoolean("ok", false);
    }

    public void setOk(String code, String id, boolean ok) {
        if (readOnly) return;
        synchronized (LOCK) {
            JSONObject o = area(code);
            try {
                JSONObject e = entry(o, id);
                if (ok) {
                    e.remove("na");
                    e.remove("nar");
                    e.remove("nat");
                    e.remove("nab");
                }
                e.put("ok", ok);
                if (ok) e.put("okat", System.currentTimeMillis());
                else e.remove("okat");
            } catch (Throwable t) {
            }
            save(code, o);
        }
    }

    public long okAt(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        return e == null ? 0 : e.optLong("okat", 0);
    }

    /** Day titles for the daily log: key is yyyyMMdd. */
    public String dayTitle(String key) {
        return sp.getString("t_" + key, "");
    }

    public void setDayTitle(String key, String title) {
        if (readOnly) return;
        if (title == null || title.trim().length() == 0) sp.edit().remove("t_" + key).apply();
        else sp.edit().putString("t_" + key, title.trim()).apply();
    }

    public java.util.List<String> dayTitles() {
        java.util.ArrayList<String> out = new java.util.ArrayList<String>();
        for (java.util.Map.Entry<String, ?> e : sp.getAll().entrySet()) {
            if (e.getKey().startsWith("t_")) out.add(e.getKey().substring(2));
        }
        return out;
    }

    public JSONObject dump() {
        synchronized (LOCK) {
            return dump0();
        }
    }

    private JSONObject dump0() {
        JSONObject o = new JSONObject();
        try {
            o.put("app", "jawla");
            o.put("v", 2);
            o.put("schema", Migrate.schema(ctx));
            o.put("at", System.currentTimeMillis());
            o.put("session", session());
            JSONObject areas = new JSONObject();
            JSONObject done = new JSONObject();
            JSONObject titles = new JSONObject();
            JSONObject sessions = new JSONObject();
            JSONObject follows = new JSONObject();
            JSONObject custom = new JSONObject();
            JSONObject drafts = new JSONObject();
            JSONObject overlay = new JSONObject();
            JSONObject visits = new JSONObject();
            JSONObject focus = focus();
            if (focus != null && Scope.active(focus)) o.put("focus", focus);
            o.put("remOn", sp.getBoolean("rem_on", false) ? "1" : "0");
            o.put("remHour", sp.getInt("rem_hour", 8));
            for (java.util.Map.Entry<String, ?> e : sp.getAll().entrySet()) {
                String k = e.getKey();
                Object v = e.getValue();
                if (k.startsWith("a_")) {
                    try {
                        areas.put(k.substring(2), new JSONObject(String.valueOf(v)));
                    } catch (Throwable t) {
                    }
                } else if (k.startsWith("done_")) {
                    try {
                        done.put(k.substring(5), v);
                    } catch (Throwable t) {
                    }
                } else if (k.startsWith("t_")) {
                    try {
                        titles.put(k.substring(2), String.valueOf(v));
                    } catch (Throwable t) {
                    }
                } else if (k.startsWith("v_")) {
                    try {
                        visits.put(k.substring(2), v);
                    } catch (Throwable t) {
                    }
                } else if (k.startsWith("f_")) {
                    try {
                        follows.put(k.substring(2), new org.json.JSONArray(String.valueOf(v)));
                    } catch (Throwable t) {
                    }
                } else if (k.startsWith("s_")) {
                    try {
                        sessions.put(k.substring(2), new JSONObject(String.valueOf(v)));
                    } catch (Throwable t) {
                    }
                } else if (k.startsWith("c_")) {
                    try {
                        custom.put(k.substring(2), new org.json.JSONArray(String.valueOf(v)));
                    } catch (Throwable t) {
                    }
                } else if (k.startsWith("ov_") || k.startsWith("ovv_")) {
                    overlay.put(k, String.valueOf(v));
                } else if (k.startsWith("dr_")) {
                    try {
                        drafts.put(k.substring(3), String.valueOf(v));
                    } catch (Throwable t) {
                    }
                }
            }
            o.put("areas", areas);
            o.put("done", done);
            o.put("titles", titles);
            o.put("sessions", sessions);
            o.put("follows", follows);
            o.put("visits", visits);
            o.put("custom", custom);
            o.put("drafts", drafts);
            o.put("overlay", overlay);
            o.put("siteHidden", siteHidden());
            if (inspector().length() > 0) o.put("inspector", inspector());
            if (siteName().length() > 0) o.put("siteName", siteName());
            o.put("naThreshold", naThreshold());
            o.put("reportEnglish", reportEnglish());
            o.put("keepOriginalPhoto", keepOriginalPhoto());
            try {
                String issues = sp.getString(Issues.K_ISSUES, "");
                if (issues != null && issues.length() > 0) o.put("issues", new org.json.JSONArray(issues));
                String cats = sp.getString(Issues.K_CATS, "");
                if (cats != null && cats.length() > 0) o.put("issueCategories", new org.json.JSONArray(cats));
                o.put("issueSeq", sp.getInt(Issues.K_SEQ, 0));
                String capas = sp.getString(Capa.K_LIST, "");
                if (capas != null && capas.length() > 0) o.put("capas", new org.json.JSONArray(capas));
                o.put("capaSeq", sp.getInt(Capa.K_SEQ, 0));
            } catch (Throwable t) {
            }
            JSONObject extras = new JSONObject();
            for (java.util.Map.Entry<String, ?> e : sp.getAll().entrySet()) {
                String k = e.getKey();
                if (!extra(k)) continue;
                try {
                    extras.put(k, e.getValue());
                } catch (Throwable t) {
                }
            }
            if (extras.length() > 0) o.put("extras", extras);
            if (sessionNote().length() > 0) o.put("sessionNote", sessionNote());
        } catch (Throwable t) {
        }
        return o;
    }

    public void restore(JSONObject o) {
        synchronized (LOCK) {
            restore0(o);
        }
    }

    private void restore0(JSONObject o) {
        if (readOnly) return;
        SharedPreferences.Editor ed = sp.edit();
        for (String k : sp.getAll().keySet()) {
            if (k.startsWith("a_") || k.startsWith("done_") || k.startsWith("t_") || k.startsWith("s_")
                    || k.startsWith("f_") || k.startsWith("v_") || k.startsWith("c_") || k.startsWith("dr_")
                    || k.startsWith("tg_") || k.startsWith("ql_") || k.startsWith("capa_")) ed.remove(k);
        }
        ed.putLong("session", o.optLong("session", System.currentTimeMillis()));
        JSONObject areas = o.optJSONObject("areas");
        if (areas != null) {
            for (java.util.Iterator<String> it = areas.keys(); it.hasNext(); ) {
                String code = it.next();
                ed.putString("a_" + code, areas.optJSONObject(code) == null ? "{}" : areas.optJSONObject(code).toString());
            }
        }
        JSONObject done = o.optJSONObject("done");
        if (done != null) {
            for (java.util.Iterator<String> it = done.keys(); it.hasNext(); ) {
                String code = it.next();
                ed.putLong("done_" + code, done.optLong(code, 0));
            }
        }
        JSONObject titles = o.optJSONObject("titles");
        if (titles != null) {
            for (java.util.Iterator<String> it = titles.keys(); it.hasNext(); ) {
                String k = it.next();
                ed.putString("t_" + k, titles.optString(k, ""));
            }
        }
        JSONObject visits = o.optJSONObject("visits");
        if (visits != null) {
            for (java.util.Iterator<String> it = visits.keys(); it.hasNext(); ) {
                String k = it.next();
                ed.putLong("v_" + k, visits.optLong(k, 0));
            }
        }
        JSONObject follows = o.optJSONObject("follows");
        if (follows != null) {
            for (java.util.Iterator<String> it = follows.keys(); it.hasNext(); ) {
                String code = it.next();
                org.json.JSONArray arr = follows.optJSONArray(code);
                if (arr != null && arr.length() > 0) ed.putString("f_" + code, arr.toString());
            }
        }
        JSONObject sessions = o.optJSONObject("sessions");
        if (sessions != null) {
            for (java.util.Iterator<String> it = sessions.keys(); it.hasNext(); ) {
                String k = it.next();
                JSONObject one = sessions.optJSONObject(k);
                if (one != null) ed.putString("s_" + k, one.toString());
            }
        }
        JSONObject custom = o.optJSONObject("custom");
        if (custom != null) {
            for (java.util.Iterator<String> it = custom.keys(); it.hasNext(); ) {
                String code = it.next();
                org.json.JSONArray arr = custom.optJSONArray(code);
                if (arr != null && arr.length() > 0) ed.putString("c_" + code, arr.toString());
            }
        }
        JSONObject overlay = o.optJSONObject("overlay");
        if (overlay != null) {
            for (java.util.Iterator<String> it = overlay.keys(); it.hasNext(); ) {
                String k = it.next();
                if (k.startsWith("ov_") || k.startsWith("ovv_")) ed.putString(k, overlay.optString(k, ""));
            }
        }
        JSONObject drafts = o.optJSONObject("drafts");
        if (drafts != null) {
            for (java.util.Iterator<String> it = drafts.keys(); it.hasNext(); ) {
                String k = it.next();
                String v = drafts.optString(k, "");
                if (v.length() > 0) ed.putString("dr_" + k, v);
            }
        }
        if (o.has("sessionNote")) {
            String t = o.optString("sessionNote", "");
            if (t.length() > 0) ed.putString("session_note", t);
            else ed.remove("session_note");
        }
        if (o.has("inspector")) {
            String who = o.optString("inspector", "");
            if (who.length() > 0) ed.putString("inspector", who);
            else ed.remove("inspector");
        }
        if (o.has("siteName")) {
            String nm = o.optString("siteName", "");
            if (nm.length() > 0) ed.putString("site_name", nm);
            else ed.remove("site_name");
        }
        if (o.has("naThreshold")) ed.putInt("na_threshold", o.optInt("naThreshold", 20));
        if (o.has("reportEnglish")) ed.putBoolean("report_en", o.optBoolean("reportEnglish", false));
        if (o.has("keepOriginalPhoto")) ed.putBoolean("photo_orig", o.optBoolean("keepOriginalPhoto", false));
        if (o.has("siteHidden")) {
            if (o.optBoolean("siteHidden", false)) ed.putBoolean("site_hide", true);
            else ed.remove("site_hide");
        }
        // every key the structured sections do not name is cleared, then written back from the file
        for (String k : new java.util.ArrayList<String>(sp.getAll().keySet())) {
            if (extra(k)) ed.remove(k);
        }
        if (o.has("focus")) {
            JSONObject focus = o.optJSONObject("focus");
            if (focus != null && Scope.active(focus)) ed.putString(Scope.K, focus.toString());
            else ed.remove(Scope.K);
        } else if (!readOnly) {
            ed.remove(Scope.K);
        }
        if (o.has("remOn")) ed.putString("rem_on", o.optString("remOn", ""));
        if (o.has("remHour")) ed.putInt("rem_hour", o.optInt("remHour", 8));
        JSONObject extras = o.optJSONObject("extras");
        if (extras != null) {
            for (Iterator<String> it = extras.keys(); it.hasNext(); ) {
                String k = it.next();
                Object v = extras.opt(k);
                if (v == null) continue;
                if (v instanceof Boolean) ed.putBoolean(k, (Boolean) v);
                else if (v instanceof Integer) ed.putInt(k, (Integer) v);
                else if (v instanceof Long) ed.putLong(k, (Long) v);
                else if (v instanceof Number) ed.putLong(k, ((Number) v).longValue());
                else ed.putString(k, String.valueOf(v));
            }
        }
        if (archive == null) {
            try {
                JSONObject focus = focus();
                if (focus != null && Scope.active(focus)) o.put("focus", focus);
                String rem = sp.getString("rem_on", "");
                if (rem != null && rem.length() > 0) o.put("remOn", rem);
                o.put("remHour", sp.getInt("rem_hour", 8));
            } catch (Throwable t) {
            }
        }
        // the Quality Log travels with the backup like every other record
        org.json.JSONArray issues = o.optJSONArray("issues");
        if (issues != null) ed.putString(Issues.K_ISSUES, issues.toString());
        org.json.JSONArray cats = o.optJSONArray("issueCategories");
        if (cats != null) ed.putString(Issues.K_CATS, cats.toString());
        if (o.has("issueSeq")) ed.putInt(Issues.K_SEQ, o.optInt("issueSeq", 0));
        org.json.JSONArray capas = o.optJSONArray("capas");
        if (capas != null) ed.putString(Capa.K_LIST, capas.toString());
        if (o.has("capaSeq")) ed.putInt(Capa.K_SEQ, o.optInt("capaSeq", 0));
        // the file says which version its data is; a restore keeps that, so the migration runs from
        // the right place instead of treating a version 2 file as a first install
        ed.putInt(Migrate.K_SCHEMA, Migrate.schemaOf(o));
        ed.apply();
        cache.clear();
    }

    public String findingSev(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        if (e == null) return null;
        String s = e.optString("sev", "");
        return s.length() == 0 ? null : s;
    }

    public String findingNote(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        return e == null ? "" : e.optString("note", "");
    }

    public long findingAt(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        return e == null ? 0 : e.optLong("at", 0);
    }

    public String photo(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        return e == null ? "" : e.optString("photo", "");
    }

    public void setPhoto(String code, String id, String name) {
        if (readOnly) return;
        synchronized (LOCK) {
            JSONObject o = area(code);
            try {
                entry(o, id).put("photo", name == null ? "" : name);
            } catch (Throwable t) {
            }
            save(code, o);
        }
    }

    public void setFinding(String code, String id, String sev, String note) {
        if (readOnly) return;
        synchronized (LOCK) {
            JSONObject o = area(code);
            try {
                JSONObject e = entry(o, id);
                // a finding replaces an N/A: the item is applicable again
                e.remove("na");
                e.remove("nar");
                e.remove("nat");
                e.remove("nab");
                e.put("sev", sev);
                e.put("note", note == null ? "" : note);
                e.put("at", System.currentTimeMillis());
                e.put("ok", false);
                // a fresh finding starts open: the lifecycle of an earlier one does not carry over
                e.remove("st");
                e.remove("own");
                e.remove("due");
                e.remove("log");
            } catch (Throwable t) {
            }
            save(code, o);
        }
    }

    /** Editing an existing finding leaves its identity, due date, owner and status history intact. */
    public boolean updateFinding(String code, String id, String sev, String note) {
        if (readOnly || sev == null || sev.isEmpty()) return false;
        synchronized (LOCK) {
            JSONObject o = area(code);
            JSONObject e = o.optJSONObject(id);
            if (e == null || e.optString("sev", "").isEmpty()) return false;
            String text = note == null ? "" : note;
            if (sev.equals(e.optString("sev", "")) && text.equals(e.optString("note", ""))) return true;
            try {
                e.put("sev", sev);
                e.put("note", text);
            } catch (Throwable error) { return false; }
            save(code,o);
            return true;
        }
    }

    public void clearFinding(String code, String id) {
        if (readOnly) return;
        synchronized (LOCK) {
            JSONObject o = area(code);
            JSONObject e = o.optJSONObject(id);
            if (e != null) {
                String p = e.optString("photo", "");
                e.remove("sev");
                e.remove("note");
                e.remove("at");
                e.remove("st");
                e.remove("own");
                e.remove("due");
                e.remove("log");
                if (p.length() > 0) {
                    e.remove("photo");
                    photoFile(p).delete();
                }
                save(code, o);
            }
        }
    }

    // ---- the finding lifecycle: status, owner, due date, and the log of every change ----
    // A finding is open the moment it is recorded, with nothing for him to tap during the tour. The
    // status, the owner and the due date are set afterwards from the findings list, and every change
    // is logged with its time and the state it moved from, so a closure can always be read back.

    public static final String OPEN = "open", PROG = "prog", DONE = "done";

    /** The status of a finding: open when it was never touched, "" when the item is not a finding. */
    public String status(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        if (e == null || e.optString("sev", "").length() == 0) return "";
        String st = e.optString("st", "");
        return st.length() == 0 ? OPEN : st;
    }

    public String owner(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        return e == null ? "" : e.optString("own", "");
    }

    /** The due date as yyyy-mm-dd, or "" when none was set. */
    public String due(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        return e == null ? "" : e.optString("due", "");
    }

    /** The log of status changes, oldest first: each entry is {at, from, to}. */
    public org.json.JSONArray statusLog(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        org.json.JSONArray a = e == null ? null : e.optJSONArray("log");
        return a == null ? new org.json.JSONArray() : a;
    }

    public void setStatus(String code, String id, String to) {
        if (readOnly) return;
        if (!OPEN.equals(to) && !PROG.equals(to) && !DONE.equals(to)) return;
        synchronized (LOCK) {
            JSONObject o = area(code);
            try {
                JSONObject e = entry(o, id);
                if (e.optString("sev", "").length() == 0) return;   // only a finding has a status
                String from = e.optString("st", OPEN);
                if (from.equals(to)) return;
                e.put("st", to);
                org.json.JSONArray log = e.optJSONArray("log");
                if (log == null) log = new org.json.JSONArray();
                org.json.JSONObject row = new org.json.JSONObject();
                row.put("at", System.currentTimeMillis());
                row.put("from", from);
                row.put("to", to);
                log.put(row);
                e.put("log", log);
            } catch (Throwable t) {
            }
            save(code, o);
        }
    }

    public void setOwner(String code, String id, String who) {
        if (readOnly) return;
        synchronized (LOCK) {
            JSONObject o = area(code);
            try {
                JSONObject e = entry(o, id);
                if (who == null || who.trim().length() == 0) e.remove("own");
                else e.put("own", who.trim());
            } catch (Throwable t) {
            }
            save(code, o);
        }
    }

    public void setDue(String code, String id, String ymd) {
        if (readOnly) return;
        synchronized (LOCK) {
            JSONObject o = area(code);
            try {
                JSONObject e = entry(o, id);
                if (ymd == null || ymd.trim().length() == 0) e.remove("due");
                else e.put("due", ymd.trim());
            } catch (Throwable t) {
            }
            save(code, o);
        }
    }

    public int okCount(String code) {
        int n = 0;
        JSONObject o = area(code);
        for (Iterator<String> it = o.keys(); it.hasNext(); ) {
            JSONObject e = o.optJSONObject(it.next());
            if (e != null && e.optBoolean("ok", false)) n++;
        }
        return n;
    }

    public int findCount(String code) {
        int n = 0;
        JSONObject o = area(code);
        for (Iterator<String> it = o.keys(); it.hasNext(); ) {
            JSONObject e = o.optJSONObject(it.next());
            if (e != null && e.optString("sev", "").length() > 0) n++;
        }
        return n;
    }

    public int sevCount(String code, String sev) {
        int n = 0;
        JSONObject o = area(code);
        for (Iterator<String> it = o.keys(); it.hasNext(); ) {
            JSONObject e = o.optJSONObject(it.next());
            if (e != null && sev.equals(e.optString("sev", ""))) n++;
        }
        return n;
    }

    public boolean done(String code) {
        return doneAt(code) > 0;
    }

    /**
     * His verdict on a pair of similar notes: "same" or "different". Stored under its own key so a
     * pair he judged is never offered again, and never merged either way.
     */
    public String pairVerdict(String key) {
        synchronized (LOCK) {
            return sp.getString("sim_" + key, "");
        }
    }

    public void setPairVerdict(String key, String verdict) {
        if (readOnly) return;
        synchronized (LOCK) {
            sp.edit().putString("sim_" + key, verdict == null ? "" : verdict).apply();
        }
    }

    // ---- the site layer: generic access, so one class owns its shape and nobody else reads the keys ----

    public String rawGet(String key) {
        synchronized (LOCK) {
            return sp.getString(key, "");
        }
    }

    public void putRaw(String key, String value) {
        if (readOnly) return;
        synchronized (LOCK) {
            if (value == null || value.length() == 0) sp.edit().remove(key).apply();
            else sp.edit().putString(key, value).apply();
        }
    }

    public void removeRaw(String key) {
        if (readOnly) return;
        synchronized (LOCK) {
            sp.edit().remove(key).apply();
        }
    }

    /** Every key that starts with this prefix, sorted, so the overlay can walk its own records. */
    public ArrayList<String> rawKeys(String prefix) {
        synchronized (LOCK) {
            ArrayList<String> out = new ArrayList<String>();
            for (String k : sp.getAll().keySet()) if (k.startsWith(prefix)) out.add(k);
            java.util.Collections.sort(out);
            return out;
        }
    }

    /** The recommendations box on the report. Stored with the session, copied into it when it closes. */
    public String sessionNote() {
        synchronized (LOCK) {
            return sp.getString("session_note", "");
        }
    }

    public void setSessionNote(String t) {
        if (readOnly) return;
        synchronized (LOCK) {
            if (t == null || t.trim().length() == 0) sp.edit().remove("session_note").apply();
            else sp.edit().putString("session_note", t.trim()).apply();
        }
    }

    // ---- the tour: how this area is walked, what is true today, and what he has folded away ----

    /** 0 = سريعة (core only), 1 = كاملة (everything). Remembered per area, so he sets it once. */
    public int mode(String code) {
        synchronized (LOCK) {
            return sp.getInt("mode_" + code, Model.MODE_FULL);
        }
    }

    public void setMode(String code, int m) {
        if (readOnly) return;
        synchronized (LOCK) {
            sp.edit().putInt("mode_" + code, m == Model.MODE_QUICK ? Model.MODE_QUICK : Model.MODE_FULL).apply();
        }
    }

    /** 0 = default order, 1 = open critical items first inside their section. */
    public int order(String code) {
        synchronized (LOCK) {
            return sp.getInt("order_" + code, Model.ORDER_DEFAULT);
        }
    }

    public void setOrder(String code, int o) {
        if (readOnly) return;
        synchronized (LOCK) {
            sp.edit().putInt("order_" + code, o == Model.ORDER_CRIT_FIRST ? Model.ORDER_CRIT_FIRST : Model.ORDER_DEFAULT).apply();
        }
    }

    /** A condition that is true today. Session-scoped: a new session starts with all of them off. */
    public boolean trigger(String code, String key) {
        synchronized (LOCK) {
            return sp.getBoolean("tg_" + code + "_" + key, false);
        }
    }

    public void setTrigger(String code, String key, boolean on) {
        if (readOnly) return;
        synchronized (LOCK) {
            sp.edit().putBoolean("tg_" + code + "_" + key, on).apply();
        }
    }

    public void clearTriggers(String code) {
        if (readOnly) return;
        synchronized (LOCK) {
            SharedPreferences.Editor ed = sp.edit();
            for (String k : sp.getAll().keySet()) {
                if (k.startsWith("tg_" + code + "_")) ed.remove(k);
            }
            ed.apply();
        }
    }

    /** A folded section in this area. Remembered per area, like the mode. */
    public boolean collapsed(String code, String tag) {
        synchronized (LOCK) {
            return sp.getBoolean("cl_" + code + "_" + tag, false);
        }
    }

    public void setCollapsed(String code, String tag, boolean on) {
        if (readOnly) return;
        synchronized (LOCK) {
            sp.edit().putBoolean("cl_" + code + "_" + tag, on).apply();
        }
    }

    /** -1 = follow the tour mode, 0 = off, 1 = on. */
    public int autoAdvance() {
        synchronized (LOCK) {
            return sp.getInt("auto_adv", -1);
        }
    }

    public void setAutoAdvance(int v) {
        if (readOnly) return;
        synchronized (LOCK) {
            sp.edit().putInt("auto_adv", v < 0 ? -1 : (v > 0 ? 1 : 0)).apply();
        }
    }

    /** Whether a saved mark should move him on: the setting when he set one, else the mode's default. */
    public boolean autoAdvanceOn(String code) {
        int v = autoAdvance();
        if (v >= 0) return v == 1;
        return mode(code) == Model.MODE_QUICK;
    }

    // ---- where he was: the last item he opened in an area, so the area can offer to go back ----

    public String lastItem(String code) {
        synchronized (LOCK) {
            return sp.getString("last_" + code, "");
        }
    }

    /** The area he was last inside, so the home screen can offer to carry on where he stopped. */
    public String lastArea() {
        synchronized (LOCK) {
            return sp.getString("last_area", "");
        }
    }

    public void setLastArea(String code) {
        if (readOnly) return;
        synchronized (LOCK) {
            if (code == null || code.length() == 0) sp.edit().remove("last_area").apply();
            else sp.edit().putString("last_area", code).apply();
        }
    }

    public void setLastItem(String code, String id) {
        if (readOnly) return;
        synchronized (LOCK) {
            if (id == null || id.length() == 0) sp.edit().remove("last_" + code).apply();
            else sp.edit().putString("last_" + code, id).apply();
        }
    }

    // ---- drafts: what he typed but has not saved yet, so a screen change never eats it ----

    public String draft(String code, String id) {
        synchronized (LOCK) {
            return sp.getString("dr_" + code + "_" + id, "");
        }
    }

    public void saveDraft(String code, String id, String text) {
        if (readOnly) return;
        synchronized (LOCK) {
            if (text == null || text.trim().length() == 0) {
                sp.edit().remove("dr_" + code + "_" + id).remove("drt_" + code + "_" + id).apply();
            } else {
                sp.edit().putString("dr_" + code + "_" + id, text)
                        .putLong("drt_" + code + "_" + id, System.currentTimeMillis()).apply();
            }
        }
    }

    public void clearDraft(String code, String id) {
        if (readOnly) return;
        synchronized (LOCK) {
            sp.edit().remove("dr_" + code + "_" + id).remove("drt_" + code + "_" + id).apply();
        }
    }

    /** When the draft was last touched, so the drafts screen can order them newest first. */
    public long draftAt(String code, String id) {
        synchronized (LOCK) {
            return sp.getLong("drt_" + code + "_" + id, 0);
        }
    }

    /**
     * Keeps the last {@link #DRAFT_VERSIONS} versions of a draft, newest first, so a bad edit or an
     * accidental clear can be looked at and copied back. The same text is never stored twice.
     */
    public static final int DRAFT_VERSIONS = 3;

    public org.json.JSONArray draftVersions(String code, String id) {
        synchronized (LOCK) {
            try {
                return new org.json.JSONArray(sp.getString("drv_" + code + "_" + id, "[]"));
            } catch (Throwable t) {
                return new org.json.JSONArray();
            }
        }
    }

    /** Records a version of this draft. Returns true when it was stored, false when it was a repeat. */
    public boolean pushDraftVersion(String code, String id, String text) {
        if (readOnly) return false;
        if (text == null || text.trim().length() == 0) return false;
        synchronized (LOCK) {
            org.json.JSONArray old = draftVersions(code, id);
            if (old.length() > 0) {
                org.json.JSONObject top = old.optJSONObject(0);
                if (top != null && text.equals(top.optString("text", ""))) return false;
            }
            org.json.JSONArray next = new org.json.JSONArray();
            try {
                org.json.JSONObject v = new org.json.JSONObject();
                v.put("at", System.currentTimeMillis());
                v.put("text", text);
                next.put(v);
                for (int i = 0; i < old.length() && next.length() < DRAFT_VERSIONS; i++) {
                    org.json.JSONObject one = old.optJSONObject(i);
                    if (one != null) next.put(one);
                }
            } catch (Throwable t) {
            }
            sp.edit().putString("drv_" + code + "_" + id, next.toString()).apply();
            return true;
        }
    }

    /**
     * The reason he is typing in the N/A dialog. It lives on its own so a hard kill inside the dialog
     * does not lose it, and it is not listed among the open drafts: it is a few seconds of typing
     * inside a modal, not text he left behind on a screen.
     */
    public String naDraft(String code, String id) {
        synchronized (LOCK) {
            return sp.getString("nr_" + code + "_" + id, "");
        }
    }

    public void saveNaDraft(String code, String id, String text) {
        if (readOnly) return;
        synchronized (LOCK) {
            if (text == null || text.trim().length() == 0) sp.edit().remove("nr_" + code + "_" + id).apply();
            else sp.edit().putString("nr_" + code + "_" + id, text).apply();
        }
    }

    public void clearNaDraft(String code, String id) {
        if (readOnly) return;
        synchronized (LOCK) {
            sp.edit().remove("nr_" + code + "_" + id).apply();
        }
    }

    /** One open draft, as the drafts screen lists it. */
    public static class Draft {
        public String code = "", id = "", text = "";
        public long at;

        /** The first line, cut to what a row can hold. */
        public String firstLine() {
            String one = text.replace('\n', ' ').trim();
            return one.length() <= 70 ? one : one.substring(0, 70).trim() + "…";
        }
    }

    /** Every open draft on the phone, newest first. Nothing else reads the dr_ keys directly. */
    public ArrayList<Draft> drafts() {
        synchronized (LOCK) {
            ArrayList<Draft> out = new ArrayList<Draft>();
            for (java.util.Map.Entry<String, ?> e : sp.getAll().entrySet()) {
                String k = e.getKey();
                if (!k.startsWith("dr_")) continue;
                String rest = k.substring(3);
                int cut = rest.indexOf('_');
                if (cut <= 0 || cut >= rest.length() - 1) continue;
                Draft d = new Draft();
                d.code = rest.substring(0, cut);
                d.id = rest.substring(cut + 1);
                d.text = String.valueOf(e.getValue());
                d.at = draftAt(d.code, d.id);
                if (d.text.trim().length() > 0) out.add(d);
            }
            java.util.Collections.sort(out, new java.util.Comparator<Draft>() {
                public int compare(Draft a, Draft b) {
                    return a.at == b.at ? a.id.compareTo(b.id) : (b.at > a.at ? 1 : -1);
                }
            });
            return out;
        }
    }

    public int draftCount() {
        return drafts().size();
    }

    // ---- the site profile: his own items, kept apart from the shipped content ----

    /** The items he added to an area, exactly as he typed them. */
    public org.json.JSONArray custom(String code) {
        synchronized (LOCK) {
            try {
                return new org.json.JSONArray(sp.getString("c_" + code, "[]"));
            } catch (Throwable t) {
                return new org.json.JSONArray();
            }
        }
    }

    public int customCount() {
        int n = 0;
        for (String k : sp.getAll().keySet()) {
            if (k.startsWith("c_")) n += custom(k.substring(2)).length();
        }
        return n;
    }

    /** A new item gets a C- code, which no shipped item can collide with. */
    public String newCustomId(String code) {
        int n = custom(code).length() + 1;
        while (hasCustom(code, "C-" + n)) n++;
        return "C-" + n;
    }

    private boolean hasCustom(String code, String id) {
        org.json.JSONArray a = custom(code);
        for (int i = 0; i < a.length(); i++) {
            org.json.JSONObject o = a.optJSONObject(i);
            if (o != null && id.equals(o.optString("id"))) return true;
        }
        return false;
    }

    public boolean addCustom(String code, String text, String good, String sev) {
        if (readOnly) return false;
        if (text == null || text.trim().length() == 0) return false;
        if (good == null || good.trim().length() == 0) return false;
        synchronized (LOCK) {
            org.json.JSONArray a = custom(code);
            org.json.JSONObject o = new org.json.JSONObject();
            try {
                o.put("id", newCustomId(code));
                o.put("text", text.trim());
                o.put("good", good.trim());
                o.put("sev", Model.sevKey(sev));
                o.put("ref", Strings.t("l10n.state.80a5bc6e5", false));
                o.put("tags", new org.json.JSONArray());
                o.put("core", false);
                o.put("mine", true);
                a.put(o);
                sp.edit().putString("c_" + code, a.toString()).apply();
            } catch (Throwable t) {
                return false;
            }
            return true;
        }
    }

    /** Removing one of his items also removes any mark on it, so no count keeps a ghost. */
    public void removeCustom(String code, String id) {
        if (readOnly) return;
        synchronized (LOCK) {
            org.json.JSONArray a = custom(code);
            org.json.JSONArray out = new org.json.JSONArray();
            for (int i = 0; i < a.length(); i++) {
                org.json.JSONObject o = a.optJSONObject(i);
                if (o == null || id.equals(o.optString("id"))) continue;
                out.put(o);
            }
            if (out.length() == 0) sp.edit().remove("c_" + code).apply();
            else sp.edit().putString("c_" + code, out.toString()).apply();
            JSONObject areas = area(code);
            if (areas.has(id)) {
                JSONObject fresh = new JSONObject();
                for (java.util.Iterator<String> it = areas.keys(); it.hasNext(); ) {
                    String k = it.next();
                    if (k.equals(id)) continue;
                    try {
                        fresh.put(k, areas.opt(k));
                    } catch (Throwable t) {
                    }
                }
                save(code, fresh);
            }
        }
    }

    /** Who is inspecting. Not a login: a name he types once, stamped on every N/A decision. */
    public String inspector() {
        synchronized (LOCK) {
            return sp.getString("inspector", "");
        }
    }

    public void setInspector(String name) {
        if (readOnly) return;
        synchronized (LOCK) {
            if (name == null || name.trim().length() == 0) sp.edit().remove("inspector").apply();
            else sp.edit().putString("inspector", name.trim()).apply();
        }
    }

    /** The site name, printed on the report cover. */
    public String siteName() {
        synchronized (LOCK) {
            return sp.getString("site_name", "");
        }
    }

    public void setSiteName(String name) {
        if (readOnly) return;
        synchronized (LOCK) {
            if (name == null || name.trim().length() == 0) sp.edit().remove("site_name").apply();
            else sp.edit().putString("site_name", name.trim()).apply();
        }
    }

    /** The N/A ratio above which the close guard warns for an area. Percent, 0 turns the warning off. */
    public int naThreshold() {
        synchronized (LOCK) {
            return sp.getInt("na_threshold", 20);
        }
    }

    public void setNaThreshold(int pct) {
        if (readOnly) return;
        synchronized (LOCK) {
            int v = Math.max(0, Math.min(100, pct));
            sp.edit().putInt("na_threshold", v).apply();
        }
    }

    /** Keep the camera's original file next to the compressed copy. Off by default. */
    public boolean keepOriginalPhoto() {
        synchronized (LOCK) {
            return sp.getBoolean("photo_orig", false);
        }
    }

    public void setKeepOriginalPhoto(boolean v) {
        if (readOnly) return;
        synchronized (LOCK) {
            sp.edit().putBoolean("photo_orig", v).apply();
        }
    }

    /** The report's language. English by default; the app's own screens stay Arabic either way. */
    public boolean reportEnglish() {
        synchronized (LOCK) {
            return sp.getBoolean("report_en", true);
        }
    }

    public void setReportEnglish(boolean v) {
        if (readOnly) return;
        synchronized (LOCK) {
            sp.edit().putBoolean("report_en", v).apply();
        }
    }

    /** Hide the items that only carry the [site practice] reference. Off unless he turns it on. */
    public boolean siteHidden() {
        synchronized (LOCK) {
            return sp.getBoolean("site_hide", false);
        }
    }

    public void setSiteHidden(boolean v) {
        if (readOnly) return;
        synchronized (LOCK) {
            sp.edit().putBoolean("site_hide", v).apply();
        }
    }

    /** Not applicable, with the reason he has to give. It leaves the pending count and the denominator. */
    public String naReason(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        if (e == null || !e.optBoolean("na", false)) return null;
        String r = e.optString("nar", "");
        return r.length() == 0 ? "" : r;
    }

    /** Who recorded the N/A decision, when a name was set. */
    public String naBy(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        return e == null ? "" : e.optString("nab", "");
    }

    public long naAt(String code, String id) {
        JSONObject e = area(code).optJSONObject(id);
        return e == null ? 0 : e.optLong("nat", 0);
    }

    /** A reason is required: an empty one is refused, so an N/A can never hide what it was for. */
    public boolean setNa(String code, String id, String reason) {
        if (readOnly) return false;
        if (reason == null || reason.trim().length() == 0) return false;
        synchronized (LOCK) {
            JSONObject o = area(code);
            try {
                JSONObject e = entry(o, id);
                e.put("na", true);
                e.put("nar", reason.trim());
                e.put("nat", System.currentTimeMillis());
                String who = inspector();
                if (who.length() > 0) e.put("nab", who);
                e.remove("ok");
                e.remove("okat");
                e.remove("sev");
                e.remove("note");
                e.remove("at");
            } catch (Throwable t) {
            }
            save(code, o);
        }
        return true;
    }

    public void clearNa(String code, String id) {
        if (readOnly) return;
        synchronized (LOCK) {
            JSONObject o = area(code);
            JSONObject e = o.optJSONObject(id);
            if (e != null) {
                e.remove("na");
                e.remove("nar");
                e.remove("nat");
                save(code, o);
            }
        }
    }

    /** Areas he opened in this session. The close guard uses it to catch an area left unfinished. */
    public void visit(String code) {
        if (readOnly) return;
        sp.edit().putLong("v_" + code, System.currentTimeMillis()).apply();
    }

    public boolean visited(String code) {
        return archive == null && sp.getLong("v_" + code, 0) > 0;
    }

    public int visitedCount() {
        if (archive != null) return 0;
        int n = 0;
        for (String k : sp.getAll().keySet()) {
            if (k.startsWith("v_")) n++;
        }
        return n;
    }

    /** Items flagged for follow-up. Kept outside the session so closing one does not lose them. */
    public boolean follow(String code, String id) {
        if (archive != null) return false;
        org.json.JSONArray a = followSet(code);
        for (int i = 0; i < a.length(); i++) {
            if (id.equals(a.optString(i))) return true;
        }
        return false;
    }

    public void setFollow(String code, String id, boolean v) {
        if (readOnly) return;
        org.json.JSONArray a = followSet(code);
        org.json.JSONArray out = new org.json.JSONArray();
        for (int i = 0; i < a.length(); i++) {
            String s = a.optString(i);
            if (s.length() > 0 && !s.equals(id)) out.put(s);
        }
        if (v) out.put(id);
        if (out.length() == 0) sp.edit().remove("f_" + code).apply();
        else sp.edit().putString("f_" + code, out.toString()).apply();
    }

    public int followCount(String code) {
        return archive != null ? 0 : followSet(code).length();
    }

    public int followTotal() {
        if (archive != null) return 0;
        int n = 0;
        for (String k : sp.getAll().keySet()) {
            if (k.startsWith("f_")) n += followSet(k.substring(2)).length();
        }
        return n;
    }

    private org.json.JSONArray followSet(String code) {
        try {
            return new org.json.JSONArray(sp.getString("f_" + code, "[]"));
        } catch (Throwable t) {
            return new org.json.JSONArray();
        }
    }

    public long doneAt(String code) {
        if (archive != null) {
            JSONObject d = archive.optJSONObject("done");
            return d == null ? 0 : d.optLong(code, 0);
        }
        return sp.getLong("done_" + code, 0);
    }

    public void setDone(String code, boolean v) {
        if (readOnly) return;
        if (v) sp.edit().putLong("done_" + code, System.currentTimeMillis()).apply();
        else sp.edit().remove("done_" + code).apply();
    }
}
