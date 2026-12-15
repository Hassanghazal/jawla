package com.hassan.jawla;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * The site profile: the content as this plant sees it.
 *
 * Two things happen here and nowhere else. Items that only carry the [site practice] reference can be
 * hidden, and the items he added himself are appended to their area. The shipped content is never
 * touched: the areas are copied first, and his items live under their own keys, so a content drop or
 * a restore can never wipe them.
 */
public class Site {

    public static final String PRACTICE = "site practice";

    /**
     * An item whose reference is only the site's own practice, not a regulation. An item carrying a
     * suggested clause is not one of these: it has a reference he can look up, even if we chose it.
     */
    public static boolean isPractice(Content.Item it) {
        if (it == null || it.ref == null) return false;
        return it.ref.toLowerCase().indexOf(PRACTICE) >= 0;
    }

    public static boolean isMine(Content.Item it) {
        return it != null && it.custom;
    }

    /** The areas as this site sees them. The list from Content is cached, so it is copied, never edited. */
    public static ArrayList<Content.Area> apply(ArrayList<Content.Area> areas, State s) {
        ArrayList<Content.Area> out = new ArrayList<Content.Area>();
        boolean hide = s != null && s.siteHidden();
        for (Content.Area a : areas) {
            Content.Area c = new Content.Area();
            c.code = a.code;
            c.name = a.name;
            c.file = a.file;
            c.error = a.error;
            c.nameEn = a.nameEn;
            c.top10 = new ArrayList<String>(a.top10);
            for (Content.Item it : a.items) {
                if (hide && isPractice(it)) continue;
                c.items.add(copy(it));
            }
            if (s != null) addMine(c, s);
            if (s != null) for (Content.Item it : c.items) Overlay.applyTo(s, c.code, it);
            // an item deleted for this site is gone from every screen, but the record stays and can be brought back
            if (s != null) {
                ArrayList<Content.Item> keep = new ArrayList<Content.Item>();
                for (Content.Item it : c.items) {
                    if (Overlay.deleted(s, c.code, it.id)) continue;
                    if (Overlay.siteNa(s, c.code, it.id)) continue;
                    keep.add(it);
                }
                c.items = keep;
            }
            out.add(c);
        }
        return out;
    }

    private static Content.Item copy(Content.Item it) {
        Content.Item x = new Content.Item();
        x.id = it.id;
        x.text = it.text;
        x.good = it.good;
        x.sev = it.sev;
        x.ref = it.ref;
        // the suggestion flag is part of the reference: dropping it here would print a suggested
        // clause on every screen as if it were the content's own
        x.refSuggested = it.refSuggested;
        x.textEn = it.textEn;
        x.goodEn = it.goodEn;
        x.translatedByUs = it.translatedByUs;
        x.core = it.core;
        x.custom = it.custom;
        x.tags = new ArrayList<String>(it.tags);
        // triggers are part of the item: dropping them here would quietly turn every conditional item
        // into an unconditional one on every screen, which is the failure the tour must never have
        x.triggers = new ArrayList<String>(it.triggers);
        return x;
    }

    /** His own items, read from their own store, appended after the shipped ones. */
    private static void addMine(Content.Area a, State s) {
        JSONArray arr = s.custom(a.code);
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            String id = o.optString("id", "");
            String text = o.optString("text", "");
            if (id.length() == 0 || text.length() == 0) continue;
            boolean clash = false;
            for (Content.Item it : a.items) if (it.id.equals(id)) clash = true;
            if (clash) continue;
            Content.Item x = new Content.Item();
            x.id = id;
            x.text = text;
            x.good = o.optString("good", "");
            x.sev = o.optString("sev", "Major");
            x.ref = o.optString("ref", Strings.t("l10n.site.80a5bc6e5", false));
            x.core = o.optBoolean("core", false);
            x.custom = true;
            JSONArray tags = o.optJSONArray("tags");
            if (tags != null) {
                for (int k = 0; k < tags.length(); k++) x.tags.add(tags.optString(k, ""));
            }
            a.items.add(x);
        }
    }

    public static Content.Area byCode(ArrayList<Content.Area> areas, String code) {
        for (Content.Area a : areas) {
            if (a.code != null && a.code.equals(code)) return a;
        }
        return null;
    }

    /** How many items the switch would hide, for the settings screen to say what it does. */
    public static int practiceCount(ArrayList<Content.Area> areas) {
        int n = 0;
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            for (Content.Item it : a.items) if (isPractice(it)) n++;
        }
        return n;
    }
}
