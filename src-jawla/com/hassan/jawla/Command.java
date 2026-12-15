package com.hassan.jawla;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;

/**
 * The Command Center: the eight questions he opens the app to answer in the morning, worked out from
 * what the app actually records and nothing else.
 *
 * Every line this class produces is meant to be printed with its own label, and the label is decided
 * here, not on the screen:
 *   FACT  - a count of something that was recorded. No interpretation.
 *   INFER - a ranking this code computes over recorded severities, with the formula printed beside it.
 *   SUGG  - where to start today. A suggestion, and it never claims a cause.
 *
 * Nothing here invents data. Where a question cannot be answered from what is stored, the answer is
 * that it is not recorded yet, and the screen says so in those words.
 */
public class Command {

    public static String fact() { return Strings.t("l10n.command.5b89d5e5a"); }
    public static String inference() { return Strings.t("l10n.command.789ab53bc"); }
    public static String suggestion() { return Strings.t("l10n.command.6b28d31de"); }

    static class RiskRows {
        ArrayList<Model.Row> findings = new ArrayList<Model.Row>();
        ArrayList<Recur.Item> repeats = new ArrayList<Recur.Item>();
        int critical;
        int score() { return 3 * critical + 2 * (findings.size() - critical) + 3 * repeats.size(); }
    }

    static RiskRows riskRows(ArrayList<Model.Row> live, ArrayList<Recur.Item> repeated, String code) {
        RiskRows rows = new RiskRows();
        for (Model.Row row : activeFindings(live,code)) {
            rows.findings.add(row);
            if ("Critical".equals(Model.sevKey(row.sev))) rows.critical++;
        }
        for (Recur.Item it : repeated) if (code.equals(it.code)) rows.repeats.add(it);
        return rows;
    }

    static final String[] TRIGGERS = {"changeover", "maintenance", "deviation", "first_batch", "rare_machine", "pest"};

    static boolean triggered(Content.Item it, Content.Area area, State state) {
        for (String key : it.triggers) if (state.trigger(area.code,key)) return true;
        return false;
    }

    static boolean priority(Content.Item it, Content.Area area, State state, boolean critical) {
        return Model.itemState(it,area,state) == Model.OPEN && (critical ? "Critical".equals(it.sev) : it.core);
    }

    static ArrayList<Model.Row> activeFindings(ArrayList<Model.Row> live, String area) {
        ArrayList<Model.Row> out = new ArrayList<Model.Row>();
        for (Model.Row r : live) if (area.isEmpty() || (area.equals(r.areaCode) && !State.DONE.equals(r.status))) out.add(r);
        return out;
    }

    static String rowCount(int n) {
        if(n==0) return Strings.t("kpi.rows.zero");
        if(n==1) return Strings.t("kpi.rows.one");
        if(n==2) return Strings.t("kpi.rows.two");
        if(n%100>=3 && n%100<=10) return Strings.f("kpi.rows.few",Ui.number(n));
        return Strings.f("kpi.rows",Ui.number(n));
    }

    static String findingCount(int n, boolean open) {
        String key = open ? "kpi.findings.open." : "kpi.findings.all.";
        String ending = n == 0 ? "zero" : n == 1 ? "one" : n == 2 ? "two" : n % 100 >= 3 && n % 100 <= 10 ? "few" : "many";
        return Strings.f(key + ending,Ui.number(n));
    }

    /** One area's line: what is still open in it, what was found in it, and its risk score. */
    public static class AreaLine {
        public String code = "", name = "";
        public int open, openCore, openCrit, finds, findsCrit;
        public int repeats;
        public int score;
    }

    /** A finding that came back in more than one closed session. */
    public static class Repeat {
        public String code = "", areaName = "", id = "", text = "", lastSev = "";
        public int sessions;
        public long lastAt;
    }

    /** One closed session on the trend: what it inspected, what it found, and how much it covered. */
    public static class TrendPoint {
        public long at;
        public String title = "";
        public int checked, finds, inspected, oks;
        /** Sound share of what was inspected, and inspected share of the whole content. */
        public int compliance, coverage, scoped;
        public boolean estimated, scopeUnknown;
        public String sessionId = "";
    }

    /** The finding lifecycle, counted. */
    public static class Life {
        public int open, prog, done, total, overdue, soon;
        /** True once any finding carries a due date; until then the screen must not imply lateness. */
        public boolean anyDue;
    }

    /**
     * One KPI on the dashboard. The four fields below are not decoration: a number without its
     * definition, its calculation, the data it came from and the period it covers is a number he
     * cannot defend in an audit, so the screen prints all four beside it.
     */
    public static class Kpi {
        public String key = "", title = "", value = "", note = "";
        public String def = "", calc = "", source = "", period = "";
        /** True when the value is a share rather than a count. */
        public boolean percent;
        public int numerator, denominator;
        public boolean available = true;
    }

    /** One area's line on the performance panel. */
    public static class AreaPerf {
        public String code = "", name = "";
        public int checked, total, oks, finds, openFinds;
        public int coverage, compliance;
    }

    /** One closed session on the activity panel. */
    public static class Activity {
        public long at;
        public String title = "";
        public int checked, finds, compliance, coverage, scoped, inspected;
        public boolean estimated, scopeUnknown;
        public String sessionId = "";
    }

    public static class Result {
        public int items, checked;
        public int open, openCrit, openCore;
        /** Conditions switched on today, and the items that only show because of them. */
        public int triggersOn, triggerItems;
        public int sessionFinds, sessionCrit, sessionMaj, sessionMin, sessionObs;
        public ArrayList<AreaLine> areas = new ArrayList<AreaLine>();
        public ArrayList<Repeat> repeats = new ArrayList<Repeat>();
        public ArrayList<TrendPoint> trend = new ArrayList<TrendPoint>();
        public Life life = new Life();
        public int sessionsClosed;
        /** Closed sessions plus the running one: an inspection is a session. */
        public int sessionsTotal, sessionsDone, sessionsDraft;
        /** Findings by severity, open ones only, and the ones closed. */
        public int openFinds, findCrit, findMaj, findMin, findObs, closedFinds;
        public ArrayList<AreaPerf> perf = new ArrayList<AreaPerf>();
        public ArrayList<Activity> activity = new ArrayList<Activity>();
        /** Every KPI the dashboard shows, each with its definition, calculation, source and period. */
        public ArrayList<Kpi> kpis = new ArrayList<Kpi>();
        public String focusCode = "", focusName = "", focusWhy = "";
        /** Which rule produced the suggestion: the risk ranking, or the coverage gap behind it. */
        public String focusRule = "";
    }

    /**
     * Builds the whole screen's numbers. {@code today} is yyyy-mm-dd, passed in so a test can pin it.
     */
    public static Result build(ArrayList<Content.Area> areas, State live,
                               ArrayList<Sessions.Snapshot> snaps, String today) {
        return build(areas, live, snaps, today, null);
    }

    /**
     * {@code capa} is Capa.counts for the same day: open, closed, overdue, failed effectiveness. It is
     * passed in rather than read here so the dashboard number and the CAPA screen's number can only
     * ever be the same count.
     */
    public static Result build(ArrayList<Content.Area> areas, State live,
                               ArrayList<Sessions.Snapshot> snaps, String today, int[] capa) {
        Result r = new Result();
        if (areas == null) return r;

        Model.Totals t = Model.totals(areas, live);
        r.items = t.totalItems;
        r.checked = t.checked;
        r.sessionFinds = t.finds;
        r.sessionCrit = t.crit;
        r.sessionMaj = t.maj;
        r.sessionMin = t.min;
        r.sessionObs = t.obs;

        // question 3 needs two closed sessions before a repeat means anything
        r.sessionsClosed = snaps == null ? 0 : snaps.size();
        ArrayList<Recur.Item> rec = r.sessionsClosed >= 2 ? Recur.run(areas, snaps).items
                : new ArrayList<Recur.Item>();
        ArrayList<Repeat> rep = new ArrayList<Repeat>();
        for (Recur.Item it : rec) {
            if (it.sessions < 2) continue;
            Repeat p = new Repeat();
            p.code = it.code;
            p.areaName = Ui.areaName(it.code, it.areaName);
            p.id = it.id;
            p.text = it.text;
            p.sessions = it.sessions;
            if (!it.sevs.isEmpty()) p.lastSev = it.sevs.get(it.sevs.size() - 1);
            if (!it.dates.isEmpty()) p.lastAt = it.dates.get(it.dates.size() - 1).longValue();
            rep.add(p);
        }
        Collections.sort(rep, new Comparator<Repeat>() {
            public int compare(Repeat a, Repeat b) {
                if (a.sessions != b.sessions) return b.sessions - a.sessions;
                return b.lastAt > a.lastAt ? 1 : (b.lastAt == a.lastAt ? 0 : -1);
            }
        });
        r.repeats = rep;

        // the lifecycle, over the running session and every closed one
        ArrayList<Model.Row> liveFinds = live == null ? new ArrayList<Model.Row>()
                : Model.findings(areas, live);
        FindingSlice findingSlice = findingSlice(liveFinds, snaps, today);
        r.life = findingSlice.life;
        for (Model.Row row : findingSlice.all) tallyFinding(row.sev, row.status, r);

        // per area: what is still open, what was found today, how often it came back, and the score
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            AreaLine l = new AreaLine();
            l.code = a.code;
            l.name = Ui.areaName(a);
            for (Content.Item it : a.items) {
                int st = Model.itemState(it, a, live);
                if (st == Model.OPEN) {
                    l.open++;
                    if (priority(it,a,live,false)) l.openCore++;
                    if (priority(it,a,live,true)) l.openCrit++;
                }
            }
            RiskRows evidence = riskRows(liveFinds, rec, a.code);
            l.finds = evidence.findings.size(); l.findsCrit=evidence.critical;
            l.repeats = evidence.repeats.size(); l.score = evidence.score();
            r.open += l.open;
            r.openCore += l.openCore;
            r.openCrit += l.openCrit;
            r.areas.add(l);
        }
        Collections.sort(r.areas, new Comparator<AreaLine>() {
            public int compare(AreaLine a, AreaLine b) {
                if (a.score != b.score) return b.score - a.score;
                return a.code.compareTo(b.code);
            }
        });

        // the conditions switched on today, and the items that ride on them
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            for (String k : TRIGGERS) if (live.trigger(a.code, k)) r.triggersOn++;
            for (Content.Item it : a.items) {
                if (triggered(it,a,live)) r.triggerItems++;
            }
        }

        // the trend: one point per closed session, oldest first
        if (snaps != null) {
            ArrayList<Sessions.Snapshot> ordered = new ArrayList<Sessions.Snapshot>(snaps);
            Collections.sort(ordered, new Comparator<Sessions.Snapshot>() {
                public int compare(Sessions.Snapshot a, Sessions.Snapshot b) {
                    return a.start < b.start ? -1 : (a.start == b.start ? 0 : 1);
                }
            });
            for (Sessions.Snapshot sn : ordered) {
                TrendPoint p = new TrendPoint();
                p.at = sn.start;
                p.sessionId = sn.id;
                p.title = sn.title();
                countSnapshot(areas, sn, p);
                r.trend.add(p);
            }
        }

        // the KPI block, the per-area panel and the recent activity, all from the same pass
        kpis(areas, live, liveFinds, snaps, r, capa);

        // The suggestion: the riskiest area when something was actually found, and otherwise the area
        // with the most critical items still unmarked. The sentence says which of the two rules chose it.
        if (!r.areas.isEmpty()) {
            AreaLine top = r.areas.get(0);
            if (top.score > 0) {
                r.focusCode = top.code;
                r.focusName = top.name;
                r.focusWhy = Strings.t("l10n.command.0007cf3fa") + why(top);
                r.focusRule = RULE_RISK;
            } else {
                AreaLine most = null;
                for (AreaLine l : r.areas) {
                    if (most == null || l.openCrit > most.openCrit
                            || (l.openCrit == most.openCrit && l.openCore > most.openCore)) most = l;
                }
                if (most != null && (most.openCrit > 0 || most.openCore > 0)) {
                    r.focusCode = most.code;
                    r.focusName = most.name;
                    r.focusWhy = Ui.number(most.openCrit) + Strings.t("l10n.command.81960a1c6") + Ui.number(most.openCore)
                            + Strings.t("l10n.command.46ebb4e83");
                    r.focusRule = RULE_COVER;
                }
            }
        }
        return r;
    }

    public static final String RULE_RISK = "risk", RULE_COVER = "cover";

    /** The sentence behind the suggestion. It names the counts, never a cause. */
    private static String why(AreaLine l) {
        StringBuilder b = new StringBuilder();
        if (l.findsCrit==1) b.append(Strings.t("kpi.risk.oneCritical"));
        else if (l.findsCrit > 1) b.append(Ui.number(l.findsCrit)).append(Strings.t("l10n.command.61ba72e13"));
        if (l.finds - l.findsCrit > 0) {
            if (b.length() > 0) b.append(Strings.t("l10n.command.8715d7bc5"));
            if (l.finds-l.findsCrit==1) b.append(Strings.t("kpi.risk.oneOther"));
            else b.append(Ui.number(l.finds - l.findsCrit)).append(Strings.t("l10n.command.a51cb8b69"));
        }
        if (l.repeats > 0) {
            if (b.length() > 0) b.append(Strings.t("l10n.command.8715d7bc5"));
            if(l.repeats==1) b.append(Strings.t("kpi.risk.oneRepeat"));
            else b.append(Ui.number(l.repeats)).append(Strings.t("l10n.command.5818f368e"));
        }
        return b.toString();
    }

    /** One closed session's own numbers, read out of the snapshot it kept. */
    private static void countSnapshot(ArrayList<Content.Area> areas, Sessions.Snapshot sn, TrendPoint p) {
        for (Sessions.Part part : Sessions.parts(areas,sn)) {
            p.checked += part.checked;
            p.oks += part.oks;
            p.finds += part.finds;
            p.scoped += part.total;
            p.estimated |= part.estimated;
            p.scopeUnknown |= part.unknown;
        }
        p.inspected = p.oks + p.finds;
        p.compliance = p.inspected == 0 ? 0 : p.oks * 100 / p.inspected;
        p.coverage = p.scopeUnknown || p.scoped == 0 ? 0 : Math.round(p.checked * 100f / p.scoped);
    }

    static final String DRILL = "jawla.kpi", DRILL_AREA = "jawla.kpi.area";

    static class FindingSlice {
        ArrayList<Model.Row> all = new ArrayList<Model.Row>();
        ArrayList<Model.Row> open = new ArrayList<Model.Row>();
        ArrayList<Model.Row> overdue = new ArrayList<Model.Row>();
        Life life = new Life();
    }

    static FindingSlice findings(ArrayList<Content.Area> areas, State state,
                                 ArrayList<Sessions.Snapshot> snaps, String today) {
        return findingSlice(Model.findings(areas, state), snaps, today);
    }

    private static FindingSlice findingSlice(ArrayList<Model.Row> liveFinds,
                                             ArrayList<Sessions.Snapshot> snaps, String today) {
        FindingSlice out = new FindingSlice();
        out.all.addAll(liveFinds);
        if (snaps != null) for (Sessions.Snapshot sn : snaps) {
            JSONObject all = sn.json == null ? null : sn.json.optJSONObject("areas");
            if (all == null) continue;
            for (Iterator<String> c = all.keys(); c.hasNext(); ) {
                String code = c.next();
                JSONObject area = all.optJSONObject(code);
                if (area == null) continue;
                for (Iterator<String> k = area.keys(); k.hasNext(); ) {
                    Model.Row row = Model.archiveFinding(sn, code, k.next());
                    if (row != null) out.all.add(row);
                }
            }
        }
        for (Model.Row row : out.all) {
            String st = row.status == null || row.status.isEmpty() ? State.OPEN : row.status;
            tally(out.life, st, row.due, today);
            if (!State.DONE.equals(st)) {
                out.open.add(row);
                if (isOverdue(row.due, today)) out.overdue.add(row);
            }
        }
        Comparator<Model.Row> newest = new Comparator<Model.Row>() {
            public int compare(Model.Row a, Model.Row b) {
                int byArea = a.areaCode.compareTo(b.areaCode);
                return byArea != 0 ? byArea : Long.compare(b.at, a.at);
            }
        };
        Collections.sort(out.open, newest); Collections.sort(out.overdue, newest);
        return out;
    }

    static boolean isOverdue(String due, String today) {
        return due != null && due.length() >= 10 && due.compareTo(today) < 0;
    }

    static boolean includesDraft(int checked) { return checked > 0; }

    static ArrayList<Sessions.Info> inspectionRows(ArrayList<Sessions.Info> closed, long start, int checked, int finds, int covered) {
        ArrayList<Sessions.Info> rows = new ArrayList<Sessions.Info>();
        if (includesDraft(checked)) {
            Sessions.Info draft = new Sessions.Info();
            draft.start = start; draft.checked = checked; draft.finds = finds; draft.areas = covered;
            rows.add(draft);
        }
        rows.addAll(closed);
        return rows;
    }

    static String fraction(int n, int d) { return Strings.f("kpi.fraction", Ui.number(n), Ui.number(d)); }
    static String ratio(int n, int d) { return d == 0 ? Strings.t("kpi.noSample") : Ui.percent(n * 100 / d); }

    private static void tally(Life out, String status, String due, String today) {
        out.total++;
        if (State.DONE.equals(status)) out.done++;
        else if (State.PROG.equals(status)) out.prog++;
        else out.open++;
        if (due == null || due.length() < 10) return;
        out.anyDue = true;
        if (State.DONE.equals(status)) return;
        if (isOverdue(due, today)) out.overdue++;
        else if (daysBetween(today, due) <= 7) out.soon++;
    }

    /** Whole days from one yyyy-mm-dd to another. 0 when either date cannot be read. */
    static int daysBetween(String from, String to) {
        long a = day(from), b = day(to);
        if (a == 0 || b == 0) return 0;
        return (int) ((b - a) / 86400000L);
    }

    /** Midnight UTC of a yyyy-mm-dd, as millis. Returns 0 for anything unreadable. */
    static long day(String ymd) {
        if (ymd == null || ymd.length() < 10) return 0;
        try {
            int y = Integer.parseInt(ymd.substring(0, 4));
            int m = Integer.parseInt(ymd.substring(5, 7));
            int d = Integer.parseInt(ymd.substring(8, 10));
            java.util.Calendar c = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"));
            c.clear();
            c.set(y, m - 1, d);
            return c.getTimeInMillis();
        } catch (Throwable t) {
            return 0;
        }
    }

    /** Today as yyyy-mm-dd in the phone's own timezone. */
    public static String today() {
        return new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(new java.util.Date());
    }

    /** The ranking formula, printed beside the ranking so the number is never a black box. */
    public static String formula() {
        return Strings.t("l10n.command.ca3799041");
    }

    /** The lifecycle rule, printed once under the status counts. */
    public static String lifeRule() {
        return Strings.t("l10n.command.bc379d6c2");
    }
    /**
     * Builds the dashboard's numbers and, for each one, the four things that make it defensible: its
     * definition, how it is calculated, where the data comes from, and the period it covers.
     *
     * Only what the app records appears here. There is no KPI for CAPAs, because there is no CAPA
     * module yet; the screen leaves that panel out rather than print a zero for it.
     */
    private static void kpis(ArrayList<Content.Area> areas, State live, ArrayList<Model.Row> liveFinds,
                             ArrayList<Sessions.Snapshot> snaps, Result r, int[] capa) {
        // ---- inspections: a session is an inspection
        r.sessionsDone = snaps == null ? 0 : snaps.size();
        r.sessionsDraft = includesDraft(r.checked) ? 1 : 0;
        r.sessionsTotal = r.sessionsDone + r.sessionsDraft;

        // ---- per area: what was inspected, what was found, and the two shares kept apart
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            AreaPerf p = new AreaPerf();
            p.code = a.code;
            p.name = Ui.areaName(a);
            p.total = a.items.size();
            for (Content.Item it : a.items) {
                int st = Model.itemState(it, a, live);
                if (st == Model.OPEN) continue;
                p.checked++;
                if (st == Model.MARK_OK) p.oks++;
                if (st == Model.MARK_FIND) p.finds++;
            }
            for (Model.Row row : liveFinds) {
                if (!row.areaCode.equals(a.code)) continue;
                if (!State.DONE.equals(row.status)) p.openFinds++;
            }
            int inspected = p.oks + p.finds;
            p.compliance = inspected == 0 ? 0 : p.oks * 100 / inspected;
            p.coverage = p.total == 0 ? 0 : p.checked * 100 / p.total;
            r.perf.add(p);
        }

        // ---- recent activity: the last closed sessions, newest first
        for (int i = r.trend.size() - 1; i >= 0 && r.activity.size() < 5; i--) {
            TrendPoint t = r.trend.get(i);
            Activity act = new Activity();
            act.at = t.at;
            act.title = t.title;
            act.checked = t.checked;
            act.finds = t.finds;
            act.compliance = t.compliance;
            act.coverage = t.coverage;
            act.scoped = t.scoped; act.inspected=t.inspected;
            act.sessionId = t.sessionId; act.estimated=t.estimated; act.scopeUnknown=t.scopeUnknown;
            r.activity.add(act);
        }

        // ---- the KPIs themselves
        int oks = 0;
        for (AreaPerf p : r.perf) oks += p.oks;
        int findsNow = 0;
        for (AreaPerf p : r.perf) findsNow += p.finds;

        Kpi k = new Kpi();
        k.key = "inspections";
        k.title = Strings.t("l10n.command.cec853c42");
        k.numerator = r.sessionsTotal;
        k.value = Ui.number(k.numerator);
        k.note = Ui.number(r.sessionsDone) + Strings.t("l10n.command.6e828579e") + Ui.number(r.sessionsDraft) + Strings.t("l10n.command.72854898c");
        k.def = Strings.t("l10n.command.c2f07c413");
        k.calc = Strings.t("l10n.command.4d60bc01d");
        k.source = Strings.t("l10n.command.c2a7f876b");
        k.period = Strings.t("l10n.command.0fe7fb3cb");
        r.kpis.add(k);

        k = new Kpi();
        k.key = "coverage";
        k.title = Strings.t("l10n.command.c7baa572c");
        k.numerator = r.checked; k.denominator = r.items;
        k.available = r.items > 0; k.value = k.available ? ratio(k.numerator, k.denominator) : "—";
        k.percent = true;
        k.note = Ui.number(r.checked) + Strings.t("l10n.command.5b41fc65a") + Ui.number(r.items) + Strings.t("l10n.command.3a1d1759c")
                + Ui.number(r.openCore) + Strings.t("l10n.command.fcc93b0cc");
        k.def = Strings.t("l10n.command.fef96da6e");
        k.calc = Strings.t("l10n.command.aa771c083");
        k.source = Strings.t("l10n.command.3b3931f88");
        k.period = Strings.t("l10n.command.b78200291");
        r.kpis.add(k);

        k = new Kpi();
        k.key = "compliance";
        k.title = Strings.t("l10n.command.643eb8e52");
        int inspected = oks + findsNow;
        k.numerator = oks; k.denominator = inspected;
        k.available = inspected > 0; k.value = k.available ? ratio(k.numerator, k.denominator) : "—";
        k.percent = true;
        k.note = Ui.number(oks) + Strings.t("l10n.command.ff31c2005") + Ui.number(inspected) + Strings.t("l10n.command.5898cc209");
        k.def = Strings.t("l10n.command.798489f9e");
        k.calc = Strings.t("l10n.command.ebad5816c");
        k.source = Strings.t("l10n.command.3b3931f88");
        k.period = Strings.t("l10n.command.b78200291");
        r.kpis.add(k);

        k = new Kpi();
        k.key = "openfindings";
        k.title = Strings.t("l10n.command.1d977f18f");
        k.numerator = r.openFinds;
        k.value = Ui.number(k.numerator);
        k.note = Ui.number(r.findCrit) + Strings.t("l10n.command.6d010d60a") + Ui.number(r.findMaj) + Strings.t("l10n.command.b26c91038")
                + Ui.number(r.findMin) + Strings.t("l10n.command.e37818efb") + Ui.number(r.findObs) + Strings.t("l10n.command.c50309c9e")
                + Ui.number(r.life.prog) + Strings.t("l10n.command.a34204277") + Ui.number(r.closedFinds) + Strings.t("l10n.command.0081612ef");
        k.def = Strings.t("l10n.command.292d016c7");
        k.calc = Strings.t("l10n.command.c696e6c48");
        k.source = Strings.t("l10n.command.bd544aaf3");
        k.period = Strings.t("l10n.command.f091cbdac");
        r.kpis.add(k);

        k = new Kpi();
        k.key = "overdue";
        k.title = Strings.t("l10n.command.d129cea11");
        k.numerator = r.life.overdue; k.available = r.life.anyDue;
        k.value = k.available ? Ui.number(k.numerator) : "—";
        k.note = r.life.anyDue
                ? Ui.number(r.life.soon) + Strings.t("l10n.command.ea724b066")
                : Strings.t("l10n.command.b940fd519");
        k.def = Strings.t("l10n.command.c5adf1ae6");
        k.calc = Strings.t("l10n.command.767b9f9b0");
        k.source = Strings.t("l10n.command.a5a247d2a");
        k.period = Strings.t("l10n.command.34bb2ac6c");
        r.kpis.add(k);

        k = new Kpi();
        k.key = "repeats";
        k.title = Strings.t("l10n.command.0007a6d14");
        k.numerator = r.repeats.size(); k.available = r.sessionsClosed >= 2;
        k.value = k.available ? Ui.number(k.numerator) : "—";
        k.note = r.sessionsClosed < 2
                ? Strings.t("l10n.command.9a929fbae")
                : Strings.t("l10n.command.9cebc7b9d") + Ui.number(r.repeats.isEmpty() ? 0 : r.repeats.get(0).sessions) + Strings.t("l10n.command.656039d1d");
        k.def = Strings.t("l10n.command.02d25b063");
        k.calc = Strings.t("l10n.command.3a1651cf4");
        k.source = Strings.t("l10n.command.70913707c");
        k.period = Strings.t("l10n.command.de3d54aa1");
        r.kpis.add(k);

        // the CAPA register exists now, so the card exists. Without it, no card at all: a zero here
        // would have claimed a register that was not built yet.
        if (capa != null) {
            k = new Kpi();
            k.key = "opencapa";
            k.title = Strings.t("l10n.command.866c14332");
            k.numerator = capa[0];
            k.value = Ui.number(k.numerator);
            k.note = capa[0] + capa[1] == 0
                    ? Strings.t("l10n.command.43d605a24")
                    : Ui.number(capa[1]) + Strings.t("l10n.command.6e828579e") + Ui.number(capa[2]) + Strings.t("l10n.command.504735fce")
                    + Ui.number(capa[3]) + Strings.t("l10n.command.6fd953e96");
            k.def = Strings.t("l10n.command.bc7623c17");
            k.calc = Strings.t("l10n.command.0dee7a259");
            k.source = Strings.t("l10n.command.8b9001b72");
            k.period = Strings.t("l10n.command.f32d9e9f9");
            r.kpis.add(k);
        }
    }

    /** Counts one finding into the severity and status totals. */
    private static void tallyFinding(String sev, String status, Result r) {
        if (sev == null || sev.length() == 0) return;
        if (State.DONE.equals(status)) {
            r.closedFinds++;
            return;
        }
        r.openFinds++;
        String k = Model.sevKey(sev);
        if ("Critical".equals(k)) r.findCrit++;
        else if ("Major".equals(k)) r.findMaj++;
        else if ("Minor".equals(k)) r.findMin++;
        else r.findObs++;
    }

}
