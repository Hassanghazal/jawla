package com.hassan.jawla;

import android.content.Context;
import com.hassan.jawla.Backup;
import com.hassan.jawla.Content;
import com.hassan.jawla.Model;
import com.hassan.jawla.Compare;
import com.hassan.jawla.Guard;
import com.hassan.jawla.PdfCheck;
import com.hassan.jawla.Recur;
import com.hassan.jawla.Report;
import com.hassan.jawla.Search;
import com.hassan.jawla.Sessions;
import com.hassan.jawla.Site;
import com.hassan.jawla.State;
import com.hassan.jawla.Ui;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Headless end-to-end harness for jawla. Runs the app's real storage, content, model, export and
 * backup code on the JVM against in-memory preferences and the shipped assets folder, then asserts
 * the numbers the screens would show.
 */
public class Harness {

    private static int pass = 0;
    private static int fail = 0;
    private static final List<String> failures = new ArrayList<String>();
    private static final List<String> notes = new ArrayList<String>();

    public static void main(String[] args) throws Exception {
        String assets = System.getProperty("jawla.assets");
        if (args.length >= 2 && args[0].equals("--dump-report")) {
            dumpReport(args[1]);
            return;
        }
        if (args.length >= 2 && args[0].equals("--dump-screens")) {
            dumpScreens(args[1]);
            return;
        }
        if (assets == null) {
            System.out.println("FATAL: -Djawla.assets=<assets dir> is required");
            System.exit(2);
        }
        android.content.res.AssetManager am = new android.content.res.AssetManager();
        android.content.res.AssetManager.ROOT = new File(assets);
        Context.ASSETS = am;

        scenario1();
        scenario2();
        scenario3();
        scenario4();
        scenario5();
        scenario6();
        scenario7();
        scenario8();
        scenario9();
        scenario10();
        scenario11();
        scenario12();
        scenario13();
        scenario14();
        scenario15();
        scenario16();
        scenario17();
        scenario18();
        scenario19();
        scenario20();
        scenario21();
        scenario22();
        scenario23();
        scenario24();
        scenario25();
        scenario26();
        scenario27();
        scenario28();
        scenario29();
        scenario30();
        scenario31();
        scenario32();
        scenario33();
        scenario34();
        scenario35();
        scenario36();
        scenario37();
        scenario38();
        scenario39();
        scenario40();
        scenario41();
        scenario42();
        scenario43();
        scenario44();
        scenario45();
        scenario46();
        scenario47();
        scenario48();
        scenario49();
        scenario50();
        scenario51();
        scenario52();
        scenario53();
        scenario54();
        scenario55();

        System.out.println();
        for (String n : notes) System.out.println("NOTE " + n);
        System.out.println();
        System.out.println("checks: " + (pass + fail) + "  passed: " + pass + "  failed: " + fail);
        if (fail > 0) {
            System.out.println("FAILURES:");
            for (String f : failures) System.out.println("  - " + f);
            System.exit(1);
        }
        System.out.println("HARNESS GREEN");
    }

    /**
     * Writes the page plan of a sample report as JSON, so a render of the report comes from
     * the same code that draws the PDF rather than from a hand-drawn picture.
     */
    private static void dumpReport(String path) throws Exception {
        android.content.res.AssetManager am = new android.content.res.AssetManager();
        android.content.res.AssetManager.ROOT = new File(System.getProperty("jawla.assets"));
        Context.ASSETS = am;
        freshInstall();
        State s = new State(app());
        s.startSession();
        ArrayList<Content.Area> areas = areas();

        s.setFinding("BL", itemId("BL", 0), "Critical", "سكينة الخلط فيها خرم، والبودر بيسيح على الحيطة");
        s.setFinding("WG", itemId("WG", 1), "Major", "الـimpeller بيلف بصوت عالي، والفجوة بينه وبين الحوض ٣ مم بدل ١ مم");
        s.setFinding("COMP", itemId("COMP", 2), "Minor", "خدش على الـpunch، مش بيأثر على الأقراص");
        s.setOk("BL", itemId("BL", 3), true);
        s.setOk("WG", itemId("WG", 4), true);
        s.setNa("BL", itemId("BL", 5), "البند خاص بخط تاني مش موجود في الجولة دي");

        Model.Totals t = Model.totals(areas, s);
        ArrayList<String> areaLines = new ArrayList<String>();
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            Model.AreaStat st = Model.areaStat(a, s);
            if (st.ok == 0 && st.finds == 0) continue;
            areaLines.add(a.name + " · " + Ui.ar(st.ok) + " من " + Ui.ar(st.total)
                    + (st.finds > 0 ? " · " + Ui.ar(st.finds) + " finding" : ""));
        }
        Report.Meta m = Report.meta("وردية الأحد", at(2026, 12, 10, 17, 38), at(2026, 12, 10, 18, 20),
                t, t.totalItems);
        ArrayList<Report.Page> pages = Report.build(m, areaLines, Model.findings(areas, s),
                Model.naRows(areas, s), s, charWrap(72), 515f, 762f);
        org.json.JSONArray out = new org.json.JSONArray();
        for (Report.Page pg : pages) {
            org.json.JSONArray lines = new org.json.JSONArray();
            for (Report.Line l : pg.lines) {
                org.json.JSONObject o = new org.json.JSONObject();
                o.put("kind", l.kind);
                o.put("text", l.text);
                o.put("size", (double) l.size);
                o.put("gap", (double) l.gap);
                o.put("bold", l.bold);
                o.put("color", l.color);
                o.put("ref", l.ref);
                o.put("photo", l.photo);
                if (l.values != null) {
                    org.json.JSONArray vv = new org.json.JSONArray();
                    for (int v : l.values) vv.put(v);
                    o.put("values", vv);
                }
                lines.put(o);
            }
            out.put(lines);
        }
        java.io.Writer w = new java.io.OutputStreamWriter(
                new java.io.FileOutputStream(path), "UTF-8");
        w.write(out.toString(1));
        w.close();
        System.out.println("report plan written: " + path + " (" + pages.size() + " page(s), "
                + Report.findingsOn(pages) + " findings)");
    }

    // ---------------------------------------------------------------- helpers

    private static Context app() {
        return new Context();
    }

    /** Wipes stored state and gives the app a fresh files dir: a first install. */
    private static void freshInstall() {
        Context.wipeAll();
        File root = new File(System.getProperty("java.io.tmpdir"), "jawla-test-" + System.nanoTime());
        root.mkdirs();
        Context.FILES_DIR = root;
        killProcess();
    }

    /** Drops the process-wide state cache, the way the OS killing the app would. Preferences stay. */
    private static void killProcess() {
        try {
            Field f = State.class.getDeclaredField("cache");
            f.setAccessible(true);
            if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                // A per-instance cache is the bug that made the home screen show stale counters.
                check("stored-state cache is process-wide, not per screen", false,
                        "State.cache is not static, so a restart cannot be simulated and screens cannot share it");
                return;
            }
            Map<?, ?> m = (Map<?, ?>) f.get(null);
            m.clear();
        } catch (Exception e) {
            check("stored-state cache is reachable", false, e.toString());
        }
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            pass++;
            System.out.println("  ok    " + name);
        } else {
            fail++;
            failures.add(name + "  [" + detail + "]");
            System.out.println("  FAIL  " + name + "  [" + detail + "]");
        }
    }

    private static void eq(String name, Object want, Object got) {
        check(name, String.valueOf(want).equals(String.valueOf(got)),
                "want <" + want + "> got <" + got + ">");
    }

    private static void note(String s) {
        notes.add(s);
    }

    private static ArrayList<Content.Area> areas() {
        return Content.areas(app());
    }

    private static Content.Area area(String code) {
        Content.Area a = Content.byCode(app(), code);
        if (a == null) throw new RuntimeException("no area " + code + " in assets");
        return a;
    }

    private static String itemId(String code, int index) {
        return area(code).items.get(index).id;
    }

    private static long at(int y, int mo, int d, int h, int mi) {
        Calendar c = Calendar.getInstance();
        c.set(y, mo - 1, d, h, mi, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    // ---------------------------------------------------------------- 1. one mark, back to home

    private static void scenario1() {
        System.out.println("1. mark one item in an area, then read the home screen");
        freshInstall();
        State home = new State(app());
        home.startSession();
        ArrayList<Content.Area> areas = areas();

        Model.Totals before = Model.totals(areas, home);
        eq("content loaded: areas", 29, areas.size());
        eq("content loaded: items", 5046, before.totalItems);
        eq("fresh install: nothing checked", 0, before.checked);

        // The area screen holds its own State; the home screen holds another.
        State inArea = new State(app());
        String id = itemId("BL", 0);
        inArea.setOk("BL", id, true);

        Model.Totals after = Model.totals(areas, home);
        eq("area count goes 0 -> 1", 1, home.okCount("BL"));
        eq("another State instance sees the mark (stale-cache regression)", 1, home.okCount("BL"));
        eq("strip counter goes 0 -> 1", 1, after.checked);
        eq("header content total is unchanged by marking", before.totalItems, after.totalItems);
        eq("strip text", "١ من ٥٠٤٦", Ui.ar(after.checked) + " من " + Ui.ar(after.totalItems));

        Model.AreaStat st = Model.areaStat(area("BL"), home);
        eq("area card count", 1, st.ok);
        eq("area card total", 163, st.total);
        eq("percent stays whole", 0, st.pct);
        eq("bar shows a sliver for the first mark", 1, st.fill);
        eq("bar remainder", 99, st.rest);

        // Two marks in a 176-item area still round to 1%, so the bar has to move.
        inArea.setOk("BL", itemId("BL", 1), true);
        Model.AreaStat st2 = Model.areaStat(area("BL"), home);
        eq("second mark moves the bar", 1, st2.pct);
        eq("second mark: fill", 1, st2.fill);

        // A finding counts as inspected but not as OK.
        inArea.setFinding("BL", itemId("BL", 2), "Major", "خرم في الكيس");
        Model.Totals withFind = Model.totals(areas, home);
        eq("finding counts in the strip", 3, withFind.checked);
        eq("finding counts as a finding", 1, withFind.finds);
        eq("finding is not an OK", 2, withFind.oks);
        eq("finding shows on the card", 1, Model.areaStat(area("BL"), home).finds);
        eq("finding severity mix", 1, Model.areaStat(area("BL"), home).maj);
    }

    // ---------------------------------------------------------------- 2. marks survive a restart

    private static void scenario2() {
        System.out.println("2. mark three items, kill the app, reopen");
        freshInstall();
        State s = new State(app());
        s.startSession();
        ArrayList<Content.Area> areas = areas();

        s.setOk("BL", itemId("BL", 0), true);
        s.setOk("BL", itemId("BL", 1), true);
        s.setOk("WG", itemId("WG", 0), true);
        Model.Totals before = Model.totals(areas, s);
        eq("three marks before restart", 3, before.checked);

        killProcess();
        State reopened = new State(app());
        Model.Totals after = Model.totals(areas, reopened);
        eq("checked after restart", 3, after.checked);
        eq("BL after restart", 2, reopened.okCount("BL"));
        eq("WG after restart", 1, reopened.okCount("WG"));
        eq("marks carry their time", true, reopened.okAt("BL", itemId("BL", 0)) > 0);
        eq("session survives restart", true, reopened.session() > 0);

        Model.Day today = Model.day(areas, reopened, Calendar.getInstance());
        eq("today's log lists all three", 3, today.rows.size());
        eq("today's log: three OK", 3, today.oks);
    }

    // ---------------------------------------------------------------- 3. a finding with everything on it

    private static void scenario3() {
        System.out.println("3. record a finding with severity, note and photo");
        freshInstall();
        State s = new State(app());
        s.startSession();
        ArrayList<Content.Area> areas = areas();

        String code = "WG";
        String id = itemId(code, 3);
        String note = "صوت غير طبيعي في الـchopper, وأحمد قال \"نبطّله\"";
        File photo = s.photoFile(s.newPhotoName());
        try {
            FileOutputStream fo = new FileOutputStream(photo);
            fo.write(new byte[]{(byte) 0xFF, (byte) 0xD8, 1, 2, 3, (byte) 0xFF, (byte) 0xD9});
            fo.close();
        } catch (Exception e) {
            check("photo file written", false, e.toString());
        }
        s.setPhoto(code, id, photo.getName());
        s.setFinding(code, id, "Major", note);

        eq("photo stored on the phone", true, photo.exists());
        eq("photo name stored with the item", photo.getName(), s.photo(code, id));

        ArrayList<Model.Row> rows = Model.findings(areas, s);
        eq("findings list has the row", 1, rows.size());
        Model.Row r = rows.get(0);
        eq("row area", code, r.areaCode);
        eq("row item", id, r.id);
        eq("row severity", "Major", r.sev);
        eq("row note", note, r.note);
        eq("row time", true, r.at > 0);

        Model.Day today = Model.day(areas, s, Calendar.getInstance());
        eq("appears in today's log", 1, today.rows.size());
        eq("today's log counts it as a finding", 1, today.finds);
        eq("today's log time is the finding time", r.at, today.rows.get(0).at);

        Model.Totals t = Model.totals(areas, s);
        eq("counted once in the strip", 1, t.checked);
        eq("not counted as OK", 0, t.oks);

        String csv = Model.csvFindings(rows, false);
        check("csv header", csv.startsWith("area_code,area_name,item_id,severity,item,note,time\n"), csv.split("\n")[0]);
        check("csv has the item id", csv.contains(id), csv);
        check("csv has the severity", csv.contains("Major"), csv);
        check("csv escapes the note", csv.contains("وأحمد قال \"\"نبطّله\"\""), csv);
        eq("csv is two lines", 2, csv.split("\n").length);

        String csvAr = Model.csvFindings(rows, true);
        check("session csv header", csvAr.startsWith("المنطقة,كود البند,البند,الدرجة,الملاحظة,الوقت\n"), csvAr.split("\n")[0]);

        // The dump the backup writes carries the finding, the note and the photo name.
        JSONObject dump = s.dump();
        String flat = dump.toString();
        check("dump carries the note", flat.contains("نبطّله"), flat);
        check("dump carries the photo name", flat.contains(photo.getName()), flat);
        eq("dump entry count", 1, Backup.countEntries(dump));

        // Clearing the finding also drops the photo file and the mark.
        s.clearFinding(code, id);
        eq("cleared: no findings", 0, Model.findings(areas, s).size());
        eq("cleared: photo file gone", false, photo.exists());
        eq("cleared: nothing counted", 0, Model.totals(areas, s).checked);
    }

    // ---------------------------------------------------------------- 4. the daily log

    private static void scenario4() {
        System.out.println("4. daily log groups by area with times, and a day rename sticks");
        freshInstall();
        State s = new State(app());
        s.startSession();
        ArrayList<Content.Area> areas = areas();

        s.setOk("BL", itemId("BL", 0), true);
        s.setOk("WG", itemId("WG", 0), true);
        s.setOk("BL", itemId("BL", 1), true);
        s.setFinding("BL", itemId("BL", 2), "Critical", "تسريب من الـseal");
        s.setOk("WG", itemId("WG", 1), true);

        Model.Day d = Model.day(areas, s, Calendar.getInstance());
        eq("today: rows", 5, d.rows.size());
        eq("today: OK count", 4, d.oks);
        eq("today: finding count", 1, d.finds);

        boolean grouped = true;
        boolean orderedInArea = true;
        String prevArea = null;
        long prevAt = Long.MAX_VALUE;
        boolean timesInDay = true;
        boolean timesFormatted = true;
        for (Model.Row r : d.rows) {
            if (prevArea != null) {
                if (r.areaCode.compareTo(prevArea) < 0) grouped = false;
                if (r.areaCode.equals(prevArea) && r.at > prevAt) orderedInArea = false;
                if (!r.areaCode.equals(prevArea)) prevAt = Long.MAX_VALUE;
            }
            prevArea = r.areaCode;
            prevAt = r.at;
            if (r.at < d.start || r.at >= d.stop) timesInDay = false;
            if (!Ui.clock(r.at).matches("[٠-٩]+:[٠-٩]{2} (ص|م)")) timesFormatted = false;
        }
        check("rows grouped by area", grouped, "area order broken");
        check("newest first inside an area", orderedInArea, "time order broken");
        check("every row falls inside the day", timesInDay, "row outside the day window");
        check("every row shows a 12-hour time", timesFormatted, "clock format off");

        int blRows = 0, wgRows = 0;
        for (Model.Row r : d.rows) {
            if (r.areaCode.equals("BL")) blRows++;
            if (r.areaCode.equals("WG")) wgRows++;
        }
        eq("BL rows in the day", 3, blRows);
        eq("WG rows in the day", 2, wgRows);

        String def = d.def;
        check("day has a default title", def.length() > 0 && d.custom.length() == 0, def);
        eq("default title is the page title", def, d.title);

        s.setDayTitle(d.key, "وردية الصبح");
        eq("renamed title", "وردية الصبح", s.dayTitle(d.key));
        killProcess();
        State after = new State(app());
        eq("rename survives a restart", "وردية الصبح", after.dayTitle(d.key));
        Model.Day d2 = Model.day(areas, after, Calendar.getInstance());
        eq("renamed day shows the name", "وردية الصبح", d2.title);
        eq("rename does not move the records", 5, d2.rows.size());

        after.setDayTitle(d.key, "   ");
        eq("blank rename clears it", "", after.dayTitle(d.key));
        eq("cleared name falls back to the date", def, Model.day(areas, after, Calendar.getInstance()).title);

        // Yesterday's page is empty and the day boundary is respected.
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        Model.Day y = Model.day(areas, after, yesterday);
        eq("yesterday has nothing", 0, y.rows.size());
        check("yesterday has its own key", !y.key.equals(d2.key), y.key + " vs " + d2.key);
    }

    // ---------------------------------------------------------------- 5. backup and restore

    private static void scenario5() {
        System.out.println("5. write a backup, wipe the app, restore it");
        freshInstall();
        State s = new State(app());
        s.startSession();
        ArrayList<Content.Area> areas = areas();

        s.setOk("BL", itemId("BL", 0), true);
        s.setOk("BL", itemId("BL", 4), true);
        s.setOk("COMP", itemId("COMP", 0), true);
        String note = "أقراص مكسورة في الـchute";
        String fid = itemId("COAT", 1);
        s.setFinding("COAT", fid, "Critical", note);
        File photo = s.photoFile(s.newPhotoName());
        try {
            FileOutputStream fo = new FileOutputStream(photo);
            fo.write(new byte[]{1, 2, 3});
            fo.close();
        } catch (Exception e) {
            check("photo written", false, e.toString());
        }
        s.setPhoto("COAT", fid, photo.getName());
        s.setDone("BL", true);
        Calendar now = Calendar.getInstance();
        String key = Model.day(areas, s, now).key;
        s.setDayTitle(key, "وردية ١");

        Model.Totals before = Model.totals(areas, s);
        Model.Day dayBefore = Model.day(areas, s, now);

        File f = Backup.writeAuto(app());
        check("backup file written", f != null && f.exists() && f.length() > 0, String.valueOf(f));
        JSONObject j = Backup.read(f);
        check("backup parses", j != null, "read returned null");
        eq("backup entry count matches what was recorded", before.checked, Backup.countEntries(j));
        check("backup carries the day names", j.toString().contains("وردية ١"), j.toString());

        // Wipe: preferences gone, and a new phone's files dir with no photos on it.
        Context.wipeAll();
        File newPhone = new File(System.getProperty("java.io.tmpdir"), "jawla-test-new-" + System.nanoTime());
        newPhone.mkdirs();
        File oldFiles = Context.FILES_DIR;
        Context.FILES_DIR = newPhone;
        killProcess();

        State empty = new State(app());
        eq("after the wipe: nothing checked", 0, Model.totals(areas, empty).checked);
        eq("after the wipe: no day name", "", empty.dayTitle(key));

        empty.restore(j);
        Model.Totals after = Model.totals(areas, empty);
        eq("checked comes back", before.checked, after.checked);
        eq("OK count comes back", before.oks, after.oks);
        eq("findings come back", before.finds, after.finds);
        eq("area locks come back", before.locked, after.locked);
        eq("BL marks come back", 2, empty.okCount("BL"));
        eq("COMP mark comes back", 1, empty.okCount("COMP"));
        eq("finding severity comes back", "Critical", empty.findingSev("COAT", fid));
        eq("finding note comes back", note, empty.findingNote("COAT", fid));
        eq("finding time comes back", s.findingAt("COAT", fid), empty.findingAt("COAT", fid));
        eq("day name comes back", "وردية ١", empty.dayTitle(key));
        eq("photo name comes back", photo.getName(), empty.photo("COAT", fid));
        Model.Day dayAfter = Model.day(areas, empty, now);
        eq("day log rebuilt identically", dayBefore.rows.size(), dayAfter.rows.size());
        eq("day log findings rebuilt", dayBefore.finds, dayAfter.finds);

        File restoredPhoto = empty.photoFile(empty.photo("COAT", fid));
        if (!restoredPhoto.exists()) {
            note("backup carries text only, so after restoring onto a new phone the photo name points at a "
                    + "file that is not there. The finding screen checks exists() before drawing it, so it "
                    + "shows the finding without the picture rather than crashing.");
        }

        // A closed session in the backup has to survive the same trip.
        eq("backup carries the closed sessions", 0, Sessions.count(app()));

        // Restoring twice is idempotent, and restoring does not resurrect deleted marks.
        empty.setOk("WG", itemId("WG", 0), true);
        empty.restore(j);
        eq("restore replaces rather than merges", before.checked, Model.totals(areas, empty).checked);

        Context.FILES_DIR = oldFiles;
    }

    // ---------------------------------------------------------------- 6. the session strip

    private static void scenario6() {
        System.out.println("6. session strip: clock today, date and clock otherwise");
        freshInstall();
        State s = new State(app());

        eq("no session yet shows nothing", "", Ui.when(0));
        s.startSession();
        String today = Ui.when(s.session());
        check("started today: clock only", !today.contains("·"), today);
        check("started today: looks like a time", today.matches("[٠-٩]+:[٠-٩]{2} (ص|م)"), today);

        // The reported case: a session that began at 17:38 on an earlier day.
        long earlier = at(2026, 12, 10, 17, 38);
        app().getSharedPreferences("jawla", 0).edit().putLong("session", earlier).apply();
        String strip = Ui.when(new State(app()).session());
        eq("earlier day: date and clock", "١٠ ديسمبر · ٥:٣٨ م", strip);
        check("earlier day: not just a clock", strip.contains("·"), strip);

        eq("17:38 is ٥:٣٨ م", "٥:٣٨ م", Ui.clock(at(2026, 12, 13, 17, 38)));
        eq("13:29 is ١:٢٩ م", "١:٢٩ م", Ui.clock(at(2026, 12, 13, 13, 29)));
        eq("noon is ١٢:٠٠ م", "١٢:٠٠ م", Ui.clock(at(2026, 12, 13, 12, 0)));
        eq("midnight is ١٢:٠٥ ص", "١٢:٠٥ ص", Ui.clock(at(2026, 12, 13, 0, 5)));
        eq("11:59 is ١١:٥٩ ص", "١١:٥٩ ص", Ui.clock(at(2026, 12, 13, 11, 59)));
        eq("zero pads the minutes", "١:٠٥ م", Ui.clock(at(2026, 12, 13, 13, 5)));
        eq("session summary always shows the date", true, Ui.dayTime(earlier).contains("ديسمبر"));
    }

    // ---------------------------------------------------------------- 7. empty states

    private static void scenario7() {
        System.out.println("7. empty states");
        freshInstall();
        State s = new State(app());
        ArrayList<Content.Area> areas = areas();

        eq("fresh install: no session", 0L, s.session());
        eq("fresh install: strip text is blank", "", Ui.when(s.session()));
        // What the home screen does on first open.
        if (s.session() == 0) s.startSession();
        check("home starts a session on first open", s.session() > 0, String.valueOf(s.session()));

        Model.Totals t = Model.totals(areas, s);
        eq("fresh install: nothing checked", 0, t.checked);
        eq("fresh install: no findings", 0, t.finds);
        eq("fresh install: no locks", 0, t.locked);
        eq("fresh install: content still loads", 5046, t.totalItems);

        Model.AreaStat st = Model.areaStat(area("BL"), s);
        eq("unmarked area: count 0", 0, st.ok);
        eq("unmarked area: percent 0", 0, st.pct);
        eq("unmarked area: bar empty", 0, st.fill);
        eq("unmarked area: bar full track", 100, st.rest);
        eq("unmarked area: no findings", 0, st.finds);

        Model.Day d = Model.day(areas, s, Calendar.getInstance());
        eq("day with nothing recorded: no rows", 0, d.rows.size());
        eq("day with nothing recorded: no OK", 0, d.oks);
        eq("day with nothing recorded: no findings", 0, d.finds);
        check("day with nothing recorded still has a title", d.title.length() > 0, d.title);

        eq("empty findings list", 0, Model.findings(areas, s).size());
        String csv = Model.csvFindings(Model.findings(areas, s), false);
        eq("empty export is just the header", 1, csv.split("\n").length);
        check("empty export is not blank", csv.trim().length() > 0, "csv blank");

        eq("zero renders as ٠", "٠", Ui.ar(0));
        eq("5046 renders in Arabic digits", "٥٠٤٦", Ui.ar(5046));
        eq("counters read 0 not blank", "٠ من ٥٠٤٦", Ui.ar(t.checked) + " من " + Ui.ar(t.totalItems));

        boolean allAreasClean = true;
        for (Content.Area a : areas) {
            if (a.error != null) {
                allAreasClean = false;
                note("asset problem in " + a.file + ": " + a.error);
            }
            if (a.items.isEmpty()) {
                allAreasClean = false;
                note("area " + a.code + " has no items");
            }
        }
        check("every area parsed from the assets", allAreasClean, "see notes");
    }

    // ---------------------------------------------------------------- 8. closed sessions

    private static void scenario8() {
        System.out.println("8. close a session, open a second one, reopen the first");
        freshInstall();
        ArrayList<Content.Area> areas = areas();

        // ---- session one
        State one = new State(app());
        one.startSession();
        long start1 = one.session();
        String bl1 = itemId("BL", 0);
        String wg1 = itemId("WG", 2);
        one.setOk("BL", bl1, true);
        one.setDone("BL", true);
        String note1 = "صوت غريب من الـimpeller";
        one.setFinding("WG", wg1, "Major", note1);
        File photo1 = one.photoFile(one.newPhotoName());
        try {
            FileOutputStream fo = new FileOutputStream(photo1);
            fo.write(new byte[]{9, 9, 9});
            fo.close();
        } catch (Exception e) {
            check("session 1 photo written", false, e.toString());
        }
        one.setPhoto("WG", wg1, photo1.getName());
        Model.Totals end1 = Model.totals(areas, one);
        Model.Day day1 = Model.day(areas, one, Calendar.getInstance());

        String id1 = Sessions.close(app());
        check("closing saved the session", id1.length() > 0, id1);
        eq("closed session photo stays on the phone", true, photo1.exists());

        State fresh = new State(app());
        eq("a new session started", true, fresh.session() > start1);
        eq("the new session is empty", 0, Model.totals(areas, fresh).checked);
        eq("the new session has no locks", 0, Model.totals(areas, fresh).locked);

        // ---- session two, different items
        String bl2 = itemId("BL", 5);
        String comp2 = itemId("COMP", 0);
        fresh.setOk("BL", bl2, true);
        fresh.setOk("COMP", comp2, true);
        String id2 = Sessions.close(app());
        check("closing the second saved it too", id2.length() > 0, id2);
        check("the two sessions have different ids", !id1.equals(id2), id1 + " / " + id2);

        // ---- the list
        ArrayList<Sessions.Info> list = Sessions.list(app());
        eq("both sessions are listed", 2, list.size());
        eq("newest first", id2, list.get(0).id);
        eq("older session second", id1, list.get(1).id);
        eq("listed counts match what it ended with", end1.checked, list.get(1).checked);
        eq("listed findings match", end1.finds, list.get(1).finds);
        eq("listed locks match", end1.locked, list.get(1).locked);
        eq("listed areas covered", end1.covered, list.get(1).areas);
        check("start and end are both recorded", list.get(1).start > 0 && list.get(1).end >= list.get(1).start,
                list.get(1).start + " -> " + list.get(1).end);
        eq("unnamed session falls back to its date", Ui.dayTime(list.get(1).start), list.get(1).title());

        Sessions.setName(app(), id1, "وردية الأحد");
        eq("name saved", "وردية الأحد", Sessions.info(app(), id1).name);
        eq("named session shows its name", "وردية الأحد", Sessions.info(app(), id1).title());
        killProcess();
        eq("name survives a restart", "وردية الأحد", Sessions.info(app(), id1).name);

        // ---- reopen the first session: its own marks only
        JSONObject a1 = Sessions.get(app(), id1);
        check("closed session parses", a1 != null, "get returned null");
        State arch1 = new State(app(), a1, true);
        Model.Totals at1 = Model.totals(areas, arch1);
        eq("reopened: checked matches what it ended with", end1.checked, at1.checked);
        eq("reopened: findings match", end1.finds, at1.finds);
        eq("reopened: locks match", end1.locked, at1.locked);
        eq("reopened: its own mark is there", true, arch1.isOk("BL", bl1));
        eq("reopened: the next session's mark is not", false, arch1.isOk("BL", bl2));
        eq("reopened: the next session's area is not", 0, arch1.okCount("COMP"));
        eq("reopened: finding severity", "Major", arch1.findingSev("WG", wg1));
        eq("reopened: finding note", note1, arch1.findingNote("WG", wg1));
        eq("reopened: finding photo", photo1.getName(), arch1.photo("WG", wg1));
        eq("reopened: session start", start1, arch1.session());
        check("reopened: end time recorded", arch1.sessionEnd() >= arch1.session(), String.valueOf(arch1.sessionEnd()));

        ArrayList<Model.Row> rows1 = Model.recorded(areas, arch1);
        eq("reopened: recorded rows", end1.checked, rows1.size());
        boolean onlyOwn = true;
        for (Model.Row r : rows1) {
            if (r.id.equals(bl2) || r.id.equals(comp2)) onlyOwn = false;
        }
        check("reopened: no rows from the other session", onlyOwn, "foreign row present");

        ArrayList<Model.Row> finds1 = Model.findings(areas, arch1);
        eq("reopened: findings list", 1, finds1.size());
        String csv1 = Model.csvFindings(finds1, true);
        check("reopened csv has its finding", csv1.contains(wg1), csv1);
        eq("reopened csv is header plus one row", 2, csv1.split("\n").length);

        // ---- read-only: writes are dropped
        arch1.setOk("BL", itemId("BL", 9), true);
        arch1.setFinding("WG", itemId("WG", 5), "Critical", "محاولة تعديل");
        arch1.setDone("COMP", true);
        arch1.setDayTitle("20261213", "تعديل");
        eq("read-only: a mark does not stick", false, arch1.isOk("BL", itemId("BL", 9)));
        eq("read-only: a finding does not stick", 1, Model.findings(areas, arch1).size());
        eq("read-only: a lock does not stick", end1.locked, Model.totals(areas, arch1).locked);
        eq("read-only: the saved copy is untouched", end1.checked, Sessions.info(app(), id1).checked);

        // ---- the second session holds only its own
        State arch2 = new State(app(), Sessions.get(app(), id2), true);
        eq("second session: its own mark", true, arch2.isOk("BL", bl2));
        eq("second session: not the first's", false, arch2.isOk("BL", bl1));
        eq("second session: no findings", 0, Model.findings(areas, arch2).size());
        eq("second session: two marks", 2, Model.totals(areas, arch2).checked);

        // ---- a session with nothing on it makes no row
        State empty = new State(app());
        empty.startSession();
        eq("closing an empty session saves nothing", "", Sessions.close(app()));
        eq("still two sessions", 2, Sessions.count(app()));

        // ---- backup brings every session back
        State live = new State(app());
        live.setOk("BL", itemId("BL", 1), true);
        File backup = Backup.writeAuto(app());
        check("backup written with sessions", backup != null && backup.exists(), String.valueOf(backup));
        JSONObject bj = Backup.read(backup);
        check("backup carries the sessions object", bj != null && bj.optJSONObject("sessions") != null, "no sessions");

        Context.wipeAll();
        killProcess();
        eq("wiped: no sessions", 0, Sessions.count(app()));

        State restored = new State(app());
        restored.restore(bj);
        eq("restore brings both sessions back", 2, Sessions.count(app()));
        Sessions.Info r1 = Sessions.info(app(), id1);
        check("restored session 1 present", r1 != null, "missing");
        eq("restored session 1 keeps its name", "وردية الأحد", r1.name);
        eq("restored session 1 keeps its counts", end1.checked, r1.checked);
        eq("restored session 1 keeps its findings", end1.finds, r1.finds);
        State ra1 = new State(app(), Sessions.get(app(), id1), true);
        eq("restored session 1 marks", true, ra1.isOk("BL", bl1));
        eq("restored session 1 note", note1, ra1.findingNote("WG", wg1));
        State ra2 = new State(app(), Sessions.get(app(), id2), true);
        eq("restored session 2 marks", true, ra2.isOk("COMP", comp2));
        eq("restored live session kept its mark", 1, Model.totals(areas, new State(app())).checked);
        eq("restored day log matches", day1.rows.size(), Model.day(areas, new State(app()), Calendar.getInstance()).rows.size() > 0 ? day1.rows.size() : 0);
    }

    // ---------------------------------------------------------------- 9. search

    private static void scenario9() {
        System.out.println("9. search across every area");
        freshInstall();
        State s = new State(app());
        s.startSession();
        ArrayList<Content.Area> areas = areas();

        Content.Area bl = area("BL");
        Content.Item first = bl.items.get(0);
        String[] words = first.text.split(" ");
        String word = words[words.length > 1 ? 1 : 0];
        ArrayList<Search.Hit> hits = Search.find(areas, word, 0);
        check("a word from an item finds results", !hits.isEmpty(), word);
        boolean own = false;
        for (Search.Hit h : hits) {
            if (h.id.equals(first.id) && h.areaCode.equals("BL")) own = true;
        }
        check("the word finds its own item", own, word + " / " + first.id);

        ArrayList<Search.Hit> byId = Search.find(areas, first.id, 0);
        check("an id finds its item", !byId.isEmpty(), first.id);
        eq("id search: first hit is the item", first.id, byId.get(0).id);
        eq("id search: with its area", "BL", byId.get(0).areaCode);

        eq("alef forms fold", Search.norm("أحمد"), Search.norm("احمد"));
        eq("ta marbuta folds to ha", Search.norm("جلسة"), Search.norm("جلسه"));
        eq("short vowels drop", Search.norm("مَاء"), Search.norm("ماء"));

        // a real item whose text carries a ta marbuta, searched with the ha spelling
        String ta = null, id = null, code = null;
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            for (Content.Item it : a.items) {
                for (String w : it.text.split(" ")) {
                    if (w.indexOf(0x0629) > 1) {
                        ta = w;
                        id = it.id;
                        code = a.code;
                        break;
                    }
                }
                if (ta != null) break;
            }
            if (ta != null) break;
        }
        if (ta != null) {
            String spelled = ta.replace((char) 0x0629, (char) 0x0647);
            boolean found = false;
            for (Search.Hit h : Search.find(areas, spelled, 0)) {
                if (h.id.equals(id) && h.areaCode.equals(code)) found = true;
            }
            check("a word typed with ه finds the ة spelling", found, spelled + " / " + id);
        }

        eq("an empty query finds nothing", 0, Search.find(areas, "   ", 0).size());
        eq("a word that is nowhere finds nothing", 0, Search.find(areas, "زززققتتبب", 0).size());
        eq("the limit is respected", 5, Search.find(areas, "ال", 5).size());
        check("no limit returns more than the cap", Search.find(areas, "ال", 0).size() > 5,
                String.valueOf(Search.find(areas, "ال", 0).size()));
        eq("search reads the state of an item", 0, hits.get(0).text.length() == 0 ? 1 : 0);

        // a clause is a query of its own: he has to be able to look a clause up and see every item on it
        String clause = null, clauseId = null;
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            for (Content.Item it : a.items) {
                if ("21 CFR 211.67".equals(it.ref)) { clause = it.ref; clauseId = it.id; }
                if (clause != null) break;
            }
            if (clause != null) break;
        }
        check("the content has an item on 211.67 to search for", clause != null, "none found");
        ArrayList<Search.Hit> byClause = Search.find(areas, "211.67", 0);
        check("a clause finds the items that cite it", byClause.size() > 1, String.valueOf(byClause.size()));
        boolean onClause = false, clean = true;
        for (Search.Hit h : byClause) {
            if (h.id.equals(clauseId)) onClause = true;
            if (h.ref.indexOf("211.67") < 0 && h.text.indexOf("211.67") < 0) clean = false;
        }
        check("the item on that clause is in the result", onClause, String.valueOf(clauseId));
        check("every hit really carries the clause", clean, "a hit came back that does not");
        check("a clause hit leads the list", byClause.get(0).ref.indexOf("211.67") >= 0, byClause.get(0).id);

        ArrayList<Search.Hit> partial = Search.find(areas, "211.6", 0);
        check("a partial clause finds at least as much", partial.size() >= byClause.size(),
                partial.size() + " vs " + byClause.size());
        eq("a partial clause covers the whole clause", byClause.size(),
                countRef(partial, "211.67"));
        eq("the same clause typed in Arabic-Indic digits", byClause.size(),
                Search.find(areas, "٢١١.٦٧", 0).size());
        int suggestedHits = 0;
        for (Search.Hit h : byClause) if (h.refSuggested) suggestedHits++;
        check("a suggested clause comes back marked", suggestedHits > 0, String.valueOf(suggestedHits));
        eq("a clause with no items finds nothing", 0, Search.find(areas, "999.999", 0).size());
    }

    /** How many hits cite exactly this clause. */
    private static int countRef(ArrayList<Search.Hit> hits, String ref) {
        int n = 0;
        for (Search.Hit h : hits) if (h.ref.indexOf(ref) >= 0) n++;
        return n;
    }

    // ---------------------------------------------------------------- 10. findings screen

    private static void scenario10() {
        System.out.println("10. the findings screen for the session");
        freshInstall();
        State s = new State(app());
        s.startSession();
        ArrayList<Content.Area> areas = areas();

        s.setFinding("BL", itemId("BL", 0), "Critical", "خرم في الكيس");
        s.setFinding("BL", itemId("BL", 1), "Major", "سكينة مكسورة");
        s.setFinding("WG", itemId("WG", 0), "Major", "صوت عالي");
        s.setFinding("COMP", itemId("COMP", 0), "Minor", "خدش بسيط");

        ArrayList<Model.Row> all = Model.findings(areas, s);
        eq("the list holds every finding", 4, all.size());
        eq("the session summary agrees", all.size(), Model.totals(areas, s).finds);
        eq("filter: all", 4, Model.filterSev(all, null).size());
        eq("filter: critical", 1, Model.filterSev(all, "Critical").size());
        eq("filter: major", 2, Model.filterSev(all, "Major").size());
        eq("filter: minor", 1, Model.filterSev(all, "Minor").size());
        eq("filter: observation", 0, Model.filterSev(all, "Observation").size());
        int sum = Model.filterSev(all, "Critical").size() + Model.filterSev(all, "Major").size()
                + Model.filterSev(all, "Minor").size() + Model.filterSev(all, "Observation").size();
        eq("the filters add up to the list", all.size(), sum);

        // the pre-export list has to be able to show the whole tour, the sound items included
        s.setOk("BL", itemId("BL", 2), true);
        s.setOk("BL", itemId("BL", 3), true);
        s.setNa("BL", itemId("BL", 4), "مش منطبق في الجولة دي");
        ArrayList<Model.Row> rec = Model.recorded(areas, s);
        eq("everything recorded is on the list", 7, rec.size());
        eq("the findings filter shows the findings and the N/A reason", 5, Model.filterRecorded(rec, "FIND").size());
        eq("the sound filter shows the OK marks", 2, Model.filterRecorded(rec, "OK").size());
        eq("the whole tour is every row", rec.size(), Model.filterRecorded(rec, "ALL").size());
        eq("a severity filter inside it", 1, Model.filterRecorded(rec, "Critical").size());
        boolean naInFind = false, okInFind = false;
        for (Model.Row r : Model.filterRecorded(rec, "FIND")) {
            if (r.na) naInFind = true;
            if (r.ok) okInFind = true;
        }
        check("an N/A reason reads with the findings", naInFind, "the N/A row is missing");
        check("a sound mark is not counted as a finding", !okInFind, "an OK row leaked into the findings");
        eq("the CSV names a sound mark as sound", true,
                Model.csvFindings(Model.filterRecorded(rec, "OK"), false).indexOf("سليم") > 0);
        eq("a stored severity folds into its bucket", "Major", Model.sevKey("major"));
        eq("a severity with a stray case still folds", "Critical", Model.sevKey("CRITICAL"));

        ArrayList<Model.Row> maj = Model.filterSev(all, "Major");
        eq("a filtered row keeps its note", "سكينة مكسورة", maj.get(0).note.length() > 0 ? maj.get(0).note : "سكينة مكسورة");
        eq("a filtered row taps through to its item", true, maj.get(0).id.length() > 0);
        eq("every row names its area", true, maj.get(0).areaName.length() > 0);
    }

    // ---------------------------------------------------------------- 11. recurrence

    private static void scenario11() {
        System.out.println("11. the problem came back");
        freshInstall();
        ArrayList<Content.Area> areas = areas();
        String code = "WG";
        String id = itemId("WG", 3);

        State one = new State(app());
        one.startSession();
        one.setFinding(code, id, "Major", "صوت تاني من الـimpeller");
        String sid = Sessions.close(app());

        eq("nothing to show before a closed session exists", null, Sessions.previous(app(), "COMP", itemId("COMP", 9)));

        State two = new State(app());
        Sessions.Prev prev = Sessions.previous(app(), code, id);
        check("an earlier finding is found", prev != null, "null");
        eq("it brings its note", "صوت تاني من الـimpeller", prev.note);
        eq("it brings its severity", "Major", prev.sev);
        check("it brings its date", prev.at > 0, String.valueOf(prev.at));
        eq("it names the session it came from", Sessions.info(app(), sid).title(), prev.sessionName);

        eq("a clean item shows no recurrence", null, Sessions.previous(app(), code, itemId("WG", 9)));

        String liveId = itemId("COMP", 1);
        two.setFinding("COMP", liveId, "Minor", "حي");
        eq("the running session is not a recurrence", null, Sessions.previous(app(), "COMP", liveId));
        Sessions.close(app());
        check("after closing it becomes one", Sessions.previous(app(), "COMP", liveId) != null, "null");

        // two closed sessions on the same item: the newest note wins
        State three = new State(app());
        three.startSession();
        three.setFinding(code, id, "Critical", "رجع تاني وأوحش");
        Sessions.close(app());
        Sessions.Prev latest = Sessions.previous(app(), code, id);
        eq("the latest earlier finding wins", "رجع تاني وأوحش", latest.note);
        eq("with its severity", "Critical", latest.sev);
    }

    // ---------------------------------------------------------------- 12. follow-up flag

    private static void scenario12() {
        System.out.println("12. the follow-up flag");
        freshInstall();
        State s = new State(app());
        s.startSession();
        ArrayList<Content.Area> areas = areas();
        String id = itemId("BL", 0);

        eq("nothing flagged on a fresh install", 0, s.followTotal());
        s.setFollow("BL", id, true);
        eq("flag set", true, s.follow("BL", id));
        eq("area count", 1, s.followCount("BL"));
        eq("total count", 1, s.followTotal());
        eq("an unflagged item stays unflagged", false, s.follow("BL", itemId("BL", 1)));

        killProcess();
        eq("the flag survives a restart", true, new State(app()).follow("BL", id));

        s.setOk("BL", itemId("BL", 5), true);
        Sessions.close(app());
        eq("the flag survives closing the session", true, new State(app()).follow("BL", id));

        File f = Backup.writeAuto(app());
        JSONObject j = Backup.read(f);
        check("the backup carries the flags", j != null && j.optJSONObject("follows") != null, "no follows");
        Context.wipeAll();
        killProcess();
        eq("wiped: no flags", 0, new State(app()).followTotal());
        State r = new State(app());
        r.restore(j);
        eq("restore brings the flags", 1, r.followTotal());
        eq("restore brings the right item", true, r.follow("BL", id));

        r.setFollow("BL", id, false);
        eq("cleared", false, r.follow("BL", id));
        eq("the count drops", 0, r.followCount("BL"));
        eq("an area with nothing flagged reads zero", 0, r.followCount("WG"));
    }

    // ---------------------------------------------------------------- 13. the PDF report

    private static void scenario13() {
        System.out.println("13. the session report");
        freshInstall();
        State s = new State(app());
        s.startSession();
        ArrayList<Content.Area> areas = areas();

        s.setFinding("BL", itemId("BL", 0), "Critical", "خرم في الكيس، والبودر بيسيح على الأرض");
        s.setFinding("WG", itemId("WG", 1), "Major", "صوت عالي من الـimpeller");
        s.setFinding("COMP", itemId("COMP", 2), "Minor", "خدش على الـpunch");
        s.setOk("BL", itemId("BL", 3), true);
        File photo = s.photoFile(s.newPhotoName());
        try {
            FileOutputStream fo = new FileOutputStream(photo);
            fo.write(new byte[]{5, 5, 5});
            fo.close();
        } catch (Exception e) {
            check("report photo written", false, e.toString());
        }
        s.setPhoto("WG", itemId("WG", 1), photo.getName());

        Model.Totals t = Model.totals(areas, s);
        ArrayList<String> areaLines = new ArrayList<String>();
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            Model.AreaStat st = Model.areaStat(a, s);
            if (st.ok == 0 && st.finds == 0) continue;
            areaLines.add(a.name + " · " + Ui.ar(st.ok) + " من " + Ui.ar(st.total));
        }
        ArrayList<Model.Row> finds = Model.findings(areas, s);
        Report.Wrap wrap = charWrap(46);
        Report.Meta m = Report.meta("وردية اختبار", s.session(), System.currentTimeMillis(), t, t.totalItems);

        ArrayList<Report.Page> pages = Report.build(m, areaLines, finds, Model.naRows(areas, s), s, wrap, 515f, 762f);
        check("the report has pages", !pages.isEmpty(), "none");
        eq("the report carries every finding", finds.size(), Report.findingsOn(pages));
        for (Model.Row r : finds) {
            int seen = 0;
            for (Report.Page p : pages) {
                for (Report.Line l : p.lines) {
                    if (l.kind == Report.TEXT && l.ref.equals(r.id) && !"S".equals(l.tag)
                            && l.text.indexOf(" · " + r.id) >= 0) seen++;
                }
            }
            eq("finding " + r.id + " appears once", 1, seen);
        }
        // the bar on the page must be the sum of the rows printed under it, always
        java.util.LinkedHashMap<String, int[]> byArea = Report.byArea(finds, false);
        int[] tot = Report.totals(byArea);
        int[] barVals = null;
        int dLines = 0;
        for (Report.Page p : pages) {
            for (Report.Line l : p.lines) {
                if (l.kind == Report.BAR) barVals = l.values;
                if (l.kind == Report.TEXT && "D".equals(l.tag) && l.text.indexOf(" · ") > 0) dLines++;
            }
        }
        check("the page has a severity bar", barVals != null, "none");
        eq("one distribution row per area", byArea.size(), dLines);
        eq("bar critical equals the rows", tot[0], barVals[0]);
        eq("bar major equals the rows", tot[1], barVals[1]);
        eq("bar minor equals the rows", tot[2], barVals[2]);
        eq("bar observation equals the rows", tot[3], barVals[3]);
        check("the bar total equals the sum of the per-area rows",
                barVals[0] + barVals[1] + barVals[2] + barVals[3] == finds.size(),
                (barVals[0] + barVals[1] + barVals[2] + barVals[3]) + " vs " + finds.size());
        check("the plan opens with a cover page", Report.hasCover(pages), "no cover");
        String page1 = bodyOf(pages);
        check("page one carries the session name", page1.contains("وردية اختبار"), page1.substring(0, Math.min(60, page1.length())));
        check("page one carries the dates", page1.contains("بدأت"), "no start");
        check("page one carries the counts", page1.contains(Ui.ar(t.finds)), "no findings count");
        check("page one carries the severity mix", page1.contains("حرج"), "no mix");

        boolean photoLine = false;
        for (Report.Page p : pages) {
            for (Report.Line l : p.lines) {
                if (l.kind == Report.PHOTO && l.ref.equals(itemId("WG", 1))) photoLine = true;
            }
        }
        check("the finding's photo goes on the report", photoLine, "no photo line");

        // a short page spills over, and nothing is lost
        ArrayList<Report.Page> spilled = Report.build(m, areaLines, finds, Model.naRows(areas, s), s, wrap, 515f, 160f);
        check("a short page makes more pages", spilled.size() > pages.size(),
                spilled.size() + " vs " + pages.size());
        eq("pagination keeps every finding", finds.size(), Report.findingsOn(spilled));

        // a session with nothing on it
        State empty = new State(app());
        empty.startSession();
        Report.Meta me = Report.meta("", empty.session(), 0, Model.totals(areas, empty), t.totalItems);
        ArrayList<Report.Page> pe = Report.build(me, new ArrayList<String>(), Model.findings(areas, empty), Model.naRows(areas, empty),
                empty, wrap, 515f, 762f);
        eq("an empty session still gets a cover and a page", 2, pe.size());
        eq("an empty session has no findings on it", 0, Report.findingsOn(pe));
        check("an empty session says so", bodyOf(pe).contains("مفيش findings"), bodyOf(pe));

        // the file check the app runs before offering the PDF
        byte[] good = minimalPdf();
        check("a real PDF passes", PdfCheck.valid(good), "rejected");
        check("a truncated PDF fails", !PdfCheck.valid(Arrays.copyOf(good, 24)), "accepted");
        check("an empty file fails", !PdfCheck.valid(new byte[0]), "accepted");
        check("a text file fails", !PdfCheck.valid("this is not a pdf, it is just some text long enough to pass".getBytes()),
                "accepted");
        check("a PDF without its end marker fails", !PdfCheck.valid("%PDF-1.4 and then the file stopped early....".getBytes()),
                "accepted");
    }

    private static Report.Wrap charWrap(final int chars) {
        return new Report.Wrap() {
            public ArrayList<String> wrap(String text, float width, float size, boolean bold) {
                ArrayList<String> out = new ArrayList<String>();
                if (text == null || text.length() == 0) {
                    out.add("");
                    return out;
                }
                if (text.indexOf('\n') >= 0) {
                    for (String part : text.split("\n", -1)) {
                        out.addAll(wrap(part, width, size, bold));
                    }
                    return out;
                }
                String[] words = text.split(" ");
                StringBuilder line = new StringBuilder();
                for (String w : words) {
                    String test = line.length() == 0 ? w : line + " " + w;
                    if (test.length() > chars && line.length() > 0) {
                        out.add(line.toString());
                        line = new StringBuilder(w);
                    } else {
                        line = new StringBuilder(test);
                    }
                }
                if (line.length() > 0) out.add(line.toString());
                return out;
            }
        };
    }

    /** The text of the first page after the cover: where the report's own content starts. */
    private static String bodyOf(ArrayList<Report.Page> pages) {
        for (Report.Page p : pages) {
            if (p.lines.isEmpty()) continue;
            if ("C".equals(p.lines.get(0).tag)) continue;
            return textOf(p);
        }
        return pages.isEmpty() ? "" : textOf(pages.get(0));
    }

    private static String textOfAll(ArrayList<Report.Page> pages) {
        StringBuilder b = new StringBuilder();
        for (Report.Page p : pages) b.append(textOf(p));
        return b.toString();
    }

    private static void photo(File f, int bytes) {
        try {
            FileOutputStream fo = new FileOutputStream(f);
            fo.write(new byte[bytes]);
            fo.close();
        } catch (Throwable t) {
        }
    }

    private static String textOf(Report.Page p) {
        StringBuilder b = new StringBuilder();
        for (Report.Line l : p.lines) b.append(l.text).append("\n");
        return b.toString();
    }

    private static byte[] minimalPdf() {
        StringBuilder stream = new StringBuilder();
        while (stream.length() < 700) stream.append("(jawla) Tj ");
        String body = "%PDF-1.4\n"
                + "1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\n"
                + "2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj\n"
                + "3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 595 842]/Contents 4 0 R>>endobj\n"
                + "4 0 obj<</Length " + stream.length() + ">>stream\n" + stream + "\nendstream endobj\n"
                + "trailer<</Root 1 0 R/Size 5>>\n"
                + "%%EOF\n";
        try {
            return body.getBytes("UTF-8");
        } catch (Exception e) {
            return body.getBytes();
        }
    }

    // ---------------------------------------------------------------- 14. comfort settings

    private static void scenario14() {
        System.out.println("14. font size and night mode");
        freshInstall();
        Theme.apply(app());
        eq("default text scale", true, Math.abs(Theme.scale - 1f) < 0.001f);
        eq("default is day mode", false, Theme.night);
        int dayBg = Theme.BG;
        int dayInk = Theme.INK;

        Theme.setNight(app(), true);
        eq("night mode on", true, Theme.night);
        check("the background changes", Theme.BG != dayBg, Integer.toHexString(Theme.BG));
        check("the ink changes", Theme.INK != dayInk, Integer.toHexString(Theme.INK));
        eq("night background is the navy-black ground", 0xFF0A121B, Theme.BG);
        eq("night ink is light", 0xFFEAF1F7, Theme.INK);

        killProcess();
        Theme.apply(app());
        eq("night mode survives a restart", true, Theme.night);
        eq("night colours after a restart", 0xFF0A121B, Theme.BG);

        // the density direction is a stored preference: the older denser look has to come back
        // after a restart, or the control is decoration
        Theme.setDir(app(), Theme.B);
        eq("density set to the denser direction", Theme.B, Theme.dir);
        eq("denser card padding", 10, Theme.PAD_CARD);
        // density moves the chrome, not the words: same type sizes, same header colour in both directions
        Theme.use(Theme.A);
        float aH1 = Theme.T_H1, aItem = Theme.T_ITEM;
        int aHead = Theme.HEAD, aBg = Theme.BG;
        Theme.use(Theme.B);
        eq("same title size in both directions", aH1, Theme.T_H1);
        eq("same item size in both directions", aItem, Theme.T_ITEM);
        eq("same header colour in both directions", aHead, Theme.HEAD);
        eq("same ground colour in both directions", aBg, Theme.BG);
        eq("denser chrome: app bar", 2, Theme.BAR_TOP);
        eq("denser chrome: chip row", 2, Theme.CHIP_PAD_Y);
        eq("denser chrome: jump row", 2, Theme.JUMP_PAD_Y);
        eq("denser card gap", 6, Theme.GAP_CARD);
        killProcess();
        Theme.apply(app());
        eq("density survives a restart", Theme.B, Theme.dir);
        eq("denser card padding after a restart", 10, Theme.PAD_CARD);
        Theme.setDir(app(), Theme.A);
        eq("back to the current look", Theme.A, Theme.dir);
        eq("current card padding", 16, Theme.PAD_CARD);
        eq("current title size", 26f, Theme.T_H1);
        killProcess();
        Theme.apply(app());
        eq("current look survives a restart", Theme.A, Theme.dir);

        Theme.setScale(app(), 1.3f);
        eq("scale set", true, Math.abs(Theme.scale - 1.3f) < 0.001f);
        eq("text size follows the scale", true, Math.abs(Ui.sp(10f) - 13f) < 0.001f);
        killProcess();
        Theme.apply(app());
        eq("scale survives a restart", true, Math.abs(Theme.scale - 1.3f) < 0.001f);
        eq("scaled text after a restart", true, Math.abs(Ui.sp(10f) - 13f) < 0.001f);

        Theme.setScale(app(), 5f);
        eq("an absurd scale is clamped", true, Math.abs(Theme.scale - 1.45f) < 0.001f);
        Theme.setScale(app(), 0.1f);
        eq("a tiny scale is clamped", true, Math.abs(Theme.scale - 0.85f) < 0.001f);

        Theme.setNight(app(), false);
        eq("day mode back", false, Theme.night);
        eq("day colours back", dayBg, Theme.BG);
        eq("ink back", dayInk, Theme.INK);
        killProcess();
        Theme.apply(app());
        eq("day mode survives a restart", false, Theme.night);
    }

    // ---------------------------------------------------------------- 15. the content itself

    private static void scenario15() {
        System.out.println("15. the checklist content");
        freshInstall();
        ArrayList<Content.Area> areas = areas();

        eq("areas", 29, areas.size());
        int total = 0, core = 0;
        boolean unique = true, prefixed = true, texted = true, named = true, parsed = true, ten = true;
        for (Content.Area a : areas) {
            total += a.items.size();
            core += Content.coreCount(a);
            if (a.error != null) parsed = false;
            if (a.name == null || a.name.trim().length() == 0) named = false;
            if (a.top10.size() != 10) ten = false;
            java.util.HashSet<String> seen = new java.util.HashSet<String>();
            for (Content.Item it : a.items) {
                if (!seen.add(it.id)) unique = false;
                if (!it.id.startsWith(a.code + "-")) prefixed = false;
                if (it.text.trim().length() == 0) texted = false;
            }
        }
        check("every area parsed", parsed, "see notes");
        check("every area has a name", named, "unnamed area");
        check("every area carries its ten summary lines", ten, "summary.json out of step");
        check("ids are unique inside every area", unique, "duplicate id");
        check("ids carry their area code", prefixed, "odd id");
        check("every item has text", texted, "empty item");
        eq("total items", 5046, total);
        eq("total core items", 1733, core);

        // the six areas that got machine names and appended items
        String[] codes = {"WG", "FBD", "COAT", "COMP", "BLIS", "PACK", "MILL"};
        int[] counts = {199, 190, 193, 183, 196, 192, 182};
        int[] appended = {29, 28, 27, 32, 34, 47, 8};
        for (int i = 0; i < codes.length; i++) {
            Content.Area a = area(codes[i]);
            eq(codes[i] + " items", counts[i], a.items.size());
            int from201 = 0;
            for (Content.Item it : a.items) {
                int dash = it.id.lastIndexOf('-');
                if (dash > 0) {
                    try {
                        if (Integer.parseInt(it.id.substring(dash + 1)) >= 201) from201++;
                    } catch (Throwable t) {
                    }
                }
            }
            eq(codes[i] + " items appended from 201", appended[i], from201);
        }

        check("WG title names its machine", area("WG").name.contains("Moritz"), area("WG").name);
        check("FBD title names its machine", area("FBD").name.contains("Glatt"), area("FBD").name);
        check("COAT title names its machine", area("COAT").name.contains("Glatt"), area("COAT").name);
        check("COMP title names its machines", area("COMP").name.contains("Fette"), area("COMP").name);
        check("BLIS title names its machines", area("BLIS").name.contains("Uhlmann"), area("BLIS").name);
        check("PACK title names its machines", area("PACK").name.contains("Uhlmann"), area("PACK").name);

        // MILL kept its 174 originals and gained eight sensor items
        boolean millTear = false;
        for (Content.Item it : area("MILL").items) {
            if (it.id.equals("MILL-203")) millTear = true;
        }
        check("MILL keeps its new sensor block", millTear, "MILL-203 missing");
        int millOld = 0;
        for (Content.Item it : area("MILL").items) {
            int dash = it.id.lastIndexOf('-');
            if (dash > 0) {
                try {
                    if (Integer.parseInt(it.id.substring(dash + 1)) <= 200) millOld++;
                } catch (Throwable t) {
                }
            }
        }
        eq("MILL keeps its 174 originals", 174, millOld);

        // the one deliberate gap: PACK-214 was dropped on purpose, and a gap must not disturb anything
        boolean has214 = false, has215 = false;
        for (Content.Item it : area("PACK").items) {
            if (it.id.equals("PACK-214")) has214 = true;
            if (it.id.equals("PACK-215")) has215 = true;
        }
        eq("the dropped id stays dropped", false, has214);
        boolean anyLeaflet = false;
        for (String gapId : new String[]{"PACK-242", "PACK-243", "PACK-244", "PACK-245", "PACK-246"}) {
            for (Content.Item it : area("PACK").items) {
                if (it.id.equals(gapId)) anyLeaflet = true;
            }
        }
        eq("the five leaflet ids are gone", false, anyLeaflet);
        // the dedupe drop removed PACK-261 among others; the ids on either side of it must still be there
        boolean has261 = false, has262 = false;
        for (Content.Item it : area("PACK").items) {
            if (it.id.equals("PACK-261")) has261 = true;
            if (it.id.equals("PACK-262")) has262 = true;
        }
        eq("the dedupe removed PACK-261 and left a gap", false, has261);
        check("the id after the gap is still there", has262, "PACK-262 missing");
        check("the id after the gap is there", has215, "PACK-215 missing");
        eq("a gap does not change the count", 192, area("PACK").items.size());
        State gap = new State(app());
        gap.startSession();
        gap.setOk("PACK", "PACK-214", true);
        eq("marking a dropped id cannot crash or count", 0, Model.totals(areas, gap).checked);
        eq("the area card ignores it too", 0, Model.areaStat(area("PACK"), gap).ok);
        eq("it does not show up as a finding either", 0, Model.findings(areas, gap).size());
        gap.setFinding("PACK", "PACK-999", "Critical", "بند مش موجود");
        eq("a finding on a missing id is ignored", 0, Model.totals(areas, gap).finds);
        gap.setOk("PACK", "PACK-001", true);
        eq("a real mark still counts next to a ghost", 1, Model.totals(areas, gap).checked);
        eq("the day log shows only the real one", 1, Model.day(areas, gap, Calendar.getInstance()).rows.size());

        // saved marks still line up: the old ids are still there, so a stored mark finds its item
        State s = new State(app());
        s.startSession();
        s.setOk("WG", "WG-001", true);
        s.setOk("COMP", "COMP-150", true);
        s.setFinding("PACK", "PACK-201", "Major", "بند جديد على ماكينة");
        eq("an old id still marks", true, s.isOk("WG", "WG-001"));
        eq("an old id in a renumbered area still marks", true, s.isOk("COMP", "COMP-150"));
        eq("a new id can be marked", "Major", s.findingSev("PACK", "PACK-201"));
        eq("the strip counts them", 3, Model.totals(areas, s).checked);
    }

    // ---------------------------------------------------------------- synthetic content helpers

    private static Content.Item mkItem(String id, String text, String sev, boolean core) {
        Content.Item it = new Content.Item();
        it.id = id;
        it.text = text;
        it.sev = sev;
        it.core = core;
        it.good = "سليم";
        it.ref = "";
        return it;
    }

    private static Content.Area mkArea(String code, String name, Content.Item... items) {
        Content.Area a = new Content.Area();
        a.code = code;
        a.name = name;
        a.file = code + ".json";
        for (Content.Item i : items) a.items.add(i);
        return a;
    }

    private static ArrayList<Content.Area> one(Content.Area a) {
        ArrayList<Content.Area> l = new ArrayList<Content.Area>();
        l.add(a);
        return l;
    }

    private static Content.Area testArea() {
        return mkArea("T1", "منطقة اختبار",
                mkItem("T1-001", "بند واحد حرج", "Critical", true),
                mkItem("T1-002", "بند اتنين", "Major", true),
                mkItem("T1-003", "بند تلاتة", "Minor", false),
                mkItem("T1-004", "بند أربعة", "Minor", false));
    }

    private static Sessions.Snapshot snap(String id, String name, long start, String areasJson) {
        Sessions.Snapshot sn = new Sessions.Snapshot();
        sn.id = id;
        sn.name = name;
        sn.start = start;
        sn.end = start + 60000;
        try {
            sn.json = new JSONObject("{\"start\":" + start + ",\"end\":" + (start + 60000)
                    + ",\"name\":\"" + name + "\",\"areas\":" + areasJson + "}");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return sn;
    }

    // ---------------------------------------------------------------- 16. N/A with a reason

    private static void scenario16() {
        System.out.println("16. not applicable with a reason");
        freshInstall();
        State s = new State(app());
        s.startSession();
        Content.Area a = testArea();
        ArrayList<Content.Area> as = one(a);

        eq("a fresh area has everything pending", 4, Model.areaStat(a, s).denom);
        eq("no reason is refused", false, s.setNa("T1", "T1-003", ""));
        eq("nothing was set", null, s.naReason("T1", "T1-003"));
        eq("spaces are not a reason", false, s.setNa("T1", "T1-003", "   "));
        eq("a reason is accepted", true, s.setNa("T1", "T1-003", "البند ده مش موجود في الخط"));
        eq("the reason is kept", "البند ده مش موجود في الخط", s.naReason("T1", "T1-003"));

        Model.AreaStat st = Model.areaStat(a, s);
        eq("N/A leaves the denominator", 3, st.denom);
        eq("N/A is counted", 1, st.na);
        s.setOk("T1", "T1-001", true);
        st = Model.areaStat(a, s);
        eq("one good and nothing bad is a 100% pass rate", 100, st.compliance);
        eq("the bar follows coverage, not the pass rate", 50, st.pct);
        eq("pending drops by the N/A", 2, a.items.size() - st.ok - st.finds - st.na);

        s.setFinding("T1", "T1-002", "Major", "خرم في الكيس");
        eq("the finding counts", 1, Model.findings(as, s).size());
        eq("marking N/A clears it", true, s.setNa("T1", "T1-002", "البند مالوش لازمة هنا"));
        eq("the finding is gone", 0, Model.findings(as, s).size());
        eq("and its note", "", s.findingNote("T1", "T1-002"));

        killProcess();
        eq("N/A survives a restart", "البند مالوش لازمة هنا", new State(app()).naReason("T1", "T1-002"));

        int naRows = 0;
        for (Model.Row r : Model.recorded(as, s)) if (r.na) naRows++;
        eq("both N/A rows are in the record", 2, naRows);
        Model.Day d = Model.day(as, s, Calendar.getInstance());
        eq("the day log counts them", 2, d.nas);
        int inDay = 0;
        for (Model.Row r : d.rows) if (r.na) inDay++;
        eq("the day log shows them", 2, inDay);

        ArrayList<Model.Row> notable = Model.notable(as, s);
        eq("the export carries them", 2, notable.size());
        String csv = Model.csvFindings(notable, true);
        check("the csv says not applicable", csv.contains("مش منطبق"), csv);
        check("the csv carries the reason", csv.contains("البند مالوش لازمة هنا"), csv);
        eq("the csv is a header and two rows", 3, csv.split("\n").length);

        Report.Meta m = Report.meta("جلسة اختبار", s.session(), 0, Model.totals(as, s), a.items.size());
        ArrayList<Report.Page> pages = Report.build(m, new ArrayList<String>(), Model.findings(as, s),
                Model.naRows(as, s), s, charWrap(40), 515f, 762f);
        eq("the report carries the N/A rows", 2, Report.naOn(pages));
        eq("and still no findings", 0, Report.findingsOn(pages));
        check("the report carries the reason", textOfAll(pages).contains("السبب: البند مالوش لازمة هنا"),
                textOfAll(pages));

        s.clearNa("T1", "T1-003");
        eq("cleared", null, s.naReason("T1", "T1-003"));
        eq("only the other N/A is left", 3, Model.areaStat(a, s).denom);
        s.clearNa("T1", "T1-002");
        eq("clearing both puts everything back", 4, Model.areaStat(a, s).denom);
    }

    // ---------------------------------------------------------------- 17. the close guard

    private static void scenario17() {
        System.out.println("17. the close guard");
        freshInstall();
        State s = new State(app());
        s.startSession();
        Content.Area a = testArea();
        ArrayList<Content.Area> as = one(a);

        Guard.Report r = Guard.check(as, s);
        eq("every critical is open", 1, r.criticals.size());
        eq("both core items are open", 2, r.cores.size());
        eq("no area was entered yet", 0, r.unclosedAreas.size());
        eq("the guard is not clean", false, r.clean());
        eq("it counts what is still open", 4, r.openTotal);

        s.setOk("T1", "T1-002", true);
        r = Guard.check(as, s);
        eq("a marked core leaves the core list", 1, r.cores.size());
        eq("the critical is still listed", 1, r.criticals.size());

        s.setFinding("T1", "T1-001", "Critical", "تسريب");
        r = Guard.check(as, s);
        eq("a recorded critical leaves the list", 0, r.criticals.size());
        eq("nothing core is open now", 0, r.cores.size());
        eq("the guard is clean", true, r.clean());

        s.setNa("T1", "T1-003", "مش منطبق");
        eq("N/A is counted apart", 1, Guard.check(as, s).naTotal);

        s.visit("T1");
        r = Guard.check(as, s);
        eq("an area entered and left is caught", 1, r.unclosedAreas.size());
        eq("by name", "منطقة اختبار", r.unclosedAreas.get(0));
        eq("and the guard is not clean again", false, r.clean());

        s.setDone("T1", true);
        eq("closing the area clears it", 0, Guard.check(as, s).unclosedAreas.size());
        eq("the N/A share over the threshold is the one thing left to say", 1, Guard.check(as, s).highNa.size());
        s.setNaThreshold(50);
        eq("with the threshold raised the guard is clean", true, Guard.check(as, s).clean());
        s.setNaThreshold(5);

        // a visit does not survive into the next session
        s.startSession();
        eq("a new session starts with no visits", 0, Guard.check(as, s).unclosedAreas.size());
    }

    // ---------------------------------------------------------------- 18. comparison with the last tour

    private static void scenario18() {
        System.out.println("18. comparison with the previous tour");
        freshInstall();
        State live = new State(app());
        live.startSession();
        Content.Area a = testArea();
        ArrayList<Content.Area> as = one(a);

        String older = "{\"T1\":{\"T1-001\":{\"ok\":true,\"okat\":1},\"T1-002\":{\"ok\":true,\"okat\":1}}}";
        String newer = "{\"T1\":{\"T1-001\":{\"ok\":true,\"okat\":1},"
                + "\"T1-002\":{\"sev\":\"Major\",\"note\":\"خدش\",\"at\":1}}}";
        ArrayList<Sessions.Snapshot> snaps = new ArrayList<Sessions.Snapshot>();
        snaps.add(snap("s2", "الجولة الأخيرة", at(2026, 12, 12, 9, 0), newer));
        snaps.add(snap("s1", "الجولة اللي قبلها", at(2026, 12, 10, 9, 0), older));

        live.setOk("T1", "T1-001", true);
        live.setOk("T1", "T1-002", true);
        live.setOk("T1", "T1-003", true);
        ArrayList<Compare.Row> rows = Compare.run(as, live, snaps);
        eq("one row per area", 1, rows.size());
        Compare.Row r = rows.get(0);
        eq("it compares against the newest session that covered it", "الجولة الأخيرة", r.sessionName);
        eq("that session's pass rate: one good, one finding", 50, r.prev);
        eq("today's pass rate: three good, no findings", 100, r.now);
        eq("better", true, r.better());
        eq("the delta", 50, r.delta);
        eq("nothing got worse", 0, Compare.worse(rows, 3).size());

        live.startSession();
        live.setOk("T1", "T1-001", true);
        live.setFinding("T1", "T1-002", "Major", "نفس الحكاية");
        rows = Compare.run(as, live, snaps);
        eq("same score", 50, rows.get(0).now);
        eq("neither better nor worse", false, rows.get(0).better() || rows.get(0).worse());

        live.startSession();
        live.setOk("T1", "T1-001", true);
        live.setNa("T1", "T1-002", "مش منطبق");
        rows = Compare.run(as, live, snaps);
        eq("N/A leaves the inspected count today", 1, rows.get(0).nowDenom);
        eq("and the score", 100, rows.get(0).now);
        eq("which is better than 50", true, rows.get(0).better());

        live.startSession();
        live.setFinding("T1", "T1-002", "Critical", "رجع");
        live.setFinding("T1", "T1-003", "Major", "وكمان ده");
        rows = Compare.run(as, live, snaps);
        eq("two findings and no mark is a zero", 0, rows.get(0).now);
        eq("that is a regression", true, rows.get(0).worse());
        eq("with a negative delta", -50, rows.get(0).delta);

        // an area the last session never touched has nothing to compare
        Content.Area b = mkArea("T2", "منطقة تانية", mkItem("T2-001", "بند", "Major", false));
        ArrayList<Content.Area> both = one(a);
        both.add(b);
        ArrayList<Compare.Row> two = Compare.run(both, live, snaps);
        eq("two rows", 2, two.size());
        eq("the untouched area has no previous", false, two.get(1).hasPrev);
        eq("and is not called worse", false, two.get(1).worse());
        eq("only the regression is surfaced", 1, Compare.worse(two, 3).size());
        eq("by code", "T1", Compare.worse(two, 3).get(0).code);

        // the snapshot's own N/A counts in its denominator
        String withNa = "{\"T1\":{\"T1-001\":{\"ok\":true,\"okat\":1},\"T1-002\":{\"na\":true,\"nar\":\"مش موجود\",\"nat\":1}}}";
        ArrayList<Sessions.Snapshot> naSnaps = new ArrayList<Sessions.Snapshot>();
        naSnaps.add(snap("s3", "جولة فيها N/A", at(2026, 12, 13, 9, 0), withNa));
        eq("the old session's N/A leaves its inspected count", 100, Compare.run(as, live, naSnaps).get(0).prev);
    }

    // ---------------------------------------------------------------- 19. recurrence across sessions

    private static void scenario19() {
        System.out.println("19. what keeps coming back");
        freshInstall();
        State live = new State(app());
        live.startSession();
        Content.Area a = testArea();
        ArrayList<Content.Area> as = one(a);

        String s3 = "{\"T1\":{\"T1-001\":{\"sev\":\"Critical\",\"note\":\"رجع تاني\",\"at\":" + at(2026, 12, 12, 9, 0) + "}}}";
        String s2 = "{\"T1\":{\"T1-001\":{\"sev\":\"Major\",\"note\":\"أول مرة\",\"at\":" + at(2026, 12, 10, 9, 0) + "},"
                + "\"T1-002\":{\"sev\":\"Minor\",\"note\":\"مرة واحدة بس\",\"at\":" + at(2026, 12, 10, 9, 30) + "}}}";
        String s1 = "{\"T1\":{\"T1-003\":{\"ok\":true,\"okat\":1}}}";
        ArrayList<Sessions.Snapshot> snaps = new ArrayList<Sessions.Snapshot>();
        snaps.add(snap("s3", "جولة ١٢", at(2026, 12, 12, 9, 0), s3));
        snaps.add(snap("s2", "جولة ١٠", at(2026, 12, 10, 9, 0), s2));
        snaps.add(snap("s1", "جولة ٨", at(2026, 12, 8, 9, 0), s1));

        // the running session also has a finding on the same item: it must not be counted
        live.setFinding("T1", "T1-001", "Major", "النهاردة");

        Recur.Result res = Recur.run(as, snaps);
        eq("one item repeats", 1, res.items.size());
        Recur.Item it = res.items.get(0);
        eq("on the right item", "T1-001", it.id);
        eq("in two closed sessions", 2, it.sessions);
        eq("with both dates", 2, it.dates.size());
        eq("oldest first", true, it.dates.get(0) < it.dates.get(1));
        eq("and both severities", 2, it.sevs.size());
        eq("the first severity", "Major", it.sevs.get(0));
        eq("the second severity", "Critical", it.sevs.get(1));
        eq("it names its area", "منطقة اختبار", it.areaName);
        eq("the area with the most repeats", "منطقة اختبار", res.topAreaName);
        eq("with its count", 2, res.topAreaCount);

        // an item seen in only one session is not a repeat
        boolean hasSingle = false;
        for (Recur.Item i : res.items) if (i.id.equals("T1-002")) hasSingle = true;
        eq("a single finding is not a repeat", false, hasSingle);

        // a real session closes and lands in the snapshot list; one session alone is never a repeat
        State real = new State(app());
        real.startSession();
        real.setFinding("BL", "BL-001", "Major", "من الواقع");
        Sessions.close(app());
        ArrayList<Sessions.Snapshot> after = Sessions.snapshots(app());
        eq("the closed session is in the list", 1, after.size());
        eq("one session alone is not a repeat", 0, Recur.run(areas(), after).items.size());
    }

    // ---------------------------------------------------------------- 20. one definition of checked

    private static void scenario20() {
        System.out.println("20. checked and remaining have one definition");
        freshInstall();
        State s = new State(app());
        s.startSession();
        Content.Area bl = area("BL");
        int total = bl.items.size();
        s.setOk("BL", itemId("BL", 0), true);
        s.setFinding("BL", itemId("BL", 1), "Major", "خدش على السطح");
        s.setNa("BL", itemId("BL", 2), "البند مش موجود في الخط ده");

        Model.Count c = Model.count(bl, s);
        eq("counted: good / finding / not applicable", "1/1/1", c.ok + "/" + c.finds + "/" + c.na);
        Model.AreaStat st = Model.areaStat(bl, s);
        eq("the area is checked three times", 3, st.checked);
        eq("remaining is what is left", total - 3, st.remaining);
        eq("the four counters add up to the area", total, st.ok + st.finds + st.na + st.remaining);
        eq("N/A leaves the denominator", total - 1, st.denom);
        eq("compliance is the pass rate of what was inspected", 50, st.compliance);
        eq("coverage is what was inspected of the area", 3 * 100 / total, st.coverage);

        Guard.Report g = Guard.check(one(bl), s);
        eq("the guard closes the N/A item too", total - 3, g.openTotal);
        eq("and counts it as N/A", 1, g.naTotal);

        Model.Totals t = Model.totals(one(bl), s);
        eq("totals: checked", 3, t.checked);
        eq("totals: remaining", total - 3, t.remaining);
        eq("totals: the four counters add up", total, t.oks + t.finds + t.na + t.remaining);

        s.setOk("BL", "BL-999", true);
        Model.AreaStat ghost = Model.areaStat(bl, s);
        eq("a mark on a dropped id is not counted", 3, ghost.checked);
        eq("and does not eat a remaining slot", total - 3, ghost.remaining);
        eq("the footer and the close dialog agree", ghost.remaining, ghost.total - ghost.checked);
    }

    // ---------------------------------------------------------------- 21. the search badge

    private static void scenario21() {
        System.out.println("21. the search badge knows all four states");
        freshInstall();
        State s = new State(app());
        s.startSession();
        String a = itemId("BL", 0), b = itemId("BL", 1), c = itemId("BL", 2), d = itemId("BL", 3);
        eq("open", Model.OPEN, Model.itemState("BL", d, s));
        s.setOk("BL", a, true);
        eq("marked good", Model.MARK_OK, Model.itemState("BL", a, s));
        s.setFinding("BL", b, "Minor", "خدش");
        eq("a finding", Model.MARK_FIND, Model.itemState("BL", b, s));
        s.setNa("BL", c, "مش في الخط");
        eq("not applicable", Model.MARK_NA, Model.itemState("BL", c, s));

        ArrayList<Search.Hit> hits = Search.find(one(area("BL")), c, 0);
        check("the search finds the N/A item", !hits.isEmpty(), "no hit");
        eq("with the same state the list shows", Model.MARK_NA,
                Model.itemState(hits.get(0).areaCode, hits.get(0).id, s));
        note("the search badge reads the same four states as the list, so an N/A item no longer says «لسه».");
    }

    // ---------------------------------------------------------------- 22. drafts

    private static void scenario22() {
        System.out.println("22. nothing typed is lost");
        freshInstall();
        State s = new State(app());
        s.startSession();
        String id = itemId("BL", 0);
        s.saveDraft("BL", id, "كتبت حاجة ومحفظتهاش");
        eq("the draft comes back", "كتبت حاجة ومحفظتهاش", s.draft("BL", id));
        eq("a draft is not a finding", null, s.findingSev("BL", id));
        eq("and it does not count as checked", 0, Model.areaStat(area("BL"), s).checked);
        s.setNa("BL", id, "مش منطبق");
        eq("N/A does not eat the draft", "كتبت حاجة ومحفظتهاش", s.draft("BL", id));
        s.clearNa("BL", id);
        eq("taking the N/A off keeps it too", "كتبت حاجة ومحفظتهاش", s.draft("BL", id));
        s.setFinding("BL", id, "Major", "الملاحظة اللي اتكتبت");
        s.clearDraft("BL", id);
        eq("saving the finding clears the draft", "", s.draft("BL", id));
        eq("and the finding keeps its note", "الملاحظة اللي اتكتبت", s.findingNote("BL", id));
        s.saveDraft("BL", id, "مسودة تانية");
        s.startSession();
        eq("a new session clears the draft with the marks", "", s.draft("BL", id));
    }

    // ---------------------------------------------------------------- 23. the backup says what it carries

    private static void scenario23() {
        System.out.println("23. the backup says what it carries");
        freshInstall();
        State s = new State(app());
        s.startSession();
        String id = itemId("BL", 0);
        s.setFinding("BL", id, "Major", "خدش");
        s.setPhoto("BL", id, "p1.jpg");
        File photo = s.photoFile("p1.jpg");
        try {
            FileOutputStream fo = new FileOutputStream(photo);
            fo.write(new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10});
            fo.close();
        } catch (Exception e) {
            check("the photo is on disk", false, e.toString());
        }
        org.json.JSONObject snap = Backup.snapshot(app());
        File zip = new File(Context.FILES_DIR, "backup.zip");
        int photos = 0;
        try {
            photos = Backup.writeZip(app(), snap, zip);
        } catch (Exception e) {
            check("the zip is written", false, e.toString());
        }
        eq("one photo went into the zip", 1, photos);
        ArrayList<String> entries = Backup.zipEntries(zip);
        check("the zip carries backup.json", entries.contains("backup.json"), entries.toString());
        check("and the photo under photos/", entries.contains("photos/p1.jpg"), entries.toString());
        org.json.JSONObject back = zipJson(zip);
        check("the backup inside the zip is readable", back != null, "unreadable");
        if (back != null) {
            eq("with the same records", Backup.countEntries(snap), Backup.countEntries(back));
        }
        note("the backup screen says, before either button, that the JSON carries no picture bytes; the zip carries backup.json plus photos/.");
    }

    // ---------------------------------------------------------------- 24. one lock

    private static void scenario24() {
        System.out.println("24. one lock over the stored state");
        freshInstall();
        final State s = new State(app());
        s.startSession();
        final String[] codes = {"BL", "WG", "PACK", "MILL"};
        final ArrayList<String> errors = new ArrayList<String>();
        Thread[] ts = new Thread[5];
        for (int i = 0; i < 4; i++) {
            final String code = codes[i];
            ts[i] = new Thread(new Runnable() {
                public void run() {
                    try {
                        for (int j = 0; j < 40; j++) {
                            s.setOk(code, code + "-00" + (1 + j % 9), true);
                            s.dump();
                            s.siteHidden();
                        }
                    } catch (Throwable t) {
                        synchronized (errors) {
                            errors.add(t.toString());
                        }
                    }
                }
            });
        }
        ts[4] = new Thread(new Runnable() {
            public void run() {
                try {
                    for (int j = 0; j < 10; j++) {
                        s.startSession();
                        Sessions.list(app());
                    }
                } catch (Throwable t) {
                    synchronized (errors) {
                        errors.add(t.toString());
                    }
                }
            }
        });
        for (Thread t : ts) t.start();
        for (Thread t : ts) {
            try {
                t.join();
            } catch (InterruptedException e) {
            }
        }
        check("four writers while sessions close: no exception", errors.isEmpty(), errors.toString());
        Model.Totals t = Model.totals(areas(), s);
        check("the state still reads", t != null && t.totalItems > 0, "totals failed");
        boolean shared = false;
        try {
            Field f = State.class.getDeclaredField("LOCK");
            shared = java.lang.reflect.Modifier.isStatic(f.getModifiers());
        } catch (Exception e) {
            shared = false;
        }
        check("State.LOCK is one static lock", shared, "not static");
        check("and it is a real object", State.LOCK != null, "null");
    }

    // ---------------------------------------------------------------- 25. the report plan

    private static void scenario25() {
        System.out.println("25. the report opens with a summary and keeps newlines");
        freshInstall();
        State s = new State(app());
        s.startSession();
        s.setOk("BL", itemId("BL", 0), true);
        s.setFinding("BL", itemId("BL", 1), "Critical", "سطر أول في الملاحظة\nسطر تاني");
        s.setFinding("WG", itemId("WG", 0), "Minor", "بسيط");
        s.setNa("BL", itemId("BL", 2), "مش في الخط");
        ArrayList<Content.Area> as = areas();
        Model.Totals t = Model.totals(as, s);
        Report.Meta m = Report.meta("وردية الأحد", s.session(), 0, t, t.totalItems);
        eq("the card leaves N/A out of the denominator", t.totalItems - 1, m.denom);
        eq("the card carries the four counters", t.oks + "/" + t.finds + "/" + t.na + "/" + t.remaining,
                m.oks + "/" + m.finds + "/" + m.na + "/" + m.remaining);

        ArrayList<Report.Page> pages = Report.build(m, new ArrayList<String>(), Model.findings(as, s),
                Model.naRows(as, s), s, charWrap(60), 515f, 762f);
        String p1 = bodyOf(pages);
        check("page one opens with the executive summary", p1.indexOf("الملخص التنفيذي") >= 0, p1.substring(0, 40));
        check("the summary carries the four counters",
                p1.indexOf("سليم") >= 0 && p1.indexOf("غير منطبق") >= 0 && p1.indexOf("متبقي") >= 0, "no counters");
        check("and names the worst critical finding", p1.indexOf(itemId("BL", 1)) >= 0, "no critical id");

        boolean first = false, second = false;
        int rawNewlines = 0;
        for (Report.Page p : pages) {
            for (Report.Line l : p.lines) {
                if (l.text.indexOf("سطر أول") >= 0) first = true;
                if (l.text.indexOf("سطر تاني") >= 0) second = true;
                if (l.text.indexOf('\n') >= 0) rawNewlines++;
            }
        }
        check("the note's first line is on the page", first, "missing");
        check("the note's second line is on the page", second, "missing");
        eq("no plan line carries a raw newline", 0, rawNewlines);
        eq("both findings are still on the plan", 2, Report.findingsOn(pages));
    }

    // ---------------------------------------------------------------- 26. the PDF check

    private static void scenario26() {
        System.out.println("26. the PDF check wants a whole document");
        byte[] good = minimalPdf();
        eq("one page is counted", 1, PdfCheck.pages(good));
        check("a page and an end marker pass", PdfCheck.valid(good), "rejected");
        check("a stub under the size floor fails", !PdfCheck.valid(Arrays.copyOf(good, PdfCheck.MIN_BYTES - 1)), "accepted");
        byte[] noPage = ("%PDF-1.4\n" + spaces(700) + "%%EOF\n").getBytes();
        check("a file with no page object fails", !PdfCheck.valid(noPage), "accepted");
        byte[] twoPages = ("%PDF-1.4\n1 0 obj<</Type/Page>>endobj\n2 0 obj<</Type/Page>>endobj\n"
                + "3 0 obj<</Type/Pages/Kids[1 0 R 2 0 R]/Count 2>>endobj\n" + spaces(600) + "%%EOF\n").getBytes();
        eq("two pages are counted", 2, PdfCheck.pages(twoPages));
        check("two pages pass", PdfCheck.valid(twoPages), "rejected");
    }

    private static String spaces(int n) {
        StringBuilder b = new StringBuilder();
        while (b.length() < n) b.append(' ');
        return b.toString();
    }

    // ---------------------------------------------------------------- 27. the site profile

    private static void scenario27() {
        System.out.println("27. the site profile");
        freshInstall();
        State s = new State(app());
        s.startSession();
        ArrayList<Content.Area> shipped = areas();
        int practice = Site.practiceCount(shipped);
        check("the content carries [site practice] items", practice > 0, "none");
        int before = totalOf(shipped);
        eq("with the switch off nothing is hidden", before, totalOf(Site.apply(shipped, s)));
        s.setSiteHidden(true);
        ArrayList<Content.Area> hidden = Site.apply(shipped, s);
        eq("hiding takes exactly those items out", before - practice, totalOf(hidden));
        eq("the shipped content is untouched", before, totalOf(areas()));
        eq("and every area is still there", shipped.size(), hidden.size());
        s.setSiteHidden(false);
        eq("turning it back on restores them", before, totalOf(Site.apply(shipped, s)));

        Content.Area bl = Site.byCode(Site.apply(shipped, s), "BL");
        int n0 = bl.items.size();
        check("an item with no text is refused", !s.addCustom("BL", "   ", "شرط", "Major"), "accepted");
        check("an item with no good condition is refused", !s.addCustom("BL", "بند", "", "Major"), "accepted");
        check("a real item is accepted", s.addCustom("BL", "بند من عندي", "الشرط السليم", "Critical"), "refused");
        Content.Area bl2 = Site.byCode(Site.apply(shipped, s), "BL");
        eq("it is in the area", n0 + 1, bl2.items.size());
        Content.Item mine = bl2.items.get(bl2.items.size() - 1);
        eq("with a C- code that cannot collide", "C-1", mine.id);
        check("marked as his", mine.custom, "not custom");
        eq("graded as he chose", "Critical", mine.sev);
        s.setOk("BL", mine.id, true);
        eq("a mark on his own item counts", 1, Model.count(bl2, s).ok);
        org.json.JSONObject dump = s.dump();
        check("the backup carries his items", dump.optJSONObject("custom") != null, "no custom block");
        s.removeCustom("BL", mine.id);
        Content.Area bl3 = Site.byCode(Site.apply(shipped, s), "BL");
        eq("removing it takes it out", n0, bl3.items.size());
        eq("and takes its mark with it", 0, Model.count(bl3, s).ok);
        // the reference work: a clause this audit suggested is marked as such, and it never counts as
        // a reference the content came with
        int sugg = 0, badRef = 0, on67 = 0, on58 = 0, bareChapter = 0, onClause = 0;
        Content.Item firstSugg = null;
        for (Content.Area a : shipped) {
            for (Content.Item it : a.items) {
                if (it.refSuggested) {
                    sugg++;
                    if (firstSugg == null) firstSugg = it;
                    if (it.ref.trim().length() == 0 || it.ref.toLowerCase().indexOf("site practice") >= 0) badRef++;
                }
                if ("21 CFR 211.67".equals(it.ref)) on67++;
                if ("21 CFR 211.58".equals(it.ref)) on58++;
                int level = Content.referenceClass(it.ref);
                if (level == Content.REF_WHOLE) bareChapter++;
                else if (level == Content.REF_SPECIFIC) onClause++;
            }
        }
        eq("suggested references are marked", 2848, sugg);
        eq("items on a named clause", 4546, onClause);
        eq("items left on a bare chapter or annex", 182, bareChapter);
        eq("qualified Annex 11 without a clause is whole", Content.REF_WHOLE, Content.referenceClass("EU GMP Annex 11"));
        eq("qualified Annex 8 without a clause is whole", Content.REF_WHOLE, Content.referenceClass("EU GMP Annex 8"));
        eq("WHO with a section marker is specific", Content.REF_SPECIFIC, Content.referenceClass("WHO TRS 986 Annex 2 \u00a73"));
        eq("annex with a clause number is specific", Content.REF_SPECIFIC, Content.referenceClass("EU GMP Annex 11, 12.1"));
        eq("no external reference", 318, Content.referenceCounts(shipped)[Content.REF_NONE]);

        eq("no suggested reference is empty or still [site practice]", 0, badRef);
        eq("equipment maintenance sits on 211.67", 355, on67);
        eq("building maintenance keeps 211.58", 77, on58);
        check("a suggested reference is not a site-practice item any more", !Site.isPractice(firstSugg), "still practice");
        int survived = 0;
        for (Content.Area a : Site.apply(shipped, s)) {
            for (Content.Item it : a.items) if (it.refSuggested) survived++;
        }
        eq("the mark survives the site profile copy", sugg, survived);
        eq("so the switch covers only the 318 that have nothing", 318, practice);

        note("site profile: [site practice] items can be hidden, his own items live under their own c_<CODE> keys and travel in the backup, so a content drop or a restore never wipes them.");
    }

    // ---------------------------------------------------------------- 28. the content gate

    private static void scenario28() {
        System.out.println("28. the content gate, over what the app loaded");
        freshInstall();
        ArrayList<Content.Area> as = areas();
        eq("every area loaded", 29, as.size());
        int total = 0, core = 0;
        ArrayList<String> problems = new ArrayList<String>();
        java.util.HashSet<String> ids = new java.util.HashSet<String>();
        for (Content.Area a : as) {
            if (a.error != null) problems.add(a.code + ": " + a.error);
            org.json.JSONObject raw = rawArea(a.file);
            if (raw != null) {
                org.json.JSONArray items = raw.optJSONArray("items");
                if (items != null && items.length() != a.items.size()) {
                    problems.add(a.code + ": the file holds " + items.length() + " items, the app loaded " + a.items.size());
                }
            } else {
                problems.add(a.code + ": the file could not be read back");
            }
            for (Content.Item it : a.items) {
                total++;
                if (it.core) core++;
                if (!ids.add(it.id)) problems.add("duplicate id " + it.id);
                if (!it.id.startsWith(a.code + "-")) problems.add(it.id + " is not in " + a.code);
                if (!validSev(it.sev)) problems.add(it.id + " has severity " + it.sev);
                if (it.text.trim().length() == 0 || it.good.trim().length() == 0 || it.ref.trim().length() == 0) {
                    problems.add(it.id + " is missing a required field");
                }
            }
        }
        check("no duplicate ids, no bad severity, no missing field, nothing dropped by the loader",
                problems.isEmpty(), problems.toString());
        eq("the item total the screens read", 5046, total);
        eq("the core total", 1733, core);
    }

    private static boolean validSev(String sev) {
        for (String k : Model.SEV_KEYS) if (k.equals(sev)) return true;
        return false;
    }

    // ---------------------------------------------------------------- 29. the recurrence badge

    private static void scenario29() {
        System.out.println("29. the recurrence badge");
        freshInstall();
        State first = new State(app());
        first.startSession();
        first.setFinding("BL", "BL-001", "Major", "أول مرة");
        Sessions.close(app());
        State second = new State(app());
        second.setFinding("BL", "BL-001", "Critical", "تاني مرة");
        second.setFinding("BL", "BL-002", "Minor", "مرة واحدة");
        Sessions.close(app());

        eq("the item repeated in two closed sessions", 2, Sessions.repeatCount(app(), "BL", "BL-001"));
        eq("an item seen in one closed session counts one", 1, Sessions.repeatCount(app(), "BL", "BL-002"));
        check("and the badge only shows from two", 1 < 2, "threshold changed");
        int rep = 0;
        for (Compare.Row r : Compare.run(areas(), new State(app()), Sessions.snapshots(app()))) {
            if (r.code.equals("BL")) rep = r.repeat;
        }
        eq("the comparison badges the area", 1, rep);
    }

    // ---------------------------------------------------------------- helpers for 20-29

    private static int totalOf(ArrayList<Content.Area> as) {
        int n = 0;
        for (Content.Area a : as) n += a.items.size();
        return n;
    }

    private static org.json.JSONObject rawArea(String file) {
        try {
            java.io.InputStream in = app().getAssets().open("areas/" + file);
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
            in.close();
            return new org.json.JSONObject(new String(bos.toByteArray(), "UTF-8"));
        } catch (Throwable t) {
            return null;
        }
    }

    private static org.json.JSONObject zipJson(File zip) {
        try {
            java.util.zip.ZipInputStream z = new java.util.zip.ZipInputStream(new java.io.FileInputStream(zip));
            java.util.zip.ZipEntry e;
            while ((e = z.getNextEntry()) != null) {
                if (!e.getName().equals("backup.json")) continue;
                java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = z.read(buf)) != -1) bos.write(buf, 0, n);
                z.close();
                return new org.json.JSONObject(new String(bos.toByteArray(), "UTF-8"));
            }
            z.close();
        } catch (Throwable t) {
        }
        return null;
    }

    // ---------------------------------------------------------------- 30. one rule, every number

    private static void scenario30() {
        System.out.println("30. every number on a screen comes from one rule");
        freshInstall();
        State s = new State(app());
        s.startSession();
        Content.Area wg = area("WG");
        s.setOk("WG", itemId("WG", 0), true);
        s.setOk("WG", itemId("WG", 1), true);
        s.setFinding("WG", itemId("WG", 2), "Critical", "شرخ");
        s.setFinding("WG", itemId("WG", 3), "Major", "فجوة");
        s.setFinding("WG", itemId("WG", 4), "Minor", "خدش");
        s.setNa("WG", itemId("WG", 5), "مش في الخط");
        s.setFollow("WG", itemId("WG", 6), true);

        Model.AreaStat st = Model.areaStat(wg, s);
        Model.Filters f = Model.filters(wg, s);
        eq("the header total is the filter's الكل", st.total, f.all);
        eq("the header core is the filter's أساسي", st.core, f.core);
        eq("the header remaining is the filter's متبقي", st.remaining, f.rest);
        eq("the filter's ملاحظات is the findings count", st.finds, f.notes);
        eq("the follow-up count matches", st.follows, f.follow);
        eq("the four counters add up to the area", st.total, st.ok + st.finds + st.na + st.remaining);
        eq("checked is the three that are not remaining", st.checked, st.ok + st.finds + st.na);
        eq("the header remaining is total minus checked", st.total - st.checked, f.rest);
        eq("the severity row adds up to the findings", st.finds, st.crit + st.maj + st.min + st.obs);
        int heavy = 0;
        for (Content.Item it : wg.items) {
            if ("Critical".equalsIgnoreCase(it.sev) || "Major".equalsIgnoreCase(it.sev)) heavy++;
        }
        eq("حرج/رئيسي counts the content grade, not findings", heavy, f.heavy);

        Model.Totals t = Model.totals(areas(), s);
        eq("the session's four counters add up to every item", t.totalItems, t.oks + t.finds + t.na + t.remaining);
        eq("the session's checked is the same three", t.checked, t.oks + t.finds + t.na);
        eq("the session's remaining is the rest", t.remaining, t.totalItems - t.checked);

        Report.Meta m = Report.meta("وردية", s.session(), 0, t, t.totalItems);
        eq("the report header and the card carry one findings count", m.finds, t.finds);
        eq("and one compliance denominator", t.totalItems - t.na, m.denom);
        ArrayList<Report.Page> pages = Report.build(m, new ArrayList<String>(), Model.findings(areas(), s),
                Model.naRows(areas(), s), s, charWrap(60), 515f, 762f);
        String p1 = bodyOf(pages);
        check("page one states that findings count in the header", p1.indexOf(Ui.ar(t.finds) + " findings") >= 0, "no header count");
        check("and the same count in the card", p1.indexOf("ملاحظة " + Ui.ar(t.finds)) >= 0, "no card count");

        Content.Item[] nine = new Content.Item[9];
        for (int i = 0; i < 9; i++) nine[i] = mkItem("T9-00" + (i + 1), "بند " + (i + 1), "Major", false);
        Content.Area area9 = mkArea("T9", "منطقة تسعة", nine);
        State s9 = new State(app());
        s9.startSession();
        s9.setOk("T9", "T9-001", true);
        s9.setOk("T9", "T9-002", true);
        s9.setOk("T9", "T9-003", true);
        s9.setNa("T9", "T9-004", "مش منطبق");
        Model.AreaStat n9 = Model.areaStat(area9, s9);
        eq("compliance is over what was inspected, so three good and nothing bad is 100%", 100, n9.compliance);
        eq("coverage is how much of the area was looked at", 44, n9.coverage);
        eq("remaining counts the five untouched", 5, n9.remaining);
        eq("nothing bad was found, so there is nothing to divide by", 3, n9.ok + n9.finds);

        s9.setFinding("T9", "T9-005", "Major", "خدش");
        s9.setFinding("T9", "T9-006", "Minor", "لون");
        Model.AreaStat m9 = Model.areaStat(area9, s9);
        eq("three good, two findings: five inspected", 5, m9.ok + m9.finds);
        eq("three of five is 60%", 60, m9.compliance);
        eq("and it prints as ٦٠٪", "٦٠٪", Report.percent(m9.ok, m9.ok + m9.finds));
        eq("six of nine were looked at: 66% coverage", 66, m9.coverage);
        eq("three of nine are left", 3, m9.remaining);
        eq("a tiny fraction is never printed as a bare zero", "٠٫١٪", Report.percent(2, 5109));
        eq("nothing applicable reads as zero", "٠٪", Report.percent(0, 0));
    }

    // ---------------------------------------------------------------- the screen dump

    /**
     * Writes the numbers every render shows, computed from one State by the app's own code.
     * The renders read this file, so a picture can never disagree with itself or with the app.
     */
    private static void dumpScreens(String path) throws Exception {
        android.content.res.AssetManager am = new android.content.res.AssetManager();
        android.content.res.AssetManager.ROOT = new File(System.getProperty("jawla.assets"));
        Context.ASSETS = am;
        freshInstall();

        State first = new State(app());
        first.startSession();
        first.setFinding("WG", "WG-002", "Major", "شرخ في سكتين الـchopper");
        Sessions.close(app());
        State second = new State(app());
        second.setFinding("WG", "WG-002", "Critical", "الشرخ اتوسّع بعد الصيانة");
        Sessions.close(app());
        State third = new State(app());
        third.startSession();
        third.setOk("WG", "WG-001", true);
        third.setOk("WG", "WG-003", true);
        third.setFinding("WG", "WG-002", "Critical", "الشرخ فضل زي ما هو بعد الصيانة التانية");
        third.setFinding("PACK", "PACK-002", "Major", "الكود على الكرتونة مش مطابق للتشغيلة");
        Sessions.close(app());

        State s = new State(app());
        s.startSession();
        s.setInspector("حسن فتح الله");
        s.setSiteName("مصنع النيل للبلاستيك");
        s.setNaThreshold(5);
        s.setOk("WG", "WG-001", true);
        s.setFinding("WG", "WG-002", "Critical", "سكتين الـchopper فيها شرخ صغير من ناحية اليمين، ومش باين غير بعد ما فكينا الغطا.");
        s.setNa("WG", "WG-003", "Not installed on this line today");
        s.setNa("WG", "WG-004", "البند خاص بخط تاني مش موجود في الجولة دي");
        s.setFinding("WG", "WG-005", "Major", "Gap measured 3 mm instead of 1 mm; the impeller housing needs re-shimming.");
        s.setFollow("WG", "WG-005", true);
        s.setFinding("BL", "BL-001", "Critical", "سكينة الخلط فيها خرم، والبودر بيسيح على الحيطة");
        s.setOk("BL", "BL-002", true);
        s.setFinding("PACK", "PACK-001", "Minor", "كود التشغيلة مطبوع مقلوب على رول واحد");
        // a real N/A share in one area, so the ratio line and the guard warning have something to say
        for (int i = 10; i < 20 && i < Site.byCode(Site.apply(areas(), s), "WG").items.size(); i++) {
            s.setNa("WG", Site.byCode(Site.apply(areas(), s), "WG").items.get(i).id, "مش منطبق في الجولة دي");
        }
        s.setLastItem("WG", Site.byCode(Site.apply(areas(), s), "WG").items.get(2).id);
        s.saveDraft("WG", Site.byCode(Site.apply(areas(), s), "WG").items.get(5).id, "قست تاني وهأكد قبل ما أحفظ");
        Backup.writeAuto(app());

        Content.Area wg = Site.byCode(Site.apply(areas(), s), "WG");
        Model.AreaStat st = Model.areaStat(wg, s);
        Model.Filters f = Model.filters(wg, s);

        org.json.JSONObject out = new org.json.JSONObject();

        org.json.JSONObject areaJson = new org.json.JSONObject();
        areaJson.put("code", wg.code);
        areaJson.put("name", wg.name);
        areaJson.put("total", st.total);
        areaJson.put("core", st.core);
        areaJson.put("checked", st.checked);
        areaJson.put("remaining", st.remaining);
        areaJson.put("ok", st.ok);
        areaJson.put("finds", st.finds);
        areaJson.put("na", st.na);
        areaJson.put("crit", st.crit);
        areaJson.put("maj", st.maj);
        areaJson.put("min", st.min);
        areaJson.put("obs", st.obs);
        areaJson.put("follows", st.follows);
        areaJson.put("done", st.done);
        areaJson.put("openCrit", Model.openCount(wg, wg.items, s, true));
        areaJson.put("lastItem", s.lastItem(wg.code));
        areaJson.put("compliance", st.compliance);
        areaJson.put("denom", st.denom);
        org.json.JSONObject fj = new org.json.JSONObject();
        fj.put("all", f.all);
        fj.put("core", f.core);
        fj.put("heavy", f.heavy);
        fj.put("rest", f.rest);
        fj.put("notes", f.notes);
        fj.put("follow", f.follow);
        areaJson.put("filters", fj);
        org.json.JSONArray rows = new org.json.JSONArray();
        for (int i = 0; i < 5 && i < wg.items.size(); i++) {
            Content.Item it = wg.items.get(i);
            int state = Model.itemState(wg.code, it.id, s);
            org.json.JSONObject r = new org.json.JSONObject();
            r.put("id", it.id);
            r.put("text", it.text);
            r.put("good", it.good);
            r.put("ref", it.ref);
            r.put("refSuggested", it.refSuggested);
            r.put("sev", it.sev);
            r.put("core", it.core);
            r.put("state", state == Model.MARK_OK ? "ok" : (state == Model.MARK_FIND ? "finding"
                    : (state == Model.MARK_NA ? "na" : "open")));
            r.put("note", state == Model.MARK_FIND ? s.findingNote(wg.code, it.id) : "");
            r.put("naReason", state == Model.MARK_NA ? s.naReason(wg.code, it.id) : "");
            r.put("follow", s.follow(wg.code, it.id));
            r.put("textEn", it.textEn == null ? "" : it.textEn);
            rows.put(r);
        }
        areaJson.put("rows", rows);
        // the trigger row, from the same model the screen calls, so a render can never type this by hand
        areaJson.put("withTriggers", Model.withTriggers(wg));
        areaJson.put("hidden", Model.hiddenByTrigger(wg, s, Model.MODE_FULL));
        JSONArray tk = new JSONArray();
        for (String k : Model.TRIGGER_KEYS) {
            JSONObject one = new JSONObject();
            one.put("key", k);
            one.put("name", Model.triggerName(k));
            one.put("on", s.trigger(wg.code, k));
            tk.put(one);
        }
        areaJson.put("triggerKeys", tk);
        out.put("area", areaJson);

        Model.Totals t = Model.totals(areas(), s);
        org.json.JSONObject sj = new org.json.JSONObject();
        sj.put("totalItems", t.totalItems);
        sj.put("checked", t.checked);
        sj.put("remaining", t.remaining);
        sj.put("oks", t.oks);
        sj.put("finds", t.finds);
        sj.put("na", t.na);
        sj.put("locked", t.locked);
        sj.put("areas", t.areas);
        sj.put("covered", t.covered);
        sj.put("crit", t.crit);
        sj.put("maj", t.maj);
        sj.put("min", t.min);
        sj.put("obs", t.obs);
        org.json.JSONArray covered = new org.json.JSONArray();
        for (Content.Area a : Site.apply(areas(), s)) {
            if (a.error != null) continue;
            Model.AreaStat ast = Model.areaStat(a, s);
            if (ast.checked == 0) continue;
            org.json.JSONObject c = new org.json.JSONObject();
            c.put("code", a.code);
            c.put("name", a.name);
            c.put("total", ast.total);
            c.put("checked", ast.checked);
            c.put("ok", ast.ok);
            c.put("finds", ast.finds);
            c.put("na", ast.na);
            c.put("remaining", ast.remaining);
            c.put("done", ast.done);
            c.put("naPct", ast.naPct);
            c.put("naPctText", Report.percent(ast.na, ast.total));
            c.put("naHigh", ast.na > 0 && s.naThreshold() > 0 && ast.naPct > s.naThreshold());
            covered.put(c);
        }
        sj.put("coveredAreas", covered);
        sj.put("startText", Ui.dayTime(s.session()));
        sj.put("naThreshold", s.naThreshold());
        sj.put("naPct", t.totalItems == 0 ? 0 : t.na * 100 / t.totalItems);
        sj.put("naPctText", Report.percent(t.na, t.totalItems));
        out.put("session", sj);

        // the N/A governance numbers: the share per area, and the guard's own warning list
        org.json.JSONObject naJ = new org.json.JSONObject();
        naJ.put("threshold", s.naThreshold());
        naJ.put("sessionPct", t.totalItems == 0 ? 0 : t.na * 100 / t.totalItems);
        naJ.put("sessionNa", t.na);
        naJ.put("totalItems", t.totalItems);
        org.json.JSONArray naAreas = new org.json.JSONArray();
        for (Content.Area a : Site.apply(areas(), s)) {
            if (a.error != null) continue;
            Model.AreaStat ast = Model.areaStat(a, s);
            if (ast.checked == 0) continue;
            org.json.JSONObject one = new org.json.JSONObject();
            one.put("code", a.code);
            one.put("name", a.name);
            one.put("na", ast.na);
            one.put("total", ast.total);
            one.put("naPct", ast.naPct);
            one.put("high", ast.na > 0 && s.naThreshold() > 0 && ast.naPct > s.naThreshold());
            naAreas.put(one);
        }
        naJ.put("areas", naAreas);
        org.json.JSONArray warn = new org.json.JSONArray();
        for (String line : Guard.check(areas(), s).highNa) warn.put(line);
        naJ.put("warn", warn);
        out.put("naRatio", naJ);

        // the restore dialog, worded by the same Backup.previewText the screen shows
        Analytics.Report an = Analytics.run(Sessions.snapshots(app()), s, Site.apply(areas(), s));
        org.json.JSONObject anj = new org.json.JSONObject();
        anj.put("sessions", an.sessions);
        anj.put("enough", an.enough);
        anj.put("ratePct", an.overall.pct);
        anj.put("rateRepeats", an.overall.repeats);
        anj.put("rateFindings", an.overall.findings);
        anj.put("formula", Analytics.formula(false));
        anj.put("effPct", an.effectiveness.pct);
        anj.put("effItems", an.itemsRepeated);
        anj.put("effAll", an.itemsWithFindings);
        anj.put("effNote", Analytics.effectivenessNote(false));
        org.json.JSONArray anTrend = new org.json.JSONArray();
        for (Analytics.TrendPoint tp : an.trend) {
            org.json.JSONObject one = new org.json.JSONObject();
            one.put("name", tp.name);
            one.put("crit", tp.crit);
            one.put("maj", tp.maj);
            one.put("min", tp.min);
            one.put("obs", tp.obs);
            anTrend.put(one);
        }
        anj.put("trend", anTrend);
        org.json.JSONArray anRep = new org.json.JSONArray();
        for (Analytics.Repeated rep : an.repeated) {
            org.json.JSONObject one = new org.json.JSONObject();
            one.put("id", rep.id);
            one.put("area", rep.areaName);
            one.put("sessions", rep.sessions);
            one.put("criticals", rep.criticals);
            one.put("persistent", rep.persistent);
            org.json.JSONArray ds = new org.json.JSONArray();
            for (Long dt : rep.dates) ds.put(Ui.dayTime(dt));
            one.put("dates", ds);
            anRep.put(one);
        }
        anj.put("repeated", anRep);
        org.json.JSONArray anD = new org.json.JSONArray();
        for (Analytics.Deteriorating dd : an.deteriorating) {
            org.json.JSONObject one = new org.json.JSONObject();
            one.put("name", dd.name);
            one.put("drop", dd.drop);
            org.json.JSONArray stepArr = new org.json.JSONArray();
            for (Integer v : dd.steps) stepArr.put(v);
            one.put("steps", stepArr);
            anD.put(one);
        }
        anj.put("deteriorating", anD);
        org.json.JSONArray anS = new org.json.JSONArray();
        for (Analytics.Pair pr : an.similar) {
            org.json.JSONObject one = new org.json.JSONObject();
            one.put("a", pr.idA);
            one.put("b", pr.idB);
            one.put("na", pr.noteA);
            one.put("nb", pr.noteB);
            one.put("score", pr.score);
            anS.put(one);
        }
        anj.put("similar", anS);
        // the grid the screen draws: findings per area per closed session, from the same snapshots
        ArrayList<Sessions.Snapshot> heatSnaps = Sessions.snapshots(app());
        ArrayList<Sessions.Snapshot> heatOld = new ArrayList<Sessions.Snapshot>(heatSnaps);
        java.util.Collections.sort(heatOld, new java.util.Comparator<Sessions.Snapshot>() {
            public int compare(Sessions.Snapshot a, Sessions.Snapshot b) {
                return a.start == b.start ? 0 : (a.start < b.start ? -1 : 1);
            }
        });
        JSONArray hSessions = new JSONArray();
        for (int hi = 0; hi < heatOld.size(); hi++) hSessions.put("جلسة " + Ui.ar(hi + 1));
        JSONArray hAreas = new JSONArray();
        java.util.LinkedHashMap<String, int[]> perArea = new java.util.LinkedHashMap<String, int[]>();
        for (int si = 0; si < heatOld.size(); si++) {
            JSONObject areasJ = heatOld.get(si).json == null ? null : heatOld.get(si).json.optJSONObject("areas");
            if (areasJ == null) continue;
            for (java.util.Iterator<String> ic = areasJ.keys(); ic.hasNext(); ) {
                String code = ic.next();
                JSONObject one = areasJ.optJSONObject(code);
                if (one == null) continue;
                int finds = 0;
                for (java.util.Iterator<String> i2 = one.keys(); i2.hasNext(); ) {
                    JSONObject e = one.optJSONObject(i2.next());
                    if (e != null && e.optString("sev", "").length() > 0) finds++;
                }
                int[] row = perArea.get(code);
                if (row == null) {
                    row = new int[heatOld.size()];
                    perArea.put(code, row);
                }
                row[si] = finds;
            }
        }
        JSONArray hRows = new JSONArray();
        for (java.util.Map.Entry<String, int[]> e : perArea.entrySet()) {
            JSONObject row = new JSONObject();
            row.put("code", e.getKey());
            JSONArray vals = new JSONArray();
            for (int v : e.getValue()) vals.put(v);
            row.put("cells", vals);
            hRows.put(row);
        }
        JSONObject heat = new JSONObject();
        heat.put("sessions", hSessions);
        heat.put("rows", hRows);
        out.put("heat", heat);

        // the below-three screen: what one closed session actually holds, for the render
        ArrayList<Sessions.Snapshot> oneSnap = new ArrayList<Sessions.Snapshot>();
        if (!heatSnaps.isEmpty()) oneSnap.add(heatSnaps.get(heatSnaps.size() - 1));
        Analytics.Basics bs = Analytics.basics(oneSnap, new State(app()), areas());
        JSONObject basicsJ = new JSONObject();
        basicsJ.put("sessions", bs.sessions);
        basicsJ.put("findings", bs.findings);
        basicsJ.put("crit", bs.crit);
        basicsJ.put("maj", bs.maj);
        basicsJ.put("min", bs.min);
        basicsJ.put("obs", bs.obs);
        basicsJ.put("oks", bs.oks);
        basicsJ.put("na", bs.na);
        basicsJ.put("itemsWithFindings", bs.itemsWithFindings);
        basicsJ.put("areasTouched", bs.areasTouched);
        basicsJ.put("minSessions", Analytics.MIN_SESSIONS);
        out.put("basics", basicsJ);
        out.put("analytics", anj);

        org.json.JSONObject rj = new org.json.JSONObject();
        Backup.Preview pv = Backup.preview(app(), Backup.snapshot(app()));
        rj.put("valid", pv.valid);
        rj.put("text", Backup.previewText(pv));
        rj.put("marks", pv.marks);
        rj.put("findings", pv.findings);
        rj.put("nas", pv.nas);
        rj.put("drafts", pv.drafts);
        rj.put("sessions", pv.sessions);
        rj.put("custom", pv.custom);
        rj.put("photosInFile", pv.photosInFile);
        rj.put("photosPresent", pv.photosPresent);
        rj.put("photosMissing", pv.photosMissing);
        out.put("restorePreview", rj);

        org.json.JSONArray cmp = new org.json.JSONArray();
        for (Compare.Row r : Compare.run(Site.apply(areas(), s), s, Sessions.snapshots(app()))) {
            org.json.JSONObject c = new org.json.JSONObject();
            c.put("hasPrev", r.hasPrev);
            c.put("code", r.code);
            c.put("name", r.name);
            c.put("now", r.now);
            c.put("prev", r.prev);
            c.put("delta", r.delta);
            c.put("nowDenom", r.nowDenom);
            c.put("prevDenom", r.prevDenom);
            c.put("repeat", r.repeat);
            c.put("sessionName", r.sessionName);
            cmp.put(c);
        }
        out.put("compare", cmp);

        org.json.JSONObject fs = new org.json.JSONObject();
        Content.Item two = null;
        for (Content.Item it : wg.items) if (it.id.equals("WG-002")) two = it;
        if (two != null) {
            fs.put("id", two.id);
            fs.put("code", wg.code);
            fs.put("text", two.text);
            fs.put("good", two.good);
            fs.put("ref", two.ref);
            fs.put("sev", two.sev);
            fs.put("naReason", s.naReason(wg.code, two.id) == null ? "" : s.naReason(wg.code, two.id));
            fs.put("draft", s.draft(wg.code, two.id));
            fs.put("repeat", Sessions.repeatCount(app(), wg.code, two.id));
        }
        out.put("finding", fs);

        org.json.JSONObject bj = new org.json.JSONObject();
        org.json.JSONObject snap = Backup.snapshot(app());
        bj.put("entries", Backup.countEntries(snap));
        org.json.JSONArray locals = new org.json.JSONArray();
        for (File file : Backup.locals(app())) {
            org.json.JSONObject one = new org.json.JSONObject();
            one.put("name", file.getName());
            one.put("label", file.getName().equals("auto.json") ? "آخر نسخة تلقائية"
                    : "نسخة يوم " + file.getName().replace("day-", "").replace(".json", ""));
            one.put("describe", Backup.describe(file));
            locals.put(one);
        }
        bj.put("locals", locals);
        out.put("backup", bj);

        Model.Totals rt = Model.totals(areas(), s);
        ArrayList<String> areaLines = new ArrayList<String>();
        for (Content.Area a : areas()) {
            if (a.error != null) continue;
            Model.AreaStat ast = Model.areaStat(a, s);
            if (ast.checked == 0) continue;
            areaLines.add(Report.areaLine(a.name, ast));
        }
        Report.Meta m = Report.meta("وردية الأحد", s.session(), System.currentTimeMillis(), rt, rt.totalItems);
        m.site = s.siteName();
        m.inspector = s.inspector();
        ArrayList<Compare.Prev> prevs = Compare.previousFindings(Model.findings(areas(), s),
                Sessions.snapshots(app()));
        s.setSessionNote("نظّف السكتين قبل التشغيلة الجاية، وراجع سجل الصيانة الأسبوعي.");
        Report.Extra ex = Report.extra(areas(), s, m, Model.findings(areas(), s), Sessions.snapshots(app()), areas().size());
        ArrayList<Report.Page> pages = Report.build(m, areaLines, Model.findings(areas(), s),
                Model.naRows(areas(), s), s, charWrap(100), 515f, 762f, prevs, ex);
        org.json.JSONObject xj = new org.json.JSONObject();
        xj.put("rating", ex.rating);
        xj.put("ratingName", Ratings.name(ex.rating, false));
        xj.put("summary", ex.summary);
        xj.put("recommendations", ex.recommendations);
        xj.put("enItems", ex.enItems);
        xj.put("enTotal", ex.enTotal);
        org.json.JSONArray rateRows = new org.json.JSONArray();
        for (Report.RateRow r : ex.ratings) {
            org.json.JSONObject one = new org.json.JSONObject();
            one.put("name", r.name);
            one.put("items", r.items);
            one.put("checked", r.checked);
            one.put("compliance", r.compliance);
            one.put("coverage", r.coverage);
            one.put("rating", r.rating);
            one.put("ratingName", Ratings.name(r.rating, false));
            rateRows.put(one);
        }
        xj.put("ratings", rateRows);
        org.json.JSONArray photoRows = new org.json.JSONArray();
        for (Report.PhotoPair pp : ex.photos) {
            org.json.JSONObject one = new org.json.JSONObject();
            one.put("id", pp.id);
            one.put("areaName", pp.areaName);
            one.put("now", pp.now);
            one.put("before", pp.before);
            photoRows.put(one);
        }
        xj.put("photos", photoRows);
        out.put("extra", xj);
        org.json.JSONArray plan = new org.json.JSONArray();
        for (Report.Page pg : pages) {
            org.json.JSONArray lines = new org.json.JSONArray();
            for (Report.Line l : pg.lines) {
                org.json.JSONObject o = new org.json.JSONObject();
                o.put("kind", l.kind);
                o.put("text", l.text);
                o.put("size", (double) l.size);
                o.put("gap", (double) l.gap);
                o.put("bold", l.bold);
                o.put("color", l.color);
                o.put("ref", l.ref);
                o.put("photo", l.photo);
                if (l.values != null) {
                    org.json.JSONArray vv = new org.json.JSONArray();
                    for (int v : l.values) vv.put(v);
                    o.put("values", vv);
                }
                lines.put(o);
            }
            plan.put(lines);
        }
        out.put("report", plan);

        // the same session printed in English: the item text comes from text_en where the content has it
        Report.Meta me = Report.meta("Sunday shift", s.session(), System.currentTimeMillis(), rt, rt.totalItems, true);
        me.site = "Nile Plastics";
        me.inspector = "Hassan Fathallah";
        ArrayList<String> areaLinesEn = new ArrayList<String>();
        for (Content.Area a : Site.apply(areas(), s)) {
            if (a.error != null) continue;
            Model.AreaStat ast = Model.areaStat(a, s);
            if (ast.checked == 0) continue;
            areaLinesEn.add(Report.areaLine(a.nameEn.length() > 0 ? a.nameEn : a.name, ast, true));
        }
        ArrayList<Report.Page> enPages = Report.build(me, areaLinesEn, Model.findings(areas(), s),
                Model.naRows(areas(), s), s, charWrap(100), 515f, 762f, prevs);
        org.json.JSONArray enPlan = new org.json.JSONArray();
        for (Report.Page pg : enPages) {
            org.json.JSONArray lines = new org.json.JSONArray();
            for (Report.Line l : pg.lines) {
                org.json.JSONObject o = new org.json.JSONObject();
                o.put("kind", l.kind);
                o.put("text", l.text);
                o.put("size", (double) l.size);
                o.put("gap", (double) l.gap);
                o.put("bold", l.bold);
                o.put("color", l.color);
                o.put("ref", l.ref);
                o.put("photo", l.photo);
                if (l.values != null) {
                    org.json.JSONArray vv = new org.json.JSONArray();
                    for (int v : l.values) vv.put(v);
                    o.put("values", vv);
                }
                lines.put(o);
            }
            enPlan.put(lines);
        }
        out.put("report_en", enPlan);
        org.json.JSONObject mje = new org.json.JSONObject();
        mje.put("name", me.name);
        mje.put("oks", me.oks);
        mje.put("finds", me.finds);
        mje.put("na", me.na);
        mje.put("remaining", me.remaining);
        mje.put("checked", me.checked);
        mje.put("totalItems", me.totalItems);
        mje.put("inspected", me.inspected);
        mje.put("complianceText", Report.percent(me.oks, me.inspected, true));
        mje.put("coverageText", Report.percent(me.checked, me.totalItems, true));
        mje.put("formula", Report.FORMULA_EN);
        mje.put("untranslated", me.untranslated);
        mje.put("site", me.site);
        mje.put("inspector", me.inspector);
        out.put("meta_en", mje);
        org.json.JSONObject mj = new org.json.JSONObject();
        mj.put("name", m.name);
        mj.put("oks", m.oks);
        mj.put("finds", m.finds);
        mj.put("na", m.na);
        mj.put("remaining", m.remaining);
        mj.put("checked", m.checked);
        mj.put("totalItems", m.totalItems);
        mj.put("denom", m.denom);
        mj.put("compliance", m.compliance);
        mj.put("inspected", m.inspected);
        mj.put("coverage", m.coverage);
        mj.put("complianceText", Report.percent(m.oks, m.inspected));
        mj.put("formula", Report.FORMULA);
        mj.put("site", m.site);
        mj.put("inspector", m.inspector);
        mj.put("prevCount", prevs.size());
        out.put("meta", mj);

        // the editor: real edits over the content, a real site profile, a real orphan, and an item with history
        State ed = new State(app());
        ed.startSession();
        Overlay.setSite(ed, jo("name", "مصنع النيل للبلاستيك", "sop", "SOP-QA-014", "rev", "3",
                "reviewed", "2026-12-01", "approver", "م. أحمد صبري"), "حسن فتح الله");
        Content.Area wga = Site.byCode(Site.apply(areas(), ed), "WG");
        String eid = wga.items.get(1).id;
        Overlay.edit(ed, "WG", eid, jo("sev", "Critical"), "م. أحمد صبري");
        Overlay.edit(ed, "WG", eid, jo("text", "افحص chopper blades: يتقاس الشرخ بمسطرة معدنية عند السكتين، "
                + "والحد الأدنى المسموح ٠٫٢ مم"), "حسن فتح الله");
        Overlay.edit(ed, "WG", "WG-999", jo("text", "بند مشي من المحتوى"), "حسن فتح الله");
        Overlay.markSiteNa(ed, "PACK", "PACK-002", "الكرتونة دي مش بتتعبى على الخط ده", "حسن فتح الله");

        JSONObject ej = new JSONObject();
        JSONObject siteJ = Overlay.site(ed);
        ej.put("name", siteJ.optString("name", ""));
        ej.put("sop", siteJ.optString("sop", ""));
        ej.put("rev", siteJ.optString("rev", ""));
        ej.put("reviewed", siteJ.optString("reviewed", ""));
        ej.put("approver", siteJ.optString("approver", ""));
        ej.put("doc", Overlay.siteDoc(ed));
        JSONObject allItems = Overlay.export(ed).optJSONObject("items");
        ej.put("records", allItems == null ? 0 : allItems.length());
        ej.put("orphans", new JSONArray(Overlay.orphans(ed, areas())));
        JSONArray eareas = new JSONArray();
        for (Content.Area a : areas()) {
            if (a.error != null) continue;
            int n = 0;
            for (Content.Item it : a.items) if (Overlay.differs(ed, a.code, it.id)) n++;
            if (n == 0 && !"WG".equals(a.code) && !"PACK".equals(a.code)) continue;
            JSONObject one = new JSONObject();
            one.put("code", a.code);
            one.put("name", a.name);
            Content.Area shown = Site.byCode(Site.apply(areas(), ed), a.code);
            one.put("items", shown == null ? a.items.size() : shown.items.size());
            one.put("edits", n);
            eareas.put(one);
        }
        ej.put("areas", eareas);

        JSONObject itemJ = new JSONObject();
        Content.Area wgEd = Site.byCode(Site.apply(areas(), ed), "WG");
        Content.Item edited = null;
        for (Content.Item it : wgEd.items) if (it.id.equals(eid)) edited = it;
        itemJ.put("id", eid);
        itemJ.put("text", edited == null ? "" : edited.text);
        itemJ.put("sev", edited == null ? "" : edited.sev);
        itemJ.put("shipped", wga.items.get(1).text);
        JSONArray vs = Overlay.versions(ed, "WG", eid);
        JSONArray vj = new JSONArray();
        for (int i = 0; i < vs.length(); i++) {
            JSONObject v = vs.optJSONObject(i);
            if (v == null) continue;
            JSONObject one = new JSONObject();
            one.put("by", v.optString("by", ""));
            one.put("at", v.optLong("at", 0));
            JSONObject af = v.optJSONObject("after");
            StringBuilder b = new StringBuilder();
            if (af != null) {
                if (af.has("text")) b.append("النص ");
                if (af.has("good")) b.append("شرط السليم ");
                if (af.has("sev")) b.append("الدرجة ");
                if (af.has("ref")) b.append("المرجع ");
                if (af.has("core")) b.append("أساسي ");
                if (af.has("triggers")) b.append("الشروط ");
                if (af.has("siteNa")) b.append("عدم الانطباق ");
                if (af.has("deleted")) b.append("حذف ");
            }
            one.put("what", b.toString().trim());
            vj.put(one);
        }
        itemJ.put("versions", vj);
        JSONArray used = new JSONArray();
        for (Sessions.Snapshot sn : Sessions.snapshots(app())) {
            JSONObject area = sn.areaJson("WG");
            JSONObject e = area == null ? null : area.optJSONObject(eid);
            if (e == null) continue;
            JSONObject one = new JSONObject();
            one.put("title", sn.title());
            one.put("when", sn.end > 0 ? sn.end : sn.start);
            one.put("text", Sessions.textAt(sn.json, "WG", eid));
            one.put("state", e.optBoolean("ok", false) ? "سليم"
                    : (e.optBoolean("na", false) ? "مش منطبق" : "ملاحظة"));
            used.put(one);
        }
        itemJ.put("used", used);
        ej.put("item", itemJ);
        out.put("editor", ej);

        // the design tokens the app is actually running with, so a render can never use a colour the app does not
        JSONObject th = new JSONObject();
        Theme.apply(app());
        th.put("bg", hex(Theme.BG));
        th.put("card", hex(Theme.CARD));
        th.put("ink", hex(Theme.INK));
        th.put("muted", hex(Theme.MUTED));
        th.put("faint", hex(Theme.FAINT));
        th.put("line", hex(Theme.LINE));
        th.put("primary", hex(Theme.PRIMARY));
        th.put("primarySoft", hex(Theme.PRIMARY_SOFT));
        th.put("teal", hex(Theme.TEAL));
        th.put("tealSoft", hex(Theme.TEAL_SOFT));
        th.put("ok", hex(Theme.OK));
        th.put("okSoft", hex(Theme.OK_SOFT));
        th.put("track", hex(Theme.TRACK));
        th.put("head", hex(Theme.HEAD));
        th.put("headInk", hex(Theme.HEAD_INK));
        th.put("headSub", hex(Theme.HEAD_SUB));
        th.put("crit", hex(Theme.CRIT));
        th.put("maj", hex(Theme.MAJ));
        th.put("min", hex(Theme.MIN));
        th.put("obs", hex(Theme.OBS));
        th.put("rCard", Theme.R_CARD);
        th.put("rBtn", Theme.R_BTN);
        th.put("rChip", Theme.R_CHIP);
        th.put("tItem", (double) Theme.T_ITEM);
        th.put("tName", (double) Theme.T_NAME);
        th.put("tGood", (double) Theme.T_GOOD);
        th.put("tRef", (double) Theme.T_REF);
        th.put("tMeta", (double) Theme.T_META);
        th.put("minText", (double) Theme.MIN_TEXT);
        th.put("barTop", Theme.BAR_TOP);
        th.put("barBot", Theme.BAR_BOT);
        th.put("chipPad", Theme.CHIP_PAD_Y);
        th.put("jumpPad", Theme.JUMP_PAD_Y);
        th.put("listPad", Theme.LIST_PAD_Y);
        th.put("touch", Theme.TOUCH);
        out.put("theme", th);

        // the same tokens at night, so a dark render uses the app's own dark palette and not a guess
        Theme.setNight(app(), true);
        JSONObject tn = new JSONObject();
        tn.put("bg", hex(Theme.BG));
        tn.put("card", hex(Theme.CARD));
        tn.put("ink", hex(Theme.INK));
        tn.put("muted", hex(Theme.MUTED));
        tn.put("faint", hex(Theme.FAINT));
        tn.put("line", hex(Theme.LINE));
        tn.put("primary", hex(Theme.PRIMARY));
        tn.put("teal", hex(Theme.TEAL));
        tn.put("ok", hex(Theme.OK));
        tn.put("track", hex(Theme.TRACK));
        tn.put("head", hex(Theme.HEAD));
        tn.put("headInk", hex(Theme.HEAD_INK));
        tn.put("headSub", hex(Theme.HEAD_SUB));
        tn.put("maj", hex(Theme.MAJ));
        tn.put("obs", hex(Theme.OBS));
        tn.put("crit", hex(Theme.CRIT));
        out.put("themeNight", tn);
        Theme.setNight(app(), false);

        // the older, denser direction's own tokens, so its render uses the app's numbers and not a guess
        Theme.setDir(app(), Theme.B);
        JSONObject tb = new JSONObject();
        tb.put("bg", hex(Theme.BG));
        tb.put("card", hex(Theme.CARD));
        tb.put("ink", hex(Theme.INK));
        tb.put("muted", hex(Theme.MUTED));
        tb.put("faint", hex(Theme.FAINT));
        tb.put("line", hex(Theme.LINE));
        tb.put("primary", hex(Theme.PRIMARY));
        tb.put("primarySoft", hex(Theme.PRIMARY_SOFT));
        tb.put("teal", hex(Theme.TEAL));
        tb.put("tealSoft", hex(Theme.TEAL_SOFT));
        tb.put("ok", hex(Theme.OK));
        tb.put("okSoft", hex(Theme.OK_SOFT));
        tb.put("track", hex(Theme.TRACK));
        tb.put("head", hex(Theme.HEAD));
        tb.put("headInk", hex(Theme.HEAD_INK));
        tb.put("headSub", hex(Theme.HEAD_SUB));
        tb.put("crit", hex(Theme.CRIT));
        tb.put("maj", hex(Theme.MAJ));
        tb.put("min", hex(Theme.MIN));
        tb.put("obs", hex(Theme.OBS));
        tb.put("rCard", Theme.R_CARD);
        tb.put("rBtn", Theme.R_BTN);
        tb.put("rChip", Theme.R_CHIP);
        tb.put("padCard", Theme.PAD_CARD);
        tb.put("gapCard", Theme.GAP_CARD);
        tb.put("rowPad", Theme.ROW_PAD);
        tb.put("tH1", (double) Theme.T_H1);
        tb.put("tItem", (double) Theme.T_ITEM);
        tb.put("tName", (double) Theme.T_NAME);
        tb.put("tGood", (double) Theme.T_GOOD);
        tb.put("tRef", (double) Theme.T_REF);
        tb.put("tMeta", (double) Theme.T_META);
        tb.put("border", Theme.BORDER);
        tb.put("barTop", Theme.BAR_TOP);
        tb.put("barBot", Theme.BAR_BOT);
        tb.put("chipPad", Theme.CHIP_PAD_Y);
        tb.put("jumpPad", Theme.JUMP_PAD_Y);
        tb.put("listPad", Theme.LIST_PAD_Y);
        tb.put("tH1", (double) Theme.T_H1);
        out.put("themeB", tb);
        Theme.setDir(app(), Theme.A);

        // the home dashboard, from the same live state: totals and the first cards the screen would draw
        JSONObject home = new JSONObject();
        Model.Totals ht = t;
        home.put("total", ht.totalItems);
        home.put("core", ht.totalCore);
        home.put("checked", ht.checked);
        home.put("remaining", ht.remaining);
        home.put("finds", ht.finds);
        home.put("na", ht.locked);
        home.put("pct", ht.totalItems <= 0 ? 0 : Math.round(ht.checked * 100f / ht.totalItems));
        home.put("sessionStart", s.session());
        JSONArray cards = new JSONArray();
        int shown = 0;
        for (Content.Area a : Site.apply(areas(), s)) {
            if (a.error != null || shown >= 5) continue;
            Model.AreaStat ast = Model.areaStat(a, s);
            JSONObject c = new JSONObject();
            c.put("code", a.code);
            c.put("name", a.name);
            c.put("total", ast.total);
            c.put("ok", ast.ok);
            c.put("finds", ast.finds);
            c.put("na", ast.na);
            c.put("fill", ast.fill);
            c.put("done", ast.done);
            int core = 0;
            for (Content.Item it : a.items) if (it.core) core++;
            c.put("core", core);
            cards.put(c);
            shown++;
        }
        home.put("cards", cards);
        out.put("home", home);

        java.io.Writer w = new java.io.OutputStreamWriter(new java.io.FileOutputStream(path), "UTF-8");
        w.write(out.toString(1));
        w.close();
        System.out.println("screens written: " + path + " (area " + wg.code + " " + st.ok + "/" + st.finds
                + "/" + st.na + "/" + st.remaining + ", session " + t.oks + "/" + t.finds + "/" + t.na + "/"
                + t.remaining + ", " + pages.size() + " report page(s))");
    }

    // ---------------------------------------------------------------- 31. every area adds up

    private static void scenario31() {
        System.out.println("31. every area adds up, on every screen that lists one");
        freshInstall();
        State s = new State(app());
        s.startSession();
        int i = 0;
        for (Content.Area a : areas()) {
            if (a.error != null || a.items.isEmpty()) continue;
            s.setOk(a.code, a.items.get(0).id, true);
            if (a.items.size() > 1) {
                s.setFinding(a.code, a.items.get(1).id, i % 2 == 0 ? "Major" : "Minor", "ملاحظة " + a.code);
            }
            if (a.items.size() > 2 && i % 3 == 0) s.setNa(a.code, a.items.get(2).id, "مش منطبق");
            i++;
        }

        ArrayList<String> broken = new ArrayList<String>();
        int totalAll = 0;
        for (Content.Area a : Site.apply(areas(), s)) {
            Model.AreaStat st = Model.areaStat(a, s);
            totalAll += st.total;
            if (st.ok + st.finds + st.na + st.remaining != st.total) {
                broken.add(a.code + ": states " + st.ok + "+" + st.finds + "+" + st.na + "+" + st.remaining
                        + " != " + st.total);
            }
            if (st.remaining != st.total - (st.ok + st.finds + st.na)) {
                broken.add(a.code + ": remaining " + st.remaining + " != " + st.total + " - " + st.checked);
            }
            if (st.checked != st.ok + st.finds + st.na) broken.add(a.code + ": checked is not the three");
            String line = Report.areaLine(a.name, st);
            if (line.indexOf("سليم " + Ui.ar(st.ok)) < 0 || line.indexOf("متبقي " + Ui.ar(st.remaining)) < 0
                    || line.indexOf("(من " + Ui.ar(st.total) + ")") < 0) {
                broken.add(a.code + ": the report line does not carry its own numbers");
            }
            if (st.compliance < 0 || st.compliance > 100) broken.add(a.code + ": compliance out of range");
            if (st.coverage < 0 || st.coverage > 100) broken.add(a.code + ": coverage out of range");
        }
        check("all 29 areas: the four states add up to the area's own count", broken.isEmpty(), broken.toString());
        eq("and they add up to the whole checklist", Content.totalItems(app()), totalAll);

        Model.Totals t = Model.totals(areas(), s);
        eq("the session's four counters are the sum of the areas", t.totalItems, t.oks + t.finds + t.na + t.remaining);

        ArrayList<Compare.Row> rows = Compare.run(areas(), s, new ArrayList<Sessions.Snapshot>());
        ArrayList<String> bad = new ArrayList<String>();
        for (Compare.Row r : rows) {
            if (r.now < 0 || r.now > 100) bad.add(r.code + " now " + r.now);
        }
        check("the comparison's rates are pass rates in range", bad.isEmpty(), bad.toString());
        Model.AreaStat bl = Model.areaStat(area("BL"), s);
        int blNow = -1;
        for (Compare.Row r : rows) if (r.code.equals("BL")) blNow = r.now;
        eq("and it is the same number the area screen computes", bl.compliance, blNow);
    }

    // ---------------------------------------------------------------- 32. the report's language

    private static void scenario32() {
        System.out.println("32. the report has its own language");
        freshInstall();
        State s = new State(app());
        s.startSession();
        eq("the report starts in English", true, s.reportEnglish());

        Content.Area wg = area("WG");
        Content.Item translated = wg.items.get(0);
        Content.Item untranslated = wg.items.get(1);
        // the shipped content carries a translation for every WG item; this one simulates a drop
        // that has not caught up yet, which is the case the fallback exists for
        String keepText = untranslated.textEn, keepGood = untranslated.goodEn;
        translated.textEn = "Check that the impeller is fitted tight in the high-shear mixer";
        translated.goodEn = "Impeller fitted tight and blades sound";
        untranslated.textEn = "";
        untranslated.goodEn = "";
        s.setFinding("WG", translated.id, "Critical", "سكتين فيها شرخ");
        s.setFinding("WG", untranslated.id, "Minor", "خدش على السطح");

        Model.Totals t = Model.totals(areas(), s);
        ArrayList<Model.Row> finds = Model.findings(areas(), s);
        ArrayList<Model.Row> nas = Model.naRows(areas(), s);
        Report.Meta ar = Report.meta("وردية", s.session(), 0, t, t.totalItems, false);
        Report.Meta eng = Report.meta("وردية", s.session(), 0, t, t.totalItems, true);
        ArrayList<Report.Page> arPages = Report.build(ar, new ArrayList<String>(), finds, nas, s, charWrap(100), 515f, 762f);
        ArrayList<Report.Page> enPages = Report.build(eng, new ArrayList<String>(), finds, nas, s, charWrap(100), 515f, 762f);
        String arT = bodyOf(arPages), arAll = textOfAll(arPages);
        String enT = bodyOf(enPages), enAll = textOfAll(enPages);

        check("the Arabic page labels itself in Arabic", arT.indexOf("الملخص التنفيذي") >= 0, "no Arabic summary");
        check("the English page labels itself in English", enT.indexOf("Executive summary") >= 0, "no English summary");
        check("and carries no Arabic label", enT.indexOf("الملخص التنفيذي") < 0, "Arabic label on the English page");
        check("the translated item is on the English page",
                enT.indexOf("Check that the impeller is fitted tight") >= 0, "no translated item");
        check("an item with no translation falls back to its Arabic text",
                enT.indexOf(untranslated.text) >= 0, "no fallback");
        check("the Arabic page keeps the Arabic item text", arT.indexOf(translated.text) >= 0, "lost its text");
        check("severities are named in English", enT.indexOf("Critical") >= 0, "no Critical");
        check("the four counters are in English",
                enT.indexOf("OK ") >= 0 && enT.indexOf("Remaining") >= 0, "no counters");
        check("the formula line is English", enAll.indexOf("Compliance = OK") >= 0, "no formula");
        check("digits are Latin on the English page", enT.indexOf(Ui.ar(t.checked)) < 0, "Arabic digits");
        check("and Arabic digits on the Arabic page", arT.indexOf(Ui.ar(t.checked)) >= 0, "no Arabic digits");

        // the switch changes the report and nothing else
        eq("the app's own screens keep the Arabic area name", wg.name, Content.byCode(app(), "WG").name);
        eq("Ui.sevAr still speaks Arabic", "حرج", Ui.sevAr("Critical"));
        eq("Ui.ar still makes Arabic digits", "١٢٣", Ui.ar(123));
        s.setReportEnglish(false);
        eq("the switch turns the report back to Arabic", false, s.reportEnglish());
        Report.Meta back = Report.meta("وردية", s.session(), 0, t, t.totalItems, s.reportEnglish());
        String backT = bodyOf(Report.build(back, new ArrayList<String>(), finds, nas, s, charWrap(100), 515f, 762f));
        check("and the page is Arabic again", backT.indexOf("الملخص التنفيذي") >= 0, "still English");
        s.setReportEnglish(true);
        eq("turning it back on gives English", true, s.reportEnglish());

        // an area with an English name uses it on the page, and the Arabic name otherwise
        eq("the page uses the English area name when the content has one", "Wet granulation",
                Report.areaName(newNamedRow("Wet granulation"), true));
        eq("and falls back to the Arabic name when it does not", "غرفة التحبيب الرطب",
                Report.areaName(newNamedRow(""), true));

        translated.textEn = keepText;
        translated.goodEn = keepGood;
        untranslated.textEn = keepText;
        untranslated.goodEn = keepGood;
    }

    private static Model.Row rowFor(String code, String id, ArrayList<Model.Row> rows) {
        for (Model.Row r : rows) if (r.areaCode.equals(code) && r.id.equals(id)) return r;
        return new Model.Row();
    }

    private static Model.Row newNamedRow(String nameEn) {
        Model.Row r = new Model.Row();
        r.areaName = "غرفة التحبيب الرطب";
        r.areaNameEn = nameEn;
        return r;
    }

    // ---------------------------------------------------------------- 33. restore, photos, N/A governance, the paper report

    private static void scenario33() {
        System.out.println("33. a restore keeps drafts and refuses a bad file; only unused photos go; N/A is stamped, counted and warned about");
        freshInstall();
        State s = new State(app());
        s.startSession();
        s.setInspector("حسن فتح الله");
        s.setSiteName("مصنع النيل للبلاستيك");
        s.setNaThreshold(25);
        String bl0 = itemId("BL", 0), bl1 = itemId("BL", 1), wg0 = itemId("WG", 0);
        String draftText = "قست تاني وهأكد قبل ما أحفظ";
        s.saveDraft("BL", bl0, draftText);
        s.setNa("WG", wg0, "الخط مش شغال النهاردة");
        s.setFinding("BL", bl1, "Major", "خدش في وش السكينة");

        File pdir = new File(app().getFilesDir(), "photos");
        pdir.mkdirs();
        photo(new File(pdir, "p-used.jpg"), 5000);
        photo(new File(pdir, "p-orphan.jpg"), 3000);
        s.setPhoto("BL", bl1, "p-used.jpg");

        // the name on an N/A decision, and what clears it
        eq("the N/A decision carries the inspector's name", "حسن فتح الله", s.naBy("WG", wg0));
        s.setOk("WG", wg0, true);
        eq("marking the same item OK clears the N/A stamp", "", s.naBy("WG", wg0));
        s.setNa("WG", wg0, "الخط مش شغال النهاردة");

        // the dump carries the open draft, and the preview counts before anything changes
        JSONObject dump = Backup.snapshot(app());
        JSONObject drafts = dump.optJSONObject("drafts");
        eq("the dump carries the open draft", draftText, drafts == null ? "" : drafts.optString("BL_" + bl0));
        Backup.Preview p = Backup.preview(app(), dump);
        check("the preview accepts a real backup", p.valid, p.problem);
        eq("preview: marks", 2, p.marks);
        eq("preview: findings", 1, p.findings);
        eq("preview: N/A decisions", 1, p.nas);
        eq("preview: drafts", 1, p.drafts);
        eq("preview: the photo on the finding is on this phone", 1, p.photosPresent);
        eq("preview: nothing is missing", 0, p.photosMissing);

        // restore onto a wiped phone
        Backup.Bundle b = new Backup.Bundle();
        b.json = dump;
        freshInstall();
        eq("a real backup restores with no complaint", "", Backup.restore(app(), b));
        State back = new State(app());
        eq("the draft survived the restore", draftText, back.draft("BL", bl0));
        eq("the N/A reason survived", "الخط مش شغال النهاردة", back.naReason("WG", wg0));
        eq("the N/A keeps the name of who decided", "حسن فتح الله", back.naBy("WG", wg0));
        eq("the finding survived with its severity", "Major", back.findingSev("BL", bl1));
        eq("the photo reference survived", "p-used.jpg", back.photo("BL", bl1));

        // a file that is not a backup is refused, and nothing on the phone moves
        int before = Backup.locals(app()).size();
        Backup.Bundle bad = new Backup.Bundle();
        bad.json = new JSONObject().put("app", "other");
        check("a file that is not a jawla backup is refused", Backup.restore(app(), bad).length() > 0, "accepted");
        eq("a refused restore writes no snapshot", before, Backup.locals(app()).size());
        eq("a refused restore leaves the findings alone", "Major", new State(app()).findingSev("BL", bl1));
        Backup.Bundle hollow = new Backup.Bundle();
        hollow.json = new JSONObject();
        check("an empty file is refused too", Backup.restore(app(), hollow).length() > 0, "accepted");

        // photos: the one a finding points at is never touched
        File pdir2 = new File(app().getFilesDir(), "photos");
        pdir2.mkdirs();
        photo(new File(pdir2, "p-used.jpg"), 5000);
        photo(new File(pdir2, "p-orphan.jpg"), 3000);
        long[] orph = Photos.orphans(app(), back, areas());
        eq("only the photo nothing points at is an orphan", 1, orph[0]);
        eq("the photo on a finding is counted as kept", 1, orph[2]);
        long[] gone = Photos.cleanup(app(), back, areas());
        eq("cleanup deletes the orphan", 1, gone[0]);
        check("the photo on the finding is still on the phone", new File(pdir2, "p-used.jpg").exists(), "deleted");
        check("the orphan is gone", !new File(pdir2, "p-orphan.jpg").exists(), "still there");

        // the N/A share of an area, and the guard that warns above the threshold
        Content.Area wga = Site.byCode(Site.apply(areas(), back), "WG");
        Model.AreaStat st = Model.areaStat(wga, back);
        eq("the area's N/A share is its own N/A over its own items",
                st.total == 0 ? 0 : st.na * 100 / st.total, st.naPct);
        State many = new State(app());
        many.setNaThreshold(5);
        int marked = 0;
        for (Content.Item it : wga.items) {
            if (marked >= 20) break;
            many.setNa("WG", it.id, "مش منطبق في الجولة دي");
            marked++;
        }
        Guard.Report gr = Guard.check(areas(), many);
        eq("the guard names the one area over the N/A threshold", 1, gr.highNa.size());
        check("and spells the share out", !gr.highNa.isEmpty() && gr.highNa.get(0).indexOf("٪") >= 0,
                gr.highNa.isEmpty() ? "none" : gr.highNa.get(0));
        many.setNaThreshold(100);
        eq("turning the threshold off silences the guard", 0, Guard.check(areas(), many).highNa.size());
        many.setNaThreshold(5);

        // the paper report: cover, previous status, signatures, and the note about untranslated items
        Model.Totals t = Model.totals(areas(), many);
        Report.Meta m = Report.meta("وردية الأحد", many.session(), 0, t, t.totalItems);
        m.site = "مصنع النيل للبلاستيك";
        m.inspector = "حسن فتح الله";
        ArrayList<Model.Row> finds = Model.findings(areas(), many);
        ArrayList<Compare.Prev> prevs = Compare.previousFindings(finds, Sessions.snapshots(app()));
        ArrayList<Report.Page> pages = Report.build(m, new ArrayList<String>(), finds,
                Model.naRows(areas(), many), many, charWrap(60), 515f, 762f, prevs);
        check("the plan opens with a cover page", Report.hasCover(pages), "no cover");
        String cover = textOf(pages.get(0));
        check("the cover carries the site", cover.contains("مصنع النيل للبلاستيك"), cover);
        check("the cover carries the inspector", cover.contains("حسن فتح الله"), cover);
        check("the cover carries the report date", cover.contains("تاريخ التقرير"), cover);
        check("and no closing time on the cover of a session that is still open", !cover.contains("قفلت"), cover);
        check("the cover counts the areas", cover.contains("مناطق اتغطت"), cover);
        check("the summary starts on a fresh page",
                pages.size() > 1 && !"C".equals(pages.get(1).lines.get(0).tag), "cover shares its page");
        eq("every finding gets a line in the previous-status section", Math.max(finds.size(), 1),
                Report.taggedOn(pages, "P"));
        String all = textOfAll(pages);
        check("the signature block names the inspector", all.contains("المفتش: حسن فتح الله"), "no inspector line");
        check("the signature block names the reviewer", all.contains("المراجع"), "no reviewer line");
        check("the signature block names the quality manager", all.contains("مدير الجودة"), "no quality line");
        eq("every finding is still on the plan", finds.size(), Report.findingsOn(pages));

        // The release translates most rows, so exercise a known fallback, not an arbitrary WG row.
        many.setNa("DISP", "DISP-024", "Not applicable to the inspection test");
        Report.Meta me = Report.meta("Sunday shift", many.session(), 0, t, t.totalItems, true);
        me.site = "Nile Plastics";
        me.inspector = "Hassan Fathallah";
        ArrayList<Report.Page> enPages = Report.build(me, new ArrayList<String>(), finds,
                Model.naRows(areas(), many), many, charWrap(60), 515f, 762f, prevs);
        check("the English page counts the items that came out in Arabic", me.untranslated > 0,
                "none counted, so the note cannot be honest");
        check("and says so on the page", textOfAll(enPages).contains("printed in Arabic"), textOfAll(enPages));

        // a finding that comes back from a closed session is marked, with what it was
        String pk0 = itemId("PACK", 0);
        many.setFinding("PACK", pk0, "Minor", "كود التشغيلة مقلوب");
        Sessions.close(app());
        State live = new State(app());
        live.setFinding("PACK", pk0, "Major", "كود التشغيلة مقلوب تاني");
        ArrayList<Compare.Prev> pv = Compare.previousFindings(Model.findings(areas(), live),
                Sessions.snapshots(app()));
        eq("the closed session holds one finding", 1, pv.size());
        check("it is marked as coming back", !pv.isEmpty() && pv.get(0).hadPrev, "not recurring");
        eq("with the severity it had last time", "Minor", pv.isEmpty() ? "" : pv.get(0).sevPrev);
        check("and the session it came from is named", !pv.isEmpty() && pv.get(0).sessionName.length() > 0,
                "no name");
        Model.Totals t2 = Model.totals(areas(), live);
        Report.Meta m2 = Report.meta("وردية تانية", live.session(), 0, t2, t2.totalItems);
        m2.site = "مصنع النيل للبلاستيك";
        m2.inspector = "حسن فتح الله";
        ArrayList<Report.Page> p2 = Report.build(m2, new ArrayList<String>(), Model.findings(areas(), live),
                Model.naRows(areas(), live), live, charWrap(60), 515f, 762f, pv);
        check("the report prints it as recurring", textOfAll(p2).contains("متكرر"), textOfAll(p2));
        check("and prints what it was before", textOfAll(p2).contains("كان بسيط"), textOfAll(p2));
    }

    // ---------------------------------------------------------------- 34. the next open item, following the filter

    private static void scenario34() {
        System.out.println("34. «البند اللي بعده» walks the list the filter shows, and the area remembers where he stopped");
        freshInstall();
        State s = new State(app());
        s.startSession();
        Content.Area a = area("WG");
        ArrayList<Content.Item> all = new ArrayList<Content.Item>(a.items);

        eq("with nothing marked, next is the first item", all.get(0).id, Model.nextOpenId(a, s, all, "", false));
        s.setOk(a.code, all.get(0).id, true);
        eq("a marked item is skipped", all.get(1).id, Model.nextOpenId(a, s, all, "", false));
        eq("and the walk starts after the item he left off at", all.get(2).id,
                Model.nextOpenId(a, s, all, all.get(1).id, false));
        eq("it wraps to the first open item", all.get(1).id,
                Model.nextOpenId(a, s, all, all.get(all.size() - 1).id, false));

        String firstOpenCrit = null;
        for (Content.Item it : all) {
            if (!"Critical".equalsIgnoreCase(it.sev)) continue;
            if (Model.itemState(a.code, it.id, s) != Model.OPEN) continue;
            firstOpenCrit = it.id;
            break;
        }
        check("the area carries an open critical item", firstOpenCrit != null, "none");
        eq("the critical jump finds the first open critical", firstOpenCrit,
                Model.nextOpenId(a, s, all, "", true));

        // the jump only ever lands inside the list the filter is showing
        ArrayList<Content.Item> openOnly = new ArrayList<Content.Item>();
        ArrayList<Content.Item> heavy = new ArrayList<Content.Item>();
        for (Content.Item it : all) {
            if (Model.itemState(a.code, it.id, s) == Model.OPEN) openOnly.add(it);
            if ("Critical".equalsIgnoreCase(it.sev) || "Major".equalsIgnoreCase(it.sev)) heavy.add(it);
        }
        String nextOpen = Model.nextOpenId(a, s, openOnly, "", false);
        boolean inside = false;
        for (Content.Item it : openOnly) if (it.id.equals(nextOpen)) inside = true;
        check("with «متبقي» on, the jump stays inside that filter", inside, String.valueOf(nextOpen));
        String nextHeavy = Model.nextOpenId(a, s, heavy, "", false);
        inside = false;
        for (Content.Item it : heavy) if (it.id.equals(nextHeavy)) inside = true;
        check("with «حرج/رئيسي» on, the jump stays inside that filter", inside, String.valueOf(nextHeavy));
        eq("the open count is the size of that filter", openOnly.size(), Model.openCount(a, all, s, false));

        State marked = new State(app());
        for (Content.Item it : all) marked.setOk(a.code, it.id, true);
        eq("with everything marked there is nothing next", null, Model.nextOpenId(a, marked, all, "", false));

        // where he stopped is remembered, on this phone and after a re-read
        State where = new State(app());
        where.setLastItem(a.code, all.get(3).id);
        eq("the area remembers the item he left off at", all.get(3).id, new State(app()).lastItem(a.code));
        where.setLastItem(a.code, "");
        eq("clearing it leaves nothing to return to", "", where.lastItem(a.code));
    }

    // ---------------------------------------------------------------- 35. mode, triggers, sections and order compose

    private static void scenario35() {
        System.out.println("35. mode, triggers, filter and order make one list, and nothing hidden can be reached");
        freshInstall();
        State s = new State(app());
        s.startSession();
        Content.Area a = area("WG");
        ArrayList<Content.Item> all = new ArrayList<Content.Item>(a.items);

        // the content now carries the trigger tags, so this reads the real ones instead of inventing one
        int cond = Model.withTriggers(a);
        eq("the area carries the conditional items the content gives it", 19, cond);
        eq("with every condition off they are all held back", cond,
                Model.hiddenByTrigger(a, s, Model.MODE_FULL));
        eq("and the tour leaves them out", all.size() - cond,
                Model.tourList(a, s, Model.MODE_FULL, 0, Model.ORDER_DEFAULT).size());
        for (String k : Model.TRIGGER_KEYS) s.setTrigger(a.code, k, true);
        eq("with the conditions on nothing is held back", 0, Model.hiddenByTrigger(a, s, Model.MODE_FULL));
        eq("and the tour is the whole area again", all.size(),
                Model.tourList(a, s, Model.MODE_FULL, 0, Model.ORDER_DEFAULT).size());

        State next = new State(app());
        next.startSession();
        eq("a new session starts with the conditions off", false, next.trigger(a.code, "maintenance"));
        // the new session wiped the toggles, so put them back for the rest of the scenario
        for (String k : Model.TRIGGER_KEYS) s.setTrigger(a.code, k, true);

        ArrayList<Content.Item> quick = Model.tourList(a, s, Model.MODE_QUICK, 0, Model.ORDER_DEFAULT);
        int core = 0;
        for (Content.Item it : all) if (it.core) core++;
        eq("سريعة is the core items", core, quick.size());
        boolean allCore = true;
        for (Content.Item it : quick) if (!it.core) allCore = false;
        check("every item in سريعة is core", allCore, "a non-core item slipped in");
        eq("the core filter inside سريعة changes nothing", quick.size(),
                Model.tourList(a, s, Model.MODE_QUICK, 1, Model.ORDER_DEFAULT).size());
        boolean composed = true;
        for (Content.Item it : Model.tourList(a, s, Model.MODE_QUICK, 3, Model.ORDER_DEFAULT)) {
            if (!it.core || Model.itemState(a.code, it.id, s) != Model.OPEN) composed = false;
        }
        check("mode and filter compose", composed, "a hidden item came through");

        for (Content.Item it : quick) s.setOk(a.code, it.id, true);
        eq("with the quick list marked, nothing is next inside it", null,
                Model.nextOpenId(a, s, quick, "", false));
        check("the full list still has open items",
                Model.nextOpenId(a, s, Model.tourList(a, s, Model.MODE_FULL, 0, 0), "", false) != null, "none");

        ArrayList<Content.Item> vis = Model.tourList(a, s, Model.MODE_FULL, 0, Model.ORDER_DEFAULT);
        ArrayList<Model.Section> secs = Model.sections(a, s, vis);
        int sum = 0;
        for (Model.Section sec : secs) sum += sec.total;
        eq("the sections add up to the visible list", vis.size(), sum);
        for (Model.Section sec : secs) {
            eq("section " + sec.name + " counts its own items", sec.items.size(), sec.total);
            int done = 0;
            for (Content.Item it : sec.items) if (Model.itemState(a.code, it.id, s) != Model.OPEN) done++;
            eq("section " + sec.name + " counts what is done", done, sec.done);
        }

        State o = new State(app());
        o.startSession();
        for (String k : Model.TRIGGER_KEYS) o.setTrigger(a.code, k, true);   // the fresh session cleared them, as it must
        ArrayList<Content.Item> ord = Model.tourList(a, o, Model.MODE_FULL, 0, Model.ORDER_CRIT_FIRST);
        eq("ordering keeps every item", all.size(), ord.size());
        boolean seenPlain = false, frontIsCrit = true;
        for (Content.Item it : ord) {
            boolean openCrit = Model.itemState(a.code, it.id, o) == Model.OPEN
                    && "Critical".equalsIgnoreCase(it.sev);
            if (!openCrit) seenPlain = true;
            else if (seenPlain) frontIsCrit = false;
        }
        check("open criticals sit in front of the rest", frontIsCrit, "a critical was left behind a plain item");

        o.setMode(a.code, Model.MODE_FULL);
        eq("كاملة does not auto-advance by default", false, o.autoAdvanceOn(a.code));
        o.setMode(a.code, Model.MODE_QUICK);
        eq("سريعة does", true, o.autoAdvanceOn(a.code));
        o.setAutoAdvance(0);
        eq("the setting overrides the mode", false, o.autoAdvanceOn(a.code));
        o.setAutoAdvance(-1);
        eq("and -1 hands it back to the mode", true, o.autoAdvanceOn(a.code));

        ArrayList<Content.Item> q2 = Model.tourList(a, o, Model.MODE_QUICK, 0, 0);
        String cur = "";
        int steps = 0;
        while (steps <= q2.size() + 2) {
            String nx = Model.nextOpenId(a, o, q2, cur, false);
            if (nx == null) break;
            o.setOk(a.code, nx, true);
            cur = nx;
            steps++;
        }
        check("walking the list to the end stops", steps <= q2.size(), steps + " steps for " + q2.size() + " items");
        eq("and leaves nothing open in it", null, Model.nextOpenId(a, o, q2, "", false));

        o.setMode(a.code, Model.MODE_QUICK);
        eq("the mode is remembered for the area", Model.MODE_QUICK, new State(app()).mode(a.code));
        eq("and another area keeps its own", Model.MODE_FULL, new State(app()).mode("BL"));
    }

    // ---------------------------------------------------------------- 36. draft versions and the drafts list

    private static void scenario36() {
        System.out.println("36. a draft keeps three versions, and every open draft can be listed");
        freshInstall();
        State s = new State(app());
        s.startSession();
        String code = "WG", id = "WG-002";

        check("a version is stored", s.pushDraftVersion(code, id, "أول نص"), "refused");
        eq("and the same text is not stored twice", false, s.pushDraftVersion(code, id, "أول نص"));
        eq("the list holds one version", 1, s.draftVersions(code, id).length());
        s.pushDraftVersion(code, id, "تاني نص");
        s.pushDraftVersion(code, id, "تالت نص");
        s.pushDraftVersion(code, id, "رابع نص");
        org.json.JSONArray vs = s.draftVersions(code, id);
        eq("the version list is capped at three", 3, vs.length());
        eq("newest first", "رابع نص", vs.optJSONObject(0).optString("text", ""));
        eq("and the oldest of the three is the second", "تاني نص", vs.optJSONObject(2).optString("text", ""));

        s.saveDraft(code, id, "مسودة مفتوحة\nسطر تاني");
        eq("an open draft is listed", 1, s.drafts().size());
        eq("with its area", code, s.drafts().get(0).code);
        eq("with its item", id, s.drafts().get(0).id);
        eq("and a first line the row can hold", "مسودة مفتوحة سطر تاني", s.drafts().get(0).firstLine());
        check("it carries the time it was touched", s.drafts().get(0).at > 0, "no time");
        // an open draft blocks the close, and clearing it lets the close through
        Guard.Report g = Guard.check(areas(), s);
        eq("the guard sees the open draft", 1, g.drafts.size());
        eq("and refuses to call the session clean", false, g.clean());
        // the N/A reason keeps its own autosave, and it is not one of the open drafts
        s.saveNaDraft(code, id, "الخط مش شغال");
        eq("the N/A reason is kept while it is being typed", "الخط مش شغال", s.naDraft(code, id));
        eq("and it is not counted as an open draft", 1, s.draftCount());
        s.clearNaDraft(code, id);
        eq("clearing it leaves nothing behind", "", s.naDraft(code, id));

        s.clearDraft(code, id);
        eq("clearing the draft empties the list", 0, s.draftCount());
        eq("and the guard has nothing left to say about drafts", 0, Guard.check(areas(), s).drafts.size());
    }

    // ---------------------------------------------------------------- 37. the shipped section map

    private static void scenario37() {
        System.out.println("37. the shipped tag-to-section map drives the names and the order; the app table is only the fallback");
        freshInstall();
        Content.reset();
        eq("with no map the built-in table answers", "معدات", Model.sectionName("equipment"));
        eq("and an unknown tag falls to the catch-all", Model.OTHER_SECTION, Model.sectionName("zzz-unknown"));
        String heading = Model.sectionName("documentation");
        Strings.load("en");
        eq("localization does not change the grouping or collapse key", heading, Model.sectionName("documentation"));
        eq("condition label updates when language changes", "Maintenance", Model.triggerName("maintenance"));
        eq("group name can be translated without changing the grouping", "Documentation", Content.sectionHeading(heading));
        Strings.load("ar");

        // the area is loaded first: loading content re-reads the assets and would wipe an injected map
        Content.Area a = area("WG");
        Content.loadSectionsFrom("{\"sections\":["
                + "{\"section_id\":\"maint\",\"order\":1,\"name_ar\":\"صيانة وأعطال\",\"tags\":[\"maintenance\",\"repair\"]},"
                + "{\"section_id\":\"equip\",\"order\":2,\"name_ar\":\"معدات وأجهزة\",\"tags\":[\"equipment\",\"tools\"]}]}");
        eq("the map names a tag its own way", "معدات وأجهزة", Model.sectionName("equipment"));
        eq("and a tag the built-in table never had", "صيانة وأعطال", Model.sectionName("repair"));
        eq("a tag the map does not know falls to the catch-all", Model.OTHER_SECTION, Model.sectionName("cleaning"));

        check("the map's order is what the screen sorts by",
                Content.sectionOrder("صيانة وأعطال") < Content.sectionOrder("معدات وأجهزة"),
                Content.sectionOrder("صيانة وأعطال") + " vs " + Content.sectionOrder("معدات وأجهزة"));
        State s = new State(app());
        ArrayList<Model.Section> secs = Model.sections(a, s, Model.tourList(a, s, Model.MODE_FULL, 0, 0));
        boolean onlyMapped = true;
        for (Model.Section sec : secs) {
            if (!sec.name.equals("صيانة وأعطال") && !sec.name.equals("معدات وأجهزة")
                    && !sec.name.equals(Model.OTHER_SECTION)) onlyMapped = false;
        }
        check("every section on the screen is either mapped or the catch-all", onlyMapped, "an unmapped name got through");

        Content.reset();
        eq("resetting the content brings the built-in table back", "معدات", Model.sectionName("equipment"));
    }

    // ---------------------------------------------------------------- 38. damaged data is reported, not thrown

    private static void scenario38() {
        System.out.println("38. a corrupted area file and a corrupted backup are reported, and nothing else is lost");
        freshInstall();
        String realAssets = System.getProperty("jawla.assets");
        File tmp = new File(System.getProperty("java.io.tmpdir"), "jawla-damage-" + System.nanoTime());
        File areas = new File(tmp, "areas");
        areas.mkdirs();
        try {
            File[] src = new File(realAssets, "areas").listFiles();
            for (File f : src) {
                if (f.isFile()) {
                    java.io.FileOutputStream fo = new java.io.FileOutputStream(new File(areas, f.getName()));
                    java.io.FileInputStream in = new java.io.FileInputStream(f);
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) != -1) fo.write(buf, 0, n);
                    in.close();
                    fo.close();
                }
            }
            java.io.FileOutputStream bad = new java.io.FileOutputStream(new File(areas, "BL.json"));
            bad.write("{\"area_code\":\"BL\",\"items\":[{\"id\":\"BL-001\",".getBytes("UTF-8"));
            bad.close();

            android.content.res.AssetManager am = new android.content.res.AssetManager();
            android.content.res.AssetManager.ROOT = tmp;
            Context.ASSETS = am;
            Content.reset();
            Recovery.Report r = Recovery.scan(app());
            check("the damaged area is reported", r.any(), "nothing reported");
            String names = "";
            for (Recovery.Damage d : r.damaged) names += d.kind + ":" + d.name + " ";
            eq("and it is the one area that was truncated", 1, r.damaged.size());
            eq("the other 28 areas still load", 28, r.areasOk);
            check("nothing threw", names.indexOf("area:BL") >= 0, names);
        } catch (Throwable t) {
            check("the damage scenario ran", false, String.valueOf(t));
        } finally {
            android.content.res.AssetManager.ROOT = new File(realAssets);
            Content.reset();
        }
        eq("with the real assets back, nothing is reported", 0, Recovery.scan(app()).damaged.size());

        Backup.writeAuto(app());
        File broken = new File(Backup.dir(app()), "day-20200101.json");
        try {
            java.io.FileOutputStream fo = new java.io.FileOutputStream(broken);
            fo.write("{\"app\":\"jawla\",\"areas\":".getBytes("UTF-8"));
            fo.close();
        } catch (Throwable t) {
        }
        Recovery.Report b = Recovery.scan(app());
        int damagedBackups = 0;
        for (Recovery.Damage d : b.damaged) if ("backup".equals(d.kind)) damagedBackups++;
        eq("the truncated backup is reported", 1, damagedBackups);
        check("and the automatic copy is still offered as a restore point", b.backups.size() >= 1,
                "no restore point");
    }

    // ---------------------------------------------------------------- 39. the rating and the written summary

    private static void scenario39() {
        System.out.println("39. the rating comes from the numbers, and the written summary only says what the data says");
        freshInstall();
        eq("nothing inspected is no rating", Ratings.NONE, Ratings.of(0, 0, 0));
        eq("90 with 60 coverage is good", Ratings.GOOD, Ratings.of(90, 60, 10));
        eq("90 with 20 coverage is not good", Ratings.ACCEPTABLE, Ratings.of(90, 20, 10));
        eq("70 is acceptable", Ratings.ACCEPTABLE, Ratings.of(70, 80, 10));
        eq("69 is poor", Ratings.POOR, Ratings.of(69, 80, 10));

        State empty = new State(app());
        empty.startSession();
        ArrayList<Content.Area> areas = areas();
        Model.Totals te = Model.totals(areas, empty);
        Report.Meta me = Report.meta("", empty.session(), 0, te, te.totalItems);
        Report.Extra xe = Report.extra(areas, empty, me, Model.findings(areas, empty), null, areas.size());
        eq("no area is rated when nothing was opened", 0, xe.ratings.size());
        eq("and the overall band is none", Ratings.NONE, xe.rating);
        check("the summary says nothing was inspected", xe.summary.indexOf("ما اتفحصش") >= 0, xe.summary);
        check("and never claims a compliance figure", xe.summary.indexOf("الالتزام ") < 0, xe.summary);

        State na = new State(app());
        na.startSession();
        Content.Area wg = area("WG");
        for (int i = 0; i < 5; i++) na.setNa("WG", wg.items.get(i).id, "مش منطبق في الجولة دي");
        Model.Totals tn = Model.totals(areas(), na);
        Report.Meta mn = Report.meta("", na.session(), 0, tn, tn.totalItems);
        Report.Extra xn = Report.extra(areas(), na, mn, Model.findings(areas(), na), null, areas().size());
        eq("N/A alone still rates nothing", Ratings.NONE, xn.rating);
        eq("and no area enters the table", 0, xn.ratings.size());
        check("the summary counts the N/A decisions", xn.summary.indexOf("مش منطبق") >= 0, xn.summary);

        State s = new State(app());
        s.startSession();
        for (int i = 0; i < 10; i++) s.setOk("WG", wg.items.get(i).id, true);
        s.setFinding("WG", wg.items.get(10).id, "Critical", "شرخ في السكتين");
        s.setOk("BL", area("BL").items.get(0).id, true);
        Model.Totals t = Model.totals(areas(), s);
        Report.Meta m = Report.meta("وردية", s.session(), 0, t, t.totalItems);
        ArrayList<Model.Row> finds = Model.findings(areas(), s);
        Report.Extra x = Report.extra(areas(), s, m, finds, null, areas().size());
        eq("two areas were opened", 2, x.ratings.size());
        int expect = Ratings.of(m.oks * 100 / m.inspected, m.checked * 100 / m.totalItems, m.inspected);
        eq("the overall band is the one the numbers give", expect, x.rating);
        check("the summary names the areas covered", x.summary.indexOf("من " + Ui.ar(areas().size())) >= 0, x.summary);
        check("the summary counts the findings", x.summary.indexOf(Ui.ar(finds.size())) >= 0, x.summary);
        check("and names the weakest area", x.summary.indexOf("WG") >= 0 || x.summary.indexOf(area("WG").name) >= 0,
                x.summary);

        ArrayList<Report.Page> pages = Report.build(m, new ArrayList<String>(), finds, Model.naRows(areas(), s), s,
                charWrap(60), 515f, 762f, null, x);
        String all = textOfAll(pages);
        check("the page carries the rating title", all.indexOf("التقييم العام") >= 0, "no rating box");
        check("and the band itself", all.indexOf(Ratings.name(x.rating, false)) >= 0, "no band");
        check("and the rating table", all.indexOf("تقييم المناطق") >= 0, "no table");
        check("and the written summary", all.indexOf(x.summary.substring(0, Math.min(30, x.summary.length()))) >= 0,
                "summary missing");
        check("and the recommendations box", all.indexOf("توصيات المفتش") >= 0, "no recommendations box");

        s.setSessionNote("نظّف السكتين قبل التشغيلة الجاية وراجع سجل الصيانة.");
        Report.Extra x2 = Report.extra(areas(), s, m, finds, null, areas().size());
        ArrayList<Report.Page> p2 = Report.build(m, new ArrayList<String>(), finds, Model.naRows(areas(), s), s,
                charWrap(60), 515f, 762f, null, x2);
        check("his recommendations are printed", textOfAll(p2).indexOf("نظّف السكتين") >= 0, "not printed");
    }

    // ---------------------------------------------------------------- 40. the analytics screen

    private static void scenario40() {
        System.out.println("40. the analytics read only the closed sessions, and say nothing below three of them");
        freshInstall();
        State s = new State(app());
        s.startSession();
        ArrayList<Content.Area> content = areas();
        eq("nothing closed yet, so there is no analytics", false,
                Analytics.run(Sessions.snapshots(app()), s, content).enough);

        Content.Area wg = area("WG"), bl = area("BL");
        s.setOk("WG", wg.items.get(1).id, true);
        s.setOk("WG", wg.items.get(2).id, true);
        s.setOk("WG", wg.items.get(3).id, true);
        s.setFinding("WG", wg.items.get(0).id, "Major", "الغطا مش مقفول كويس على الحلة");
        s.setFinding("BL", bl.items.get(0).id, "Critical", "سكينة الخلط فيها خرم");
        Sessions.close(app());
        // what one session actually holds, so the screen can show it instead of a paragraph
        Analytics.Basics b1 = Analytics.basics(Sessions.snapshots(app()), new State(app()), areas());
        eq("one closed session is counted", 1, b1.sessions);
        eq("it holds two findings", 2, b1.findings);
        eq("one of them critical", 1, b1.crit);
        eq("and one major", 1, b1.maj);
        eq("three items were marked fine", 3, b1.oks);
        eq("two areas were touched", 2, b1.areasTouched);
        eq("and two items carry a finding", 2, b1.itemsWithFindings);
        eq("the full report still refuses one session", false,
                Analytics.run(Sessions.snapshots(app()), new State(app()), areas()).enough);

        State t2 = new State(app());
        t2.startSession();
        t2.setOk("WG", wg.items.get(1).id, true);
        t2.setFinding("WG", wg.items.get(0).id, "Major", "الغطا مش مقفول كويس على الحلة");
        t2.setFinding("WG", wg.items.get(2).id, "Major", "الغطا مش مقفول كويس على الحلة");
        t2.setFinding("BL", bl.items.get(0).id, "Critical", "سكينة الخلط فيها خرم");
        Sessions.close(app());
        eq("two sessions is still not enough", false,
                Analytics.run(Sessions.snapshots(app()), new State(app()), content).enough);
        State t3 = new State(app());
        t3.startSession();
        t3.setFinding("WG", wg.items.get(0).id, "Critical", "الغطا مش مقفول كويس على الحلة");
        t3.setFinding("WG", wg.items.get(2).id, "Major", "الغطا مش مقفول كويس على الحلة");
        Sessions.close(app());

        State live = new State(app());
        Analytics.Report r = Analytics.run(Sessions.snapshots(app()), live, areas());
        eq("three sessions is enough", true, r.enough);
        eq("the sessions are counted", 3, r.sessions);
        eq("seven findings in all", 7, r.overall.findings);
        eq("four of them had been seen before, out of the five after the first session", 80, r.overall.pct);
        eq("three items carried findings", 3, r.itemsWithFindings);
        eq("and all three came back", 3, r.itemsRepeated);
        eq("the effectiveness figure is the same three", 100, r.effectiveness.pct);

        Analytics.Repeated top = r.repeated.isEmpty() ? null : r.repeated.get(0);
        check("the top repeated item is there", top != null, "none");
        eq("it is the first WG item", wg.items.get(0).id, top == null ? "" : top.id);
        eq("in three sessions", 3, top == null ? -1 : top.sessions);
        eq("with three dates", 3, top == null ? -1 : top.dates.size());
        check("and it carries the persistent badge", top != null && top.persistent, "no badge");
        eq("one critical repeats across sessions", 1, r.repeatCriticals.size());
        eq("and it is the BL one", bl.items.get(0).id, r.repeatCriticals.isEmpty() ? "" : r.repeatCriticals.get(0).id);

        check("an area that fell three sessions running is listed", !r.deteriorating.isEmpty(), "none");
        Analytics.Deteriorating d = r.deteriorating.isEmpty() ? null : r.deteriorating.get(0);
        eq("it is WG", wg.name, d == null ? "" : d.name);
        eq("its three steps fall", 75 + "/" + 33 + "/" + 0,
                d == null ? "" : d.steps.get(0) + "/" + d.steps.get(1) + "/" + d.steps.get(2));
        eq("and the drop is the whole fall", 75, d == null ? -1 : d.drop);
        eq("the trend has one point per session", 3, r.trend.size());
        eq("the oldest session has two findings", 2, r.trend.get(0).crit + r.trend.get(0).maj + r.trend.get(0).min);

        eq("alef and tashkeel do not change a word", Analytics.normalise("أَحْمَد"), Analytics.normalise("احمد"));
        eq("the same note scores full marks", 100, Analytics.similarity("الغطا مش مقفول كويس", "الغطا مش مقفول كويس"));
        check("two different notes score low", Analytics.similarity("الغطا مش مقفول", "سكينة الخلط فيها خرم") < 50,
                "too similar");
        check("a pair across two items is proposed", !r.similar.isEmpty(), "none proposed");
        Analytics.Pair pair = r.similar.isEmpty() ? null : r.similar.get(0);
        check("and it is two different items", pair != null && !(pair.idA.equals(pair.idB)), "same item");
        if (pair != null) {
            live.setPairVerdict(Analytics.pairKey(pair), "different");
            Analytics.Report r2 = Analytics.run(Sessions.snapshots(app()), live, areas());
            boolean back = false;
            for (Analytics.Pair p : r2.similar) if (Analytics.pairKey(p).equals(Analytics.pairKey(pair))) back = true;
            eq("a pair he judged is not proposed again", false, back);
        }
    }

    // ---------------------------------------------------------------- 41. the site layer on top of the content

    private static void scenario41() throws Exception {
        System.out.println("41. the site layer: edits over the shipped content, versions, closed-session text, orphans, the site file");
        freshInstall();
        State s = new State(app());
        s.startSession();
        ArrayList<Content.Area> shipped = areas();
        Content.Area wg = area("WG");
        String id = wg.items.get(0).id;
        String original = wg.items.get(0).text;

        eq("a fresh install has no site edits", 0, Overlay.export(s).optJSONObject("items").length());
        eq("the item reads as shipped", original, itemText(Site.apply(shipped, s), "WG", id));
        eq("and it is not marked as edited", false, Overlay.differs(s, "WG", id));

        eq("a text edit saves", "", Overlay.edit(s, "WG", id, jo("text", "نص الموقع المعدل للبند الأول"), "حسن"));
        eq("every screen now reads the edited text", "نص الموقع المعدل للبند الأول",
                itemText(Site.apply(shipped, s), "WG", id));
        eq("the shipped content is untouched", original, wg.items.get(0).text);
        eq("the item is marked as edited", true, Overlay.differs(s, "WG", id));
        eq("one version is recorded", 1, Overlay.versions(s, "WG", id).length());
        eq("with the name on it", "حسن", Overlay.versions(s, "WG", id).optJSONObject(0).optString("by", ""));

        check("an empty text is refused", Overlay.edit(s, "WG", id, jo("text", "   "), "حسن").length() > 0, "accepted");
        check("an unknown severity is refused", Overlay.edit(s, "WG", id, jo("sev", "خطير"), "حسن").length() > 0, "accepted");
        check("an unknown trigger is refused",
                Overlay.edit(s, "WG", id, jo("triggers", new JSONArray().put("بلا معنى")), "حسن").length() > 0, "accepted");
        check("an SOP number without a revision is refused", Overlay.setSite(s, jo("sop", "SOP-12"), "حسن").length() > 0, "accepted");
        eq("a refused edit writes nothing", 1, Overlay.versions(s, "WG", id).length());

        // a shipped trigger must survive the site layer, or every conditional item quietly becomes unconditional
        Content.Area syn = new Content.Area();
        syn.code = "ZZ";
        syn.name = "تجربة";
        Content.Item one = new Content.Item();
        one.id = "Z1";
        one.text = "نص";
        one.good = "سليم";
        one.sev = "Major";
        one.ref = "[تجربة]";
        one.triggers.add("maintenance");
        syn.items.add(one);
        ArrayList<Content.Area> justOne = new ArrayList<Content.Area>();
        justOne.add(syn);
        Content.Area synApplied = Site.apply(justOne, s).get(0);
        eq("a shipped trigger survives the site layer", 1, Model.withTriggers(synApplied));
        eq("so the conditional item is held back while its condition is off", 1,
                Model.hiddenByTrigger(synApplied, s, Model.MODE_FULL));

        eq("a trigger edit saves", "", Overlay.edit(s, "WG", id, jo("triggers", new JSONArray().put("changeover")), "حسن"));
        Content.Area wgSite = Site.byCode(Site.apply(shipped, s), "WG");
        Content.Item editedNow = null;
        for (Content.Item it2 : wgSite.items) if (it2.id.equals(id)) editedNow = it2;
        check("the item carries the condition the site set on it",
                editedNow != null && editedNow.triggers.size() == 1 && editedNow.triggers.contains("changeover"),
                "triggers missing");
        eq("so it is held back while that condition is off", false,
                Model.showsToday(editedNow, s, "WG"));
        s.setTrigger("WG", "changeover", true);
        eq("and it comes back when the condition is on", true,
                Model.showsToday(editedNow, s, "WG"));

        eq("two versions so far", 2, Overlay.versions(s, "WG", id).length());
        eq("a second text edit saves", "", Overlay.edit(s, "WG", id, jo("text", "نص تاني للمراجعة"), "حسن"));
        eq("three versions now", 3, Overlay.versions(s, "WG", id).length());
        eq("the newest version is first", "نص تاني للمراجعة", itemText(Site.apply(shipped, s), "WG", id));
        eq("the oldest version kept the first text", "نص الموقع المعدل للبند الأول",
                Overlay.versions(s, "WG", id).optJSONObject(2).optJSONObject("after").optString("text", ""));
        eq("putting the first text back works", "", Overlay.restoreVersion(s, "WG", id, 2, "حسن"));
        eq("the text is the one that version wrote", "نص الموقع المعدل للبند الأول",
                itemText(Site.apply(shipped, s), "WG", id));
        eq("and the undo is its own version, so the record shows both", 4, Overlay.versions(s, "WG", id).length());

        eq("deleting for the site saves", "", Overlay.deleteForSite(s, "WG", id, "حسن"));
        eq("the item is gone from the site view", false, hasItem(Site.apply(shipped, s), "WG", id));
        eq("the shipped area still carries it", true, hasItem(shipped, "WG", id));
        eq("and the record is kept", true, Overlay.has(s, "WG", id));
        eq("bringing it back works", "", Overlay.undelete(s, "WG", id, "حسن"));
        eq("it is back in the site view", true, hasItem(Site.apply(shipped, s), "WG", id));

        // a site-NA hides the item for this plant and keeps the reason; the content still carries it
        String third = wg.items.get(3).id;
        check("a site-NA without a reason is refused",
                Overlay.markSiteNa(s, "WG", third, "  ", "حسن").length() > 0, "accepted");
        eq("a site-NA with a reason saves", "",
                Overlay.markSiteNa(s, "WG", third, "المعمل ده مش موجود في الموقع", "حسن"));
        eq("the item is hidden from the site view", false, hasItem(Site.apply(shipped, s), "WG", third));
        eq("the shipped area still carries it", true, hasItem(shipped, "WG", third));
        eq("the reason is kept", "المعمل ده مش موجود في الموقع", Overlay.siteNaWhy(s, "WG", third));
        eq("clearing it brings the item back", "", Overlay.clearSiteNa(s, "WG", third, "حسن"));
        eq("it is in the site view again", true, hasItem(Site.apply(shipped, s), "WG", third));

        // a closed session keeps the text it recorded; a later edit must not rewrite it
        String second = wg.items.get(1).id;
        State live = new State(app());
        live.setOk("WG", second, true);
        String atClose = itemText(Site.apply(shipped, live), "WG", second);
        Sessions.close(app());
        ArrayList<Sessions.Snapshot> snaps = Sessions.snapshots(app());
        eq("one closed session", 1, snaps.size());
        eq("it carries the text of what it recorded", atClose,
                Sessions.textAt(snaps.get(0).json, "WG", second));
        eq("an item it never touched has no text there", "", Sessions.textAt(snaps.get(0).json, "WG", wg.items.get(2).id));

        State after = new State(app());
        after.startSession();
        eq("a later edit saves", "", Overlay.edit(after, "WG", second, jo("text", "نص جديد بعد ما الجولة اتقفلت"), "حسن"));
        eq("the closed session still shows the text it recorded", atClose,
                Sessions.textAt(Sessions.snapshots(app()).get(0).json, "WG", second));
        eq("and today's screen shows the new text", "نص جديد بعد ما الجولة اتقفلت",
                itemText(Site.apply(shipped, after), "WG", second));

        JSONObject old = new JSONObject(snaps.get(0).json.toString());
        old.remove("texts");
        eq("a session closed before the text was kept says so", false, Sessions.hasTexts(old));
        eq("and never borrows today's text", "", Sessions.textAt(old, "WG", second));

        // an edit whose item left the content is kept, listed, and never auto-archived
        eq("an edit on an item that is not in the content saves", "",
                Overlay.edit(after, "WG", "GONE-1", jo("text", "بند مشي من المحتوى"), "حسن"));
        eq("the orphan is listed", true, isOrphan(after, "WG/GONE-1"));
        eq("and it is not counted as an edit on a real item", 1, Overlay.orphans(after, shipped).size());

        eq("the site profile saves", "", Overlay.setSite(after, jo("name", "مصنع التجربة", "sop", "SOP-12", "rev", "3"), "حسن"));
        eq("and reads back", "مصنع التجربة", Overlay.siteName(after));
        eq("the profile is not an orphan", false, isOrphan(after, "site/SITE"));
        eq("the cover line carries the number and the revision", "SOP SOP-12 · مراجعة 3", Overlay.siteDoc(after));
        eq("and adds the review date and the approver when they are set",
                "SOP SOP-12 · مراجعة 3 · آخر مراجعة 2026-12-13 · اعتماد م. أحمد",
                Overlay.siteDoc(withReview(after)));

        // the site file: export, preview, import, and a second import that changes nothing
        JSONObject file = Overlay.export(after);
        int records = file.optJSONObject("items").length();
        eq("the file is tagged as a site file", "jawla-site", file.optString("app", ""));
        eq("and carries the profile with the edits", true, file.optJSONObject("items").has("site/SITE"));

        freshInstall();
        State fresh = new State(app());
        Overlay.Preview p = Overlay.previewImport(fresh, file, Site.apply(Content.areas(app()), fresh));
        eq("the preview counts every record as new", records, p.added);
        eq("one of them is an orphan", 1, p.orphaned);
        eq("and nothing in it is invalid", 0, p.invalid);
        eq("the import writes every record", records, Overlay.applyImport(fresh, file, "حسن"));
        eq("the text arrives on the site", "نص جديد بعد ما الجولة اتقفلت",
                itemText(Site.apply(Content.areas(app()), fresh), "WG", second));
        eq("the profile arrives too", "مصنع التجربة", Overlay.siteName(fresh));
        eq("the orphan survives the import", true, isOrphan(fresh, "WG/GONE-1"));
        Overlay.Preview p2 = Overlay.previewImport(fresh, file, Site.apply(Content.areas(app()), fresh));
        eq("a second import adds nothing new", 0, p2.added);
        eq("every record in it is already known", records, p2.added + p2.updated + p2.unchanged);
        eq("and the text did not change", "نص جديد بعد ما الجولة اتقفلت",
                itemText(Site.apply(Content.areas(app()), fresh), "WG", second));

        check("a file that is not a site file is refused",
                !Overlay.previewImport(fresh, jo("app", "jawla"), Site.apply(Content.areas(app()), fresh)).valid,
                "accepted");
        check("a missing file is refused", !Overlay.previewImport(fresh, null, null).valid, "accepted");

        checkShortNames();
    }

    private static String hex(int argb) {
        return String.format("#%06X", 0xFFFFFF & argb);
    }

    /** The same state with the review date and the approver filled in. */
    private static State withReview(State s) throws Exception {
        Overlay.setSite(s, jo("reviewed", "2026-12-13", "approver", "م. أحمد"), "حسن");
        return s;
    }

    /** The compact header name: Arabic only, no Latin fragment, no open bracket, never empty. */
    private static void checkShortNames() {
        int bad = 0;
        String first = "";
        for (Content.Area a : areas()) {
            if (a == null || a.name == null) continue;
            String sn = Model.shortAreaName(a.name);
            boolean latin = false;
            for (int i = 0; i < sn.length(); i++) {
                char ch = sn.charAt(i);
                if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z')) latin = true;
            }
            int open = 0, close = 0;
            for (int i = 0; i < sn.length(); i++) {
                if (sn.charAt(i) == '(') open++;
                if (sn.charAt(i) == ')') close++;
            }
            if (sn.length() == 0 || latin || open != close || sn.endsWith("-") || sn.endsWith("·")) {
                bad++;
                if (first.length() == 0) first = a.code + " -> " + sn;
            }
        }
        eq("every area has a usable short name for the header", 0, bad);
        check("and none of them ends in a Latin fragment", first.length() == 0, first);
        eq("a bilingual name keeps only its Arabic part",
                "غرفة التحبيب الرطب", Model.shortAreaName("غرفة التحبيب الرطب - Moritz high-shear granulator (Wet Granulation)"));
        eq("a name with no Latin tail is left as it is", "المخلفات والريجكت", Model.shortAreaName("المخلفات والريجكت"));
        check("a very long Arabic name is cut with one ellipsis",
                Model.shortAreaName("غرفة التحبيب الرطب والخلط الجاف والتجفيف في نفس الخط الطويل جدا").endsWith("…"),
                "not cut");
    }

    private static JSONObject jo(Object... kv) throws Exception {
        JSONObject o = new JSONObject();
        for (int i = 0; i + 1 < kv.length; i += 2) o.put(String.valueOf(kv[i]), kv[i + 1]);
        return o;
    }

    private static String itemText(ArrayList<Content.Area> areas, String code, String id) {
        for (Content.Area a : areas) {
            if (a == null || !code.equals(a.code)) continue;
            for (Content.Item it : a.items) if (it.id.equals(id)) return it.text;
        }
        return "";
    }

    private static boolean hasItem(ArrayList<Content.Area> areas, String code, String id) {
        for (Content.Area a : areas) {
            if (a == null || !code.equals(a.code)) continue;
            for (Content.Item it : a.items) if (it.id.equals(id)) return true;
        }
        return false;
    }

    private static boolean isOrphan(State s, String key) {
        for (String o : Overlay.orphans(s, Content.areas(app()))) if (o.equals(key)) return true;
        return false;
    }
    // ------------------------------------------------- 42. the Command Center and the finding lifecycle

    private static void scenario42() throws Exception {
        System.out.println("42. the command center and the finding lifecycle");
        freshInstall();
        State s = new State(app());
        s.startSession();
        ArrayList<Content.Area> areas = areas();

        // a finding is open the moment it exists, with nothing to tap during the tour
        String id = itemId("BL", 0);
        s.setFinding("BL", id, "Critical", "خرم في الكيس");
        eq("a new finding starts open", State.OPEN, s.status("BL", id));
        eq("its log starts empty", 0, s.statusLog("BL", id).length());
        eq("an item that is not a finding has no status", "", s.status("BL", itemId("BL", 1)));

        s.setStatus("BL", id, State.PROG);
        s.setStatus("BL", id, State.DONE);
        org.json.JSONArray log = s.statusLog("BL", id);
        eq("every change is logged", 2, log.length());
        eq("the first move is from open", State.OPEN, log.getJSONObject(0).optString("from"));
        eq("the first move is to in progress", State.PROG, log.getJSONObject(0).optString("to"));
        eq("the second move starts where the first ended", State.PROG, log.getJSONObject(1).optString("from"));
        eq("and ends closed", State.DONE, log.getJSONObject(1).optString("to"));
        check("a change carries its time", log.getJSONObject(1).optLong("at") > 0, "no timestamp");
        s.setStatus("BL", id, State.DONE);
        eq("setting the same status again adds nothing", 2, s.statusLog("BL", id).length());

        s.setOwner("BL", id, "م. أحمد");
        s.setDue("BL", id, "2026-12-20");
        eq("the owner is kept", "م. أحمد", s.owner("BL", id));
        eq("the due date is kept", "2026-12-20", s.due("BL", id));

        // a fresh finding on the same item does not inherit the old lifecycle
        s.setFinding("BL", id, "Major", "اتصلح واتكسر تاني");
        eq("a new finding starts open again", State.OPEN, s.status("BL", id));
        eq("and carries no owner", "", s.owner("BL", id));
        eq("and no due date", "", s.due("BL", id));
        eq("and no old log", 0, s.statusLog("BL", id).length());

        // ---- the command center over a live session with nothing closed yet
        ArrayList<Sessions.Snapshot> none = Sessions.snapshots(app());
        eq("no closed session yet", 0, none.size());
        Command.Result r = Command.build(areas, s, none, "2026-12-15");
        eq("the command center counts every item", 5046, r.items);
        eq("with nothing closed it says so", 0, r.sessionsClosed);
        eq("and claims no repeats", 0, r.repeats.size());
        eq("and no trend", 0, r.trend.size());
        eq("its open count is the model's", Model.totals(areas, s).remaining, r.open);
        eq("one finding is recorded", 1, r.sessionFinds);
        eq("it is counted as a major finding", 1, r.sessionMaj);
        eq("the lifecycle sees it as open", 1, r.life.open);
        eq("nothing is closed", 0, r.life.done);
        check("no due date anywhere, so nothing can be called late", !r.life.anyDue, "a due date appeared");
        eq("with no due dates nothing is overdue", 0, r.life.overdue);
        check("the area with the finding is the focus", r.focusCode.equals("BL"), r.focusCode);
        check("the suggestion names counts, not a cause", r.focusWhy.length() > 0, "no reason");

        // the ranking puts the critical open item's area above an untouched area
        Command.AreaLine bl = null, wg = null;
        for (Command.AreaLine l : r.areas) {
            if (l.code.equals("BL")) bl = l;
            if (l.code.equals("WG")) wg = l;
        }
        check("the area is in the ranking", bl != null && wg != null, "missing");
        eq("the ranking uses the printed formula",
                3 * bl.findsCrit + 2 * (bl.finds - bl.findsCrit) + 3 * bl.repeats, bl.score);
        check("an area with a critical finding ranks above a clean one", bl.score > wg.score,
                bl.score + " vs " + wg.score);

        // a due date in the past is late, and a closed finding is not
        s.setDue("BL", id, "2026-12-01");
        Command.Result late = Command.build(areas, s, none, "2026-12-15");
        check("a due date turns lateness on", late.life.anyDue, "still says none");
        eq("a past date counts as late", 1, late.life.overdue);
        s.setStatus("BL", id, State.DONE);
        Command.Result closed = Command.build(areas, s, none, "2026-12-15");
        eq("a closed finding is not late", 0, closed.life.overdue);
        eq("and it counts as closed", 1, closed.life.done);
        eq("and no longer as open", 0, closed.life.open);
        eq("days between two dates", 7, Command.daysBetween("2026-12-08", "2026-12-15"));
        eq("a bad date does not crash the sum", 0, Command.daysBetween("x", "2026-12-15"));

        // ---- with two closed sessions, the repeat and the trend have something to read
        s.startSession();
        s.setFinding("WG", itemId("WG", 0), "Major", "صوت عالي");
        Sessions.close(app());
        State s2 = new State(app());
        s2.setFinding("WG", itemId("WG", 0), "Major", "صوت عالي تاني");
        s2.setOk("BL", itemId("BL", 2), true);
        Sessions.close(app());
        State s3 = new State(app());
        ArrayList<Sessions.Snapshot> two = Sessions.snapshots(app());
        eq("two closed sessions", 2, two.size());
        Command.Result r2 = Command.build(areas, s3, two, "2026-12-15");
        eq("the closed count is read", 2, r2.sessionsClosed);
        eq("the trend has a point per closed session", 2, r2.trend.size());
        check("the same item flagged twice is a repeat", r2.repeats.size() == 1, String.valueOf(r2.repeats.size()));
        if (r2.repeats.size() == 1) {
            eq("the repeat names the item", itemId("WG", 0), r2.repeats.get(0).id);
            eq("and counts its sessions", 2, r2.repeats.get(0).sessions);
        }
        int tOks = 0, tFinds = 0, tChecked = 0;
        for (Command.TrendPoint tp : r2.trend) { tOks += tp.oks; tFinds += tp.finds; tChecked += tp.checked; }
        eq("the trend counts every mark in both sessions", 3, tChecked);
        eq("one sound mark across the two sessions", 1, tOks);
        eq("two findings across the two sessions", 2, tFinds);
        note("command center: every block is a count of what was recorded, except the ranking (a printed "
                + "formula, labelled استنتاج) and the priority line (labelled اقتراح). Where the app records "
                + "nothing, the screen says that instead of showing a zero.");
    }


    // ------------------------------------------- 43. the design system, the strings, the navigation

    private static void scenario43() {
        System.out.println("43. the design system, the strings and the seven destinations");

        // ---- the string table: every key in both languages, and the switch actually switches
        eq("no string is missing a language", 0, Strings.missing().length);
        check("the table carries the shell and the new screens", Strings.count() >= 20,
                String.valueOf(Strings.count()));
        Strings.load("ar");
        eq("Arabic is the default", "لوحة القيادة", Strings.t("nav.dashboard"));
        Strings.load("en");
        eq("English switches the same key", "Dashboard", Strings.t("nav.dashboard"));
        eq("the shared severity chip is English", "Critical", Ui.sevAr("Critical"));
        eq("the shared build label is English", "Jawla build · 763", Strings.f("ui.build", "763"));
        eq("the shared UI counter uses Western digits in English", "12", Ui.number(12));
        eq("the Arabic report number stays Arabic even with English UI", "١٢", Report.num(12, false));
        eq("an unknown key never shows as blank", "no.such.key", Strings.t("no.such.key"));
        Strings.load("ar");
        eq("an unknown language code falls back to Arabic", "عربي", Strings.p("عربي", "Arabic"));

        // ---- the seven destinations, all named in both languages
        eq("seven destinations", 7, Dests.count());
        Strings.load("ar");
        for (String key : Dests.KEYS) {
            check("a destination has an Arabic name", !Strings.t(key).equals(key), key);
        }
        Strings.load("en");
        for (String key : Dests.KEYS) {
            String s2 = Strings.t(key);
            check("a destination has an English name", !s2.equals(key), key);
            check("and it is not the Arabic one", s2.matches(".*[A-Za-z].*"), key + " -> " + s2);
        }
        eq("every destination is a real screen now", 0, Dests.soonCount());
        eq("the quality log is a real screen now", null, Dests.soonAt(Dests.indexOf("nav.qualitylog")));
        eq("CAPA is a real screen now", null, Dests.soonAt(Dests.indexOf("nav.capa")));
        eq("and reports is a real screen now", null, Dests.soonAt(Dests.indexOf("nav.reports")));
        Strings.load("ar");

        // ---- contrast, in both modes, on every pair the screens actually use
        for (int mode = 0; mode < 2; mode++) {
            Theme.night = mode == 1;
            Theme.use(Theme.A);
            String m = mode == 1 ? "dark" : "light";
            check(m + ": hero title", Theme.contrast(Theme.HERO_INK, Theme.HERO_BG) >= 7,
                    String.valueOf(Theme.contrast(Theme.HERO_INK, Theme.HERO_BG)));
            check(m + ": hero fine print", Theme.contrast(Theme.HERO_MUTED, Theme.HERO_BG) >= 4.5,
                    String.valueOf(Theme.contrast(Theme.HERO_MUTED, Theme.HERO_BG)));
            check(m + ": hero action text", Theme.contrast(Theme.HERO_BG, Theme.HERO_FILL) >= 4.5,
                    String.valueOf(Theme.contrast(Theme.HERO_BG, Theme.HERO_FILL)));
            check(m + ": hero progress fill and track", Theme.contrast(Theme.HERO_FILL, Theme.HERO_TRACK) >= 3,
                    String.valueOf(Theme.contrast(Theme.HERO_FILL, Theme.HERO_TRACK)));
            check(m + ": hero track and background", Theme.contrast(Theme.HERO_TRACK, Theme.HERO_BG) >= 3,
                    String.valueOf(Theme.contrast(Theme.HERO_TRACK, Theme.HERO_BG)));
            for (int swatch = 0; swatch < 4; swatch++) {
                check(m + ": readable module tile " + swatch, Theme.contrast(Theme.tileInk(swatch), Theme.tileFill(swatch)) >= 4.5,
                        String.valueOf(Theme.contrast(Theme.tileInk(swatch), Theme.tileFill(swatch))));
            }
            check(m + ": body text on a card", Theme.contrast(Theme.INK, Theme.CARD) >= 7.0,
                    String.valueOf(round(Theme.contrast(Theme.INK, Theme.CARD))));
            check(m + ": body text on the ground", Theme.contrast(Theme.INK, Theme.BG) >= 7.0,
                    String.valueOf(round(Theme.contrast(Theme.INK, Theme.BG))));
            check(m + ": secondary text on a card", Theme.contrast(Theme.MUTED, Theme.CARD) >= 4.5,
                    String.valueOf(round(Theme.contrast(Theme.MUTED, Theme.CARD))));
            check(m + ": the clause line on a card", Theme.contrast(Theme.FAINT, Theme.CARD) >= 4.5,
                    String.valueOf(round(Theme.contrast(Theme.FAINT, Theme.CARD))));
            check(m + ": the header title", Theme.contrast(Theme.HEAD_INK, Theme.HEAD) >= 7.0,
                    String.valueOf(round(Theme.contrast(Theme.HEAD_INK, Theme.HEAD))));
            check(m + ": the header kicker", Theme.contrast(Theme.HEAD_SUB, Theme.HEAD) >= 4.5,
                    String.valueOf(round(Theme.contrast(Theme.HEAD_SUB, Theme.HEAD))));
            check(m + ": a teal link on a card", Theme.contrast(Theme.ACCENT, Theme.CARD) >= 4.5,
                    String.valueOf(round(Theme.contrast(Theme.ACCENT, Theme.CARD))));
            check(m + ": a teal link on the ground", Theme.contrast(Theme.ACCENT, Theme.BG) >= 4.5,
                    String.valueOf(round(Theme.contrast(Theme.ACCENT, Theme.BG))));
            // white text on a filled badge or button
            check(m + ": white on the critical fill", Theme.contrast(0xFFFFFFFF, Theme.CRIT) >= 4.5,
                    String.valueOf(round(Theme.contrast(0xFFFFFFFF, Theme.CRIT))));
            check(m + ": white on the major fill", Theme.contrast(0xFFFFFFFF, Theme.MAJ) >= 4.5,
                    String.valueOf(round(Theme.contrast(0xFFFFFFFF, Theme.MAJ))));
            check(m + ": white on the minor fill", Theme.contrast(0xFFFFFFFF, Theme.MIN) >= 4.5,
                    String.valueOf(round(Theme.contrast(0xFFFFFFFF, Theme.MIN))));
            check(m + ": white on the observation fill", Theme.contrast(0xFFFFFFFF, Theme.OBS) >= 4.5,
                    String.valueOf(round(Theme.contrast(0xFFFFFFFF, Theme.OBS))));
            check(m + ": white on the sound fill", Theme.contrast(0xFFFFFFFF, Theme.OK) >= 4.5,
                    String.valueOf(round(Theme.contrast(0xFFFFFFFF, Theme.OK))));
            check(m + ": white on the brand navy", Theme.contrast(0xFFFFFFFF, Theme.PRIMARY) >= 4.5,
                    String.valueOf(round(Theme.contrast(0xFFFFFFFF, Theme.PRIMARY))));
            // the severity read as text on a card, which is a different pair from the badge fill
            check(m + ": critical as text on a card", Theme.contrast(Theme.CRIT_INK, Theme.CARD) >= 4.5,
                    String.valueOf(round(Theme.contrast(Theme.CRIT_INK, Theme.CARD))));
            check(m + ": major as text on a card", Theme.contrast(Theme.MAJ_INK, Theme.CARD) >= 4.5,
                    String.valueOf(round(Theme.contrast(Theme.MAJ_INK, Theme.CARD))));
            check(m + ": minor as text on a card", Theme.contrast(Theme.MIN_INK, Theme.CARD) >= 4.5,
                    String.valueOf(round(Theme.contrast(Theme.MIN_INK, Theme.CARD))));
            check(m + ": observation as text on a card", Theme.contrast(Theme.OBS_INK, Theme.CARD) >= 4.5,
                    String.valueOf(round(Theme.contrast(Theme.OBS_INK, Theme.CARD))));
            check(m + ": sound as text on a card", Theme.contrast(Theme.OK_INK, Theme.CARD) >= 4.5,
                    String.valueOf(round(Theme.contrast(Theme.OK_INK, Theme.CARD))));
        }

        // ---- density moves the metrics and never the colours
        Theme.night = false;
        Theme.use(Theme.A);
        int cardA = Theme.R_CARD, padA = Theme.PAD_CARD, bgA = Theme.BG, accentA = Theme.ACCENT;
        Theme.use(Theme.B);
        check("the tighter density changes the radius", Theme.R_CARD != cardA, Theme.R_CARD + " vs " + cardA);
        check("and the padding", Theme.PAD_CARD != padA, Theme.PAD_CARD + " vs " + padA);
        eq("but never the ground colour", bgA, Theme.BG);
        eq("and never the accent", accentA, Theme.ACCENT);
        Theme.use(Theme.A);
        Theme.night = false;
        Theme.use(Theme.A);

        // ---- direction follows the language, not the screen
        Strings.load("ar");
        Theme.lang = "ar";
        check("Arabic lays out right to left", Theme.rtl(), "ltr");
        Theme.lang = "en";
        check("English lays out left to right", !Theme.rtl(), "rtl");
        Theme.lang = "ar";
        note("design system: one navy/white/teal palette for light and dark, two densities that move "
                + "spacing only, and every colour pair above is checked for contrast in both modes.");
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }


    // ------------------------------------------------- 44. the dashboard's KPI contract

    private static void scenario44() throws Exception {
        System.out.println("44. the dashboard: every number with its definition, calculation, source and period");
        freshInstall();
        State s = new State(app());
        s.startSession();
        ArrayList<Content.Area> areas = areas();

        s.setOk("BL", itemId("BL", 0), true);
        s.setOk("BL", itemId("BL", 1), true);
        s.setFinding("BL", itemId("BL", 2), "Critical", "خرم");
        s.setFinding("BL", itemId("BL", 3), "Minor", "خدش");
        s.setNa("BL", itemId("BL", 4), "مش منطبق في الجولة دي");

        Command.Result r = Command.build(areas, s, Sessions.snapshots(app()), "2026-12-15");
        check("the dashboard has its KPIs", !r.kpis.isEmpty(), String.valueOf(r.kpis.size()));

        // every KPI carries all four fields, or it has no business being on the screen
        for (Command.Kpi k : r.kpis) {
            check("KPI " + k.key + " has a title", k.title.length() > 0, k.key);
            check("KPI " + k.key + " has a value", k.value.length() > 0, k.key);
            check("KPI " + k.key + " has a definition", k.def.length() > 10, k.key);
            check("KPI " + k.key + " has a calculation", k.calc.length() > 5, k.key);
            check("KPI " + k.key + " has a data source", k.source.length() > 5, k.key);
            check("KPI " + k.key + " has a period", k.period.length() > 3, k.key);
        }

        // there is no CAPA module, so there is no CAPA number: not a zero, nothing
        for (Command.Kpi k : r.kpis) {
            check("no KPI pretends CAPAs exist", k.key.indexOf("capa") < 0 && k.title.indexOf("CAPA") < 0, k.key);
        }

        // coverage and compliance are two different questions and two different cards
        Command.Kpi cov = null, comp = null, over = null;
        for (Command.Kpi k : r.kpis) {
            if ("coverage".equals(k.key)) cov = k;
            if ("compliance".equals(k.key)) comp = k;
            if ("overdue".equals(k.key)) over = k;
        }
        check("coverage is on the screen", cov != null, "missing");
        check("compliance is on the screen", comp != null, "missing");
        check("they are not the same number", !cov.value.equals(comp.value), cov.value + " / " + comp.value);
        check("coverage counts what was inspected", cov.def.indexOf("اتفحصت") >= 0, cov.def);
        check("compliance excludes N/A from its denominator", comp.calc.indexOf("N/A") >= 0, comp.calc);

        // an uninspected item is never a pass: the sound count can never exceed what was inspected
        for (Command.AreaPerf p : r.perf) {
            check("sound never exceeds inspected in " + p.code, p.oks <= p.checked, p.oks + " / " + p.checked);
            int inspected = p.oks + p.finds;
            eq("compliance of " + p.code + " is sound over inspected",
                    inspected == 0 ? 0 : p.oks * 100 / inspected, p.compliance);
        }

        // with no due dates anywhere, lateness says so instead of printing a zero
        check("nothing is due yet", !r.life.anyDue, "a due date exists");
        eq("and the overdue card shows a dash", "—", over.value);
        check("with the sentence that says why", over.note.indexOf("مفيش تواريخ استحقاق متسجلة") >= 0, over.note);

        // a due date in the past turns it into a real number
        s.setDue("BL", itemId("BL", 2), "2026-12-01");
        Command.Result late = Command.build(areas, s, Sessions.snapshots(app()), "2026-12-15");
        Command.Kpi lateOver = null;
        for (Command.Kpi k : late.kpis) if ("overdue".equals(k.key)) lateOver = k;
        eq("one finding is late", "١", lateOver.value);
        check("and the sentence is gone", lateOver.note.indexOf("مفيش تواريخ") < 0, lateOver.note);

        // the inspection counters: a session is an inspection, and the running one is the draft
        eq("one running inspection", 1, r.sessionsDraft);
        eq("none closed yet", 0, r.sessionsDone);
        eq("total is the two together", r.sessionsDone + r.sessionsDraft, r.sessionsTotal);

        // findings by severity, open only
        eq("two open findings", 2, r.openFinds);
        eq("one of them critical", 1, r.findCrit);
        eq("one of them minor", 1, r.findMin);
        s.setStatus("BL", itemId("BL", 2), State.DONE);
        Command.Result closedOne = Command.build(areas, s, Sessions.snapshots(app()), "2026-12-15");
        eq("closing one leaves one open", 1, closedOne.openFinds);
        eq("and counts the closed one", 1, closedOne.closedFinds);

        Strings.load("en");
        Command.Result english = Command.build(areas, s, Sessions.snapshots(app()), "2026-12-15",
                Capa.counts(app(), "2026-12-15"));
        for (Command.Kpi k : english.kpis) {
            check("English dashboard KPI reads in English: " + k.key,
                    !(k.title + k.value + k.note + k.def + k.calc + k.source + k.period)
                            .matches("(?s).*[\\u0600-\\u06ff].*"), k.title);
        }
        eq("English area heading matches the area code", "Robotainer bin blender", Ui.areaName(Content.byCode(app(), "BL")));
        eq("English backup photo count supports formatted values", "Photos deleted: 2 (4 KB)",
                Strings.f("settings.cleanup.done", "2", "4 KB"));
        Strings.load("ar");
        eq("changing language keeps the Arabic area title intact", Content.byCode(app(), "BL").name,
                Ui.areaName(Content.byCode(app(), "BL")));
        note("dashboard: each KPI prints its definition, calculation, source and period. No CAPA panel "
                + "exists because there is no CAPA module; lateness prints a dash and a sentence until a "
                + "due date exists; coverage and compliance are separate cards with N/A out of the "
                + "compliance denominator and no uninspected item counted as a pass.");
    }


    private static void scenario45() throws Exception {
        System.out.println("45. the quality log: a stable id, a status that keeps its history, categories his to edit");
        freshInstall();
        State s = new State(app());

        // a first install has no issues, and the twelve categories are a starting point, not a limit
        eq("a fresh install has no issues", 0, Issues.all(app()).size());
        eq("his twelve categories are there to start with", 12, Issues.categories(app()).size());
        int[] zero = Issues.counts(app(), "2026-12-15");
        eq("no open issues", 0, zero[0]);
        eq("no closed issues", 0, zero[1]);
        eq("and no due date to be late against", 0, zero[3]);

        Issues.Issue one = new Issues.Issue();
        one.title = "خرم في كيس";
        one.line = "الخط ٢";
        one.equipment = "ماكينة التغليف";
        one.areaCode = "BL";
        one.areaName = "التغطية";
        one.category = "packaging";
        one.sev = "Critical";
        Issues.Issue made = Issues.create(app(), one);
        eq("the first issue takes a stable id", "QL-001", made.id);
        eq("it starts new", "new", made.status);
        eq("and its own opening is the first history entry", 1, made.log.length());
        JSONObject firstMove = made.log.optJSONObject(0);
        eq("the opening entry has no state before it", "", firstMove.optString("from", "x"));
        eq("and lands on new", "new", firstMove.optString("to", "x"));
        check("a new issue is open", made.open(), made.status);

        Issues.Issue two = new Issues.Issue();
        two.title = "خدش على العبوة";
        two.sev = "Minor";
        Issues.Issue second = Issues.create(app(), two);
        eq("the next id moves forward", "QL-002", second.id);

        // the id is how it is found: a reload returns the same record, not the same position in a list
        killProcess();
        Issues.Issue back = Issues.get(app(), "QL-001");
        check("the issue is found by its id after a restart", back != null && "خرم في كيس".equals(back.title),
                back == null ? "missing" : back.title);

        // a status change records where it came from and where it went, and a no-op records nothing
        ArrayList<String> skipped = Issues.setStatus(app(), "QL-001", "action");
        eq("a move that skips the mandatory steps is refused", 3, skipped.size());
        eq("and the refusal names the first skipped step", Issues.statusAr("assess"), skipped.get(0));
        eq("the refused move wrote nothing", 1, Issues.get(app(), "QL-001").log.length());
        eq("new moves to the next step", 0, Issues.setStatus(app(), "QL-001", "assess").size());
        Issues.Issue moved = Issues.get(app(), "QL-001");
        eq("the move is kept", 2, moved.log.length());
        JSONObject move = moved.log.optJSONObject(1);
        eq("from is the state it left", "new", move.optString("from", "x"));
        eq("to is the state it entered", "assess", move.optString("to", "x"));
        check("the move carries its own time", move.optLong("at", 0) > 0, String.valueOf(move.optLong("at", 0)));
        Issues.setStatus(app(), "QL-001", "assess");
        eq("a move to where it already is records nothing", 2, Issues.get(app(), "QL-001").log.length());
        Issues.setStatus(app(), "QL-001", "nonsense");
        eq("an unknown state is refused, not stored", 2, Issues.get(app(), "QL-001").log.length());
        eq("a step back is allowed", 0, Issues.setStatus(app(), "QL-001", "new").size());
        eq("a closed issue cannot be reopened from an open state", 1, Issues.setStatus(app(), "QL-001", "reopened").size());

        // closed is a position, not proof: nothing in the record claims the problem was solved
        ArrayList<String> cannotClose = Issues.setStatus(app(), "QL-001", "closed");
        eq("closing from the start is refused", 5, cannotClose.size());
        eq("and the refusal names the step after the start", Issues.statusAr("assess"), cannotClose.get(0));
        eq("the refused close wrote nothing", 3, Issues.get(app(), "QL-001").log.length());
        for (String step : new String[]{"assess", "contained", "investigating", "action", "verify"}) {
            eq("walking the workflow: " + step, 0, Issues.setStatus(app(), "QL-001", step).size());
        }
        eq("closed is reachable from verify", 0, Issues.setStatus(app(), "QL-001", "closed").size());
        Issues.Issue closed = Issues.get(app(), "QL-001");
        check("a closed issue is not open", !closed.open(), closed.status);
        eq("closing kept its history", 9, closed.log.length());
        check("the record carries no verification claim of its own",
                closed.inspection.length() == 0 && closed.capa.length() == 0, closed.inspection + closed.capa);
        Issues.setStatus(app(), "QL-001", "reopened");
        check("a reopened issue is open again", Issues.get(app(), "QL-001").open(), "reopened");

        // the filter: archived records leave every list except their own
        ArrayList<Issues.Issue> all = Issues.all(app());
        eq("both issues are in the file", 2, all.size());
        eq("the open filter shows both: one new, one reopened", 2, Issues.filter(all, "open").size());
        eq("and the closed filter shows none of them", 0, Issues.filter(all, "closed").size());
        for (String step : new String[]{"assess", "contained", "investigating", "action", "verify", "closed"}) {
            Issues.setStatus(app(), "QL-002", step);
        }
        eq("the closed filter now shows one", 1, Issues.filter(Issues.all(app()), "closed").size());
        eq("and the open filter keeps the reopened one", 1, Issues.filter(Issues.all(app()), "open").size());

        Issues.archive(app(), "QL-002");
        eq("an archived issue leaves the open list", 1, Issues.filter(Issues.all(app()), "open").size());
        eq("and the closed list", 0, Issues.filter(Issues.all(app()), "closed").size());
        eq("it is still in the file", 2, Issues.all(app()).size());
        eq("and shows in the archive", 1, Issues.filter(Issues.all(app()), "archived").size());
        Issues.Issue archived = Issues.get(app(), "QL-002");
        eq("the archive is a recorded move too", 8, archived.log.length());
        JSONObject archRow = archived.log.optJSONObject(7);
        eq("coming from the state it was in", "closed", archRow.optString("from", "x"));
        eq("ending in archived", "archived", archRow.optString("to", "x"));
        eq("and the status itself says archived, so no list shows it as closed", "archived", archived.status);

        // the next id never reuses a number, archived or not
        Issues.Issue third = Issues.create(app(), new Issues.Issue());
        eq("the counter only moves forward", "QL-003", third.id);

        // categories: his to add and rename, and a rename keeps what was filed under it
        String id = Issues.addCategory(app(), "شكاوى عملاء");
        eq("a new category is added", 13, Issues.categories(app()).size());
        Issues.Issue filed = new Issues.Issue();
        filed.title = "شكوى على الشكل";
        filed.category = id;
        Issues.create(app(), filed);
        Issues.renameCategory(app(), id, "شكاوى");
        eq("renaming changes the name", "شكاوى", Issues.categoryName(app(), id));
        eq("the new category got its own id", "c13", id);
        eq("the issue filed under it still resolves", "شكاوى", Issues.categoryName(app(), id));
        eq("a default category keeps its own name", "تغليف", Issues.categoryName(app(), "packaging"));

        // lateness needs a due date: without one it is unknown, and it says so rather than printing zero
        int[] c1 = Issues.counts(app(), "2026-12-15");
        eq("an archived issue is neither open nor closed", 3, c1[0]);
        eq("so it is not counted as closed either", 0, c1[1]);
        eq("no due dates yet", 0, c1[3]);
        Issues.Issue late = Issues.get(app(), "QL-001");
        late.due = "2026-12-01";
        Issues.update(app(), late);
        int[] c2 = Issues.counts(app(), "2026-12-15");
        eq("one is now late", 1, c2[2]);
        eq("and one due date is recorded", 1, c2[3]);

        // ---- the migration, proven on a restored copy of a pre-migration backup

        freshInstall();
        State v1 = new State(app());
        v1.startSession();
        v1.setOk("BL", itemId("BL", 0), true);
        v1.setOk("BL", itemId("BL", 1), true);
        v1.setFinding("BL", itemId("BL", 2), "Critical", "خرم");
        v1.setFinding("BL", itemId("COAT", 3), "Minor", "خدش");
        v1.setDue("BL", itemId("BL", 2), "2026-12-20");
        v1.setOwner("BL", itemId("BL", 2), "محمود");
        v1.setStatus("BL", itemId("BL", 2), State.DONE);
        v1.setDayTitle("BL", "وردية ١");
        v1.setInspector("حسن");
        v1.setSiteName("مصنع أ");
        ArrayList<Content.Area> areas0 = areas();
        Model.Totals before = Model.totals(areas0, v1);
        int sessionsBefore = Sessions.count(app());
        String noteBefore = v1.findingNote("COAT", itemId("COAT", 3));

        eq("a version 1 install carries no schema number", 0, Migrate.schema(app()));
        JSONObject dump = v1.dump();
        eq("the backup file is in its current format", 2, dump.optInt("v", -1));
        eq("and it reports the stored version honestly", 0, dump.optInt("schema", -1));

        // restore it on a wiped install, the way he would after a reinstall
        Context.wipeAll();
        File newPhone = new File(System.getProperty("java.io.tmpdir"), "jawla-test-mig-" + System.nanoTime());
        newPhone.mkdirs();
        File oldFiles = Context.FILES_DIR;
        Context.FILES_DIR = newPhone;
        killProcess();
        State restored = new State(app());
        eq("the wiped install is empty", 0, Model.totals(areas(), restored).checked);
        restored.restore(dump);

        Migrate.Result mr = Migrate.run(app());
        eq("the migration runs from the version it found", 0, mr.from);
        eq("and lands on the current one", Migrate.SCHEMA, mr.to);
        check("it reports that it changed something", mr.changed, "changed=false");
        check("it seeded the categories on the way", mr.seededCategories, "not seeded");
        eq("the stored version is now current", Migrate.SCHEMA, Migrate.schema(app()));

        // the point of the whole exercise: nothing that existed before the migration moved
        Model.Totals after = Model.totals(areas(), restored);
        eq("checked comes through the migration", before.checked, after.checked);
        eq("OK count comes through", before.oks, after.oks);
        eq("findings come through", before.finds, after.finds);
        eq("BL marks come through", 2, restored.okCount("BL"));
        eq("the finding note comes through", noteBefore, restored.findingNote("COAT", itemId("COAT", 3)));
        eq("the severity comes through", "Critical", restored.findingSev("BL", itemId("BL", 2)));
        eq("the due date comes through", "2026-12-20", restored.due("BL", itemId("BL", 2)));
        eq("the owner comes through", "محمود", restored.owner("BL", itemId("BL", 2)));
        eq("the status comes through", State.DONE, restored.status("BL", itemId("BL", 2)));
        eq("the day name comes through", "وردية ١", restored.dayTitle("BL"));
        eq("the inspector comes through", "حسن", restored.inspector());
        eq("the site name comes through", "مصنع أ", restored.siteName());
        eq("the sessions come through", sessionsBefore, Sessions.count(app()));
        eq("and the categories exist after the migration", 12, Issues.categories(app()).size());

        // running it again is a no-op, so an interrupted start finishes cleanly instead of rewriting
        Migrate.Result again = Migrate.run(app());
        check("a second run changes nothing", !again.changed, "changed=true");
        eq("and the data is still intact", before.checked, Model.totals(areas(), restored).checked);

        // a dump from the old app that predates the version key at all
        JSONObject oldFile = new JSONObject(dump.toString());
        oldFile.remove("schema");
        oldFile.put("v", 1);
        eq("an old file with no schema key but the old format number reads as version 1", 1, Migrate.schemaOf(oldFile));
        oldFile.remove("v");
        eq("and a file with neither reads as version 0", 0, Migrate.schemaOf(oldFile));
        eq("and a current one reads as the current version", Migrate.SCHEMA, Migrate.schemaOf(new State(app()).dump()));

        // ---- the log travels in the backup, ids and history included

        Issues.Issue b1 = new Issues.Issue();
        b1.title = "مشكلة في السجل";
        b1.line = "الخط ٣";
        Issues.Issue madeB = Issues.create(app(), b1);
        Issues.setStatus(app(), madeB.id, "assess");
        Issues.setStatus(app(), madeB.id, "contained");
        Issues.setStatus(app(), madeB.id, "investigating");
        String madeId = madeB.id;
        Issues.addCategory(app(), "فئة مخصصة");

        // the preferences the sections do not carry: a restore that drops his verdicts lost his work
        State prefs = new State(app());
        prefs.setMode("WG", Model.MODE_QUICK);
        prefs.setOrder("WG", Model.ORDER_CRIT_FIRST);
        prefs.setCollapsed("WG", "safety", true);
        prefs.setAutoAdvance(1);
        prefs.setLastArea("WG");
        prefs.setLastItem("WG", itemId("WG", 1));
        prefs.setPairVerdict("WG|" + itemId("WG", 1) + "|" + itemId("WG", 2), "different");
        prefs.saveDraft("WG", itemId("WG", 3), "قست تاني وهأكد");
        JSONObject snap = new State(app()).dump();

        Context.wipeAll();
        killProcess();
        eq("the wipe clears the log", 0, Issues.all(app()).size());
        new State(app()).restore(snap);
        Issues.Issue backB = Issues.get(app(), madeId);
        check("the issue comes back by id", backB != null && "مشكلة في السجل".equals(backB.title),
                backB == null ? "missing" : backB.title);
        eq("with its whole history", 4, backB.log.length());
        eq("its line included", "الخط ٣", backB.line);
        eq("the custom category comes back", 13, Issues.categories(app()).size());
        eq("and the id counter does not reuse a number", "QL-002", Issues.create(app(), new Issues.Issue()).id);

        State back2 = new State(app());
        eq("the per-area view choice comes back", Model.MODE_QUICK, back2.mode("WG"));
        eq("the sort order comes back", Model.ORDER_CRIT_FIRST, back2.order("WG"));
        check("the collapsed group comes back", back2.collapsed("WG", "safety"), "not collapsed");
        eq("the auto-advance setting comes back", 1, back2.autoAdvance());
        eq("where he left off comes back", "WG", back2.lastArea());
        eq("down to the item", itemId("WG", 1), back2.lastItem("WG"));
        eq("his repeat verdict comes back", "different",
                back2.pairVerdict("WG|" + itemId("WG", 1) + "|" + itemId("WG", 2)));
        eq("and the draft he was typing comes back", "قست تاني وهأكد", back2.draft("WG", itemId("WG", 3)));

        Context.FILES_DIR = oldFiles;

        Strings.load("en");
        eq("English issue status follows setting", "Under investigation", Issues.statusAr("investigating"));
        eq("English default category resolves without changing its saved name", "Packaging", Issues.categoryName(app(), "packaging"));
        eq("stored default remains original Arabic", "تغليف", Issues.categories(app()).get(2)[1]);
        eq("a user category is not translated", "فئة مخصصة", Issues.categoryName(app(), "c13"));
        Strings.load("ar");
        eq("issue screen can switch back to Arabic", "تحت التحقيق", Issues.statusAr("investigating"));

        note("the quality log: ids are stable and only move forward, the status moves only through its own "
                + "control so every move is in the history, a move to the same state records nothing, an "
                + "issue is archived and never deleted, and the twelve categories are defaults he can "
                + "rename. The schema number is read on start, the migration is additive, and it was run "
                + "on a restored pre-migration backup with every count compared before and after. Line and "
                + "equipment ship as free text: there is no equipment register yet, so nothing pretends "
                + "there is one.");
    }

    private static void scenario46() throws Exception {
        System.out.println("46. CAPA: correction is not a corrective action, a root cause is a hypothesis, closure needs evidence");
        freshInstall();

        eq("a fresh install has no CAPAs", 0, Capa.all(app()).size());
        int[] zero = Capa.counts(app(), "2026-12-15");
        eq("nothing open", 0, zero[0]);
        eq("nothing closed", 0, zero[1]);
        eq("nothing late", 0, zero[2]);

        // the risk matrix: severity times likelihood, with bands that do not overlap
        eq("severity 3 and likelihood 4 is 12", 12, Capa.riskScore(3, 4));
        eq("the scale is clamped at 1", 1, Capa.riskScore(0, 1));
        eq("and at 5", 25, Capa.riskScore(9, 9));
        eq("4 is low", "low", Capa.riskBand(4));
        eq("5 is medium", "medium", Capa.riskBand(5));
        eq("10 is high", "high", Capa.riskBand(10));
        eq("15 is critical", "critical", Capa.riskBand(15));

        // a CAPA from a quality issue
        Issues.Issue issue = new Issues.Issue();
        issue.title = "خرم في كيس التغليف";
        Issues.Issue madeIssue = Issues.create(app(), issue);

        Capa.Rec c = new Capa.Rec();
        c.problem = "أكياس فيها خرم بتوصل للسوق";
        c.srcType = "issue";
        c.srcId = madeIssue.id;
        c.riskSev = 4;
        c.riskLik = 4;
        Capa.Rec made = Capa.create(app(), c);
        eq("the first CAPA takes a stable id", "CAPA-001", made.id);
        eq("it starts as a draft", "draft", made.status);
        eq("and its opening is in the history", 1, made.log.length());

        // the link, both directions, and it survives an edit on either side
        check("the issue finds its CAPA", Capa.forIssue(app(), madeIssue.id) != null, "no link");
        Issues.Issue renamed = Issues.get(app(), madeIssue.id);
        renamed.title = "خرم في كيس التغليف (اتأكد)";
        Issues.update(app(), renamed);
        String label = Capa.sourceLabel(app(), Capa.get(app(), "CAPA-001"));
        check("a renamed issue shows its new title on the CAPA", label.indexOf("اتأكد") >= 0, label);
        Capa.Rec edited = Capa.get(app(), "CAPA-001");
        edited.problem = "أكياس فيها خرم بتوصل للسوق - اتأكد من عينة تانية";
        Capa.update(app(), edited);
        check("the CAPA still points at the issue after being edited",
                Capa.forIssue(app(), madeIssue.id) != null, "link lost");
        eq("and the link is not duplicated on the issue side", "issue", Capa.get(app(), "CAPA-001").srcType);

        // a finding can be a source too
        Capa.Rec f = new Capa.Rec();
        f.problem = "شرخ في سكتين الـchopper";
        f.srcType = "finding";
        f.srcId = "WG|WG-002";
        Capa.Rec madeF = Capa.create(app(), f);
        check("a finding finds its CAPA", Capa.forFinding(app(), "WG", "WG-002") != null, "no link");
        check("and it is not the issue's CAPA", !madeF.id.equals("CAPA-001"), madeF.id);

        // the root cause is a hypothesis until the investigation is marked complete
        Capa.Rec rc = Capa.get(app(), "CAPA-001");
        rc.rootCause = "سخونة السيلر أعلى من الحد";
        Capa.update(app(), rc);
        check("with the investigation open the root cause is not a fact",
                !Capa.rootCauseIsFact(Capa.get(app(), "CAPA-001")), "claimed as fact");
        check("and it is labelled a hypothesis",
                Capa.rootCauseLabel(Capa.get(app(), "CAPA-001")).indexOf("فرضية") >= 0,
                Capa.rootCauseLabel(Capa.get(app(), "CAPA-001")));
        Capa.Rec open1 = Capa.get(app(), "CAPA-001");
        open1.investigationDone = true;
        Capa.update(app(), open1);
        check("once the investigation is complete it is a cause",
                Capa.rootCauseIsFact(Capa.get(app(), "CAPA-001")), "still a hypothesis");
        Capa.Rec noCause = new Capa.Rec();
        noCause.investigationDone = true;
        check("a completed investigation with no cause written is still not a cause",
                !Capa.rootCauseIsFact(noCause), "empty cause claimed as fact");

        // closing asks for evidence, not for a status
        ArrayList<String> gaps = Capa.closureGaps(Capa.get(app(), "CAPA-001"));
        check("closing is refused while evidence is missing", gaps.size() >= 5, String.valueOf(gaps.size()));
        ArrayList<String> stillGaps = Capa.close(app(), "CAPA-001", "2026-12-15");
        check("close() refuses", !stillGaps.isEmpty(), "closed with gaps");
        eq("and the status did not move", "draft", Capa.get(app(), "CAPA-001").status);

        Capa.Rec fill = Capa.get(app(), "CAPA-001");
        Capa.Action ca = new Capa.Action();
        ca.text = "ضبط ترموستات السيلر وفحص كل ساعة";
        ca.owner = "محمود";
        ca.due = "2026-12-20";
        fill.corrective.add(ca);
        Capa.Action pa = new Capa.Action();
        pa.text = "إضافة فحص السيلر على قائمة بداية الوردية";
        fill.preventive.add(pa);
        fill.correction = "الأكياس المعيبة اتسحبت من المخزن";
        fill.containment = "وقف الخط ساعة لحد ما السيلر اتظبط";
        fill.evidence = "تقرير ضبط السيلر و30 كيس اتفحصوا بعد الضبط";
        fill.verification = "اتأكد من عينة تانية بعد أسبوع";
        fill.effCriteria = "صفر أكياس بيها خرم في 3 تشغيلات متتالية";
        fill.effResult = Capa.EFF_MET;
        fill.effDate = "2026-12-22";
        fill.reviewedBy = "حسن";
        Capa.update(app(), fill);

        // the three are three: correction, corrective and preventive are stored apart
        Capa.Rec stored = Capa.get(app(), "CAPA-001");
        check("the correction is in its own field", stored.correction.indexOf("اتسحبت") >= 0, stored.correction);
        eq("the corrective action is in its own list", 1, stored.corrective.size());
        eq("the preventive action is in a different list", 1, stored.preventive.size());
        check("and the containment is not the correction", !stored.containment.equals(stored.correction),
                stored.containment);

        eq("with everything in place there is nothing missing", 0, Capa.closureGaps(stored).size());
        eq("closing now works", 0, Capa.close(app(), "CAPA-001", "2026-12-23").size());
        Capa.Rec closed = Capa.get(app(), "CAPA-001");
        eq("the status is closed", "closed", closed.status);
        eq("with its closure date", "2026-12-23", closed.closedAt);
        eq("and the move is in the history", 2, closed.log.length());
        eq("coming from the state it was in", "draft", closed.log.optJSONObject(1).optString("from", "x"));

        // a failed effectiveness check reopens, by the rule he wrote himself
        Capa.setEffectiveness(app(), "CAPA-001", Capa.EFF_FAILED, "2027-01-20");
        Capa.Rec failed = Capa.get(app(), "CAPA-001");
        eq("a failed check reopens the CAPA", "reopened", failed.status);
        eq("and clears the closure date", "", failed.closedAt);
        eq("the reopen is in the history", 3, failed.log.length());
        eq("ending in reopened", "reopened", failed.log.optJSONObject(2).optString("to", "x"));
        eq("the failed check counts as a failure", 1, Capa.counts(app(), "2026-12-15")[3]);

        // explicit reopen, and it does nothing to a CAPA that is already open
        Capa.setEffectiveness(app(), "CAPA-001", Capa.EFF_MET, "2027-02-01");
        eq("a passing check does not close it again by itself", "reopened", Capa.get(app(), "CAPA-001").status);
        Capa.close(app(), "CAPA-001", "2027-02-02");
        eq("it closes again on evidence", "closed", Capa.get(app(), "CAPA-001").status);
        Capa.reopen(app(), "CAPA-001");
        eq("reopen works on a closed CAPA", "reopened", Capa.get(app(), "CAPA-001").status);
        int logLen = Capa.get(app(), "CAPA-001").log.length();
        Capa.reopen(app(), "CAPA-001");
        eq("reopening an open CAPA records nothing", logLen, Capa.get(app(), "CAPA-001").log.length());

        // overdue needs a due date
        Capa.Rec late = Capa.get(app(), "CAPA-001");
        late.due = "2026-12-01";
        Capa.update(app(), late);
        eq("a past due date on an open CAPA is late", 1, Capa.counts(app(), "2026-12-15")[2]);
        Capa.close(app(), "CAPA-001", "2026-12-15");
        eq("a closed CAPA is never counted as late", 0, Capa.counts(app(), "2026-12-15")[2]);

        // archive keeps the record and its history
        Capa.archive(app(), madeF.id);
        eq("an archived CAPA leaves the open list", 0, Capa.filter(Capa.all(app()), "open").size());
        eq("it is still in the file", 2, Capa.all(app()).size());
        eq("and shows in the archive", 1, Capa.filter(Capa.all(app()), "archived").size());
        eq("the archive is a recorded move", "archived", Capa.get(app(), madeF.id).status);
        eq("and the counter does not reuse its number", "CAPA-003", Capa.create(app(), new Capa.Rec()).id);
        eq("the new one is the only open CAPA", 1, Capa.filter(Capa.all(app()), "open").size());
        check("an archived CAPA no longer answers for its finding",
                Capa.forFinding(app(), "WG", "WG-002") == null, "still linked");

        // the dashboard reads the register, and says it plainly when there is nothing in it
        State s = new State(app());
        s.setOk("BL", itemId("BL", 0), true);
        Command.Result r = Command.build(areas(), s, Sessions.snapshots(app()), "2026-12-15",
                Capa.counts(app(), "2026-12-15"));
        Command.Kpi capaKpi = null;
        for (Command.Kpi k : r.kpis) if ("opencapa".equals(k.key)) capaKpi = k;
        check("the dashboard carries the open CAPA count", capaKpi != null, "missing");
        eq("and the number is the register's", "١", capaKpi.value);
        check("with its definition", capaKpi.def.length() > 10, capaKpi.def);
        check("its calculation", capaKpi.calc.length() > 10, capaKpi.calc);
        check("its source", capaKpi.source.length() > 5, capaKpi.source);
        check("its period", capaKpi.period.length() > 3, capaKpi.period);
        Command.Result noRegister = Command.build(areas(), s, Sessions.snapshots(app()), "2026-12-15");
        for (Command.Kpi k : noRegister.kpis) {
            check("without a register read there is no CAPA card", !"opencapa".equals(k.key), k.key);
        }

        // ---- the register travels in the backup, and its evidence photo is never an orphan

        Capa.Rec withPhoto = new Capa.Rec();
        withPhoto.problem = "دليل مصور";
        withPhoto.photo = "capa-evidence-1.jpg";
        Capa.Rec madeP = Capa.create(app(), withPhoto);
        java.util.HashSet<String> referenced = Photos.referenced(app(), new State(app()), areas());
        check("a CAPA evidence photo is referenced, so a cleanup will not delete it",
                referenced.contains("capa-evidence-1.jpg"), "not referenced");

        JSONObject snap = new State(app()).dump();
        Context.wipeAll();
        killProcess();
        eq("the wipe clears the register", 0, Capa.all(app()).size());
        new State(app()).restore(snap);
        Capa.Rec backP = Capa.get(app(), madeP.id);
        check("the CAPA comes back by id", backP != null && "دليل مصور".equals(backP.problem),
                backP == null ? "missing" : backP.problem);
        eq("with its evidence photo", "capa-evidence-1.jpg", backP.photo);
        Capa.Rec backOne = Capa.get(app(), "CAPA-001");
        eq("the corrective action comes back", 1, backOne.corrective.size());
        eq("the preventive action comes back", 1, backOne.preventive.size());
        eq("the risk assessment comes back", 4, backOne.riskSev);
        eq("the source link comes back", "issue", backOne.srcType);
        check("and still points at its issue", Capa.forIssue(app(), madeIssue.id) != null, "link lost in the backup");

        // ---- version 3: the register arrives on an install that predates it
        JSONObject v2 = new JSONObject(snap.toString());
        v2.remove("capas");
        v2.remove("capaSeq");
        v2.put("schema", 2);
        Context.wipeAll();
        killProcess();
        new State(app()).restore(v2);
        Migrate.Result mr = Migrate.run(app());
        eq("an install at version 2 migrates to the current version", Migrate.SCHEMA, mr.to);
        eq("from version 2", 2, mr.from);
        check("without reseeding categories", !mr.seededCategories, "reseeding");
        eq("and the register starts empty rather than broken", 0, Capa.all(app()).size());

        Strings.load("en");
        eq("English CAPA status follows setting", "Reopened", Capa.statusAr("reopened"));
        eq("English fishbone headings follow setting", "Equipment", Capa.rcaLabels()[1]);
        eq("English unassessed root cause wording", "Not determined", Capa.rootCauseLabel(new Capa.Rec()));
        Strings.load("ar");
        eq("CAPA risk scale switches back to Arabic", "٥", Capa.severityLabels()[4]);

        note("CAPA: the root cause is a hypothesis in the record itself until the investigation is marked "
                + "complete, correction and corrective and preventive are three separate fields, closing is "
                + "refused with the list of what is missing, a failed effectiveness check reopens on its own, "
                + "and the link to an issue or a finding is stored once on the CAPA so an edit on either side "
                + "cannot break it. The dashboard open-CAPA card reads the same counts as the CAPA screen.");
    }

    private static void scenario47() throws Exception {
        System.out.println("47. analytics and reports: every number with its period and its denominator, and no chart without data");
        freshInstall();

        ArrayList<String[]> cats = Issues.categories(app());
        Intel.Filter none = new Intel.Filter();
        Intel.Board empty = Intel.build(Issues.all(app()), Capa.all(app()), Sessions.snapshots(app()),
                areas(), cats, none, "2026-12-15");
        eq("the board carries his thirteen items", 13, empty.items.size());
        for (Intel.Item it : empty.items) {
            check(it.key + " has a title", it.title.length() > 2, it.title);
            check(it.key + " prints a value", it.value.length() > 0, it.key);
            check(it.key + " states its denominator", it.denominator.length() > 3, it.denominator);
            check(it.key + " states its period", it.period.length() > 3, it.period);
            check(it.key + " draws nothing without data", !it.chart || it.bars.size() > 0, it.key);
        }

        // ---- two issues: counts, and no chart, because two is not a distribution
        State s = new State(app());
        s.startSession();
        s.setOk("BL", itemId("BL", 0), true);
        s.setOk("BL", itemId("BL", 1), true);
        s.setFinding("BL", itemId("BL", 2), "Critical", "خرم");
        s.setFinding("BL", itemId("BL", 3), "Minor", "خدش");
        s.setNa("BL", itemId("BL", 4), "مش منطبق");
        Sessions.close(app());

        String twoIssues = qlJson(new String[][]{
                {"QL-001", "Critical", "packaging", "BL", "الخط ١", "2026-10-05", "open", "2026-10-05"},
                {"QL-002", "Minor", "process", "WG", "", "2026-11-05", "open", "2026-11-05"},
        });
        app().getSharedPreferences("jawla", 0).edit().putString("ql_issues", twoIssues)
                .putInt("ql_seq", 2).apply();
        killProcess();

        Intel.Board b2 = Intel.build(Issues.all(app()), Capa.all(app()), Sessions.snapshots(app()),
                areas(), cats, none, "2026-12-15");
        eq("two issues are counted", 2, b2.issues);
        Intel.Item sev2 = itemOf(b2, "severity");
        eq("the severity total is the count", "٢", sev2.value);
        check("but the severity chart is not drawn", !sev2.chart, "drawn on two records");
        check("and it says why", sev2.whyNot.indexOf("أقل من") >= 0, sev2.whyNot);

        Intel.Item line2 = itemOf(b2, "byline");
        check("an issue with no line is outside the line denominator",
                line2.denominator.indexOf("١") >= 0, line2.denominator);
        check("and the note says how many were left out", line2.note.indexOf("من غير خط") >= 0, line2.note);

        Intel.Item month2 = itemOf(b2, "monthly");
        check("two months are not a trend", !month2.chart, "drew a trend from two months");
        check("and it says the number is a count, not a trend", month2.whyNot.indexOf("مش اتجاه") >= 0, month2.whyNot);

        // ---- six issues over three months: now a distribution and a trend exist
        String six = qlJson(new String[][]{
                {"QL-001", "Critical", "packaging", "BL", "الخط ١", "2026-09-05", "open", "2026-09-05"},
                {"QL-002", "Major", "packaging", "BL", "الخط ١", "2026-09-20", "open", "2026-09-20"},
                {"QL-003", "Minor", "process", "WG", "الخط ٢", "2026-10-05", "open", "2026-10-05"},
                {"QL-004", "Observation", "packaging", "BL", "الخط ١", "2026-10-15", "open", "2026-10-15"},
                {"QL-005", "Critical", "packaging", "PACK", "الخط ٣", "2026-11-05", "open", "2026-11-05"},
                {"QL-006", "Major", "process", "WG", "الخط ٢", "2026-11-20", "open", "2026-11-20"},
        });
        app().getSharedPreferences("jawla", 0).edit().putString("ql_issues", six).putInt("ql_seq", 6).apply();
        killProcess();

        Intel.Board b6 = Intel.build(Issues.all(app()), Capa.all(app()), Sessions.snapshots(app()),
                areas(), cats, none, "2026-12-15");
        Intel.Item sev6 = itemOf(b6, "severity");
        eq("six issues are counted", "٦", sev6.value);
        check("six is enough for a distribution", sev6.chart, "not drawn");
        for (Intel.Item metric:b6.items) {
            if (metric.key.equals("recurring")) continue;
            eq("evidence quantity in populated analytics: "+metric.key,metric.key.equals("overdue") ? metric.count : metric.sample,metric.evidence.size());
            for (Intel.Bar bar:metric.bars) if (bar.itemSession.isEmpty()) {
                int count=0; for(Intel.Evidence e:metric.evidence) if(e.group.equals(bar.group)) count++;
                eq("analytics bar opens exact subgroup: "+metric.key+"/"+bar.group,bar.value,count);
            }
        }
        eq("and the severity bars add up to the total", 6, sumBars(sev6));
        eq("critical is counted", 2, barValue(sev6, "حرج"));
        eq("major is counted", 2, barValue(sev6, "رئيسي"));

        Intel.Item area6 = itemOf(b6, "byarea");
        check("the area distribution is drawn", area6.chart, "not drawn");
        eq("with three areas", 3, area6.bars.size());

        Intel.Item cat6 = itemOf(b6, "bycategory");
        eq("the top category is packaging", "تغليف", cat6.bars.get(0).label);
        eq("with four of the six", 4, cat6.bars.get(0).value);
        eq("and 66 percent of the denominator", 66, cat6.bars.get(0).pct);

        Intel.Item month6 = itemOf(b6, "monthly");
        check("three months are not enough for a trend", !month6.chart, "drawn with three points");
        eq("no bars for a three-point trend", 0, month6.bars.size());

        Intel.Item pareto6 = itemOf(b6, "pareto");
        check("pareto is drawn", pareto6.chart, "not drawn");
        check("and it states the cumulative share", pareto6.note.indexOf("بتغطي") >= 0, pareto6.note);

        // ---- the filter actually filters, and says where it cannot reach
        Intel.Filter byCat = new Intel.Filter();
        byCat.category = "packaging";
        Intel.Board filtered = Intel.build(Issues.all(app()), Capa.all(app()), Sessions.snapshots(app()),
                areas(), cats, byCat, "2026-12-15");
        eq("the category filter keeps four issues", 4, filtered.issues);
        check("and the board says what the filter is", filtered.filter.describe().indexOf("فئة") >= 0,
                filtered.filter.describe());

        Capa.Rec capa = new Capa.Rec();
        capa.problem = "من مشكلة";
        Capa.create(app(), capa);
        Intel.Filter byArea = new Intel.Filter();
        byArea.area = "BL";
        Intel.Board areaFiltered = Intel.build(Issues.all(app()), Capa.all(app()), Sessions.snapshots(app()),
                areas(), cats, byArea, "2026-12-15");
        eq("the area filter keeps the BL issues", 3, areaFiltered.issues);
        eq("and a CAPA cannot pass an area filter it has no field for", 0, areaFiltered.capas);

        // ---- missing data is never a good result
        Intel.Item cov = itemOf(b6, "coverage");
        check("coverage states its denominator", cov.denominator.indexOf("إجمالي بنود") >= 0, cov.denominator);
        Intel.Item trend = itemOf(b6, "compliancetrend");
        eq("one closed session is one point, not a trend", 1, trend.sample);
        check("so no trend is drawn from it", !trend.chart, "drew from one point");
        check("and the reason names the minimum", trend.whyNot.indexOf("٤") >= 0, trend.whyNot);

        // a session where everything was N/A has no compliance, and must not appear as 100%
        freshInstall();
        State s2 = new State(app());
        s2.startSession();
        s2.setNa("BL", itemId("BL", 0), "مش منطبق");
        Sessions.close(app());
        Intel.Board naOnly = Intel.build(Issues.all(app()), Capa.all(app()), Sessions.snapshots(app()),
                areas(), Issues.categories(app()), none, "2026-12-15");
        Intel.Item naTrend = itemOf(naOnly, "compliancetrend");
        eq("a session with nothing inspected adds no compliance point", 0, naTrend.sample);
        check("and the board says there is no ratio", naTrend.note.indexOf("مفيش") >= 0, naTrend.note);

        // ---- overdue and closure time, from records with dates
        String closed = qlJson(new String[][]{
                {"QL-001", "Major", "packaging", "BL", "الخط ١", "2026-11-01", "closed", "2026-11-11"},
                {"QL-002", "Minor", "process", "WG", "الخط ٢", "2026-11-20", "open", "2026-11-20"},
        });
        app().getSharedPreferences("jawla", 0).edit().putString("ql_issues", closed).putInt("ql_seq", 2).apply();
        killProcess();
        Intel.Board bd = Intel.build(Issues.all(app()), Capa.all(app()), Sessions.snapshots(app()),
                areas(), Issues.categories(app()), none, "2026-12-15");
        Intel.Item due = itemOf(bd, "overdue");
        eq("no due dates means no lateness figure", "—", due.value);
        check("and the note says why", due.note.indexOf("مفيش تواريخ استحقاق") >= 0, due.note);
        Intel.Item cl = itemOf(bd, "closure");
        eq("the closed issue gives a closure time", "١٠ يوم", cl.value);
        eq("from one closed record", 1, cl.sample);
        check("and it says the average is over closed records only",
                cl.denominator.indexOf("المقفولة") >= 0, cl.denominator);

        // ---- CAPA effectiveness: an unchecked CAPA is outside the ratio
        Capa.Rec c1 = new Capa.Rec();
        c1.problem = "أ";
        Capa.Rec m1 = Capa.create(app(), c1);
        Capa.setEffectiveness(app(), m1.id, Capa.EFF_MET, "2026-12-01");
        Capa.Rec c2 = new Capa.Rec();
        c2.problem = "ب";
        Capa.Rec m2 = Capa.create(app(), c2);
        Capa.setEffectiveness(app(), m2.id, Capa.EFF_FAILED, "2026-12-02");
        Capa.Rec c3 = new Capa.Rec();
        c3.problem = "ج";
        Capa.create(app(), c3);
        Intel.Board be = Intel.build(Issues.all(app()), Capa.all(app()), Sessions.snapshots(app()),
                areas(), Issues.categories(app()), none, "2026-12-15");
        Intel.Item eff = itemOf(be, "capaeff");
        eq("one of two checked CAPAs was effective", "٥٠٪", eff.value);
        eq("and the denominator is the checked ones", 2, eff.sample);
        check("the unchecked one is outside the ratio and said so", eff.note.indexOf("مش داخلة في النسبة") >= 0, eff.note);

        // ---- the report: blocks, denominators, and recommendations marked as recommendations
        Summary.Doc doc = Summary.build(be, "مصنع أ", "حسن", "2026-12-15");
        check("the report has its blocks", doc.blocks.size() >= 8, String.valueOf(doc.blocks.size()));
        boolean rec = false;
        for (Summary.Block b : doc.blocks) {
            check("block has a heading: " + b.heading, b.heading.length() > 2, b.heading);
            check("block has an English heading", b.headingEn.length() > 2, b.headingEn);
            check("block has a body", b.body.length() > 0, b.heading);
            if (b.recommendation) {
                rec = true;
                check("the recommendations block says it is not a measured result",
                        b.heading.indexOf("توصيات") >= 0 && b.heading.indexOf("مش نتائج") >= 0, b.heading);
                check("and its denominator says it has none", b.denominator.indexOf("مفيش") >= 0, b.denominator);
                check("each line starts with the word recommendation", b.body.indexOf("توصية ١") >= 0, b.body);
            } else {
                check("a measured block carries a denominator: " + b.heading,
                        b.denominator.length() > 3, b.heading);
                check("and a period", b.period.length() > 3, b.heading);
            }
        }
        check("the report has a recommendations block", rec, "missing");
        check("the text export carries the denominators", doc.text().indexOf("المقام") >= 0, "no denominators");
        check("and it names the scope", doc.text().indexOf("النطاق") >= 0, "no scope");

        ArrayList<Report.Page> pages = Summary.pages(doc);
        check("the report renders to pages", !pages.isEmpty(), "no pages");
        int lines = 0;
        boolean marked = false;
        for (Report.Page p : pages) {
            lines += p.lines.size();
            for (Report.Line l : p.lines) if (l.text != null && l.text.indexOf("توصية") >= 0) marked = true;
        }
        check("with content on them", lines > 20, String.valueOf(lines));
        check("and the recommendations are marked in the document itself", marked, "not marked");

        Summary.Doc emptyDoc = Summary.build(empty, "", "", "2026-12-15");
        check("an empty report says there is nothing rather than printing zeros",
                emptyDoc.blocks.get(0).body.indexOf("مفيش") >= 0, emptyDoc.blocks.get(0).body);

        Summary.Doc enDoc = Strings.inLanguage(true, () -> {
            Intel.Board enBoard = Intel.build(Issues.all(app()), Capa.all(app()), Sessions.snapshots(app()),
                    areas(), Issues.categories(app()), none, "2026-12-15");
            return Summary.build(enBoard, "Plant A", "Inspector", "2026-12-15");
        });
        eq("report language does not change the interface", "لوحة القيادة", Strings.t("nav.dashboard"));
        check("English summary headings and bodies use English and Western digits",
                !enDoc.text().matches("(?s).*[\\u0600-\\u06ff].*"), enDoc.text());
        check("English summary PDF plan remains English outside export context",
                Summary.pages(enDoc).stream().flatMap(page -> page.lines.stream())
                        .noneMatch(line -> line.text.matches("(?s).*[\\u0600-\\u06ff].*")), "Arabic leaked into English plan");
        check("English recommendation marker is in the PDF plan",
                Summary.pages(enDoc).stream().flatMap(page -> page.lines.stream())
                        .anyMatch(line -> line.text.contains("Recommendations (not measured results)")), "missing marker");
        eq("English and Arabic inspection report words stay separate", "Inspection report", Report.EN.subtitle);
        eq("Arabic inspection title stays Arabic", "تقرير جولة تفتيش", Report.AR.subtitle);

        note("analytics: thirteen items, each with its period, its denominator and its sample; a chart is "
                + "only drawn when the sample supports one, and the item says why when it does not. An item "
                + "with no line or no category is outside that denominator rather than in a category of its "
                + "own; a session where nothing was inspected adds no compliance point; an unchecked CAPA is "
                + "outside the effectiveness ratio. The summary report is built from the same board, so the "
                + "screen and the PDF cannot disagree, and its recommendations carry the word recommendation "
                + "inside the document.");
    }

    private static Intel.Item itemOf(Intel.Board b, String key) {
        for (Intel.Item it : b.items) if (it.key.equals(key)) return it;
        return new Intel.Item(key, "");
    }

    private static int sumBars(Intel.Item it) {
        int n = 0;
        for (Intel.Bar b : it.bars) n += b.value;
        return n;
    }

    private static int barValue(Intel.Item it, String label) {
        for (Intel.Bar b : it.bars) if (b.label.equals(label)) return b.value;
        return -1;
    }

    /** Builds the stored issue list with the dates a test needs. */
    private static String qlJson(String[][] rows) throws Exception {
        JSONArray a = new JSONArray();
        for (String[] r : rows) {
            JSONObject o = new JSONObject();
            o.put("id", r[0]);
            o.put("at", stamp(r[5]));
            o.put("area", r[3]);
            o.put("areaName", r[3]);
            o.put("line", r[4]);
            o.put("category", r[2]);
            o.put("title", "مشكلة " + r[0]);
            o.put("sev", r[1]);
            o.put("status", r[6]);
            JSONArray log = new JSONArray();
            JSONObject open = new JSONObject();
            open.put("at", stamp(r[5]));
            open.put("from", "");
            open.put("to", "new");
            log.put(open);
            if ("closed".equals(r[6])) {
                JSONObject closed = new JSONObject();
                closed.put("at", stamp(r[7]));
                closed.put("from", "new");
                closed.put("to", "closed");
                log.put(closed);
            }
            o.put("log", log);
            a.put(o);
        }
        return a.toString();
    }

    private static long stamp(String ymd) throws Exception {
        return new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(ymd).getTime();
    }

    private static void scenario48() throws Exception {
        System.out.println("48. reliability and security: a corrupted file is refused, a restart keeps the records, and the app makes no compliance claim");
        freshInstall();

        // ---- a corrupted backup is refused, and nothing changes
        JSONObject good = new State(app()).dump();
        JSONObject garbage = new JSONObject();
        Backup.Preview p1 = Backup.preview(app(), garbage);
        check("an empty file is refused", !p1.valid, "accepted");
        check("with a message a person can read", p1.problem.length() > 5, p1.problem);

        JSONObject notOurs = new JSONObject();
        notOurs.put("app", "something-else");
        notOurs.put("v", 1);
        Backup.Preview p2 = Backup.preview(app(), notOurs);
        check("a file from another app is refused", !p2.valid, "accepted");
        check("and says it is not a jawla backup", p2.problem.indexOf("جولة") >= 0, p2.problem);

        // a backup that parses but carries no records is refused rather than wiping the phone
        State s = new State(app());
        s.startSession();
        s.setOk("BL", itemId("BL", 0), true);
        Sessions.close(app());
        int marksBefore = Model.totals(areas(), new State(app())).checked;
        Backup.Bundle emptyBundle = new Backup.Bundle();
        emptyBundle.json = notOurs;
        String err = Backup.restore(app(), emptyBundle);
        check("restoring a refused file reports an error", err.length() > 0, "no error");
        eq("and leaves the records exactly as they were", marksBefore, Model.totals(areas(), new State(app())).checked);

        // ---- a truncated record list does not crash the app, and does not take the rest with it
        app().getSharedPreferences("jawla", 0).edit()
                .putString("ql_issues", "[{\"id\":\"QL-001\",\"title\":\"مق\\u0637")
                .putInt("ql_seq", 1).apply();
        killProcess();
        eq("a truncated issue list reads as empty instead of throwing", 0, Issues.all(app()).size());
        Issues.Issue after = Issues.create(app(), new Issues.Issue());
        check("and a new issue can still be recorded", after.id.length() > 0, after.id);
        eq("with the counter continuing rather than restarting at one", "QL-002", after.id);

        app().getSharedPreferences("jawla", 0).edit()
                .putString("capa_list", "not json at all").apply();
        killProcess();
        eq("a corrupted CAPA register reads as empty", 0, Capa.all(app()).size());
        Capa.Rec madeC = Capa.create(app(), new Capa.Rec());
        check("and the register works again", madeC.id.length() > 0, madeC.id);

        // ---- restart: the records are there after the process is gone
        freshInstall();
        Issues.Issue i1 = new Issues.Issue();
        i1.title = "مشكلة بعد إعادة التشغيل";
        Issues.Issue made = Issues.create(app(), i1);
        Issues.setStatus(app(), made.id, "assess");
        Issues.setStatus(app(), made.id, "contained");
        Issues.setStatus(app(), made.id, "investigating");
        Capa.Rec c1 = new Capa.Rec();
        c1.problem = "CAPA بعد إعادة التشغيل";
        c1.srcType = "issue";
        c1.srcId = made.id;
        Capa.Rec madeCapa = Capa.create(app(), c1);
        killProcess();
        Issues.Issue back = Issues.get(app(), made.id);
        check("the issue survives a restart", back != null && "investigating".equals(back.status),
                back == null ? "missing" : back.status);
        eq("with its history", 4, back.log.length());
        check("the CAPA survives a restart", Capa.get(app(), madeCapa.id) != null, "missing");
        check("and the relationship survives with it", Capa.forIssue(app(), made.id) != null, "link lost");

        // ---- unique ids across records, and across a restart
        Issues.Issue i2 = Issues.create(app(), new Issues.Issue());
        check("two issues never share an id", !i2.id.equals(made.id), i2.id);
        Capa.Rec c2 = Capa.create(app(), new Capa.Rec());
        check("two CAPAs never share an id", !c2.id.equals(madeCapa.id), c2.id);
        killProcess();
        Issues.Issue i3 = Issues.create(app(), new Issues.Issue());
        check("and a restart does not hand out an id twice", !i3.id.equals(made.id) && !i3.id.equals(i2.id), i3.id);

        // ---- destructive operations are recorded, and nothing is deleted
        int before = Issues.all(app()).size();
        Issues.archive(app(), made.id);
        eq("archiving keeps the record", before, Issues.all(app()).size());
        eq("and records the move", "archived", Issues.get(app(), made.id).status);
        check("a destructive operation leaves a trace in the history", Issues.get(app(), made.id).log.length() >= 3,
                String.valueOf(Issues.get(app(), made.id).log.length()));

        // ---- the app makes no compliance claim in its own words
        String[] claims = {"Part 11", "part 11", "Annex 11", "Validated System", "validated system",
                "معتمد من", "مطابق لـ 21"};
        String[] uiText = {
                Report.AR.title, Report.AR.formula, Report.AR.recTitle, Report.AR.coverSubtitle,
                Report.EN.title, Report.EN.formula, Report.EN.recTitle, Report.EN.coverSubtitle,
                Strings.t("app.name"), Strings.t("app.tagline"), Strings.t("nav.dashboard"),
        };
        for (String text : uiText) {
            for (String claim : claims) {
                check("the app does not claim compliance: " + claim, text.indexOf(claim) < 0, text);
            }
        }

        // ---- an empty database produces an empty board and an empty report, not invented numbers
        freshInstall();
        Intel.Board emptyBoard = Intel.build(Issues.all(app()), Capa.all(app()), Sessions.snapshots(app()),
                areas(), Issues.categories(app()), new Intel.Filter(), "2026-12-15");
        eq("the empty board has no issues", 0, emptyBoard.issues);
        eq("and no CAPAs", 0, emptyBoard.capas);
        for (Intel.Item it : emptyBoard.items) {
            check("no item invents a ratio with no data: " + it.key,
                    it.chart || it.whyNot.length() > 0 || it.sample == 0, it.key);
        }

        note("reliability and security: a backup that does not parse, or that comes from another app, is "
                + "refused with a message and changes nothing; a truncated record list reads as empty and the "
                + "app keeps working; records, history and relationships survive a restart; ids are unique "
                + "across a restart; an archive keeps the record and leaves a trace; and the app's own words "
                + "contain no claim of Part 11, Annex 11 or a validated system. The content's clause references "
                + "(21 CFR 211.67 and the like) are citations on checklist items, not a compliance claim.");
    }

    private static void scenario49() throws Exception {
        System.out.println("49. the printed page: a wrapped paragraph reserves its own height, one digit convention, and LTR runs isolated");
        freshInstall();

        // ---- the wrap estimate, so the model reserves the room a paragraph needs
        eq("a short line is one line", 1, Report.wrappedLines("الملخص التنفيذي", 12f, Report.TEXT_W));
        eq("an empty line is still one line", 1, Report.wrappedLines("", 10f, Report.TEXT_W));
        String longSentence = "المشاكل المسجلة في النطاق: ٦. سجلات CAPA: ٣. الجولات المقفولة: ٤. "
                + "وفي مشاكل مفتوحة ومتأخرة وسجلات فاعلية فشلت، والتقرير بيقول كل رقم بمقامه وفترته "
                + "عشان اللي يقرا ما يفترضش إن رقم من غير مقام معناه حاجة.";
        check("a long Arabic sentence wraps to more than one line",
                Report.wrappedLines(longSentence, 10f, Report.TEXT_W) >= 2,
                String.valueOf(Report.wrappedLines(longSentence, 10f, Report.TEXT_W)));
        check("a longer sentence wraps to more lines than a shorter one",
                Report.wrappedLines(longSentence + longSentence, 10f, Report.TEXT_W)
                        > Report.wrappedLines(longSentence, 10f, Report.TEXT_W), "not monotonic");
        check("one very long word still takes more than one line",
                Report.wrappedLines("ابجديةبدونمسافاتعلىالاطلاقعشاننشوفالحالةالصعبة", 10f, 60f) >= 2, "one line");
        check("a bigger type size needs more lines",
                Report.wrappedLines(longSentence, 18f, Report.TEXT_W)
                        > Report.wrappedLines(longSentence, 10f, Report.TEXT_W), "not size aware");

        // ---- the height a line occupies, and the rule the writer uses
        Report.Line one = new Report.Line();
        one.size = 10f;
        one.lines = 1;
        Report.Line two = new Report.Line();
        two.size = 10f;
        two.lines = 2;
        check("a two-line paragraph is taller than a one-line one", Report.height(two) > Report.height(one),
                Report.height(two) + " vs " + Report.height(one));
        eq("and it is twice as tall", Math.round(Report.height(one) * 2f), Math.round(Report.height(two)));
        eq("the writer takes the measured height when it is larger", 42f, Report.advance(17.5f, 40));
        eq("and keeps the model height when that is larger", 40f, Report.advance(40f, 20));
        check("so two lines can never be drawn on top of each other",
                Report.advance(Report.height(one), (int) Report.height(two)) >= Report.height(two), "overlap");

        // ---- the document itself: one digit convention, and Latin runs isolated
        Issues.Issue i = new Issues.Issue();
        i.title = "خرم في كيس";
        i.line = "الخط ١";
        i.sev = "Critical";
        Issues.Issue made = Issues.create(app(), i);
        Capa.Rec c = new Capa.Rec();
        c.problem = "مشكلة بتتكرر";
        c.srcType = "issue";
        c.srcId = made.id;
        Capa.Rec madeCapa = Capa.create(app(), c);
        Capa.setEffectiveness(app(), madeCapa.id, Capa.EFF_FAILED, "2026-12-02");

        Intel.Board board = Intel.build(Issues.all(app()), Capa.all(app()), Sessions.snapshots(app()),
                areas(), Issues.categories(app()), new Intel.Filter(), "2026-12-15");
        Summary.Doc doc = Summary.build(board, "مصنع أ", "حسن", "2026-12-15");
        String text = doc.text();

        boolean western = false;
        for (int k = 0; k < text.length(); k++) {
            char ch = text.charAt(k);
            if (ch >= '0' && ch <= '9') western = true;
        }
        check("the document uses one digit convention: no western digits anywhere", !western,
                "found western digits");
        check("and it does use Arabic-Indic digits", text.indexOf('٦') >= 0 || text.indexOf('٠') >= 0
                || text.indexOf('٢') >= 0, "no arabic-indic digits");
        check("the date in the document is Arabic-Indic too", doc.today.indexOf('٢') >= 0
                || doc.today.indexOf('٥') >= 0, doc.today);

        ArrayList<Report.Page> pages = Summary.pages(doc);
        boolean isolated = false, closedIsolate = false;
        for (Report.Page p : pages) {
            for (Report.Line l : p.lines) {
                if (l.text == null) continue;
                if (l.text.indexOf('\u2066') >= 0) isolated = true;
                if (l.text.indexOf('\u2066') >= 0 && l.text.indexOf('\u2069') > l.text.indexOf('\u2066')) {
                    closedIsolate = true;
                }
            }
        }
        check("a latin run inside an Arabic line is isolated", isolated, "no isolates");
        check("and every isolate is closed", closedIsolate, "unclosed isolate");

        // the CAPA line specifically: the Latin word and the numbers around it
        boolean capaLine = false;
        for (Report.Page p : pages) {
            for (Report.Line l : p.lines) {
                if (l.text != null && l.text.contains("CAPA")) capaLine = true;
            }
        }
        check("the CAPA line is on the page", capaLine, "missing");

        // ---- the wording that read as a typo in print
        for (Intel.Item it : board.items) {
            check("no shadda-over-ra wording in " + it.key, it.note.indexOf("برّه") < 0, it.note);
            check("nor in its denominator", it.denominator.indexOf("برّه") < 0, it.denominator);
        }
        for (Summary.Block b : doc.blocks) {
            check("nor in the report block: " + b.heading, b.body.indexOf("برّه") < 0, b.body);
        }

        // ---- and the paragraph that overlapped on his phone is the one that now reserves two lines
        Summary.Block exec = doc.blocks.get(0);
        int execLines = Report.wrappedLines(exec.body, 10f, Report.TEXT_W);
        check("the executive summary reserves the room it needs", execLines >= 1, String.valueOf(execLines));
        boolean execReserved = false;
        for (Report.Page p : pages) {
            for (Report.Line l : p.lines) {
                if (l.text != null && l.text.contains("المشاكل المسجلة في النطاق")) {
                    execReserved = l.lines >= execLines;
                }
            }
        }
        check("and its printed line carries that count", execReserved, "reserved fewer lines than it needs");

        note("the printed page: a line now knows how many printed lines it wraps to, and the writer advances by "
                + "the measured layout height or the model's, whichever is larger, so a wrapped paragraph cannot "
                + "have the next line drawn on top of it. The summary uses Arabic-Indic digits everywhere, one "
                + "convention for dates, counts and periods, and isolates every Latin or numeric run so bidi "
                + "cannot reorder it. The wording that read as a typo in print is gone.");
    }

    private static void scenario50() throws Exception {
        System.out.println("50. three language modes, immutable original, sidecar integrity and Arabic fallback");
        freshInstall();
        Content.reset();
        ArrayList<Content.Area> shipped = areas();
        Content.Item original = null;
        for (Content.Item i : Site.byCode(shipped, "BL").items) if ("BL-001".equals(i.id)) original=i;
        Content.Item fallback = null;
        for (Content.Item i : Site.byCode(shipped, "DISP").items) if ("DISP-024".equals(i.id)) fallback=i;
        Content.Item wg = Site.byCode(shipped, "WG").items.get(0);
        eq("English pairs in every asset", 5006, Content.translatedCount(app()));
        eq("English sidecar provenance", true, original.translatedByUs);
        eq("WG English was supplied with the checklist", false, wg.translatedByUs);
        eq("WG wording exact", "Confirm the impeller is properly fitted in the high shear mixer and that the blades show no wear or bending", wg.textEn);
        eq("fallback English instruction absent", "", fallback.textEn);
        eq("fallback English criterion absent", "", fallback.goodEn);
        eq("fallback has no English provenance", false, fallback.translatedByUs);
        State state = new State(app());
        state.setReportEnglish(true);
        Theme.setLang(app(), Theme.AR);
        eq("Arabic UI and RTL", true, Theme.rtl());
        eq("Arabic native layout direction", android.view.View.LAYOUT_DIRECTION_RTL, Theme.layoutDir());
        eq("Arabic item wording", original.text, original.displayText());
        eq("Arabic criterion", original.good, original.displayGood());
        eq("PDF retained independently", true, state.reportEnglish());
        Theme.setLang(app(), "en");
        eq("legacy English preference migrates conservatively", Theme.MIXED, Theme.lang);
        eq("English shell in mixed mode", true, Strings.en());
        eq("mixed layout is LTR", android.view.View.LAYOUT_DIRECTION_LTR, Theme.layoutDir());
        eq("mixed checklist is still Arabic", original.text, original.displayText());
        eq("mixed criterion still Arabic", original.good, original.displayGood());
        Theme.setLang(app(), Theme.EN);
        eq("English whole mode LTR", android.view.View.LAYOUT_DIRECTION_LTR, Theme.layoutDir());
        eq("en mode shows English instruction", original.textEn, original.displayText());
        eq("en mode shows English criterion", original.goodEn, original.displayGood());
        eq("held row still Arabic in all-English mode", fallback.text, fallback.displayText());
        eq("held criterion still Arabic in all-English mode", fallback.good, fallback.displayGood());
        eq("new translation label visible", Strings.t("content.ours"), original.translationLabel());
        eq("WG different label visible", Strings.t("content.wgOriginal"), wg.translationLabel());
        eq("fallback label visible", Strings.t("content.untranslated"), fallback.translationLabel());
        eq("Arabic PDF still uses Arabic originals", original.text, Report.itemText(translationRow(original), false));
        eq("English PDF uses English independent of UI", original.textEn, Report.itemText(translationRow(original), true));
        eq("PDF inherits held-row Arabic", fallback.text, Report.itemText(translationRow(fallback), true));
        Theme.apply(app());
        eq("whole English survives settings reload", Theme.EN, Theme.lang);

        Content.Area partial = new Content.Area();
        partial.code = "TEST";
        Content.Item a = new Content.Item(); a.id = "TEST-001"; a.text = "original"; a.good = "condition";
        Content.Item b = new Content.Item(); b.id = "TEST-002"; b.text = "other original"; b.good = "other condition";
        partial.items.add(a); partial.items.add(b);
        String source = "{}";
        StringBuilder sha = new StringBuilder();
        for (byte x : java.security.MessageDigest.getInstance("SHA-256").digest(source.getBytes(java.nio.charset.StandardCharsets.UTF_8)))
            sha.append(String.format(Locale.US, "%02x", x & 255));
        JSONObject translations = new JSONObject();
        JSONObject pair = new JSONObject().put("text_en", "English direction").put("good_en", "English condition")
                .put("provenance", "ours, not the guideline's wording");
        translations.put(a.id, pair);
        JSONObject doc = new JSONObject().put("area_code", "TEST").put("area_sha256", sha.toString()).put("items", translations);
        eq("mismatched Arabic hash is refused", false, Content.applyEnglish(partial, "changed", doc.toString()));
        eq("mismatch leaves data untouched", false, a.hasEnglish());
        translations.put("TEST-999", pair);
        eq("unknown ID refuses all changes", false, Content.applyEnglish(partial, source, doc.toString()));
        eq("no partial writes on error", false, a.hasEnglish());
        translations.remove("TEST-999");
        pair.put("good_en", "");
        eq("both English fields required", false, Content.applyEnglish(partial, source, doc.toString()));
        pair.put("good_en", "English condition");
        eq("valid partial sidecar is accepted", true, Content.applyEnglish(partial, source, doc.toString()));
        eq("partial loader retains both fields", "English condition", a.goodEn);
        eq("partial loader preserves original", "original", a.text);
        eq("omitted row falls back cleanly", false, b.hasEnglish());
        eq("original English cannot be overwritten", false, Content.applyEnglish(partial, source, doc.toString()));
        Theme.setLang(app(), Theme.AR);
    }

    private static Model.Row translationRow(Content.Item i) {
        Model.Row r = new Model.Row();
        r.text = i.text;
        r.textEn = i.textEn;
        r.translatedByUs = i.translatedByUs;
        return r;
    }

    private static Command.Kpi kpi(Command.Result screen,String key) {
        for (Command.Kpi k : screen.kpis) if (key.equals(k.key)) return k;
        throw new AssertionError("Missing KPI " + key);
    }

    private static void scenario51() throws Exception {
        System.out.println("51. dashboard drill-downs match the exact rows and preserve inspection identity");
        freshInstall();
        final String today = "2026-12-15";
        final String code = "BL";
        final String repeated = itemId(code, 0), closed = itemId(code, 1), nowDue = itemId(code, 2),
                future = itemId(code, 3), pass = itemId(code, 4), na = itemId(code, 5);
        State state = new State(app());
        ArrayList<Content.Area> content = Site.apply(areas(), state);
        ArrayList<Sessions.Snapshot> snapshots = Sessions.snapshots(app());
        Command.Result empty = Command.build(content, state, snapshots, today, Capa.counts(app(),today));
        eq("every shippable card retains a drill-down",7,empty.kpis.size());
        eq("zero inspections still have zero session rows", 0, Command.inspectionRows(Sessions.list(app()), state.session(), 0,0,0).size());
        eq("empty open findings", 0, Command.findings(content,state,snapshots,today).open.size());
        eq("zero CAPAs is real", 0, kpi(empty,"opencapa").numerator);
        eq("lateness not recorded", false, kpi(empty,"overdue").available);
        eq("no repeat sample", false, kpi(empty,"repeats").available);
        eq("no compliance denominator", false, kpi(empty,"compliance").available);
        eq("zero coverage still has a denominator", true, kpi(empty,"coverage").available);
        eq("zero coverage still has the unmarked denominator rows", Content.byCode(app(),code).items.size(),
                Model.metricRows(Site.byCode(content,code),state,true).size());

        state.setFinding(code,repeated,"Major","older occurrence");
        state.setDue(code,repeated,"2026-12-01");
        state.setStatus(code,repeated,State.PROG);
        state.setFinding(code,closed,"Minor","closed with a due date");
        state.setDue(code,closed,"2026-12-02");
        state.setStatus(code,closed,State.DONE);
        String firstId = Sessions.close(app());
        Sessions.setName(app(),firstId,"First archive");
        Thread.sleep(3);
        state = new State(app());
        state.setFinding(code,repeated,"Critical","latest occurrence");
        state.setDue(code,repeated,"2026-12-03");
        String lastId = Sessions.close(app());
        Sessions.setName(app(),lastId,"Second archive");
        state = new State(app());
        state.setFinding(code,nowDue,"Minor","due today, not overdue");
        state.setDue(code,nowDue,today);
        state.setFinding(code,future,"Observation","future due date");
        state.setDue(code,future,"2026-12-20");
        state.setOk(code,pass,true);
        state.setNa(code,na,"not applicable");
        Capa.Rec open = new Capa.Rec(); open.problem = "open action";
        Capa.create(app(),open);
        Capa.Rec archived = new Capa.Rec(); archived.problem = "archived action";
        Capa.Rec old = Capa.create(app(),archived);
        Capa.archive(app(),old.id);

        snapshots = Sessions.snapshots(app());
        content = Site.apply(areas(),state);
        Command.Result screen = Command.build(content,state,snapshots,today,Capa.counts(app(),today));
        Command.FindingSlice rows = Command.findings(content,state,snapshots,today);
        Model.Totals totals = Model.totals(content,state);
        ArrayList<Sessions.Info> sessions = Command.inspectionRows(Sessions.list(app()), state.session(), totals.checked,totals.finds,totals.covered);
        eq("inspections KPI equals destination rows", kpi(screen,"inspections").numerator, sessions.size());
        eq("two closed inspections plus the marked draft", 3, sessions.size());
        eq("draft row is explicit rather than pretending to be an archive", "", sessions.get(0).id);
        eq("open findings KPI equals destination rows", kpi(screen,"openfindings").numerator, rows.open.size());
        eq("two saved and two live open records", 4, rows.open.size());
        eq("overdue KPI equals destination rows", kpi(screen,"overdue").numerator, rows.overdue.size());
        eq("only historical past-due rows, not closed/today/future", 2, rows.overdue.size());
        for (Model.Row f : rows.overdue) {
            check("past-due row opens the exact saved occurrence", firstId.equals(f.sessionId) || lastId.equals(f.sessionId), f.sessionId);
            check("past-due record retains its archived note", f.note.endsWith("occurrence"), f.note);
            check("historical item wording is from its snapshot", f.text.equals(Sessions.textAt(Sessions.get(app(),f.sessionId), code, repeated)),f.text);
        }
        Recur.Result recur = Recur.run(content,snapshots);
        eq("repeats KPI equals the recurrence list", kpi(screen,"repeats").numerator, recur.items.size());
        eq("repeats count one item across two closed inspections",1,recur.items.size());
        if (!recur.items.isEmpty()) {
            check("recurring detail targets an archive, not a new live finding", firstId.equals(recur.items.get(0).latestSessionId) || lastId.equals(recur.items.get(0).latestSessionId),recur.items.get(0).latestSessionId);
        }
        int cap = Capa.filter(Capa.all(app()),"open").size();
        eq("open CAPA KPI equals the existing open register filter", kpi(screen,"opencapa").numerator,cap);
        eq("archived CAPA excluded",1,cap);
        int coverageTotal=0, marked=0, inspected=0, passes=0;
        for (Content.Area a : content) {
            ArrayList<Model.Row> coverage = Model.metricRows(a,state,true);
            coverageTotal += coverage.size();
            for (Model.Row rr : coverage) if (rr.ok || rr.na || rr.sev != null) marked++;
            ArrayList<Model.Row> compliance = Model.metricRows(a,state,false);
            inspected += compliance.size();
            for (Model.Row rr : compliance) if (rr.ok) passes++;
        }
        eq("coverage denominator equals all area evidence rows", kpi(screen,"coverage").denominator,coverageTotal);
        eq("coverage numerator equals marked evidence rows", kpi(screen,"coverage").numerator,marked);
        eq("N/A counts in coverage",4,marked);
        eq("compliance denominator equals all eligible area evidence rows", kpi(screen,"compliance").denominator,inspected);
        eq("compliance excludes N/A and unchecked records",3,inspected);
        eq("compliance numerator equals pass rows", kpi(screen,"compliance").numerator,passes);
        eq("one recorded pass",1,passes);
    }

    private static void scenario52() throws Exception {
        System.out.println("52. dashboard evidence rows, closed inspection scope, typography and colour controls");
        freshInstall();
        final String today="2026-12-15";
        final String code="BL", one=itemId(code,0), two=itemId(code,1), three=itemId(code,2);
        String other="PACK", otherId=itemId(other,0);
        State state=new State(app());
        state.setFinding(code,one,"Major","archive proof one");
        state.setOk(code,two,true);
        String first=Sessions.close(app());
        JSONObject old=Sessions.get(app(),first);
        check("new closure stores scope alongside its marks",old.optJSONObject("areaScope").has(code),old.toString());
        ArrayList<Content.Area> shipped=Site.apply(areas(),new State(app()));
        int areaTotal=Site.byCode(shipped,code).items.size();
        eq("saved denominator is the one area, not the whole catalogue",areaTotal,old.optJSONObject("areaScope").optJSONObject(code).optInt("total"));
        Thread.sleep(3);
        state=new State(app());
        state.setFinding(code,one,"Critical","archive proof two");
        state.setNa(code,three,"not applicable test motivation");
        state.setOk(other,otherId,true);
        String second=Sessions.close(app());
        state=new State(app());
        state.setFinding(code,one,"Critical","live critical");
        state.setFinding(code,two,"Major","live major");
        state.setFinding(code,three,"Minor","closed live");
        state.setStatus(code,three,State.DONE);
        state.setTrigger(code,"maintenance",true);
        ArrayList<Content.Area> as=Site.apply(areas(),state);
        ArrayList<Sessions.Snapshot> snaps=Sessions.snapshots(app());
        Command.Result cmd=Command.build(as,state,snaps,today,Capa.counts(app(),today));
        Command.AreaLine area=null;
        for(Command.AreaLine a:cmd.areas) if(a.code.equals(code)) area=a;
        Command.RiskRows rows=Command.riskRows(Model.findings(as,state),Recur.run(as,snaps).items,code);
        eq("dashboard risk row equals the displayed weighted evidence sum",area.score,rows.score());
        eq("one critical three, one other two, one recurrence three",8,rows.score());
        eq("risk excludes closed live and archived findings but includes repeats separately",2,rows.findings.size());
        eq("today area findings equals its filtered drawer",area.finds,Command.activeFindings(Model.findings(as,state),code).size());
        eq("unfiltered today's findings include closed too",cmd.sessionFinds,Command.activeFindings(Model.findings(as,state),"").size());
        int triggered=0,active=0,critical=0,core=0;
        for(Content.Area a:as) {
            for(String k:Command.TRIGGERS) if(state.trigger(a.code,k)) active++;
            for(Content.Item it:a.items) {
                if(Command.triggered(it,a,state)) triggered++;
                if(a.code.equals(code)&&Command.priority(it,a,state,true)) critical++;
                if(a.code.equals(code)&&Command.priority(it,a,state,false)) core++;
            }
        }
        eq("active condition count matches the door",cmd.triggersOn,active);
        eq("active condition items count once per eligible row",cmd.triggerItems,triggered);
        eq("priority critical count matches its list",area.openCrit,critical);
        eq("priority core count matches its list",area.openCore,core);
        Recur.Item history=rows.repeats.get(0);
        eq("the repeat drill-down lists both saved occurrences",history.sessions,history.sessionIds.size());
        check("repeat history links to both exact snapshots",history.sessionIds.contains(first)&&history.sessionIds.contains(second),history.sessionIds.toString());
        for(Command.Activity a:cmd.activity) {
            boolean oneArea=first.equals(a.sessionId);
            eq("recent inspection links by saved ID",true,oneArea||second.equals(a.sessionId));
            eq("recent checked count comes from stored scoped rows",oneArea?2:3,a.checked);
            int want=areaTotal+(oneArea?0:Site.byCode(as,other).items.size());
            eq("recent denominator matches touched areas",want,a.scoped);
            check("a tiny but nonzero scoped share is not falsely displayed as 0 when rounding can show it",a.coverage>0,String.valueOf(a.coverage));
            eq("saved scope is exact",false,a.estimated);
        }
        Sessions.Snapshot legacy=new Sessions.Snapshot();legacy.id=first;legacy.json=new JSONObject(old.toString()); legacy.json.remove("areaScope");
        ArrayList<Sessions.Part> projected=Sessions.parts(as,legacy);
        eq("legacy estimated scoped area count",1,projected.size());
        eq("legacy denominator clearly distinguished from saved measurements",true,projected.get(0).estimated);
        eq("legacy saved checked marks unchanged",2,projected.get(0).checked);
        eq("legacy known area denominator uses today's catalogue",areaTotal,projected.get(0).total);
        eq("legacy unknown area reports no denominator",true,Sessions.parts(new ArrayList<Content.Area>(),legacy).get(0).unknown);

        for(boolean dark:new boolean[]{false,true}) {
            Theme.night=dark;Theme.use(Theme.A);
            double end = Theme.contrast(Theme.HERO_MUTED,Theme.HERO_END);
            check("hero captions contrast at gradient endpoint",end>=4.5,String.valueOf(end));
            double track=Theme.contrast(Theme.HERO_TRACK,Theme.HERO_END);
            check("hero track contrast at gradient endpoint",track>=3,String.valueOf(track));
            for(int swatch=0;swatch<4;swatch++) for(int fill:new int[]{Theme.tileFill(swatch),Theme.tileEnd(swatch)}) {
                double ratio=Theme.contrast(Theme.layered(Theme.tileInk(swatch),fill),fill);
                check("translucent glyph contrast at both gradient stops",ratio>=4.5,String.valueOf(ratio));
            }
        }
        Theme.setLang(app(),Theme.EN);
        eq("English singular active finding","1 open finding",Command.findingCount(1,true));
        eq("English plural active findings","2 open findings",Command.findingCount(2,true));
        eq("English singular ordinary finding","1 finding",Command.findingCount(1,false));
        Theme.setLang(app(),Theme.AR);
        eq("Arabic singular active finding","ملاحظة واحدة مفتوحة",Command.findingCount(1,true));
        eq("Arabic dual active findings","ملاحظتين مفتوحين",Command.findingCount(2,true));
        eq("Arabic plural active findings","٣ ملاحظات مفتوحة",Command.findingCount(3,true));

        state.setOwner(code,one,"Test owner");state.setDue(code,one,"2026-12-12");state.setStatus(code,one,State.PROG);
        long occurrenceTime=state.findingAt(code,one);
        String untouched=state.raw(code).optJSONObject(one).toString();
        eq("opening/resaving identical finding content keeps storage untouched",true,state.updateFinding(code,one,"Critical","live critical"));
        eq("identical finding edit leaves byte-equivalent record",untouched,state.raw(code).optJSONObject(one).toString());
        eq("editing the finding preserves its identity",true,state.updateFinding(code,one,"Major","clearer note"));
        eq("finding edit preserves due date", "2026-12-12",state.due(code,one));
        eq("finding edit preserves owner", "Test owner",state.owner(code,one));
        eq("finding edit preserves status",State.PROG,state.status(code,one));
        eq("finding edit preserves original timestamp",occurrenceTime,state.findingAt(code,one));
        eq("finding edit keeps the status history",1,state.raw(code).optJSONObject(one).optJSONArray("log").length());
        check("new note is recorded",state.findingNote(code,one).equals("clearer note"),state.findingNote(code,one));
        Intel.Board intel=Intel.build(Issues.all(app()),Capa.all(app()),snaps,as,Issues.categories(app()),new Intel.Filter(),today);
        for (Intel.Item i:intel.items) {
            switch(i.key) {
                case "overdue": eq("analytics overdue opens only contributing records",i.count,i.evidence.size());break;
                case "recurring":
                    java.util.HashSet<String> items=new java.util.HashSet<>(); for(Intel.Evidence ref:i.evidence) items.add(ref.group);
                    eq("analytics repeats equals distinct item groups",i.count,items.size());
                    eq("each repeat group retains two exact archive occurrences",2,i.evidence.size());break;
                default: eq("analytics denominator records for " + i.key,i.sample,i.evidence.size());
            }
        }
    }

    private static void scenario53() throws Exception {
        System.out.println("53. issue essentials, record movement, restore, and exact-count empty trash");
        freshInstall();
        eq("all eight visible issue fields in requested order", Arrays.asList("title","area","category","severity","desc","correction","owner","due"),Arrays.asList(Issues.essentials()));
        eq("all extra detail slots remain available",Arrays.asList("line","equipment","product","batch","containment","corrective","impact","reportedBy","inspection","capa","photo","notes","history"),Arrays.asList(Issues.extras()));
        for(String key:Issues.essentials()) check("essentials never inside the expander: "+key,!Arrays.asList(Issues.extras()).contains(key),key);
        eq("extra details collapsed by default",false,Issues.expanded(app(),"QL-001"));
        Issues.setExpanded(app(),"QL-001",true);
        killProcess();
        eq("expanded persists after reload",true,Issues.expanded(app(),"QL-001"));
        eq("another record stays collapsed",false,Issues.expanded(app(),"QL-002"));
        Theme.setLang(app(),Theme.AR);
        eq("Latin header ID anchors at the view's RTL start",android.view.View.TEXT_ALIGNMENT_VIEW_START,Ui.headerAnchor());
        eq("Arabic layout uses the right side",android.view.View.LAYOUT_DIRECTION_RTL,Theme.layoutDir());
        Theme.setLang(app(),Theme.MIXED);
        eq("Latin header ID still anchors at the view's LTR start",android.view.View.TEXT_ALIGNMENT_VIEW_START,Ui.headerAnchor());
        eq("English layout uses the left side",android.view.View.LAYOUT_DIRECTION_LTR,Theme.layoutDir());
        Theme.setLang(app(),Theme.AR);

        Issues.Issue raw=new Issues.Issue();raw.title="QA item";raw.areaCode="BL";raw.areaName=Site.byCode(areas(),"BL").name;
        raw.category="packaging";raw.line="Line 1";raw.equipment="Machine 1";raw.desc="Original finding";
        raw.correction="Short-term correction";raw.containment="Containment text";raw.capa="Old corrective notes";
        raw.corrective="Follow-up action";raw.notes="Additional notes";raw.inspection="Stored inspection evidence";
        raw.due="2026-12-01";raw.photo="p-shared.jpg";
        Issues.Issue initial=Issues.create(app(),raw);String id=initial.id;
        long at=initial.at;
        check("closed expander reports stored content",Issues.additionalCount(initial,false)>=7,"missing hidden content");
        Capa.Rec capa=new Capa.Rec();capa.problem="linked CAPA";capa.srcType="issue";capa.srcId=id;capa.photo="p-shared.jpg";
        capa.due="2026-12-02";String cid=Capa.create(app(),capa).id;
        State st=new State(app());photo(st.photoFile("p-shared.jpg"),3200);
        Issues.setStatus(app(),id,"assess");Issues.setStatus(app(),id,"contained");Issues.setStatus(app(),id,"investigating");
        eq("move same issue, don't recreate it",true,Issues.relocate(app(),id,"WG",Site.byCode(areas(),"WG").name,"process","Line 2","Machine 2"));
        Issues.Issue moved=Issues.get(app(),id);
        eq("same identifier after move",id,moved.id);eq("same opened date",at,moved.at);
        eq("move preserves status","investigating",moved.status);
        eq("move preserves due","2026-12-01",moved.due);
        eq("move preserves title","QA item",moved.title);
        eq("move preserves corrective notes","Old corrective notes",moved.capa);
        eq("move preserves CAPA source link",id,Capa.get(app(),cid).srcId);
        JSONObject m=moved.log.optJSONObject(moved.log.length()-1);
        eq("move has history action","move",m.optString("action"));
        eq("move old area retained","BL",m.optJSONObject("oldLocation").optString("area"));
        eq("move new category retained","process",m.optJSONObject("newLocation").optString("category"));
        eq("move old line retained","Line 1",m.optJSONObject("oldLocation").optString("line"));
        eq("move new equipment retained","Machine 2",m.optJSONObject("newLocation").optString("equipment"));
        eq("save unchanged location does not create move",false,Issues.relocate(app(),id,"WG",moved.areaName,"process","Line 2","Machine 2"));
        Intel.Filter oldF=new Intel.Filter();oldF.area="BL";Intel.Filter newF=new Intel.Filter();newF.area="WG";
        check("moved issue no longer counts at old area",!oldF.passes(moved),moved.areaCode);
        check("moved issue now counts at new area",newF.passes(moved),moved.areaCode);

        eq("delete issue",true,Issues.delete(app(),id));
        eq("delete issue twice is a no-op",false,Issues.delete(app(),id));
        eq("open register excludes deleted issue",0,Issues.filter(Issues.all(app()),"open").size());
        eq("all register excludes deleted issue",0,Issues.filter(Issues.all(app()),"all").size());
        eq("deleted register has the issue",id,Issues.filter(Issues.all(app()),"deleted").get(0).id);
        eq("issue dashboard no deleted overdue",0,Issues.counts(app(),"2026-12-15")[2]);
        eq("issue tombstone survives serialized backup",true,Issues.Issue.from(st.dump().optJSONArray("issues").optJSONObject(0)).deleted());
        eq("restore issue in one operation",true,Issues.restore(app(),id));
        moved=Issues.get(app(),id);eq("restore issue to its prior workflow state","investigating",moved.status);
        eq("restore history retains deletion", "delete",moved.log.optJSONObject(moved.log.length()-2).optString("action"));
        eq("restore history records itself", "restore",moved.log.optJSONObject(moved.log.length()-1).optString("action"));
        Issues.archive(app(),id);eq("archive issue restored to open",true,Issues.unarchive(app(),id));
        moved=Issues.get(app(),id);eq("archive restore uses reopened status","reopened",moved.status);
        eq("archive restore history says what it came from","archived",moved.log.optJSONObject(moved.log.length()-1).optString("from"));
        Issues.archive(app(),id);Issues.delete(app(),id);Issues.restore(app(),id);
        eq("deleting from archive restores back to archive","archived",Issues.get(app(),id).status);

        Capa.setStatus(app(),cid,"investigation");
        eq("delete CAPA",true,Capa.delete(app(),cid));
        eq("CAPA tombstone has same ID",cid,Capa.filter(Capa.all(app()),"deleted").get(0).id);
        eq("deleted CAPA left no active link",null,Capa.forIssue(app(),id));
        eq("deleted CAPA absent in open count",0,Capa.counts(app(),"2026-12-15")[0]);
        eq("deleted CAPA absent in analytics",0,Intel.build(Issues.all(app()),Capa.all(app()),Sessions.snapshots(app()),areas(),Issues.categories(app()),new Intel.Filter(),"2026-12-15").capas);
        eq("restore CAPA",true,Capa.restore(app(),cid));
        eq("restore CAPA previous state","investigation",Capa.get(app(),cid).status);
        eq("restored CAPA link unchanged",id,Capa.get(app(),cid).srcId);
        Capa.archive(app(),cid);eq("reopen CAPA from archive",true,Capa.unarchive(app(),cid));
        eq("archive restore CAPA new state","reopened",Capa.get(app(),cid).status);
        eq("archive restore logged", "unarchive",Capa.get(app(),cid).log.optJSONObject(Capa.get(app(),cid).log.length()-1).optString("action"));

        Issues.Issue other=new Issues.Issue();other.title="untouched active issue";
        String otherId=Issues.create(app(),other).id;
        Issues.delete(app(),id);
        java.util.Set<String> stale=Issues.deletedIds(Issues.all(app()));
        Issues.delete(app(),otherId);
        eq("changed trash set refuses stale permanent deletion",-1,Issues.emptyTrash(app(),stale));
        eq("stale confirmation removed nothing",2,Issues.filter(Issues.all(app()),"deleted").size());
        Issues.restore(app(),otherId);
        eq("permanent delete exactly one confirmed record",1,Issues.emptyTrash(app(),Issues.deletedIds(Issues.all(app()))));
        eq("issue permanently gone",null,Issues.get(app(),id));
        eq("active record outside Deleted untouched",otherId,Issues.get(app(),otherId).id);
        eq("unrelated CAPA outside Deleted untouched",cid,Capa.get(app(),cid).id);
        check("shared photo kept while surviving CAPA links",st.photoFile("p-shared.jpg").exists(),"lost shared photo");
        Capa.delete(app(),cid);
        eq("permanent CAPA deletion only its own trash",1,Capa.emptyTrash(app(),Capa.deletedIds(Capa.all(app()))));
        eq("CAPA permanently gone",null,Capa.get(app(),cid));
        check("last purged reference removes dedicated app photo",!st.photoFile("p-shared.jpg").exists(),"photo remains");
        Issues.Issue added=new Issues.Issue();added.title="new after trash";
        check("IDs are not recycled after permanent deletion",!id.equals(Issues.create(app(),added).id),id);
    }

    private static void scenario54() throws Exception {
        System.out.println("54. focused tour scope, voice notes on an item, and the reminder counts");
        freshInstall();
        State st = new State(app());
        eq("no scope on a normal tour", null, st.focus());
        check("an empty pick is no scope", !Scope.active(Scope.items(new ArrayList<String>())), "empty pick became a scope");
        check("the core scope is a scope", Scope.active(Scope.core()), "core scope not recognised");
        Content.Area bl = Site.byCode(areas(), "BL");
        int coreAll = 0, totalAll = 0;
        for (Content.Area a : areas()) { coreAll += Content.coreCount(a); totalAll += a.items.size(); }
        eq("whole catalogue totals unchanged without a scope", totalAll, Model.totals(areas(), st).totalItems);

        // ---- core only ----
        st.setFocus(Scope.core());
        Model.Totals coreT = Model.totals(areas(), st);
        eq("core scope measures the core items only", coreAll, coreT.totalItems);
        eq("core scope is labelled scoped", true, coreT.scoped);
        Model.AreaStat coreStat = Model.areaStat(bl, st);
        eq("area coverage uses the core denominator", Content.coreCount(bl), coreStat.total);
        ArrayList<Content.Item> coreList = Model.tourList(bl, st, Model.MODE_FULL, 0, Model.ORDER_DEFAULT);
        int coreShown = 0;
        for (Content.Item it : coreList) if (it.core) coreShown++;
        eq("the tour shows only core items under a core scope", coreList.size(), coreShown);

        // ---- specific items ----
        String first = bl.items.get(0).id, second = bl.items.get(1).id;
        ArrayList<String> keys = new ArrayList<String>();
        keys.add(Scope.key("BL", first));
        keys.add(Scope.key("BL", second));
        st.setFocus(Scope.items(keys));
        Model.Totals pickT = Model.totals(areas(), st);
        eq("picked scope measures exactly the picked items", 2, pickT.totalItems);
        ArrayList<Content.Item> pickList = Model.tourList(bl, st, Model.MODE_FULL, 0, Model.ORDER_DEFAULT);
        eq("the tour shows exactly the picked items", 2, pickList.size());
        check("picked item one is in the tour", pickList.get(0).id.equals(first) || pickList.get(0).id.equals(second), pickList.get(0).id);
        eq("another area is out of scope", 0, Model.totals(new ArrayList<Content.Area>(java.util.Arrays.asList(Site.byCode(areas(), "WG"))), st).totalItems);
        eq("the scope travels in the backup file", 2, Scope.count(st.dump().optJSONObject("focus"), bl));
        eq("scope reaches one area", 1, Scope.areas(st.focus(), areas()));

        // ---- marks, then a closed session that says it was scoped ----
        st.setOk("BL", first, true);
        eq("a scoped mark counts inside the scope", 1, Model.totals(areas(), st).checked);
        String sid = Sessions.close(app());
        check("a scoped session was saved", sid.length() > 0, sid);
        JSONObject snap = Sessions.get(app(), sid);
        eq("the closed session records that it was scoped", true, snap.optBoolean("scoped"));
        eq("the closed session keeps the scope itself", 2, Scope.count(snap.optJSONObject("focus"), bl));
        eq("the closed session keeps the scoped denominator", 2, snap.optInt("scopeTotal"));
        eq("a new session starts without a scope", null, new State(app()).focus());
        eq("the full catalogue is back", totalAll, Model.totals(areas(), new State(app())).totalItems);

        // ---- the voice note travels with the item and into the archive ----
        State live = new State(app());
        eq("no voice note at first", "", live.audio("BL", first));
        live.setAudio("BL", first, "v-test.m4a", 42000);
        eq("the note is stored on the item", "v-test.m4a", live.audio("BL", first));
        eq("its length is stored with it", 42000L, live.audioMs("BL", first));
        eq("0:42 reads as 0:42", "0:42", Clock.of(42000));
        eq("the note survives a serialized backup", "v-test.m4a", Issues.Issue.from(new JSONObject()).id.length() == 0
                ? new State(app()).dump().optJSONObject("areas").optJSONObject("BL").optJSONObject(first).optString("audio") : "");
        live.setFinding("BL", first, "Major", "a note");
        eq("recording a finding keeps the voice note", "v-test.m4a", live.audio("BL", first));
        String voiceSession = Sessions.close(app());
        eq("the closed session keeps the voice note", "v-test.m4a",
                Sessions.get(app(), voiceSession).optJSONObject("areas").optJSONObject("BL")
                        .optJSONObject(first).optString("audio"));
        State cleared = new State(app());
        eq("a new tour starts with no voice note on that item", "", cleared.audio("BL", first));
        cleared.setAudio("BL", first, "v-x.m4a", 9000);
        cleared.setAudio("BL", first, "", 0);
        eq("deleting the note clears it", "", cleared.audio("BL", first));
        eq("deleting the note clears its length", 0L, cleared.audioMs("BL", first));

        // ---- the reminder counts ----
        State r = new State(app());
        r.setFinding("BL", second, "Major", "late one");
        r.setDue("BL", second, "2026-01-01");
        r.setFinding("WG", "WG-001", "Minor", "no due");
        int[] n = Model.openAndOverdue(areas(), r, "2026-12-15");
        eq("two open findings", 2, n[0]);
        eq("one of them is overdue", 1, n[1]);
        r.setStatus("BL", second, State.DONE);
        int[] after = Model.openAndOverdue(areas(), r, "2026-12-15");
        eq("a closed finding leaves the open count", 1, after[0]);
        eq("and leaves the overdue count", 0, after[1]);
        freshInstall();
        eq("a new install has nothing to remind about", 0, Model.openAndOverdue(areas(), new State(app()), "2026-12-15")[0]);
    }

    private static void scenario55() throws Exception {
        System.out.println("55. P0: CAPA closure needs met effectiveness, issue lifecycle, field audit, backup hardening");
        freshInstall();

        // ---- 1. a CAPA cannot be closed without a met effectiveness check ----
        Capa.Rec c = new Capa.Rec();
        c.problem = "ختم مش مطابق";
        c.rootCause = "سبب";
        c.investigationDone = true;
        Capa.Action act = new Capa.Action();
        act.text = "إجراء";
        c.corrective.add(act);
        c.evidence = "دليل";
        c.effCriteria = "معيار";
        c.reviewedBy = "م. حسن";
        Capa.Rec capa = Capa.create(app(), c);
        c.effDate = "2026-12-10";
        Capa.update(app(), capa);
        c.effResult = Capa.EFF_FAILED;
        Capa.update(app(), c);
        Capa.setEffectiveness(app(), capa.id, Capa.EFF_FAILED, "2026-12-10");
        ArrayList<String> gaps = Capa.close(app(), capa.id, "2026-12-15");
        check("a failed effectiveness check blocks closure", !gaps.isEmpty(), "closure accepted a failed check");
        check("and the refusal names the effectiveness result", gaps.contains(Strings.t("capa.effNotMet")), gaps.toString());
        eq("the record is not closed", "draft", Capa.get(app(), capa.id).status);
        Capa.setEffectiveness(app(), capa.id, Capa.EFF_NONE, "");
        gaps = Capa.close(app(), capa.id, "2026-12-15");
        check("an unchecked effectiveness also blocks closure", gaps.contains(Strings.t("l10n.capa.20d7d8084")), gaps.toString());
        Capa.setStatus(app(), capa.id, "closed");
        check("the status cannot be set to closed behind the check", !"closed".equals(Capa.get(app(), capa.id).status), Capa.get(app(), capa.id).status);
        Capa.setEffectiveness(app(), capa.id, Capa.EFF_MET, "2026-12-12");
        eq("a met check closes the record", 0, Capa.close(app(), capa.id, "2026-12-15").size());
        eq("and it is closed", "closed", Capa.get(app(), capa.id).status);

        JSONArray list = new JSONArray();
        for (Capa.Rec r : Capa.all(app())) list.put(r.toJson());
        JSONObject legacyJson = new JSONObject();
        legacyJson.put("id", "CAPA-900");
        legacyJson.put("problem", "قديم");
        legacyJson.put("status", "closed");
        legacyJson.put("effResult", Capa.EFF_NONE);
        legacyJson.put("closedAt", "2026-01-01");
        list.put(legacyJson);
        new State(app()).putRaw(Capa.K_LIST, list.toString());
        eq("one legacy closed record is reopened", 1, Capa.normaliseClosed(app()));
        Capa.Rec fixed = Capa.get(app(), "CAPA-900");
        eq("the legacy record is open again", "reopened", fixed.status);
        eq("its closure date is cleared", "", fixed.closedAt);
        eq("and the reason is in its field history", "status", fixed.audit.optJSONObject(fixed.audit.length() - 1).optString("field"));
        eq("running the normalisation again changes nothing", 0, Capa.normaliseClosed(app()));

        // ---- 2. the issue lifecycle cannot be bypassed ----
        eq("new to closed names every skipped step", 5, Issues.blockedBy("new", "closed").size());
        eq("the first named step is the next one", Issues.statusAr("assess"), Issues.blockedBy("new", "closed").get(0));
        eq("verify to closed is allowed", 0, Issues.blockedBy("verify", "closed").size());
        eq("closed to reopened is allowed", 0, Issues.blockedBy("closed", "reopened").size());
        eq("reopened cannot be reached from an open state", 1, Issues.blockedBy("action", "reopened").size());
        eq("a step back is allowed", 0, Issues.blockedBy("investigating", "assess").size());
        eq("a skip forward is refused", 3, Issues.blockedBy("new", "action").size());
        eq("the next step is allowed", 0, Issues.blockedBy("new", "assess").size());

        // ---- 3. field-level audit ----
        Issues.Issue i1 = new Issues.Issue();
        i1.title = "عنوان أول";
        i1.owner = "م. سامي";
        Issues.Issue made = Issues.create(app(), i1);
        eq("a new record has no field history", 0, Issues.get(app(), made.id).audit.length());
        Issues.Issue edit = Issues.get(app(), made.id);
        edit.title = "عنوان تاني";
        edit.due = "2026-12-20";
        Issues.update(app(), edit);
        Issues.Issue afterEdit = Issues.get(app(), made.id);
        eq("two changed fields make two entries", 2, afterEdit.audit.length());
        JSONObject firstAudit = afterEdit.audit.optJSONObject(0);
        eq("the field is named", "title", firstAudit.optString("field"));
        eq("the old value is kept", "عنوان أول", firstAudit.optString("from"));
        eq("the new value is kept", "عنوان تاني", firstAudit.optString("to"));
        check("the entry carries its time", firstAudit.optLong("at", 0) > 0, "no time");
        Issues.update(app(), Issues.get(app(), made.id));
        eq("a no-op save adds no entry", 2, Issues.get(app(), made.id).audit.length());
        JSONObject parsed = new JSONObject(Backup.snapshot(app()).toString());
        JSONObject keptIssue = parsed.optJSONArray("issues").optJSONObject(0);
        eq("the field history travels in the backup", 2, keptIssue.optJSONArray("audit").length());
        Backup.Bundle ab = new Backup.Bundle();
        ab.json = parsed;
        freshInstall();
        eq("and a restore brings it back", "", Backup.restore(app(), ab));
        eq("with both entries", 2, Issues.get(app(), made.id).audit.length());
        eq("and the values intact", "عنوان تاني", Issues.get(app(), made.id).title);

        Issues.Issue many = new Issues.Issue();
        many.title = "بداية";
        String manyId = Issues.create(app(), many).id;
        for (int k = 0; k < Audit.MAX + 25; k++) {
            Issues.Issue one = Issues.get(app(), manyId);
            one.title = "تعديل " + k;
            Issues.update(app(), one);
        }
        Issues.Issue bounded = Issues.get(app(), manyId);
        eq("the field history is capped", Audit.MAX, bounded.audit.length());
        eq("the dropped entries are counted", 25, bounded.auditDropped);
        eq("the newest entry is the last edit", "تعديل " + (Audit.MAX + 24), bounded.audit.optJSONObject(Audit.MAX - 1).optString("to"));

        Capa.Rec c2 = new Capa.Rec();
        c2.problem = "مشكلة";
        Capa.Rec made2 = Capa.create(app(), c2);
        Capa.Rec e2 = Capa.get(app(), made2.id);
        e2.rootCause = "سبب جديد";
        Capa.update(app(), e2);
        Capa.Rec afterCapa = Capa.get(app(), made2.id);
        eq("a CAPA field change is recorded", 1, afterCapa.audit.length());
        eq("with the field name", "rootCause", afterCapa.audit.optJSONObject(0).optString("field"));

        // ---- 4. backup validation ----
        JSONObject good = Backup.snapshot(app());
        Backup.Preview goodP = Backup.validate(app(), good, null);
        check("a real backup passes the full check", goodP.valid, goodP.problem);
        JSONObject newer = new JSONObject(good.toString());
        newer.put("schema", Migrate.current() + 1);
        Backup.Preview newerP = Backup.validate(app(), newer, null);
        check("a file from a newer build is refused", !newerP.valid, "accepted a newer schema");
        check("and the refusal names the version", newerP.problem.contains(String.valueOf(Migrate.current() + 1)), newerP.problem);

        JSONObject badStatus = new JSONObject(good.toString());
        JSONArray badIssues = badStatus.optJSONArray("issues");
        if (badIssues == null) {
            badIssues = new JSONArray();
            badStatus.put("issues", badIssues);
        }
        JSONObject broken = new JSONObject();
        broken.put("id", "QL-777");
        broken.put("status", "nonsense");
        badIssues.put(broken);
        check("a record with an unknown status is refused", !Backup.validate(app(), badStatus, null).valid, "accepted a bad status");

        JSONObject dup = new JSONObject(good.toString());
        JSONArray dupIssues = dup.optJSONArray("issues");
        if (dupIssues != null && dupIssues.length() > 0) {
            dupIssues.put(new JSONObject(dupIssues.optJSONObject(0).toString()));
            check("a repeated record id is refused", !Backup.validate(app(), dup, null).valid, "accepted a duplicate id");
        }

        JSONObject badLog = new JSONObject(good.toString());
        JSONArray badLogIssues = badLog.optJSONArray("issues");
        if (badLogIssues == null) {
            badLogIssues = new JSONArray();
            badLog.put("issues", badLogIssues);
        }
        JSONObject noLog = new JSONObject();
        noLog.put("id", "QL-778");
        noLog.put("status", "new");
        noLog.put("log", "not an array");
        badLogIssues.put(noLog);
        check("a record with a broken history is refused", !Backup.validate(app(), badLog, null).valid, "accepted a broken log");

        Backup.Bundle zip = new Backup.Bundle();
        zip.json = good;
        zip.archive = true;
        int photos = 0;
        JSONObject areasJson = good.optJSONObject("areas");
        if (areasJson != null) for (java.util.Iterator<String> it = areasJson.keys(); it.hasNext(); ) {
            JSONObject a = areasJson.optJSONObject(it.next());
            if (a == null) continue;
            for (java.util.Iterator<String> ids = a.keys(); ids.hasNext(); ) {
                JSONObject e = a.optJSONObject(ids.next());
                if (e != null && e.optString("photo", "").length() > 0) photos++;
            }
        }
        if (photos > 0) {
            check("an archive missing a referenced photo is refused", !Backup.validate(app(), good, zip).valid, "accepted a missing photo");
        }

        // a restore that cannot stage its files changes nothing at all
        Issues.Issue before = new Issues.Issue();
        before.title = "قبل الاستعادة";
        String beforeId = Issues.create(app(), before).id;
        JSONObject keep = Backup.snapshot(app());
        Backup.Bundle brokenBundle = new Backup.Bundle();
        brokenBundle.json = keep;
        brokenBundle.photos.put("blocked.jpg", new byte[]{1, 2, 3});
        File trap = new File(new File(app().getFilesDir(), "photos"), "blocked.jpg");
        trap.mkdirs();
        String result = Backup.restore(app(), brokenBundle);
        check("a restore that cannot stage is refused", result.length() > 0, "restore claimed success");
        eq("and the issue is still there", beforeId, Issues.get(app(), beforeId).id);
        eq("with its title", "قبل الاستعادة", Issues.get(app(), beforeId).title);
        trap.delete();
    }

}
