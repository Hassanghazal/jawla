package com.hassan.jawla;

import java.util.ArrayList;

/** What the close guard shows before a session is allowed to close. */
public class Guard {

    public static class Item {
        public String code, areaName, id, text, sev;
        public boolean core;
    }

    public static class Report {
        /** Critical items still open: no mark, no finding, not N/A. */
        public ArrayList<Item> criticals = new ArrayList<Item>();
        /** Core items still open. */
        public ArrayList<Item> cores = new ArrayList<Item>();
        /** Areas he opened this session and did not close. */
        public ArrayList<String> unclosedAreas = new ArrayList<String>();
        /** Areas whose N/A share is above the threshold, spelled out with the share. */
        public ArrayList<String> highNa = new ArrayList<String>();
        /** Text he typed and has not saved. A tour does not close while any of it is still open. */
        public ArrayList<State.Draft> drafts = new ArrayList<State.Draft>();
        public int openTotal, naTotal, naThreshold;

        public boolean clean() {
            return criticals.isEmpty() && cores.isEmpty() && unclosedAreas.isEmpty() && highNa.isEmpty()
                    && drafts.isEmpty();
        }
    }

    /** The default N/A share above which the guard speaks up, unless the settings say otherwise. */
    public static final int NA_THRESHOLD = 20;

    public static Report check(ArrayList<Content.Area> areas, State s) {
        return check(areas, s, s == null ? NA_THRESHOLD : s.naThreshold());
    }

    public static Report check(ArrayList<Content.Area> areas, State s, int naThreshold) {
        Report r = new Report();
        r.naThreshold = naThreshold;
        if (s != null) r.drafts.addAll(s.drafts());
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            if (s.visited(a.code) && !s.done(a.code)) r.unclosedAreas.add(Ui.areaName(a));
            if (naThreshold > 0) {
                Model.AreaStat st = Model.areaStat(a, s);
                if (st.naPct > naThreshold && st.na > 0) {
                    r.highNa.add(Strings.f("guard.na", Ui.areaName(a), Ui.percent(st.naPct),
                            Ui.number(st.na), Ui.number(st.total)));
                }
            }
            for (Content.Item it : a.items) {
                // The same four-state rule every screen uses: N/A closes an item, a finding closes it.
                int st = Model.itemState(a.code, it.id, s);
                if (st == Model.MARK_NA) {
                    r.naTotal++;
                    continue;
                }
                if (st != Model.OPEN) continue;
                r.openTotal++;
                Item x = new Item();
                x.code = a.code;
                x.areaName = a.name;
                x.id = it.id;
                x.text = it.text;
                x.sev = it.sev;
                x.core = it.core;
                if (it.core) r.cores.add(x);
                if ("Critical".equalsIgnoreCase(it.sev)) r.criticals.add(x);
            }
        }
        return r;
    }
}
