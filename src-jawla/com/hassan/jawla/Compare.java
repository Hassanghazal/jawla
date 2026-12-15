package com.hassan.jawla;

import java.util.ArrayList;

/** Today's compliance per area against the last closed session that covered that area. */
public class Compare {

    public static class Row {
        public String code, name, sessionName = "";
        public long sessionAt;
        public int now, prev, delta, nowDenom, prevDenom;
        /** Items in this area whose finding came back in two closed sessions or more. */
        public int repeat;
        public boolean hasPrev;

        public boolean worse() {
            return hasPrev && delta < 0;
        }

        public boolean better() {
            return hasPrev && delta > 0;
        }
    }

    /** Areas with no earlier coverage come back with hasPrev false and are left out of the summary. */
    public static ArrayList<Row> run(ArrayList<Content.Area> areas, State live, ArrayList<Sessions.Snapshot> snaps) {
        ArrayList<Row> out = new ArrayList<Row>();
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            Model.AreaStat st = Model.areaStat(a, live);
            Row r = new Row();
            r.code = a.code;
            r.name = a.name;
            r.now = st.compliance;
            // the count the rate is over: what was inspected today, findings included
            r.nowDenom = st.ok + st.finds;
            for (Sessions.Snapshot sn : snaps) {
                Model.Count c = Model.countJson(a, sn.areaJson(a.code));
                if (c.ok + c.finds + c.na == 0) continue;
                r.hasPrev = true;
                r.sessionName = sn.title();
                r.sessionAt = sn.start;
                // the same pass rate the live area uses: good out of what was inspected
                r.prevDenom = c.ok + c.finds;
                r.prev = r.prevDenom == 0 ? 0 : (c.ok * 100 / r.prevDenom);
                break;
            }
            r.delta = r.hasPrev ? r.now - r.prev : 0;
            r.repeat = repeats(a, snaps);
            out.add(r);
        }
        return out;
    }

    /** How many items in this area were found in two closed sessions or more: the recurrence badge. */
    static int repeats(Content.Area a, ArrayList<Sessions.Snapshot> snaps) {
        if (snaps == null || snaps.size() < 2) return 0;
        int n = 0;
        for (Content.Item it : a.items) {
            int sessions = 0;
            for (Sessions.Snapshot sn : snaps) {
                org.json.JSONObject aj = sn.areaJson(a.code);
                org.json.JSONObject e = aj == null ? null : aj.optJSONObject(it.id);
                if (e != null && e.optString("sev", "").length() > 0) sessions++;
                if (sessions >= 2) break;
            }
            if (sessions >= 2) n++;
        }
        return n;
    }

    /** A finding in this session, and whether the same item came back from a closed one. */
    public static class Prev {
        public String areaName, areaNameEn = "", id, sevNow, sevPrev = "", sessionName = "";
        public long at;
        public boolean hadPrev;
    }

    /**
     * For every finding in the running session, the newest closed session that recorded the same item,
     * so the report can say what is new and what came back. Findings with no history are listed too.
     */
    public static ArrayList<Prev> previousFindings(ArrayList<Model.Row> findings,
                                                   ArrayList<Sessions.Snapshot> snaps) {
        ArrayList<Prev> out = new ArrayList<Prev>();
        for (Model.Row row : findings) {
            Prev p = new Prev();
            p.areaName = row.areaName;
            p.areaNameEn = row.areaNameEn;
            p.id = row.id;
            p.sevNow = row.sev;
            for (Sessions.Snapshot sn : snaps) {
                org.json.JSONObject aj = sn.areaJson(row.areaCode);
                org.json.JSONObject e = aj == null ? null : aj.optJSONObject(row.id);
                if (e == null) continue;
                String sev = e.optString("sev", "");
                if (sev.length() == 0) continue;
                p.hadPrev = true;
                p.sevPrev = sev;
                p.sessionName = sn.title();
                p.at = e.optLong("at", 0);
                break;
            }
            out.add(p);
        }
        return out;
    }

    /** Only the areas that got worse, worst first. This is what goes on the home screen. */
    public static ArrayList<Row> worse(ArrayList<Row> rows, int limit) {
        ArrayList<Row> out = new ArrayList<Row>();
        for (Row r : rows) {
            if (r.worse()) out.add(r);
        }
        java.util.Collections.sort(out, new java.util.Comparator<Row>() {
            public int compare(Row a, Row b) {
                return a.delta == b.delta ? a.code.compareTo(b.code) : (a.delta - b.delta);
            }
        });
        while (limit > 0 && out.size() > limit) out.remove(out.size() - 1);
        return out;
    }
}
