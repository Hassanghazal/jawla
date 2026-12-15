import io, re

p = '/home/sandbox/work/proj/src-jawla/com/hassan/jawla/Command.java'
s = io.open(p, encoding='utf-8').read()

# ---------------------------------------------------------------- 1. the KPI type and the result fields
s = s.replace('''    public static class Result {''',
'''    /**
     * One KPI on the dashboard. The four fields below are not decoration: a number without its
     * definition, its calculation, the data it came from and the period it covers is a number he
     * cannot defend in an audit, so the screen prints all four beside it.
     */
    public static class Kpi {
        public String key = "", title = "", value = "", note = "";
        public String def = "", calc = "", source = "", period = "";
        /** True when the value is a share rather than a count. */
        public boolean percent;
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
        public int checked, finds;
    }

    public static class Result {''')

s = s.replace('''        public int sessionsClosed;''',
'''        public int sessionsClosed;
        /** Closed sessions plus the running one: an inspection is a session. */
        public int sessionsTotal, sessionsDone, sessionsDraft;
        /** Findings by severity, open ones only, and the ones closed. */
        public int openFinds, openCrit, openMaj, openMin, openObs, closedFinds;
        public ArrayList<AreaPerf> perf = new ArrayList<AreaPerf>();
        public ArrayList<Activity> activity = new ArrayList<Activity>();
        /** Every KPI the dashboard shows, each with its definition, calculation, source and period. */
        public ArrayList<Kpi> kpis = new ArrayList<Kpi>();''')

io.open(p, 'w', encoding='utf-8').write(s)
print('command: types added')
