import io

p = '/home/sandbox/work/proj/src-jawla/com/hassan/jawla/Command.java'
s = io.open(p, encoding='utf-8').read()

# the call, right before the suggestion block
s = s.replace('''        // The suggestion: the riskiest area when something was actually found''',
'''        // the KPI block, the per-area panel and the recent activity, all from the same pass
        kpis(areas, live, liveFinds, snaps, r);

        // The suggestion: the riskiest area when something was actually found''')

# the new methods, appended before the closing brace of the class
methods = '''
    /**
     * Builds the dashboard's numbers and, for each one, the four things that make it defensible: its
     * definition, how it is calculated, where the data comes from, and the period it covers.
     *
     * Only what the app records appears here. There is no KPI for CAPAs, because there is no CAPA
     * module yet; the screen leaves that panel out rather than print a zero for it.
     */
    private static void kpis(ArrayList<Content.Area> areas, State live, ArrayList<Model.Row> liveFinds,
                             ArrayList<Sessions.Snapshot> snaps, Result r) {
        // ---- inspections: a session is an inspection
        r.sessionsDone = snaps == null ? 0 : snaps.size();
        r.sessionsDraft = r.checked > 0 ? 1 : 0;
        r.sessionsTotal = r.sessionsDone + r.sessionsDraft;

        // ---- findings by severity and status, over the running session and every closed one
        for (Model.Row row : liveFinds) tallyFinding(row.sev, row.status, r);
        if (snaps != null) {
            for (Sessions.Snapshot sn : snaps) {
                org.json.JSONObject all = sn.json == null ? null : sn.json.optJSONObject("areas");
                if (all == null) continue;
                for (java.util.Iterator<String> c = all.keys(); c.hasNext(); ) {
                    org.json.JSONObject o = all.optJSONObject(c.next());
                    if (o == null) continue;
                    for (java.util.Iterator<String> k = o.keys(); k.hasNext(); ) {
                        org.json.JSONObject e = o.optJSONObject(k.next());
                        if (e == null || e.optString("sev", "").length() == 0) continue;
                        tallyFinding(e.optString("sev"), e.optString("st", ""), r);
                    }
                }
            }
        }

        // ---- per area: what was inspected, what was found, and the two shares kept apart
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            AreaPerf p = new AreaPerf();
            p.code = a.code;
            p.name = a.name;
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
            r.activity.add(act);
        }

        // ---- the KPIs themselves
        int inspected = r.checked - r.na;
        int oks = 0;
        for (AreaPerf p : r.perf) oks += p.oks;
        int findsNow = 0;
        for (AreaPerf p : r.perf) findsNow += p.finds;

        Kpi k = new Kpi();
        k.key = "inspections";
        k.title = "التفتيشات";
        k.value = Ui.ar(r.sessionsTotal);
        k.note = Ui.ar(r.sessionsDone) + " مقفولة · " + Ui.ar(r.sessionsDraft) + " جارية";
        k.def = "عدد الجولات المسجلة على الجهاز، الجارية والمقفولة.";
        k.calc = "الجولات المقفولة + الجولة الجارية لو فيها أي تعليم.";
        k.source = "الجلسات المحفوظة في التطبيق.";
        k.period = "كل اللي متسجل لحد دلوقتي.";
        r.kpis.add(k);

        k = new Kpi();
        k.key = "coverage";
        k.title = "التغطية";
        k.value = Ui.pct(r.items == 0 ? 0 : r.checked * 100 / r.items);
        k.percent = true;
        k.note = Ui.ar(r.checked) + " من " + Ui.ar(r.items) + " بند";
        k.def = "نسبة البنود اللي اتفحصت من إجمالي المحتوى. البند اللي لسه متعلمش مش بند سليم، هو بند ماتفحصش.";
        k.calc = "المتعلم ÷ إجمالي البنود.";
        k.source = "تعليمات البنود في الجلسة الجارية.";
        k.period = "الجولة الجارية.";
        r.kpis.add(k);

        k = new Kpi();
        k.key = "compliance";
        k.title = "الالتزام";
        k.value = Ui.pct(inspected == 0 ? 0 : oks * 100 / inspected);
        k.percent = true;
        k.note = Ui.ar(oks) + " سليم من " + Ui.ar(inspected) + " اتفحص";
        k.def = "نسبة السليم من اللي اتفحص فعلاً، مش من كل المحتوى. البنود اللي مش منطبقة برّه المقام.";
        k.calc = "سليم ÷ (سليم + ملاحظات). الـN/A مش في المقام، واللي ماتفحصش مش ناجح.";
        k.source = "تعليمات البنود في الجلسة الجارية.";
        k.period = "الجولة الجارية.";
        r.kpis.add(k);

        k = new Kpi();
        k.key = "openfindings";
        k.title = "ملاحظات مفتوحة";
        k.value = Ui.ar(r.openFinds);
        k.note = Ui.ar(r.openCrit) + " حرج · " + Ui.ar(r.openMaj) + " رئيسي · "
                + Ui.ar(r.openMin) + " بسيط · " + Ui.ar(r.openObs) + " ملاحظة";
        k.def = "الملاحظات اللي حالتها لسه أو قيد المعالجة، في كل الجولات.";
        k.calc = "أي ملاحظة مش مقفولة.";
        k.source = "حالة كل ملاحظة، وبتتغير من شاشة الملاحظات بس.";
        k.period = "كل الجولات المسجلة.";
        r.kpis.add(k);

        k = new Kpi();
        k.key = "overdue";
        k.title = "متأخر";
        k.value = r.life.anyDue ? Ui.ar(r.life.overdue) : "—";
        k.note = r.life.anyDue
                ? Ui.ar(r.life.soon) + " خلال أسبوع"
                : "مفيش تواريخ استحقاق متسجلة، فمفيش حاجة تتقال إنها متأخرة.";
        k.def = "ملاحظة مفتوحة تاريخ استحقاقها فات.";
        k.calc = "الاستحقاق قبل النهاردة، والحالة مش مقفولة.";
        k.source = "تاريخ الاستحقاق اللي بيتحط من شاشة الملاحظات.";
        k.period = "النهاردة.";
        r.kpis.add(k);

        k = new Kpi();
        k.key = "repeats";
        k.title = "ملاحظات متكررة";
        k.value = r.sessionsClosed < 2 ? "—" : Ui.ar(r.repeats.size());
        k.note = r.sessionsClosed < 2
                ? "محتاج جولتين مقفولتين على الأقل عشان التكرار يبان."
                : "أعلى بند اتكرر في " + Ui.ar(r.repeats.isEmpty() ? 0 : r.repeats.get(0).sessions) + " جولات";
        k.def = "بند اتسجلت عليه ملاحظة في أكتر من جولة مقفولة.";
        k.calc = "عدد الجولات اللي فيها ملاحظة على نفس البند، أكبر من ١.";
        k.source = "ملاحظات الجولات المقفولة.";
        k.period = "كل الجولات المقفولة.";
        r.kpis.add(k);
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
        if ("Critical".equals(k)) r.openCrit++;
        else if ("Major".equals(k)) r.openMaj++;
        else if ("Minor".equals(k)) r.openMin++;
        else r.openObs++;
    }
'''

i = s.rindex('\n}')
s = s[:i] + methods + s[i:]
io.open(p, 'w', encoding='utf-8').write(s)
print('command: kpis added')
