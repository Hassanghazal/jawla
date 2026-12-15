package com.hassan.jawla;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The quality intelligence board: his Phase 7 list, with his integrity rules built into the numbers
 * rather than written beside them.
 *
 * Every item carries four things on the screen it feeds: the period it covers, the denominator it
 * divides by, the sample it is based on, and whether that sample is enough to draw anything. When the
 * sample is too small the item says why instead of drawing a chart, and no item ever counts a missing
 * record as a good result: an item that was not inspected is out of the compliance denominator, not
 * into the numerator.
 *
 * Nothing here reads a Context: the screen passes in what it already has, and the harness passes in
 * the same thing, so the number on the screen and the number in the test are one computation.
 */
public class Intel {

    /** Below this, a distribution is a list of what happened, not a pattern. */
    public static final int MIN_DIST = 5;
    /** Below this many points, a trend is not a trend. */
    public static final int MIN_TREND = 4;

    public static class Filter {
        public String from = "", to = "";
        public String area = "", line = "", equipment = "", category = "", severity = "", status = "";

        public boolean any() {
            return len(from) || len(to) || len(area) || len(line) || len(equipment)
                    || len(category) || len(severity) || len(status);
        }

        public String describe() {
            ArrayList<String> parts = new ArrayList<String>();
            if (len(from) || len(to)) parts.add(Strings.t("l10n.intel.b047df877") + (len(from) ? from : Strings.t("l10n.intel.76f96eb94"))
                    + Strings.t("l10n.intel.106e7aa00") + (len(to) ? to : Strings.t("l10n.intel.f615e044a")));
            if (len(area)) parts.add(Strings.t("l10n.intel.ecb57eac1") + area);
            if (len(line)) parts.add(Strings.t("l10n.intel.28ef754de") + line);
            if (len(equipment)) parts.add(Strings.t("l10n.intel.8081da326") + equipment);
            if (len(category)) parts.add(Strings.t("l10n.intel.aaf43bba1") + category);
            if (len(severity)) parts.add(Strings.t("l10n.intel.f6287026a") + Ui.sevAr(severity));
            if (len(status)) parts.add(Strings.t("l10n.intel.6e82c6be9") + Issues.statusAr(status));
            if (parts.isEmpty()) return Strings.t("l10n.intel.960d2c59e");
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < parts.size(); i++) {
                if (i > 0) sb.append(" · ");
                sb.append(parts.get(i));
            }
            return sb.toString();
        }

        /** Whether one issue passes. A blank field means that field is not filtered. */
        public boolean passes(Issues.Issue i) {
            String day = day(i.at);
            if (len(from) && day.compareTo(from) < 0) return false;
            if (len(to) && day.compareTo(to) > 0) return false;
            if (len(area) && !area.equals(i.areaCode)) return false;
            if (len(line) && !line.equals(i.line)) return false;
            if (len(equipment) && !equipment.equals(i.equipment)) return false;
            if (len(category) && !category.equals(i.category)) return false;
            if (len(severity) && !severity.equals(i.sev)) return false;
            if (len(status) && !status.equals(i.status)) return false;
            return true;
        }

        /** CAPAs carry no area, line or category, so those filters cannot reach them. */
        public boolean passes(Capa.Rec r) {
            String day = day(r.at);
            if (len(from) && day.compareTo(from) < 0) return false;
            if (len(to) && day.compareTo(to) > 0) return false;
            if (len(area) || len(line) || len(equipment) || len(category)) return false;
            if (len(severity)) return false;
            if (len(status) && !status.equals(r.status)) return false;
            return true;
        }
    }

    public static class Bar {
        public String label = "", group = "", itemSession = "";
        public int value, pct;

        public Bar(String label, int value, int pct) {
            this.label = label;
            this.group = label;
            this.value = value;
            this.pct = pct;
        }
    }

    static class Evidence {
        String type, id, code, title, detail, group;
        Evidence(String type,String id,String code,String title,String detail,String group) {
            this.type=type;this.id=id;this.code=code;this.title=title;this.detail=detail;this.group=group;
        }
    }
    private static Evidence issueEvidence(Issues.Issue i,String group,String detail) {
        return new Evidence("issue",i.id,i.areaCode,i.title.isEmpty()?i.id:i.title,detail,group);
    }
    private static Evidence capaEvidence(Capa.Rec r,String group,String detail) {
        return new Evidence("capa",r.id,"",r.problem.isEmpty()?r.id:r.problem,detail,group);
    }

    /** One line of the board: a number, and everything needed to read it honestly. */
    public static class Item {
        public String key = "", title = "";
        public String value = "";
        public String note = "";
        public String denominator = "";
        public String period = "";
        public int sample, count;
        public boolean chart;
        public String whyNot = "";
        public ArrayList<Bar> bars = new ArrayList<Bar>();
        final ArrayList<Evidence> evidence = new ArrayList<Evidence>();

        public Item(String key, String title) {
            this.key = key;
            this.title = title;
        }
    }

    public static class Board {
        public ArrayList<Item> items = new ArrayList<Item>();
        public Filter filter = new Filter();
        public String caveat = "";
        public int issues, capas, sessions;
    }

    static boolean len(String s) {
        return s != null && s.length() > 0;
    }

    static String day(long ts) {
        return new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                .format(new java.util.Date(ts));
    }

    static String month(long ts) {
        return new java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.US)
                .format(new java.util.Date(ts));
    }

    /** Builds the board from the records the screen already holds. */
    public static Board build(ArrayList<Issues.Issue> allIssues, ArrayList<Capa.Rec> allCapas,
                              ArrayList<Sessions.Snapshot> snaps, ArrayList<Content.Area> areas,
                              ArrayList<String[]> categories, Filter f, String today) {
        Board b = new Board();
        b.filter = f == null ? new Filter() : f;

        ArrayList<Issues.Issue> issues = new ArrayList<Issues.Issue>();
        for (Issues.Issue i : allIssues) if (!i.deleted() && b.filter.passes(i)) issues.add(i);
        ArrayList<Capa.Rec> capas = new ArrayList<Capa.Rec>();
        for (Capa.Rec r : allCapas) if (!r.deleted() && b.filter.passes(r)) capas.add(r);
        b.issues = issues.size();
        b.capas = capas.size();
        b.sessions = snaps == null ? 0 : snaps.size();

        java.util.HashSet<String> scope = new java.util.HashSet<String>();
        if (areas != null) for (Content.Area a : areas) if (a.error == null)
            for (Content.Item i : a.items) scope.add(a.code + "|" + i.id);

        severity(b, issues);
        byArea(b, issues, areas);
        byLine(b, issues);
        byCategory(b, issues, categories);
        pareto(b, issues, categories);
        monthly(b, issues);
        openClosed(b, issues, capas);
        overdue(b, issues, capas, today);
        avgClosure(b, issues, capas);
        capaEffectiveness(b, capas);
        recurring(b, snaps);
        coverage(b, snaps, scope);
        complianceTrend(b, snaps);

        b.caveat = Strings.t("l10n.intel.d1ea78480")
                + Strings.t("l10n.intel.54774b592");
        return b;
    }

    // ---- 1. severity

    static void severity(Board b, ArrayList<Issues.Issue> issues) {
        Item it = new Item("severity", Strings.t("l10n.intel.d22597c30"));
        int crit = 0, maj = 0, min = 0, obs = 0;
        for (Issues.Issue i : issues) {
            it.evidence.add(issueEvidence(i,Ui.sevAr(i.sev),Issues.statusAr(i.status)));
            if ("Critical".equals(i.sev)) crit++;
            else if ("Major".equals(i.sev)) maj++;
            else if ("Minor".equals(i.sev)) min++;
            else obs++;
        }
        int n = issues.size();
        it.value = Ui.number(n);
        it.note = Ui.number(crit) + Strings.t("l10n.intel.6d010d60a") + Ui.number(maj) + Strings.t("l10n.intel.b26c91038") + Ui.number(min) + Strings.t("l10n.intel.e37818efb")
                + Ui.number(obs) + Strings.t("l10n.intel.e864b2d33");
        it.denominator = Strings.t("l10n.intel.6e2a7ce05");
        it.period = periodOf(issues);
        it.sample = n;
        it.chart = n >= MIN_DIST;
        if (!it.chart) it.whyNot = n == 0 ? Strings.t("l10n.intel.5cef15959")
                : Strings.t("l10n.intel.36e890bb0") + Ui.number(n) + Strings.t("l10n.intel.63199d5e0") + Ui.number(MIN_DIST) + Strings.t("l10n.intel.f7602a5ea");
        if (it.chart) {
            it.bars.add(new Bar(Strings.t("l10n.intel.578fc664c"), crit, pct(crit, n)));
            it.bars.add(new Bar(Strings.t("l10n.intel.ee77c6c70"), maj, pct(maj, n)));
            it.bars.add(new Bar(Strings.t("l10n.intel.c78e43427"), min, pct(min, n)));
            it.bars.add(new Bar(Strings.t("l10n.intel.8fca520bb"), obs, pct(obs, n)));
        }
        b.items.add(it);
    }

    // ---- 2. by area

    static void byArea(Board b, ArrayList<Issues.Issue> issues, ArrayList<Content.Area> areas) {
        Item it = new Item("byarea", Strings.t("l10n.intel.4751a021d"));
        LinkedHashMap<String, Integer> m = new LinkedHashMap<String, Integer>();
        for (Issues.Issue i : issues) {
            String k = len(i.areaName) ? Ui.areaName(i.areaCode, i.areaName) : Strings.t("l10n.intel.270661760");
            it.evidence.add(issueEvidence(i,k,Issues.statusAr(i.status)));
            Integer v = m.get(k);
            m.put(k, v == null ? 1 : v + 1);
        }
        int n = issues.size();
        it.value = Ui.number(m.size()) + Strings.t("l10n.intel.529877322");
        it.note = m.isEmpty() ? Strings.t("l10n.intel.a162c90ca") : topNote(m);
        it.denominator = Strings.t("l10n.intel.6e2a7ce05");
        it.period = periodOf(issues);
        it.sample = n;
        it.chart = n >= MIN_DIST && m.size() >= 2;
        if (!it.chart) it.whyNot = n < MIN_DIST
                ? Strings.t("l10n.intel.678a2bbf3") + Ui.number(n) + Strings.t("l10n.intel.814dd5bd1")
                : Strings.t("l10n.intel.4a3996071");
        if (it.chart) it.bars = bars(m, n);
        b.items.add(it);
    }

    // ---- 3. by line

    static void byLine(Board b, ArrayList<Issues.Issue> issues) {
        Item it = new Item("byline", Strings.t("l10n.intel.047b147f9"));
        LinkedHashMap<String, Integer> m = new LinkedHashMap<String, Integer>();
        int unknown = 0;
        for (Issues.Issue i : issues) {
            if (!len(i.line)) {
                unknown++;
                continue;
            }
            it.evidence.add(issueEvidence(i,i.line,Issues.statusAr(i.status)));
            Integer v = m.get(i.line);
            m.put(i.line, v == null ? 1 : v + 1);
        }
        int n = issues.size();
        it.value = Ui.number(m.size()) + Strings.t("l10n.intel.d18b54e19");
        it.note = unknown > 0
                ? Ui.number(unknown) + Strings.t("l10n.intel.0e4f8529d")
                : (m.isEmpty() ? Strings.t("l10n.intel.a162c90ca") : topNote(m));
        it.denominator = Strings.t("l10n.intel.3d07acced") + Ui.number(n - unknown);
        it.period = periodOf(issues);
        it.sample = n - unknown;
        it.chart = it.sample >= MIN_DIST && m.size() >= 2;
        if (!it.chart) it.whyNot = it.sample < MIN_DIST
                ? Strings.t("l10n.intel.c5d5174df") + Ui.number(it.sample) + Strings.t("l10n.intel.793d170c5") + Ui.number(MIN_DIST) + "."
                : Strings.t("l10n.intel.26f1a0ae8");
        if (it.chart) it.bars = bars(m, it.sample);
        b.items.add(it);
    }

    // ---- 4. by category

    static void byCategory(Board b, ArrayList<Issues.Issue> issues, ArrayList<String[]> cats) {
        Item it = new Item("bycategory", Strings.t("l10n.intel.e620b84e0"));
        LinkedHashMap<String, Integer> m = new LinkedHashMap<String, Integer>();
        int unknown = 0;
        for (Issues.Issue i : issues) {
            if (!len(i.category)) {
                unknown++;
                continue;
            }
            String name = catName(cats, i.category);
            it.evidence.add(issueEvidence(i,name,Issues.statusAr(i.status)));
            Integer v = m.get(name);
            m.put(name, v == null ? 1 : v + 1);
        }
        int n = issues.size();
        it.value = Ui.number(m.size()) + Strings.t("l10n.intel.dbbf26edc");
        it.note = unknown > 0
                ? Ui.number(unknown) + Strings.t("l10n.intel.277cfa154")
                : (m.isEmpty() ? Strings.t("l10n.intel.a162c90ca") : topNote(m));
        it.denominator = Strings.t("l10n.intel.9cd650a8f") + Ui.number(n - unknown);
        it.period = periodOf(issues);
        it.sample = n - unknown;
        it.chart = it.sample >= MIN_DIST && m.size() >= 2;
        if (!it.chart) it.whyNot = it.sample < MIN_DIST
                ? Strings.t("l10n.intel.059a4775b") + Ui.number(it.sample) + Strings.t("l10n.intel.793d170c5") + Ui.number(MIN_DIST) + "."
                : Strings.t("l10n.intel.e50d154b3");
        if (it.chart) it.bars = bars(m, it.sample);
        b.items.add(it);
    }

    // ---- 5. Pareto: the same counts, ordered, with the cumulative share

    static void pareto(Board b, ArrayList<Issues.Issue> issues, ArrayList<String[]> cats) {
        Item it = new Item("pareto", Strings.t("l10n.intel.696c50902"));
        LinkedHashMap<String, Integer> m = new LinkedHashMap<String, Integer>();
        for (Issues.Issue i : issues) {
            String k = len(i.category) ? catName(cats, i.category) : Strings.t("l10n.intel.1b0289d72");
            it.evidence.add(issueEvidence(i,k,Issues.statusAr(i.status)));
            Integer v = m.get(k);
            m.put(k, v == null ? 1 : v + 1);
        }
        int n = issues.size();
        ArrayList<Bar> sorted = bars(m, n);
        it.sample = n;
        it.denominator = Strings.t("l10n.intel.6e2a7ce05");
        it.period = periodOf(issues);
        if (sorted.isEmpty()) {
            it.value = "—";
            it.note = Strings.t("l10n.intel.1fd00bd37");
            it.chart = false;
            it.whyNot = Strings.t("l10n.intel.3a377a2dc");
            b.items.add(it);
            return;
        }
        int cum = 0, count = 0;
        for (Bar x : sorted) {
            cum += x.pct;
            count++;
            if (count >= 4) break;
        }
        it.value = Ui.percent(cum);
        it.note = Strings.t("l10n.intel.4babafd66") + Ui.number(Math.min(4, sorted.size())) + Strings.t("l10n.intel.48f61441e") + Ui.percent(cum)
                + Strings.t("l10n.intel.5dd880df5") + Ui.number(n) + Strings.t("l10n.intel.0f3d75e80");
        it.chart = n >= MIN_DIST;
        if (!it.chart) it.whyNot = Strings.t("l10n.intel.722784b47") + Ui.number(n) + Strings.t("l10n.intel.63199d5e0") + Ui.number(MIN_DIST)
                + Strings.t("l10n.intel.4d7c7c661");
        if (it.chart) {
            int running = 0;
            for (int i = 0; i < sorted.size() && i < 6; i++) {
                Bar x = sorted.get(i);
                running += x.pct;
                Bar row=new Bar(x.label + Strings.t("l10n.intel.c12b2f599") + Ui.percent(running),x.value,x.pct);
                row.group=x.label;it.bars.add(row);
            }
        }
        b.items.add(it);
    }

    // ---- 6. monthly

    static void monthly(Board b, ArrayList<Issues.Issue> issues) {
        Item it = new Item("monthly", Strings.t("l10n.intel.4b1d5e335"));
        LinkedHashMap<String, Integer> m = new LinkedHashMap<String, Integer>();
        for (Issues.Issue i : issues) {
            String k = month(i.at);
            it.evidence.add(issueEvidence(i,k,Issues.statusAr(i.status)));
            Integer v = m.get(k);
            m.put(k, v == null ? 1 : v + 1);
        }
        int n = issues.size();
        it.value = Ui.number(m.size()) + Strings.t("l10n.intel.65f12f07a");
        it.denominator = Strings.t("l10n.intel.6e2a7ce05");
        it.period = periodOf(issues);
        it.sample = n;
        it.chart = m.size() >= MIN_TREND && n >= MIN_DIST;
        if (m.isEmpty()) {
            it.note = Strings.t("l10n.intel.a162c90ca");
            it.whyNot = Strings.t("l10n.intel.3a377a2dc");
        } else if (!it.chart) {
            it.note = Strings.t("l10n.intel.a0afb2dc0") + Ui.number(m.size()) + Strings.t("l10n.intel.e954bdec2");
            it.whyNot = Strings.t("l10n.intel.ed13af8ec") + Ui.number(MIN_TREND) + Strings.t("l10n.intel.d1c2b963b")
                    + Ui.number(MIN_DIST) + Strings.t("l10n.intel.9a087497e");
        } else {
            it.note = topNote(m);
        }
        if (it.chart) {
            for (String label : new java.util.TreeSet<String>(m.keySet()))
                it.bars.add(new Bar(label, m.get(label), pct(m.get(label), n)));
        }
        b.items.add(it);
    }

    // ---- 7. open vs closed

    static void openClosed(Board b, ArrayList<Issues.Issue> issues, ArrayList<Capa.Rec> capas) {
        Item it = new Item("openclosed", Strings.t("l10n.intel.a49ee0d5f"));
        int iOpen = 0, iClosed = 0, cOpen = 0, cClosed = 0;
        for (Issues.Issue i : issues) {
            if ("archived".equals(i.status)) continue;
            it.evidence.add(issueEvidence(i,Strings.t(i.open()? "l10n.intel.cd14599b3":"l10n.intel.52f8226ef"),Issues.statusAr(i.status)));
            if (i.open()) iOpen++;
            else iClosed++;
        }
        for (Capa.Rec r : capas) {
            if ("archived".equals(r.status)) continue;
            it.evidence.add(capaEvidence(r,Strings.t(r.open()? "l10n.intel.866c14332":"l10n.intel.026aafb29"),Capa.statusAr(r.status)));
            if (r.open()) cOpen++;
            else cClosed++;
        }
        int n = iOpen + iClosed + cOpen + cClosed;
        it.value = Ui.number(iOpen) + " / " + Ui.number(cOpen);
        it.note = Strings.t("l10n.intel.14b90d93f") + Ui.number(iOpen) + Strings.t("l10n.intel.960a89dae") + Ui.number(iClosed) + Strings.t("l10n.intel.aa1948858")
                + Ui.number(cOpen) + Strings.t("l10n.intel.960a89dae") + Ui.number(cClosed) + Strings.t("l10n.intel.c30890575");
        it.denominator = Strings.t("l10n.intel.690abf4f4") + Ui.number(n);
        it.period = periodOf(issues);
        it.sample = n;
        it.chart = n > 0;
        if (!it.chart) it.whyNot = Strings.t("l10n.intel.9bb2f6608");
        if (it.chart) {
            it.bars.add(new Bar(Strings.t("l10n.intel.cd14599b3"), iOpen, pct(iOpen, n)));
            it.bars.add(new Bar(Strings.t("l10n.intel.52f8226ef"), iClosed, pct(iClosed, n)));
            it.bars.add(new Bar(Strings.t("l10n.intel.866c14332"), cOpen, pct(cOpen, n)));
            it.bars.add(new Bar(Strings.t("l10n.intel.026aafb29"), cClosed, pct(cClosed, n)));
        }
        b.items.add(it);
    }

    // ---- 8. overdue actions

    static void overdue(Board b, ArrayList<Issues.Issue> issues, ArrayList<Capa.Rec> capas, String today) {
        Item it = new Item("overdue", Strings.t("l10n.intel.d129cea11"));
        int withDue = 0, lateIssues = 0, lateCapas = 0;
        for (Issues.Issue i : issues) {
            if (!len(i.due) || i.due.length() < 10) continue;
            withDue++;
            if (i.open() && !"archived".equals(i.status) && i.due.compareTo(today) < 0) { lateIssues++;it.evidence.add(issueEvidence(i,"",i.due)); }
        }
        for (Capa.Rec r : capas) {
            if (!len(r.due) || r.due.length() < 10) continue;
            withDue++;
            if (r.open() && !"archived".equals(r.status) && r.due.compareTo(today) < 0) { lateCapas++;it.evidence.add(capaEvidence(r,"",r.due)); }
        }
        it.count = lateIssues + lateCapas;
        it.value = withDue == 0 ? "—" : Ui.number(lateIssues + lateCapas);
        it.note = withDue == 0
                ? Strings.t("l10n.intel.b940fd519")
                : Ui.number(lateIssues) + Strings.t("l10n.intel.ac3b0c898") + Ui.number(lateCapas) + Strings.t("l10n.intel.7f39896a8");
        it.denominator = Strings.t("l10n.intel.55238f3f2") + Ui.number(withDue);
        it.period = Strings.t("l10n.intel.4621f9502") + today;
        it.sample = withDue;
        it.chart = false;
        it.whyNot = withDue == 0 ? Strings.t("l10n.intel.c827a1ce4") : "";
        b.items.add(it);
    }

    // ---- 9. average closure time

    static void avgClosure(Board b, ArrayList<Issues.Issue> issues, ArrayList<Capa.Rec> capas) {
        Item it = new Item("closure", Strings.t("l10n.intel.b9309864e"));
        long issueSum = 0;
        int issueN = 0;
        for (Issues.Issue i : issues) {
            long closedAt = 0;
            for (int k = 0; k < i.log.length(); k++) {
                JSONObject row = i.log.optJSONObject(k);
                if (row == null) continue;
                if ("closed".equals(row.optString("to", ""))) closedAt = row.optLong("at", 0);
            }
            if (closedAt > i.at && i.at > 0) {
                issueSum += (closedAt - i.at) / 86400000L;
                issueN++;
                it.evidence.add(issueEvidence(i,"",Ui.number((int)((closedAt-i.at)/86400000L))+Strings.t("l10n.intel.58ff50750")));
            }
        }
        long capaSum = 0;
        int capaN = 0;
        for (Capa.Rec r : capas) {
            if (!"closed".equals(r.status) && !len(r.closedAt)) continue;
            if (!len(r.closedAt) || r.closedAt.length() < 10 || r.at <= 0) continue;
            long closedMs = 0;
            try {
                closedMs = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                        .parse(r.closedAt).getTime();
            } catch (Throwable t) {
                closedMs = 0;
            }
            if (closedMs > r.at) {
                capaSum += (closedMs - r.at) / 86400000L;
                capaN++;
                it.evidence.add(capaEvidence(r,"",Ui.number((int)((closedMs-r.at)/86400000L))+Strings.t("l10n.intel.58ff50750")));
            }
        }
        int n = issueN + capaN;
        long sum = issueSum + capaSum;
        it.value = n == 0 ? "—" : Ui.number((int) Math.round((double) sum / n)) + Strings.t("l10n.intel.58ff50750");
        it.note = n == 0
                ? Strings.t("l10n.intel.83f12eb89")
                : Strings.t("l10n.intel.14b90d93f") + (issueN == 0 ? "—" : Ui.number((int) Math.round((double) issueSum / issueN)) + Strings.t("l10n.intel.58ff50750"))
                + " · CAPA: " + (capaN == 0 ? "—" : Ui.number((int) Math.round((double) capaSum / capaN)) + Strings.t("l10n.intel.58ff50750"));
        it.denominator = Strings.t("l10n.intel.d128966f1") + Ui.number(n);
        it.period = Strings.t("l10n.intel.ab35b1ec8");
        it.sample = n;
        it.chart = false;
        it.whyNot = n == 0 ? Strings.t("l10n.intel.9b45db122") : "";
        b.items.add(it);
    }

    // ---- 10. CAPA effectiveness

    static void capaEffectiveness(Board b, ArrayList<Capa.Rec> capas) {
        Item it = new Item("capaeff", Strings.t("l10n.intel.defc7a8f8"));
        int met = 0, failed = 0, unchecked = 0;
        for (Capa.Rec r : capas) {
            if ("archived".equals(r.status)) continue;
            if (Capa.EFF_MET.equals(r.effResult)) {
                met++; it.evidence.add(capaEvidence(r,Strings.t("l10n.intel.8aae48c1a"),Capa.statusAr(r.status)));
            } else if (Capa.EFF_FAILED.equals(r.effResult)) {
                failed++; it.evidence.add(capaEvidence(r,Strings.t("l10n.intel.6a9d9fa2e"),Capa.statusAr(r.status)));
            }
            else unchecked++;
        }
        it.count = failed;
        int checked = met + failed;
        it.value = checked == 0 ? "—" : Ui.percent(met * 100 / checked);
        it.note = checked == 0
                ? Ui.number(unchecked) + Strings.t("l10n.intel.287e21932")
                : Ui.number(met) + Strings.t("l10n.intel.819593667") + Ui.number(failed) + Strings.t("l10n.intel.103026ea0") + Ui.number(unchecked)
                + Strings.t("l10n.intel.be91d5cdc");
        it.denominator = Strings.t("l10n.intel.aff586968") + Ui.number(checked);
        it.period = periodOfCapas(capas);
        it.sample = checked;
        it.chart = checked > 0;
        if (!it.chart) it.whyNot = Strings.t("l10n.intel.14b13ad6a");
        if (it.chart) {
            it.bars.add(new Bar(Strings.t("l10n.intel.8aae48c1a"), met, pct(met, checked)));
            it.bars.add(new Bar(Strings.t("l10n.intel.6a9d9fa2e"), failed, pct(failed, checked)));
        }
        b.items.add(it);
    }

    // ---- 11. recurring

    static void recurring(Board b, ArrayList<Sessions.Snapshot> snaps) {
        Item it = new Item("recurring", Strings.t("l10n.intel.0007a6d14"));
        int n = snaps == null ? 0 : snaps.size();
        LinkedHashMap<String, Integer> seen = new LinkedHashMap<String, Integer>();
        ArrayList<Evidence> occurrences=new ArrayList<Evidence>();
        LinkedHashMap<String, String> names = new LinkedHashMap<String, String>();
        for (Sessions.Snapshot sn : snaps == null ? new ArrayList<Sessions.Snapshot>() : snaps) {
            JSONObject all = sn.json == null ? null : sn.json.optJSONObject("areas");
            if (all == null) continue;
            for (java.util.Iterator<String> it2 = all.keys(); it2.hasNext(); ) {
                String code = it2.next();
                JSONObject a = all.optJSONObject(code);
                if (a == null) continue;
                for (java.util.Iterator<String> ids = a.keys(); ids.hasNext(); ) {
                    String id = ids.next();
                    JSONObject e = a.optJSONObject(id);
                    if (e == null) continue;
                    String sev = e.optString("sev", "");
                    if (!len(sev)) continue;
                    String key = code + "|" + id;
                    Integer v = seen.get(key);
                    seen.put(key, v == null ? 1 : v + 1);
                    occurrences.add(new Evidence("archive_item",sn.id,code,id,sn.title()+" · "+Ui.sevAr(sev),key));
                    if (!names.containsKey(key)) names.put(key, e.optString("text", id));
                }
            }
        }
        int repeated = 0;
        for (Map.Entry<String, Integer> e : seen.entrySet()) if (e.getValue() >= 2) repeated++;
        for(Evidence e:occurrences) if(seen.get(e.group)>=2) it.evidence.add(e);
        it.count=repeated;
        it.value = n < 2 ? "—" : Ui.number(repeated);
        it.note = n < 2
                ? Strings.t("l10n.intel.9a929fbae")
                : Strings.t("l10n.intel.69704f608") + Ui.number(seen.size()) + Strings.t("l10n.intel.e649855a9");
        it.denominator = Strings.t("l10n.intel.c74259b4b") + Ui.number(n);
        it.period = Strings.t("l10n.intel.f3354e8b7");
        it.sample = n;
        it.chart = n >= MIN_TREND && repeated > 0;
        if (!it.chart) it.whyNot = n < MIN_TREND
                ? Strings.t("l10n.intel.d443cdcea") + Ui.number(MIN_TREND) + Strings.t("l10n.intel.6f4a27823") + Ui.number(n) + "."
                : Strings.t("l10n.intel.23a8eef3d");
        if (it.chart) {
            ArrayList<Bar> bs = new ArrayList<Bar>();
            for (Map.Entry<String, Integer> e : seen.entrySet()) {
                if (e.getValue() < 2) continue;
                Bar row=new Bar(names.get(e.getKey()),e.getValue(),0);row.group=e.getKey();bs.add(row);
            }
            Collections.sort(bs, new Comparator<Bar>() {
                public int compare(Bar a, Bar b2) {
                    return b2.value - a.value;
                }
            });
            for (int i = 0; i < bs.size() && i < 5; i++) it.bars.add(bs.get(i));
        }
        b.items.add(it);
    }

    // ---- 12. inspection coverage

    static void coverage(Board b, ArrayList<Sessions.Snapshot> snaps, java.util.Set<String> scope) {
        Item it = new Item("coverage", Strings.t("l10n.intel.3f30038f1"));
        java.util.HashSet<String> checkedIds = new java.util.HashSet<String>();
        int totalItems = scope.size();
        for (Sessions.Snapshot sn : snaps == null ? new ArrayList<Sessions.Snapshot>() : snaps) {
            JSONObject all = sn.json == null ? null : sn.json.optJSONObject("areas");
            if (all == null) continue;
            for (java.util.Iterator<String> k = all.keys(); k.hasNext(); ) {
                String code = k.next();
                JSONObject a = all.optJSONObject(code);
                if (a == null) continue;
                for (java.util.Iterator<String> ids = a.keys(); ids.hasNext(); ) {
                    String id = ids.next();
                    JSONObject e = a.optJSONObject(id);
                    if (e == null) continue;
                    if (e.optBoolean("ok", false) || len(e.optString("sev", "")) || e.optBoolean("na", false)) {
                        String key = code + "|" + id;
                        if (scope.contains(key)) checkedIds.add(key);
                    }
                }
            }
        }
        for(String key:new java.util.TreeSet<String>(scope)) {
            int bar=key.indexOf('|'); if(bar<0)continue;
            String code=key.substring(0,bar),id=key.substring(bar+1);
            it.evidence.add(new Evidence("catalogue",id,code,id,Strings.t(checkedIds.contains(key)? "analytics.marked":"kpi.unchecked"),code));
        }
        int checked = checkedIds.size();
        it.count = checked;
        it.value = totalItems == 0 ? "—" : Ui.percent(checked * 100 / totalItems);
        it.note = Strings.t("l10n.intel.91ac529b6");
        it.denominator = Strings.t("l10n.intel.d61d3a554") + Ui.number(totalItems);
        it.period = Strings.t("l10n.intel.f3354e8b7");
        it.sample = totalItems;
        it.chart = false;
        it.whyNot = checked == 0 ? Strings.t("l10n.intel.b786b55f8") : "";
        b.items.add(it);
    }

    // ---- 13. compliance trend, session by session

    static void complianceTrend(Board b, ArrayList<Sessions.Snapshot> snaps) {
        Item it = new Item("compliancetrend", Strings.t("l10n.intel.df5d313e5"));
        ArrayList<Bar> points = new ArrayList<Bar>();
        int n = 0;
        for (Sessions.Snapshot sn : snaps == null ? new ArrayList<Sessions.Snapshot>() : snaps) {
            JSONObject all = sn.json == null ? null : sn.json.optJSONObject("areas");
            if (all == null) continue;
            int oks = 0, finds = 0;
            for (java.util.Iterator<String> k = all.keys(); k.hasNext(); ) {
                JSONObject a = all.optJSONObject(k.next());
                if (a == null) continue;
                for (java.util.Iterator<String> ids = a.keys(); ids.hasNext(); ) {
                    JSONObject e = a.optJSONObject(ids.next());
                    if (e == null) continue;
                    if (len(e.optString("sev", ""))) finds++;
                    else if (e.optBoolean("ok", false)) oks++;
                }
            }
            int inspected = oks + finds;
            // a session where nothing was inspected has no compliance: it is not 100% and not 0%
            if (inspected == 0) continue;
            n++;
            // the third field carries the session's inspected count, so the note can print its own denominator
            Bar point=new Bar(day(sn.end), oks * 100 / inspected, inspected);
            point.itemSession=sn.id;points.add(point);
            it.evidence.add(new Evidence("session",sn.id,"",sn.title(),Command.fraction(oks,inspected)+" · "+Ui.percent(oks*100/inspected),""));
        }
        it.sample = n;
        it.denominator = Strings.t("l10n.intel.c44cb4ea7");
        it.period = Strings.t("l10n.intel.e8daec0d5");
        if (n == 0) {
            it.value = "—";
            it.note = Strings.t("l10n.intel.08d9a0cf5");
            it.chart = false;
            it.whyNot = Strings.t("l10n.intel.4e71540ac");
            b.items.add(it);
            return;
        }
        Collections.sort(points, (left, right) -> left.label.compareTo(right.label));
        Bar last = points.get(points.size() - 1);
        it.value = Ui.percent(last.value);
        it.note = Strings.t("l10n.intel.b372751cb") + last.label + Strings.t("l10n.intel.062722687") + Ui.number(last.pct)
                + Strings.t("l10n.intel.6dac84560");
        it.chart = n >= MIN_TREND;
        if (!it.chart) it.whyNot = Strings.t("l10n.intel.7c9aad040") + Ui.number(MIN_TREND)
                + Strings.t("l10n.intel.c77f2caaa") + Ui.number(n) + ".";
        if (it.chart) it.bars = points;
        b.items.add(it);
    }

    // ---- helpers

    /** The category's name as it stands now, or its id when the list no longer carries it. */
    static String catName(ArrayList<String[]> cats, String id) {
        if (cats != null) {
            for (String[] row : cats) if (row[0].equals(id)) return Issues.displayCategory(row[0], row[1]);
        }
        for (String[] row : Issues.DEFAULT_CATS) if (row[0].equals(id)) return Issues.displayCategory(row[0], row[1]);
        return id;
    }

    static int pct(int part, int whole) {
        return whole <= 0 ? 0 : part * 100 / whole;
    }

    static ArrayList<Bar> bars(LinkedHashMap<String, Integer> m, int n) {
        ArrayList<Bar> out = new ArrayList<Bar>();
        for (Map.Entry<String, Integer> e : m.entrySet()) out.add(new Bar(e.getKey(), e.getValue(), pct(e.getValue(), n)));
        Collections.sort(out, new Comparator<Bar>() {
            public int compare(Bar a, Bar b) {
                return b.value - a.value;
            }
        });
        return out;
    }

    static String topNote(LinkedHashMap<String, Integer> m) {
        String best = null;
        int top = -1;
        for (Map.Entry<String, Integer> e : m.entrySet()) {
            if (e.getValue() > top) {
                top = e.getValue();
                best = e.getKey();
            }
        }
        return best == null ? "" : Strings.t("l10n.intel.d77c3f31f") + best + Strings.t("l10n.intel.877d7bdb2") + Ui.number(top);
    }

    static String periodOf(ArrayList<Issues.Issue> issues) {
        if (issues.isEmpty()) return Strings.t("l10n.intel.ec7a5deb4");
        long min = Long.MAX_VALUE, max = 0;
        for (Issues.Issue i : issues) {
            if (i.at < min) min = i.at;
            if (i.at > max) max = i.at;
        }
        return day(min) + " ← " + day(max);
    }

    static String periodOfCapas(ArrayList<Capa.Rec> capas) {
        if (capas.isEmpty()) return Strings.t("l10n.intel.ec7a5deb4");
        long min = Long.MAX_VALUE, max = 0;
        for (Capa.Rec r : capas) {
            if (r.at < min) min = r.at;
            if (r.at > max) max = r.at;
        }
        return day(min) + " ← " + day(max);
    }
}
