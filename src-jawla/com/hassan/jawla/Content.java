package com.hassan.jawla;

import android.content.Context;
import android.content.res.AssetManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;

/** Reads the checklist content from assets/areas/*.json. */
public class Content {

    public static class Item {
        public String id, text, good, sev, ref;
        /** English translation of the item and of its good condition. Empty until the content carries one. */
        public String textEn = "", goodEn = "";
        public boolean translatedByUs;

        public boolean hasEnglish() {
            return textEn != null && !textEn.trim().isEmpty() && goodEn != null && !goodEn.trim().isEmpty();
        }

        public String displayText() { return Theme.englishItems() && hasEnglish() ? textEn : text; }
        public String displayGood() { return Theme.englishItems() && hasEnglish() ? goodEn : good; }

        public String translationLabel() {
            return Content.translationLabel(hasEnglish(), translatedByUs, custom);
        }
        public boolean core;
        /** True when the reference is one this audit suggested, not one the content came with. */
        public boolean refSuggested;
        /** True for an item he added on the site profile screen: not part of the shipped content. */
        public boolean custom;
        public ArrayList<String> tags = new ArrayList<String>();
        /** Conditions that make this item worth checking today; empty means it always shows. */
        public ArrayList<String> triggers = new ArrayList<String>();
    }

    public static class Area {
        public String code, name, file;
        /** English area name, when the content carries one. Empty otherwise. */
        public String nameEn = "";
        public ArrayList<Item> items = new ArrayList<Item>();
        public ArrayList<String> top10 = new ArrayList<String>();
        public String error;
    }

    static final int REF_NONE = 0, REF_WHOLE = 1, REF_SPECIFIC = 2;
    // Same classification used by the checklist workbook. This says how precisely a source is
    // cited, not whether it applies. Never rewrite the reference on this basis.
    private static final java.util.regex.Pattern SPECIFIC_REF = java.util.regex.Pattern.compile(
            "^21 CFR [0-9]+\\.[0-9]+|,\\s*[0-9]|\u00a7\\s*[0-9]");

    static int referenceClass(String ref) {
        String s = ref == null ? "" : ref.trim();
        if (s.isEmpty() || "[site practice]".equalsIgnoreCase(s)) return REF_NONE;
        return SPECIFIC_REF.matcher(s).find() ? REF_SPECIFIC : REF_WHOLE;
    }

    static int[] referenceCounts(ArrayList<Area> areas) {
        int[] out = new int[3];
        for (Area a : areas) for (Item it : a.items) if (!it.custom) out[referenceClass(it.ref)]++;
        return out;
    }

    private static ArrayList<Area> cache;

    /** One section from areas/sections.json: a stable id, its Arabic name and the tags it holds. */
    public static class SectionDef {
        public String id = "", nameAr = "";
        public int order;
        public ArrayList<String> tags = new ArrayList<String>();
    }

    /** The section map the content ships, in the content's own order. Empty when the file is absent. */
    public static ArrayList<SectionDef> sections = new ArrayList<SectionDef>();

    /** Drops the parsed content, so a test or a content reload reads the files again. */
    public static synchronized void reset() {
        cache = null;
        sections = new ArrayList<SectionDef>();
    }

    /**
     * Reads areas/sections.json: {sections:[{section_id, order, name_ar, tags:[...]}]}.
     * Absent or broken leaves the list empty and the app falls back to its built-in tag table.
     */
    private static void loadSections(AssetManager am) {
        sections = new ArrayList<SectionDef>();
        try {
            parseSections(read(am, "areas/sections.json"));
        } catch (Throwable t) {
            sections = new ArrayList<SectionDef>();
        }
    }

    /** Parses the map from a string, so the harness can prove the reader without touching the assets. */
    public static void loadSectionsFrom(String json) {
        sections = new ArrayList<SectionDef>();
        try {
            parseSections(json);
        } catch (Throwable t) {
            sections = new ArrayList<SectionDef>();
        }
    }

    private static void parseSections(String json) throws Exception {
        try {
            JSONObject o = new JSONObject(json);
            JSONArray arr = o.optJSONArray("sections");
            if (arr == null) return;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject e = arr.optJSONObject(i);
                if (e == null) continue;
                SectionDef d = new SectionDef();
                d.id = e.optString("section_id", "");
                d.nameAr = e.optString("name_ar", "");
                d.order = e.optInt("order", i + 1);
                JSONArray t = e.optJSONArray("tags");
                if (t != null) {
                    for (int k = 0; k < t.length(); k++) d.tags.add(t.optString(k, ""));
                }
                if (d.nameAr.length() > 0) sections.add(d);
            }
        } catch (Throwable t) {
            sections = new ArrayList<SectionDef>();
        }
    }

    /** The section a tag belongs to, or "" when the shipped map does not know the tag. */
    public static String sectionFor(String tag) {
        if (tag == null) return "";
        for (SectionDef d : sections) if (d.tags.contains(tag)) return d.nameAr;
        return "";
    }

    /** Translate the heading only; grouping and sort use the original section identity. */
    public static String sectionHeading(String name) {
        if (!Strings.en()) return name;
        for (SectionDef d : sections) if (d.nameAr.equals(name) && Strings.has("section." + d.id))
            return Strings.t("section." + d.id);
        return Model.fallbackHeading(name);
    }

    /** Where the shipped map puts a section, so the screen draws them in the content's order. */
    public static int sectionOrder(String nameAr) {
        for (SectionDef d : sections) if (d.nameAr.equals(nameAr)) return d.order;
        return Integer.MAX_VALUE;
    }

    public static synchronized ArrayList<Area> areas(Context c) {
        if (cache != null) return cache;
        ArrayList<Area> out = new ArrayList<Area>();
        AssetManager am = c.getAssets();
        loadSections(am);

        ArrayList<String[]> expected = new ArrayList<String[]>();
        try {
            JSONArray m = new JSONArray(read(am, "areas/manifest.json"));
            for (int i = 0; i < m.length(); i++) {
                JSONObject o = m.optJSONObject(i);
                if (o == null) continue;
                expected.add(new String[]{o.optString("code"), o.optString("name"), o.optString("file")});
            }
        } catch (Throwable t) {
            expected.clear();
        }
        if (expected.isEmpty()) {
            try {
                String[] files = am.list("areas");
                Arrays.sort(files);
                for (String f : files) {
                    if (!f.endsWith(".json") || f.equals("manifest.json") || f.equals("summary.json")
                            || f.equals("sections.json")) continue;
                    expected.add(new String[]{f.substring(0, f.length() - 5), "", f});
                }
            } catch (Throwable t) {
            }
        }

        for (String[] e : expected) {
            Area a = new Area();
            a.code = e[0];
            a.name = e[1];
            a.file = e[2];
            try {
                String original = read(am, "areas/" + a.file);
                JSONObject o = new JSONObject(original);
                a.nameEn = o.optString("area_name_en", "");
                if (a.name == null || a.name.length() == 0) a.name = o.optString("area_name_ar", a.code);
                if (a.code == null || a.code.length() == 0) a.code = o.optString("area_code", "");
                JSONArray items = o.optJSONArray("items");
                if (items == null) throw new Exception("no items array");
                for (int i = 0; i < items.length(); i++) {
                    JSONObject it = items.optJSONObject(i);
                    if (it == null) continue;
                    Item x = new Item();
                    x.id = it.optString("id", "");
                    x.text = it.optString("text", "");
                    x.good = it.optString("good", "");
                    x.sev = it.optString("sev", "Observation");
                    x.ref = it.optString("ref", "");
                    x.refSuggested = it.optBoolean("ref_suggested", false);
                    x.textEn = it.optString("text_en", "");
                    x.goodEn = it.optString("good_en", "");
                    x.core = it.optBoolean("core", false);
                    JSONArray tg = it.optJSONArray("tags");
                    if (tg != null) {
                        for (int k = 0; k < tg.length(); k++) x.tags.add(tg.optString(k, ""));
                    }
                    JSONArray tr = it.optJSONArray("triggers");
                    if (tr != null) {
                        for (int k = 0; k < tr.length(); k++) {
                            String t = tr.optString(k, "");
                            if (Model.validTrigger(t)) x.triggers.add(t);
                        }
                    }
                    if (x.id.length() > 0 && x.text.length() > 0) a.items.add(x);
                }
                if (a.items.isEmpty()) throw new Exception("empty");
                loadEnglish(am, a, original);
            } catch (Throwable t) {
                a.error = Strings.t("l10n.content.8a15f3f06") + a.file + Strings.t("l10n.content.9169b4545");
            }
            out.add(a);
        }

        loadSummary(c, out);
        cache = out;
        return out;
    }

    public static int translatedCount(Context c) {
        int count = 0;
        for (Area area : areas(c)) for (Item item : area.items) if (item.hasEnglish()) count++;
        return count;
    }

    static String translationLabel(boolean hasEnglish, boolean ours, boolean custom) {
        if (!Theme.englishItems() || custom) return "";
        if (!hasEnglish) return Strings.t("content.untranslated");
        return ours ? Strings.t("content.ours") : Strings.t("content.wgOriginal");
    }

    private static void loadEnglish(AssetManager am, Area area, String original) {
        try {
            String candidate = read(am, "translations/" + area.code + ".json");
            applyEnglish(area, original, candidate);
        } catch (Exception ignored) {
            // No sidecar is normal while this area awaits translation. The Arabic remains available.
        }
    }

    static boolean applyEnglish(Area area, String original, String candidate) {
        try {
            JSONObject data = new JSONObject(candidate);
            if (!area.code.equals(data.optString("area_code"))) return false;
            byte[] hash = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(original.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format(java.util.Locale.US, "%02x", b & 255));
            if (!hex.toString().equals(data.optString("area_sha256"))) return false;
            JSONObject values = data.optJSONObject("items");
            if (values == null || values.length() == 0) return false;
            java.util.LinkedHashMap<Item, String[]> changes = new java.util.LinkedHashMap<Item, String[]>();
            for (Item i : area.items) {
                if (i.hasEnglish() && values.has(i.id)) return false;
                if (i.hasEnglish() || !values.has(i.id)) continue;
                JSONObject pair = values.optJSONObject(i.id);
                if (pair == null || !"ours, not the guideline's wording".equals(pair.optString("provenance"))) return false;
                String text = pair.optString("text_en").trim(), good = pair.optString("good_en").trim();
                if (text.isEmpty() || good.isEmpty()) return false;
                changes.put(i, new String[]{text, good});
            }
            if (changes.size() != values.length()) return false;
            for (java.util.Map.Entry<Item, String[]> entry : changes.entrySet()) {
                Item i = entry.getKey();
                i.textEn = entry.getValue()[0];
                i.goodEn = entry.getValue()[1];
                i.translatedByUs = true;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** summary.json carries the 10-line الخلاصة for each area, matched by area_code. */
    private static void loadSummary(Context c, ArrayList<Area> areas) {
        JSONObject o;
        try {
            o = new JSONObject(read(c.getAssets(), "summary.json"));
        } catch (Throwable t) {
            return;
        }
        JSONArray list = o.optJSONArray("areas");
        if (list == null) return;
        for (int i = 0; i < list.length(); i++) {
            JSONObject a = list.optJSONObject(i);
            if (a == null) continue;
            String code = a.optString("area_code", "");
            JSONArray top = a.optJSONArray("top10");
            if (top == null) continue;
            for (Area ar : areas) {
                if (!code.equals(ar.code)) continue;
                for (int k = 0; k < top.length(); k++) {
                    String line = top.optString(k, "");
                    if (line.length() > 0) ar.top10.add(line);
                }
            }
        }
    }

    public static int coreCount(Area a) {
        int n = 0;
        for (Item i : a.items) if (i.core) n++;
        return n;
    }

    public static int coreTotal(Context c) {
        int n = 0;
        for (Area a : areas(c)) n += coreCount(a);
        return n;
    }

    public static Area byCode(Context c, String code) {
        for (Area a : areas(c)) {
            if (a.code != null && a.code.equals(code)) return a;
        }
        return null;
    }

    public static int totalItems(Context c) {
        int n = 0;
        for (Area a : areas(c)) n += a.items.size();
        return n;
    }

    private static String read(AssetManager am, String path) throws Exception {
        InputStream in = am.open(path);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
        in.close();
        return new String(bos.toByteArray(), "UTF-8");
    }
}
