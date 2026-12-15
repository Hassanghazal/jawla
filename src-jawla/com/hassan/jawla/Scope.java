package com.hassan.jawla;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

/**
 * The subset a focused tour covers: either the core items only, or the exact items he picked.
 * The scope lives in the session state, so every screen and every count reads the same one.
 */
public final class Scope {

    /** {mode:"core"} or {mode:"items", items:{"CODE|ID":true}} */
    public static final String K = "focus";

    private Scope() { }

    public static JSONObject core() {
        JSONObject o = new JSONObject();
        try {
            o.put("mode", "core");
        } catch (Throwable t) {
        }
        return o;
    }

    public static JSONObject items(Collection<String> keys) {
        JSONObject o = new JSONObject();
        JSONObject set = new JSONObject();
        try {
            o.put("mode", "items");
            if (keys != null) for (String k : keys) if (k != null && k.length() > 0) set.put(k, true);
            o.put("items", set);
        } catch (Throwable t) {
        }
        return o;
    }

    public static String key(String code, String id) {
        return code + "|" + id;
    }

    /** False for a missing, empty or unrecognised scope: an empty scope is no scope. */
    public static boolean active(JSONObject focus) {
        if (focus == null) return false;
        if ("core".equals(focus.optString("mode", ""))) return true;
        JSONObject set = focus.optJSONObject("items");
        return set != null && set.length() > 0;
    }

    public static boolean includes(JSONObject focus, String code, String id, boolean coreItem) {
        if (!active(focus)) return true;
        if ("core".equals(focus.optString("mode", ""))) return coreItem;
        JSONObject set = focus.optJSONObject("items");
        return set != null && set.optBoolean(key(code, id), false);
    }

    /** The items of this area the scope covers, in content order. */
    public static ArrayList<Content.Item> list(JSONObject focus, Content.Area a) {
        ArrayList<Content.Item> out = new ArrayList<Content.Item>();
        if (a == null) return out;
        for (Content.Item it : a.items) if (includes(focus, a.code, it.id, it.core)) out.add(it);
        return out;
    }

    public static int count(JSONObject focus, Content.Area a) {
        return list(focus, a).size();
    }

    public static int coreCount(ArrayList<Content.Item> items) {
        int n = 0;
        for (Content.Item it : items) if (it.core) n++;
        return n;
    }

    /** How many areas the scope reaches at all. */
    public static int areas(JSONObject focus, ArrayList<Content.Area> areas) {
        int n = 0;
        for (Content.Area a : areas) {
            if (a == null || a.error != null) continue;
            if (count(focus, a) > 0) n++;
        }
        return n;
    }

    public static int total(JSONObject focus, ArrayList<Content.Area> areas) {
        int n = 0;
        for (Content.Area a : areas) {
            if (a == null || a.error != null) continue;
            n += count(focus, a);
        }
        return n;
    }

    /** The picked keys, so the selection screen can show what is already chosen. */
    public static ArrayList<String> keys(JSONObject focus) {
        ArrayList<String> out = new ArrayList<String>();
        if (focus == null) return out;
        JSONObject set = focus.optJSONObject("items");
        if (set == null) return out;
        for (Iterator<String> it = set.keys(); it.hasNext(); ) out.add(it.next());
        return out;
    }
}
