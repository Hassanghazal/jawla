package com.hassan.jawla;

import java.util.ArrayList;

/**
 * Finds any item by a word in its text, by its id, or by the clause it cites, across every area.
 * The clause match is what makes the app usable as a reference: «211.67» or a partial «211.6» has to
 * bring back every item that cites it, the ones this audit suggested included.
 */
public class Search {

    public static class Hit {
        public String areaCode, areaName, id, text, good;
        public Content.Item item;
        /** The clause the item cites, and whether this audit suggested it rather than the content. */
        public String ref = "";
        public boolean refSuggested;
    }

    /**
     * Folds the things that make Arabic search miss: the short vowels, the tatweel,
     * the different alefs, alef maqsura and ta marbuta. Latin is lowercased.
     */
    public static String norm(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0x064B && c <= 0x0652) continue;
            if (c == 0x0640) continue;
            if (c == 0x0623 || c == 0x0625 || c == 0x0622) c = 0x0627;
            if (c == 0x0649) c = 0x064A;
            if (c == 0x0629) c = 0x0647;
            // Arabic-Indic and Persian digits fold to the Latin ones, so «٢١١.٦٧» and «211.67» are one
            // query and a clause typed on an Arabic keyboard still finds its items
            if (c >= 0x0660 && c <= 0x0669) c = (char) ('0' + (c - 0x0660));
            if (c >= 0x06F0 && c <= 0x06F9) c = (char) ('0' + (c - 0x06F0));
            b.append(Character.toLowerCase(c));
        }
        return b.toString();
    }

    /**
     * Empty query returns nothing: the screen shows its hint instead of 4898 rows.
     *
     * Two passes, so a clause query reads like an answer: the items whose id or clause carries the
     * query come first, then the items that only carry it in their text. A clause number typed in
     * lands at the top instead of being buried under every item whose wording happens to match.
     */
    public static ArrayList<Hit> find(ArrayList<Content.Area> areas, String query, int limit) {
        ArrayList<Hit> out = new ArrayList<Hit>();
        String q = norm(query).trim();
        if (q.length() == 0) return out;
        // pass one: the id and the clause
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            for (Content.Item it : a.items) {
                if (norm(it.id).indexOf(q) < 0 && norm(it.ref).indexOf(q) < 0) continue;
                out.add(hit(a, it));
                if (limit > 0 && out.size() >= limit) return out;
            }
        }
        // pass two: the wording, for everything the first pass did not already take
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            for (Content.Item it : a.items) {
                if (norm(it.text).indexOf(q) < 0 && norm(it.displayText()).indexOf(q) < 0
                        && norm(it.displayGood()).indexOf(q) < 0) continue;
                if (norm(it.id).indexOf(q) >= 0 || norm(it.ref).indexOf(q) >= 0) continue;
                out.add(hit(a, it));
                if (limit > 0 && out.size() >= limit) return out;
            }
        }
        return out;
    }

    private static Hit hit(Content.Area a, Content.Item it) {
        Hit h = new Hit();
        h.areaCode = a.code;
        h.areaName = a.name;
        h.id = it.id;
        h.text = it.displayText();
        h.good = it.displayGood();
        h.item = it;
        h.ref = it.ref == null ? "" : it.ref;
        h.refSuggested = it.refSuggested;
        return h;
    }
}
