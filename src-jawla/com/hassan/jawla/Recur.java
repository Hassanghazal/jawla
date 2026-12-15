package com.hassan.jawla;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/** Items whose finding came back in more than one closed session. */
public class Recur {

    public static class Item {
        public String code, areaName, id, text;
        public int sessions;
        public String latestSessionId = "";
        long latestSessionStart = Long.MIN_VALUE;
        public ArrayList<Long> dates = new ArrayList<Long>();
        public ArrayList<String> sevs = new ArrayList<String>();
        public ArrayList<String> sessionIds = new ArrayList<String>();
    }

    public static class Result {
        public ArrayList<Item> items = new ArrayList<Item>();
        public String topAreaName = "";
        public int topAreaCount;
    }

    /** Dates and severities travel together: a date without its own severity is worse than useless. */
    private static void sortByDate(Item r) {
        for (int i = 1; i < r.dates.size(); i++) {
            long d = r.dates.get(i).longValue();
            String sv = r.sevs.get(i), id = r.sessionIds.get(i);
            int j = i - 1;
            while (j >= 0 && r.dates.get(j).longValue() > d) {
                r.dates.set(j + 1, r.dates.get(j));
                r.sevs.set(j + 1, r.sevs.get(j));
                r.sessionIds.set(j + 1, r.sessionIds.get(j));
                j--;
            }
            r.dates.set(j + 1, Long.valueOf(d));
            r.sevs.set(j + 1, sv);
            r.sessionIds.set(j + 1, id);
        }
    }

    public static Result run(ArrayList<Content.Area> areas, ArrayList<Sessions.Snapshot> snaps) {
        Result res = new Result();
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            for (Content.Item it : a.items) {
                Item r = null;
                for (Sessions.Snapshot sn : snaps) {
                    org.json.JSONObject aj = sn.areaJson(a.code);
                    org.json.JSONObject e = aj == null ? null : aj.optJSONObject(it.id);
                    if (e == null) continue;
                    String sev = e.optString("sev", "");
                    if (sev.length() == 0) continue;
                    if (r == null) {
                        r = new Item();
                        r.code = a.code;
                        r.areaName = a.name;
                        r.id = it.id;
                        r.text = it.displayText();
                    }
                    if (sn.start > r.latestSessionStart || (sn.start == r.latestSessionStart && sn.id.compareTo(r.latestSessionId) > 0)) {
                        r.latestSessionStart = sn.start;
                        r.latestSessionId = sn.id;
                    }
                    r.sessions++;
                    r.dates.add(Long.valueOf(e.optLong("at", 0)));
                    r.sevs.add(sev);
                    r.sessionIds.add(sn.id);
                }
                if (r != null && r.sessions >= 2) {
                    sortByDate(r);
                    res.items.add(r);
                }
            }
        }
        Collections.sort(res.items, new Comparator<Item>() {
            public int compare(Item a, Item b) {
                if (a.sessions != b.sessions) return b.sessions - a.sessions;
                return a.id.compareTo(b.id);
            }
        });

        // the area with the most repeat findings
        java.util.LinkedHashMap<String, Integer> byArea = new java.util.LinkedHashMap<String, Integer>();
        java.util.LinkedHashMap<String, String> names = new java.util.LinkedHashMap<String, String>();
        for (Item i : res.items) {
            Integer n = byArea.get(i.code);
            byArea.put(i.code, Integer.valueOf(n == null ? i.sessions : n.intValue() + i.sessions));
            names.put(i.code, i.areaName);
        }
        for (java.util.Map.Entry<String, Integer> e : byArea.entrySet()) {
            if (e.getValue().intValue() > res.topAreaCount) {
                res.topAreaCount = e.getValue().intValue();
                res.topAreaName = names.get(e.getKey());
            }
        }
        return res;
    }
}
