package com.hassan.jawla;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * The site layer: what this plant changed about the shipped content, kept apart from it.
 *
 * One record per item, keyed by area code and item id under `ov_<CODE>_<ID>`, and one history list
 * per item under `ovv_<CODE>_<ID>`. The shipped assets are never written to, so a content drop
 * replaces the text underneath and every site edit still points at the item it was made for.
 *
 * A record can carry: an edit to the text, the good condition, the severity, the reference, the core
 * flag and the triggers; the site's own SOP fields (number, revision, last reviewed date); a site
 * "not applicable" with its reason; and who last touched it and when. Deleting an item for this site
 * is a flag on the record, not a hole in the content, so it comes back if he clears it.
 */
public class Overlay {

    public static final String PFX = "ov_";
    public static final String VPFX = "ovv_";
    /** How many versions of one item are kept. Enough to undo a bad edit, not a growing log. */
    public static final int VERSIONS = 20;

    public static final String[] SEVS = {"Critical", "Major", "Minor", "Observation"};

    /** The site's own record lives in the same store, under a code no area can have. */
    public static final String SITE_CODE = "site";
    public static final String SITE_ID = "SITE";

    public static JSONObject site(State s) {
        return get(s, SITE_CODE, SITE_ID);
    }

    public static String setSite(State s, JSONObject change, String who) {
        return edit(s, SITE_CODE, SITE_ID, change, who);
    }

    /** The site's name, number, revision, review date and approver, for the report cover. */
    public static String siteName(State s) {
        return site(s).optString("name", "");
    }

    /** One cover line: the SOP number, its revision, the review date and who approved it. */
    public static String siteDoc(State s) {
        JSONObject o = site(s);
        String sop = o.optString("sop", ""), rev = o.optString("rev", "");
        String reviewed = o.optString("reviewed", ""), approver = o.optString("approver", "");
        StringBuilder b = new StringBuilder();
        if (sop.length() > 0) b.append("SOP ").append(sop);
        if (rev.length() > 0) b.append(b.length() > 0 ? " · " : "").append(Strings.t("l10n.overlay.9961f8e17")).append(rev);
        if (reviewed.length() > 0) b.append(b.length() > 0 ? " · " : "").append(Strings.t("l10n.overlay.661fdf73d")).append(reviewed);
        if (approver.length() > 0) b.append(b.length() > 0 ? " · " : "").append(Strings.t("l10n.overlay.0b2a3a2d0")).append(approver);
        return b.toString();
    }

    public static String key(String code, String id) {
        return PFX + code + "_" + id;
    }

    public static String vkey(String code, String id) {
        return VPFX + code + "_" + id;
    }

    public static JSONObject get(State s, String code, String id) {
        if (s == null) return new JSONObject();
        try {
            String raw = s.rawGet(key(code, id));
            return raw.length() == 0 ? new JSONObject() : new JSONObject(raw);
        } catch (Throwable t) {
            return new JSONObject();
        }
    }

    public static boolean has(State s, String code, String id) {
        return get(s, code, id).length() > 0;
    }

    public static boolean deleted(State s, String code, String id) {
        return get(s, code, id).optBoolean("deleted", false);
    }

    /** This plant decided the item does not apply to it at all, with the reason kept. */
    public static boolean siteNa(State s, String code, String id) {
        return get(s, code, id).optBoolean("siteNa", false);
    }

    public static String siteNaWhy(State s, String code, String id) {
        return get(s, code, id).optString("siteNaWhy", "");
    }

    public static String markSiteNa(State s, String code, String id, String why, String who) {
        JSONObject c = new JSONObject();
        try {
            c.put("siteNa", true);
            c.put("siteNaWhy", why == null ? "" : why.trim());
        } catch (Throwable t) {
        }
        return edit(s, code, id, c, who);
    }

    public static String clearSiteNa(State s, String code, String id, String who) {
        JSONObject c = new JSONObject();
        try {
            c.put("siteNa", false);
            c.put("siteNaWhy", "");
        } catch (Throwable t) {
        }
        return edit(s, code, id, c, who);
    }

    /** True when this item differs from what shipped, so the list can mark it. */
    public static boolean differs(State s, String code, String id) {
        JSONObject o = get(s, code, id);
        if (o.length() == 0) return false;
        return o.has("text") || o.has("good") || o.has("sev") || o.has("ref") || o.has("core")
                || o.has("triggers") || o.optBoolean("deleted", false) || o.optBoolean("siteNa", false);
    }

    /** Applies the site's edits to a copy of a shipped item. The shipped item itself is untouched. */
    public static void applyTo(State s, String code, Content.Item it) {
        JSONObject o = get(s, code, it.id);
        if (o.length() == 0) return;
        if (o.has("text")) {
            String text = o.optString("text", it.text);
            if (!text.equals(it.text)) it.textEn = "";
            it.text = text;
        }
        if (o.has("good")) {
            String good = o.optString("good", it.good);
            if (!good.equals(it.good)) it.goodEn = "";
            it.good = good;
        }
        if (o.has("sev")) it.sev = o.optString("sev", it.sev);
        if (o.has("ref")) it.ref = o.optString("ref", it.ref);
        if (o.has("core")) it.core = o.optBoolean("core", it.core);
        if (o.has("triggers")) {
            it.triggers = new ArrayList<String>();
            JSONArray a = o.optJSONArray("triggers");
            if (a != null) {
                for (int i = 0; i < a.length(); i++) {
                    String t = a.optString(i, "");
                    if (Model.validTrigger(t)) it.triggers.add(t);
                }
            }
        }
    }

    /** The same rules the build-time gate uses, worded for a person on a phone. */
    public static String validate(JSONObject change) {
        if (change == null) return Strings.t("l10n.overlay.de29f4f3f");
        if (change.has("text") && change.optString("text", "").trim().length() == 0) {
            return Strings.t("l10n.overlay.12f45eb5c");
        }
        if (change.has("good") && change.optString("good", "").trim().length() == 0) {
            return Strings.t("l10n.overlay.b4a8242ec");
        }
        if (change.has("sev")) {
            String sev = change.optString("sev", "");
            boolean ok = false;
            for (String one : SEVS) if (one.equalsIgnoreCase(sev)) ok = true;
            if (!ok) return Strings.t("l10n.overlay.d787bb936");
        }
        if (change.has("triggers")) {
            JSONArray a = change.optJSONArray("triggers");
            if (a != null) {
                for (int i = 0; i < a.length(); i++) {
                    String t = a.optString(i, "");
                    if (!Model.validTrigger(t)) return Strings.t("l10n.overlay.f0b075c24") + t;
                }
            }
        }
        if (change.optBoolean("siteNa", false) && change.optString("siteNaWhy", "").trim().length() == 0) {
            return Strings.t("l10n.overlay.992406f16");
        }
        if (change.has("sop") && change.optString("sop", "").length() > 0
                && change.optString("rev", "").length() == 0) {
            return Strings.t("l10n.overlay.553045ebf");
        }
        return "";
    }

    /**
     * One edit, with its version. Returns "" when it was saved, or the reason it was refused.
     * The version records who, when, and only the fields that changed, before and after.
     */
    public static String edit(State s, String code, String id, JSONObject change, String who) {
        if (s == null || change == null || change.length() == 0) return Strings.t("l10n.overlay.de29f4f3f");
        String bad = validate(change);
        if (bad.length() > 0) return bad;
        JSONObject old = get(s, code, id);
        JSONObject before = new JSONObject();
        JSONObject after = new JSONObject();
        JSONObject rec = new JSONObject();
        try {
            for (java.util.Iterator<String> it = old.keys(); it.hasNext(); ) {
                String k = it.next();
                rec.put(k, old.opt(k));
            }
            for (java.util.Iterator<String> it = change.keys(); it.hasNext(); ) {
                String k = it.next();
                Object now = change.opt(k);
                Object was = old.opt(k);
                String a = now == null ? "" : String.valueOf(now);
                String b = was == null ? "" : String.valueOf(was);
                if (a.equals(b)) continue;
                before.put(k, was == null ? JSONObject.NULL : was);
                after.put(k, now);
                rec.put(k, now);
            }
            if (after.length() == 0) return "";   // nothing actually changed
            rec.put("by", who == null ? "" : who);
            rec.put("at", System.currentTimeMillis());
        } catch (Throwable t) {
            return Strings.t("l10n.overlay.4fd5ba311");
        }
        s.putRaw(key(code, id), rec.toString());
        pushVersion(s, code, id, before, after, who);
        return "";
    }

    /** Marks an item deleted for this site. It stays in the content and can be brought back. */
    public static String deleteForSite(State s, String code, String id, String who) {
        JSONObject change = new JSONObject();
        try {
            change.put("deleted", true);
        } catch (Throwable t) {
        }
        return edit(s, code, id, change, who);
    }

    public static String undelete(State s, String code, String id, String who) {
        JSONObject change = new JSONObject();
        try {
            change.put("deleted", false);
        } catch (Throwable t) {
        }
        return edit(s, code, id, change, who);
    }

    private static void pushVersion(State s, String code, String id, JSONObject before, JSONObject after, String who) {
        JSONArray old = versions(s, code, id);
        JSONArray next = new JSONArray();
        try {
            JSONObject v = new JSONObject();
            v.put("by", who == null ? "" : who);
            v.put("at", System.currentTimeMillis());
            v.put("before", before);
            v.put("after", after);
            next.put(v);
            for (int i = 0; i < old.length() && next.length() < VERSIONS; i++) {
                JSONObject one = old.optJSONObject(i);
                if (one != null) next.put(one);
            }
        } catch (Throwable t) {
        }
        s.putRaw(vkey(code, id), next.toString());
    }

    /** Newest first. */
    public static JSONArray versions(State s, String code, String id) {
        if (s == null) return new JSONArray();
        try {
            String raw = s.rawGet(vkey(code, id));
            return raw.length() == 0 ? new JSONArray() : new JSONArray(raw);
        } catch (Throwable t) {
            return new JSONArray();
        }
    }

    /**
     * Puts a past version back. It writes a new version rather than rewriting the old one, so the
     * history shows both the change and the undo.
     */
    public static String restoreVersion(State s, String code, String id, int index, String who) {
        JSONArray all = versions(s, code, id);
        if (index < 0 || index >= all.length()) return Strings.t("l10n.overlay.5f7010ad6");
        JSONObject v = all.optJSONObject(index);
        JSONObject after = v == null ? null : v.optJSONObject("after");
        if (after == null || after.length() == 0) return Strings.t("l10n.overlay.3a43e9d59");
        return edit(s, code, id, after, who);
    }

    /** How many closed sessions carry this item, and when the last one was. */
    public static int[] usedIn(ArrayList<Sessions.Snapshot> snaps, String code, String id) {
        int n = 0;
        long last = 0;
        for (Sessions.Snapshot sn : snaps) {
            JSONObject area = sn.areaJson(code);
            if (area == null) continue;
            JSONObject e = area.optJSONObject(id);
            if (e == null) continue;
            if (e.optBoolean("ok", false) || e.optBoolean("na", false) || e.optString("sev", "").length() > 0) {
                n++;
                long at = sn.end > 0 ? sn.end : sn.start;
                if (at > last) last = at;
            }
        }
        return new int[]{n, (int) (last / 1000)};
    }

    /**
     * Site records whose item id is no longer in the content. Kept, listed, never deleted.
     *
     * Pass the shipped areas, not the site view: an item this site hid or marked not-applicable is
     * still in the content, and calling it an orphan would be a lie on the screen.
     */
    public static ArrayList<String> orphans(State s, ArrayList<Content.Area> areas) {
        ArrayList<String> out = new ArrayList<String>();
        for (String k : s.rawKeys(PFX)) {
            String rest = k.substring(PFX.length());
            int cut = rest.indexOf('_');
            if (cut <= 0) continue;
            String code = rest.substring(0, cut);
            String id = rest.substring(cut + 1);
            if (SITE_CODE.equals(code)) continue;
            boolean found = false;
            for (Content.Area a : areas) {
                if (a == null || !code.equals(a.code)) continue;
                for (Content.Item it : a.items) if (it.id.equals(id)) found = true;
            }
            if (!found) out.add(code + "/" + id);
        }
        return out;
    }

    /** The overlay as its own file: only the site layer, no marks and no sessions. */
    public static JSONObject export(State s) {
        JSONObject out = new JSONObject();
        JSONObject items = new JSONObject();
        try {
            out.put("app", "jawla-site");
            out.put("v", 1);
            out.put("at", System.currentTimeMillis());
            for (String k : s.rawKeys(PFX)) {
                String rest = k.substring(PFX.length());
                int cut = rest.indexOf('_');
                if (cut <= 0) continue;
                items.put(rest.substring(0, cut) + "/" + rest.substring(cut + 1), new JSONObject(s.rawGet(k)));
            }
            out.put("items", items);
        } catch (Throwable t) {
        }
        return out;
    }

    /** What an import would do, worked out before anything is written. */
    public static class Preview {
        public int added, updated, unchanged, orphaned, invalid;
        public ArrayList<String> problems = new ArrayList<String>();
        public boolean valid;
        public String problem = "";
    }

    public static Preview previewImport(State s, JSONObject file, ArrayList<Content.Area> areas) {
        Preview p = new Preview();
        if (file == null) {
            p.problem = Strings.t("l10n.overlay.653587044");
            return p;
        }
        if (!"jawla-site".equals(file.optString("app", ""))) {
            p.problem = Strings.t("l10n.overlay.424d26c3a");
            return p;
        }
        JSONObject items = file.optJSONObject("items");
        if (items == null) {
            p.problem = Strings.t("l10n.overlay.5fbcbf5de");
            return p;
        }
        for (java.util.Iterator<String> it = items.keys(); it.hasNext(); ) {
            String key = it.next();
            JSONObject rec = items.optJSONObject(key);
            if (rec == null) continue;
            int cut = key.indexOf('/');
            if (cut <= 0) {
                p.invalid++;
                continue;
            }
            String code = key.substring(0, cut);
            String id = key.substring(cut + 1);
            String bad = validate(rec);
            if (bad.length() > 0) {
                p.invalid++;
                if (p.problems.size() < 5) p.problems.add(key + ": " + bad);
                continue;
            }
            boolean exists = has(s, code, id);
            if (!exists) p.added++;
            else if (s.rawGet(key(code, id)).equals(rec.toString())) p.unchanged++;
            else p.updated++;
            boolean found = SITE_CODE.equals(code);
            for (Content.Area a : areas) {
                if (a == null || !code.equals(a.code)) continue;
                for (Content.Item one : a.items) if (one.id.equals(id)) found = true;
            }
            if (!found) p.orphaned++;
        }
        p.valid = true;
        return p;
    }

    /** Merge by key: every record in the file wins, nothing is deleted, orphans are kept. */
    public static int applyImport(State s, JSONObject file, String who) {
        JSONObject items = file == null ? null : file.optJSONObject("items");
        if (items == null) return 0;
        int n = 0;
        for (java.util.Iterator<String> it = items.keys(); it.hasNext(); ) {
            String key = it.next();
            JSONObject rec = items.optJSONObject(key);
            int cut = key.indexOf('/');
            if (rec == null || cut <= 0) continue;
            String code = key.substring(0, cut);
            String id = key.substring(cut + 1);
            JSONObject change = new JSONObject();
            try {
                for (java.util.Iterator<String> f = rec.keys(); f.hasNext(); ) {
                    String k = f.next();
                    if ("by".equals(k) || "at".equals(k)) continue;
                    change.put(k, rec.opt(k));
                }
            } catch (Throwable t) {
            }
            if (edit(s, code, id, change, who).length() == 0) n++;
        }
        return n;
    }
}
