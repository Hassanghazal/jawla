package com.hassan.jawla;

import java.util.ArrayList;

/**
 * The page plan for a session report: what goes on which page, in what size and colour.
 * Pure Java, so the harness can read the plan and count what a reader would see.
 *
 * The report has its own language, chosen in settings and stored on {@link Meta#en}. It is the only
 * thing that language touches: every screen in the app stays Arabic. An item is printed in English
 * when the content carries a translation for it, and falls back to the Arabic text when it does not,
 * so a half-translated content set still produces a clean page.
 */
public class Report {

    public static final int TEXT = 0, PHOTO = 1, RULE = 2, BAR = 3;

    /** Print colours: fixed, so a night-mode phone still sends a readable report. */
    public static final int INK = 0xFF14191B, MUTED = 0xFF5F6A67, FAINT = 0xFF8B958F;
    public static final int CRIT = 0xFFB3261E, MAJ = 0xFFB26B00, MIN = 0xFF7A6A1E, OBS = 0xFF4A6B7C;
    public static final int OK_GREEN = 0xFF2F7D5B;

    public static class Line {
        public int kind = TEXT;
        public String text = "";
        public String photo = "";
        /** The item this line belongs to, so a reader of the plan can tell what is on the page. */
        public String ref = "";
        /** "F" on a finding heading, "NA" on a not-applicable heading. */
        public String tag = "";
        public float size = 10f, gap = 0f;
        /** How many printed lines this text wraps to. The writer measures it too and takes the larger. */
        public int lines = 1;
        public boolean bold;
        public int color = INK;
        /** On a BAR line: the four severity counts, critical first. */
        public int[] values;
    }

    /** One row of the rating table: an area that was actually inspected. */
    public static class RateRow {
        public String name = "", nameEn = "";
        public int items, checked, inspected, oks, finds, compliance, coverage, rating;
    }

    /** One photo on the evidence page, with the same item's photo from the session before it. */
    public static class PhotoPair {
        public String id = "", areaName = "", now = "", before = "";
    }

    /** Everything report 2.0 adds, all of it computed from the same state as the rest of the page. */
    public static class Extra {
        public ArrayList<RateRow> ratings = new ArrayList<RateRow>();
        public ArrayList<PhotoPair> photos = new ArrayList<PhotoPair>();
        public String recommendations = "";
        public int rating;
        public String summary = "";
        /** How much of the whole content carried an English translation when the report was made. */
        public int enItems, enTotal;
    }

    public static class Page {
        public ArrayList<Line> lines = new ArrayList<Line>();
        public float used;
    }

    public static class Meta {
        public String name = "";
        public long start, end;
        public int checked, finds, covered, locked, crit, maj, min, obs, totalItems;
        /** The four counters of the executive summary card: سليم / ملاحظة / غير منطبق / متبقي. */
        public int oks, na, remaining, denom, compliance, coverage, inspected;
        /** True for an English report. Nothing outside the report reads this. */
        public boolean en;
        /** True when the tour this report closes was a focused one: the denominator is its scope. */
        public boolean scoped;
        /** The site and the inspector as they go on the cover, and how many items printed in Arabic. */
        public String site = "", inspector = "";
        /** The site's document line: SOP number, revision, review date, approver. Empty when unset. */
        public String doc = "";
        public int untranslated;
    }

    /** Every fixed string on the page, in the two languages the report can be printed in. */
    public static class Words {
        public String title, subtitle, started, closed, items, findingsWord, areasWord, lockedWord;
        public String crit, maj, min, obs;
        public String summaryTitle, counterOk, counterFind, counterNa, counterRemain;
        public String compliance, inspectedWord, checkedOf, noCrit, topCrit;
        public String areasTitle, noAreas, areaHint;
        public String naTitle, naIntro, naHead, reason;
        public String findsTitle, noFinds, noteLabel, coverageWord;
        public String percentSign, decimalSep;
        public String formula;
        public String coverSubtitle, coverSite, coverDate, coverInspector, coverAreas;
        public String sigTitle, sigInspector, sigReviewer, sigQuality, sigLine;
        public String prevTitle, prevNone, prevNew, prevRepeat, prevFrom, prevSev, untransNote;
        public String rateTitle, rateTableTitle, distTitle, photoTitle, photoBefore, photoAfter;
        public String naTableHead, naBy, actionTitle, actionCols, recTitle, recEmpty;
        public String colItems, colChecked, colComp, colCov, colRate, coverEnglish;
    }

    public static final Words AR = new Words();
    public static final Words EN = new Words();
    static {
        AR.title = Strings.t("report.title", false);
        AR.subtitle = Strings.t("report.subtitle", false);
        AR.started = Strings.t("report.started", false);
        AR.closed = Strings.t("report.closed", false);
        AR.items = Strings.t("report.items", false);
        AR.findingsWord = Strings.t("report.findingsWord", false);
        AR.areasWord = Strings.t("report.areasWord", false);
        AR.lockedWord = Strings.t("report.lockedWord", false);
        AR.crit = Strings.t("report.crit", false);
        AR.maj = Strings.t("report.maj", false);
        AR.min = Strings.t("report.min", false);
        AR.obs = Strings.t("report.obs", false);
        AR.summaryTitle = Strings.t("report.summaryTitle", false);
        AR.counterOk = Strings.t("report.counterOk", false);
        AR.counterFind = Strings.t("report.counterFind", false);
        AR.counterNa = Strings.t("report.counterNa", false);
        AR.counterRemain = Strings.t("report.counterRemain", false);
        AR.compliance = Strings.t("report.compliance", false);
        AR.inspectedWord = Strings.t("report.inspectedWord", false);
        AR.checkedOf = Strings.t("report.checkedOf", false);
        AR.noCrit = Strings.t("report.noCrit", false);
        AR.topCrit = Strings.t("report.topCrit", false);
        AR.areasTitle = Strings.t("report.areasTitle", false);
        AR.noAreas = Strings.t("report.noAreas", false);
        AR.areaHint = Strings.t("report.areaHint", false);
        AR.naTitle = Strings.t("report.naTitle", false);
        AR.naIntro = Strings.t("report.naIntro", false);
        AR.naHead = Strings.t("report.naHead", false);
        AR.reason = Strings.t("report.reason", false);
        AR.findsTitle = Strings.t("report.findsTitle", false);
        AR.noFinds = Strings.t("report.noFinds", false);
        AR.noteLabel = Strings.t("report.noteLabel", false);
        AR.coverageWord = Strings.t("report.coverageWord", false);
        AR.percentSign = Strings.t("report.percentSign", false);
        AR.decimalSep = Strings.t("report.decimalSep", false);
        AR.coverSubtitle = Strings.t("report.coverSubtitle", false);
        AR.coverSite = Strings.t("report.coverSite", false);
        AR.coverDate = Strings.t("report.coverDate", false);
        AR.coverInspector = Strings.t("report.coverInspector", false);
        AR.coverAreas = Strings.t("report.coverAreas", false);
        AR.sigTitle = Strings.t("report.sigTitle", false);
        AR.sigInspector = Strings.t("report.sigInspector", false);
        AR.sigReviewer = Strings.t("report.sigReviewer", false);
        AR.sigQuality = Strings.t("report.sigQuality", false);
        AR.sigLine = Strings.t("report.sigLine", false);
        AR.prevTitle = Strings.t("report.prevTitle", false);
        AR.prevNone = Strings.t("report.prevNone", false);
        AR.prevNew = Strings.t("report.prevNew", false);
        AR.prevRepeat = Strings.t("report.prevRepeat", false);
        AR.prevFrom = Strings.t("report.prevFrom", false);
        AR.prevSev = Strings.t("report.prevSev", false);
        AR.untransNote = Strings.t("report.untransNote", false);
        AR.rateTitle = Strings.t("report.rateTitle", false);
        AR.rateTableTitle = Strings.t("report.rateTableTitle", false);
        AR.distTitle = Strings.t("report.distTitle", false);
        AR.photoTitle = Strings.t("report.photoTitle", false);
        AR.photoBefore = Strings.t("report.photoBefore", false);
        AR.photoAfter = Strings.t("report.photoAfter", false);
        AR.naTableHead = Strings.t("report.naTableHead", false);
        AR.naBy = Strings.t("report.naBy", false);
        AR.actionTitle = Strings.t("report.actionTitle", false);
        AR.actionCols = Strings.t("report.actionCols", false);
        AR.recTitle = Strings.t("report.recTitle", false);
        AR.recEmpty = Strings.t("report.recEmpty", false);
        AR.colItems = Strings.t("report.colItems", false);
        AR.colChecked = Strings.t("report.colChecked", false);
        AR.colComp = Strings.t("report.colComp", false);
        AR.colCov = Strings.t("report.colCov", false);
        AR.colRate = Strings.t("report.colRate", false);
        AR.coverEnglish = Strings.t("report.coverEnglish", false);
        AR.formula = Strings.t("report.formula", false);

        EN.title = Strings.t("report.title", true);
        EN.subtitle = Strings.t("report.subtitle", true);
        EN.started = Strings.t("report.started", true);
        EN.closed = Strings.t("report.closed", true);
        EN.items = Strings.t("report.items", true);
        EN.findingsWord = Strings.t("report.findingsWord", true);
        EN.areasWord = Strings.t("report.areasWord", true);
        EN.lockedWord = Strings.t("report.lockedWord", true);
        EN.crit = Strings.t("report.crit", true);
        EN.maj = Strings.t("report.maj", true);
        EN.min = Strings.t("report.min", true);
        EN.obs = Strings.t("report.obs", true);
        EN.summaryTitle = Strings.t("report.summaryTitle", true);
        EN.counterOk = Strings.t("report.counterOk", true);
        EN.counterFind = Strings.t("report.counterFind", true);
        EN.counterNa = Strings.t("report.counterNa", true);
        EN.counterRemain = Strings.t("report.counterRemain", true);
        EN.compliance = Strings.t("report.compliance", true);
        EN.inspectedWord = Strings.t("report.inspectedWord", true);
        EN.checkedOf = Strings.t("report.checkedOf", true);
        EN.noCrit = Strings.t("report.noCrit", true);
        EN.topCrit = Strings.t("report.topCrit", true);
        EN.areasTitle = Strings.t("report.areasTitle", true);
        EN.noAreas = Strings.t("report.noAreas", true);
        EN.areaHint = Strings.t("report.areaHint", true);
        EN.naTitle = Strings.t("report.naTitle", true);
        EN.naIntro = Strings.t("report.naIntro", true);
        EN.naHead = Strings.t("report.naHead", true);
        EN.reason = Strings.t("report.reason", true);
        EN.findsTitle = Strings.t("report.findsTitle", true);
        EN.noFinds = Strings.t("report.noFinds", true);
        EN.noteLabel = Strings.t("report.noteLabel", true);
        EN.coverageWord = Strings.t("report.coverageWord", true);
        EN.percentSign = Strings.t("report.percentSign", true);
        EN.decimalSep = Strings.t("report.decimalSep", true);
        EN.coverSubtitle = Strings.t("report.coverSubtitle", true);
        EN.coverSite = Strings.t("report.coverSite", true);
        EN.coverDate = Strings.t("report.coverDate", true);
        EN.coverInspector = Strings.t("report.coverInspector", true);
        EN.coverAreas = Strings.t("report.coverAreas", true);
        EN.sigTitle = Strings.t("report.sigTitle", true);
        EN.sigInspector = Strings.t("report.sigInspector", true);
        EN.sigReviewer = Strings.t("report.sigReviewer", true);
        EN.sigQuality = Strings.t("report.sigQuality", true);
        EN.sigLine = Strings.t("report.sigLine", true);
        EN.prevTitle = Strings.t("report.prevTitle", true);
        EN.prevNone = Strings.t("report.prevNone", true);
        EN.prevNew = Strings.t("report.prevNew", true);
        EN.prevRepeat = Strings.t("report.prevRepeat", true);
        EN.prevFrom = Strings.t("report.prevFrom", true);
        EN.prevSev = Strings.t("report.prevSev", true);
        EN.untransNote = Strings.t("report.untransNote", true);
        EN.rateTitle = Strings.t("report.rateTitle", true);
        EN.rateTableTitle = Strings.t("report.rateTableTitle", true);
        EN.distTitle = Strings.t("report.distTitle", true);
        EN.photoTitle = Strings.t("report.photoTitle", true);
        EN.photoBefore = Strings.t("report.photoBefore", true);
        EN.photoAfter = Strings.t("report.photoAfter", true);
        EN.naTableHead = Strings.t("report.naTableHead", true);
        EN.naBy = Strings.t("report.naBy", true);
        EN.actionTitle = Strings.t("report.actionTitle", true);
        EN.actionCols = Strings.t("report.actionCols", true);
        EN.recTitle = Strings.t("report.recTitle", true);
        EN.recEmpty = Strings.t("report.recEmpty", true);
        EN.colItems = Strings.t("report.colItems", true);
        EN.colChecked = Strings.t("report.colChecked", true);
        EN.colComp = Strings.t("report.colComp", true);
        EN.colCov = Strings.t("report.colCov", true);
        EN.colRate = Strings.t("report.colRate", true);
        EN.coverEnglish = Strings.t("report.coverEnglish", true);
        EN.formula = Strings.t("report.formula", true);
    }

    public static Words words(boolean en) {
        return en ? EN : AR;
    }

    /**
     * Wraps a line of text to the page width in the size and weight it will be drawn in.
     * The device measures with the real font; the harness counts characters. A hard newline in the
     * text is always a new line, whatever the width.
     */
    public interface Wrap {
        ArrayList<String> wrap(String text, float width, float size, boolean bold);
    }

    public static Meta meta(String name, long start, long end, Model.Totals t, int totalItems) {
        return meta(name, start, end, t, totalItems, false);
    }

    public static Meta meta(String name, long start, long end, Model.Totals t, int totalItems, boolean en) {
        Meta m = new Meta();
        m.en = en;
        m.name = name == null ? "" : name;
        m.start = start;
        m.end = end;
        m.checked = t.checked;
        m.finds = t.finds;
        m.covered = t.covered;
        m.locked = t.locked;
        m.crit = t.crit;
        m.maj = t.maj;
        m.min = t.min;
        m.obs = t.obs;
        m.totalItems = totalItems;
        m.oks = t.oks;
        m.na = t.na;
        m.remaining = t.remaining;
        m.denom = Math.max(totalItems - t.na, 0);
        m.inspected = t.oks + t.finds;
        // compliance is the pass rate among what was inspected, not over the whole checklist
        m.compliance = m.inspected == 0 ? 0 : (t.oks * 100 / m.inspected);
        m.coverage = totalItems == 0 ? 0 : (t.checked * 100 / totalItems);
        m.scoped = t.scoped;
        return m;
    }

    public static int sevColor(String sev) {
        if (sev == null) return MUTED;
        String s = sev.toLowerCase();
        if (s.startsWith("crit")) return CRIT;
        if (s.startsWith("maj")) return MAJ;
        if (s.startsWith("min")) return MIN;
        return OBS;
    }

    /** The severity as the report spells it: Critical/Major/Minor/Observation, or the Arabic names. */
    public static String sevName(String sev, boolean en) {
        Words w = words(en);
        String k = Model.sevKey(sev);
        if ("Critical".equals(k)) return w.crit;
        if ("Major".equals(k)) return w.maj;
        if ("Minor".equals(k)) return w.min;
        return w.obs;
    }

    /** A clock time as the page spells it: Arabic-Indic on an Arabic page, Latin on an English one. */
    public static String time(long ts, boolean en) {
        if (ts <= 0) return "";
        if (!en) return Ui.clock(ts, false);
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.setTimeInMillis(ts);
        int h = c.get(java.util.Calendar.HOUR_OF_DAY);
        int m = c.get(java.util.Calendar.MINUTE);
        int h12 = h % 12;
        if (h12 == 0) h12 = 12;
        return h12 + ":" + (m < 10 ? "0" : "") + m + (h < 12 ? " am" : " pm");
    }

    /** A date and a clock, for the line under a heading. */
    public static String dayTime(long ts, boolean en) {
        if (ts <= 0) return "";
        if (!en) return Ui.dayTime(ts, false);
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("d MMM", java.util.Locale.US);
        return f.format(new java.util.Date(ts)) + " · " + time(ts, true);
    }

    /** Numbers are Latin on an English page and Arabic-Indic on an Arabic one. */
    public static String num(int v, boolean en) {
        return en ? String.valueOf(v) : Ui.ar(v);
    }

    /** The width the text is laid out in: A4 less the two margins. One number for both writers. */
    public static final float TEXT_W = 515f;

    /**
     * How many printed lines a text needs at a given size.
     *
     * This is an estimate from the character count, not a measurement: it exists so the page model
     * reserves the room a wrapped paragraph needs. The writer measures the real layout as well and
     * advances by whichever is larger, so an estimate that is too small cannot make two lines overlap.
     */
    public static int wrappedLines(String text, float size, float width) {
        if (text == null || text.length() == 0) return 1;
        float perChar = size * 0.52f;                 // an Arabic letter plus its shaping, on average
        int perLine = Math.max(8, (int) (width / perChar));
        int lines = 1, used = 0;
        for (String word : text.split(" ")) {
            int w = word.length() + 1;
            if (used == 0) {
                used = w;
                while (used > perLine) {                  // one very long word still takes more than a line
                    lines++;
                    used -= perLine;
                }
            } else if (used + w > perLine) {
                lines++;
                used = w;
            } else {
                used += w;
            }
        }
        return Math.max(1, lines);
    }

    /** How far down the page one line moves the cursor: the model's height, or the measured one, whichever is more. */
    public static float advance(float modelHeight, int measuredHeight) {
        return Math.max(modelHeight, measuredHeight + 2f);
    }

    public static float height(Line l) {
        if (l.kind == PHOTO) return 150f;
        if (l.kind == RULE) return 10f;
        if (l.kind == BAR) return 30f;
        return l.size * 1.75f * Math.max(1, l.lines) + l.gap;
    }

    private static class Builder {
        final ArrayList<Page> pages = new ArrayList<Page>();
        final float pageH, width;
        final Wrap wrap;
        Page cur;

        Builder(float pageH, float width, Wrap wrap) {
            this.pageH = pageH;
            this.width = width;
            this.wrap = wrap;
            cur = new Page();
            pages.add(cur);
        }

        void add(Line l) {
            float h = height(l);
            if (cur.used + h > pageH && !cur.lines.isEmpty()) {
                cur = new Page();
                pages.add(cur);
            }
            cur.lines.add(l);
            cur.used += h;
        }

        void text(String s, float size, boolean bold, int color, float gap, String ref) {
            text(s, size, bold, color, gap, ref, "");
        }

        void text(String s, float size, boolean bold, int color, float gap, String ref, String tag) {
            Line l = new Line();
            l.tag = tag;
            l.kind = TEXT;
            l.text = s;
            l.size = size;
            l.bold = bold;
            l.color = color;
            l.gap = gap;
            l.ref = ref;
            add(l);
        }

        void wrapped(String s, float size, boolean bold, int color, float gap, String ref) {
            wrapped(s, size, bold, color, gap, ref, "");
        }

        void wrapped(String s, float size, boolean bold, int color, float gap, String ref, String tag) {
            ArrayList<String> parts = new ArrayList<String>();
            if (wrap == null) {
                parts.add(s == null ? "" : s);
            } else {
                String[] hard = (s == null ? "" : s).split("\n", -1);
                for (String h : hard) {
                    ArrayList<String> got = wrap.wrap(h, width, size, bold);
                    if (got.isEmpty()) got.add(h);
                    parts.addAll(got);
                }
            }
            if (parts.isEmpty()) parts.add("");
            for (int i = 0; i < parts.size(); i++) {
                text(parts.get(i), size, bold, color, i == 0 ? gap : 0f, ref, tag);
            }
        }

        /** How tall a wrapped paragraph will be, measured with the same wrapper that will draw it. */
        float wrappedHeight(String s, float size, boolean bold) {
            int lines = 0;
            String[] hard = (s == null ? "" : s).split("\n", -1);
            for (String h : hard) {
                ArrayList<String> got = wrap == null ? null : wrap.wrap(h, width, size, bold);
                lines += got == null || got.isEmpty() ? 1 : got.size();
            }
            return Math.max(lines, 1) * size * 1.75f;
        }

        /** Starts a new page when the block that follows would not fit on this one. */
        void keep(float blockH) {
            if (cur.used + blockH > pageH && !cur.lines.isEmpty()) {
                cur = new Page();
                pages.add(cur);
            }
        }

        /** Forces the next line onto a fresh page; used after the cover. */
        void newPage() {
            if (cur.lines.isEmpty()) return;
            cur = new Page();
            pages.add(cur);
        }

        void rule() {
            Line l = new Line();
            l.kind = RULE;
            l.color = 0xFFD6DAD4;
            add(l);
        }

        /** One severity bar for the whole report: four segments, each with its count printed beside it. */
        void bar(int crit, int maj, int min, int obs) {
            if (crit + maj + min + obs == 0) return;
            Line l = new Line();
            l.kind = BAR;
            l.values = new int[]{crit, maj, min, obs};
            add(l);
        }

        void photo(String name, String ref) {
            Line l = new Line();
            l.kind = PHOTO;
            l.photo = name;
            l.ref = ref;
            add(l);
        }
    }

    /** The text an item shows on the page: its translation when the content has one, else the Arabic. */
    public static String itemText(Model.Row r, boolean en) {
        if (en && r.textEn != null && r.textEn.length() > 0) return r.textEn;
        return r.text == null ? "" : r.text;
    }

    /** The area name on the page: its English name when the content has one, else the Arabic. */
    public static String areaName(Model.Row r, boolean en) {
        if (en && r.areaNameEn != null && r.areaNameEn.length() > 0) return r.areaNameEn;
        return r.areaName == null ? "" : r.areaName;
    }

    /** Every finding gets a heading line carrying its id, so nothing can go missing silently. */
    public static ArrayList<Page> build(Meta m, ArrayList<String> areaLines, ArrayList<Model.Row> findings,
                                        ArrayList<Model.Row> naRows, State s, Wrap wrap,
                                        float contentW, float pageH) {
        return build(m, areaLines, findings, naRows, s, wrap, contentW, pageH, null);
    }

    /**
     * The plan with the sections the paper report carries: a cover page, the status of every finding
     * against the closed sessions before it, and a signature block for inspector, reviewer and
     * quality manager. Passing no previous-findings list leaves that section off the plan.
     */
    public static ArrayList<Page> build(Meta m, ArrayList<String> areaLines, ArrayList<Model.Row> findings,
                                        ArrayList<Model.Row> naRows, State s, Wrap wrap,
                                        float contentW, float pageH, ArrayList<Compare.Prev> prevs) {
        return build(m, areaLines, findings, naRows, s, wrap, contentW, pageH, prevs, null);
    }

    /** The full plan: the cover, the rating and its written summary, the tables, the photos, the plan. */
    public static ArrayList<Page> build(Meta m, ArrayList<String> areaLines, ArrayList<Model.Row> findings,
                                        ArrayList<Model.Row> naRows, State s, Wrap wrap,
                                        float contentW, float pageH, ArrayList<Compare.Prev> prevs,
                                        Extra ex) {
        Words w = words(m.en);
        boolean en = m.en;
        int untranslated = 0;
        if (en) {
            for (Model.Row r : findings) if (r.textEn == null || r.textEn.length() == 0) untranslated++;
            if (naRows != null) for (Model.Row r : naRows) if (r.textEn == null || r.textEn.length() == 0) untranslated++;
        }
        m.untranslated = untranslated;
        Builder b = new Builder(pageH, contentW, wrap);
        cover(b, m, w, areaLines.size());
        if (en && ex != null && ex.enTotal > 0) {
            b.text(w.coverEnglish.replace("{a}", num(ex.enItems, true)).replace("{b}", num(ex.enTotal, true)),
                    9.5f, false, MUTED, 4f, "", "C");
        }
        if (en && (containsWorkingTranslation(findings) || containsWorkingTranslation(naRows))) {
            b.wrapped(Strings.t("report.translationProvenance", true), 9f, false, MUTED, 4f, "", "C");
        }
        if (en && untranslated > 0) {
            b.wrapped(w.untransNote.replace("{a}", num(untranslated, true)), 9f, false, FAINT, 0f, "");
        }
        b.text(m.name.length() > 0 ? m.name : w.title, 18f, true, INK, 0f, "");
        b.text(w.subtitle, 10.5f, false, MUTED, 0f, "");
        b.text(w.started + dayTime(m.start, en) + (m.end > 0 ? w.closed + dayTime(m.end, en) : ""),
                10f, false, MUTED, 4f, "");
        b.text(num(m.checked, en) + (en ? " of " : Strings.t("report.of", en)) + num(m.totalItems, en) + w.items + " · "
                        + num(m.finds, en) + w.findingsWord + " · " + num(m.covered, en) + w.areasWord
                        + (m.locked > 0 ? " · " + num(m.locked, en) + w.lockedWord : ""),
                11f, true, INK, 8f, "");
        b.text(w.crit + " " + num(m.crit, en) + " · " + w.maj + " " + num(m.maj, en) + " · "
                + w.min + " " + num(m.min, en) + " · " + w.obs + " " + num(m.obs, en), 10f, false, MUTED, 8f, "");
        summary(b, m, findings, w);
        if (ex != null) ratingBlock(b, m, w, ex);
        b.rule();
        b.text(w.areasTitle, 11f, true, MUTED, 4f, "");
        if (areaLines.isEmpty()) b.text(w.noAreas, 10f, false, FAINT, 2f, "");
        for (String line : areaLines) b.wrapped(line, 10f, false, INK, 2f, "");
        b.text(w.areaHint, 9f, false, FAINT, 2f, "");
        if (ex != null) ratingTable(b, w, ex, en);
        distribution(b, w, findings, en);
        b.rule();
        if (naRows != null && !naRows.isEmpty()) {
            b.text(w.naTitle, 12f, true, MUTED, 4f, "");
            b.text(w.naIntro.replace("{a}", num(naRows.size(), en)), 9.5f, false, FAINT, 2f, "");
            for (Model.Row r : naRows) {
                b.text(w.naHead + r.id, 10f, true, OBS, 5f, r.id, "NA");
                b.wrapped(itemText(r, en), 10f, false, INK, 1f, r.id);
                b.wrapped(w.reason + r.naReason, 10f, false, MUTED, 1f, r.id);
                String who = s == null ? "" : s.naBy(r.areaCode, r.id);
                b.text(areaName(r, en) + " · " + time(r.at, en)
                        + (who != null && who.length() > 0 ? " · " + w.naBy + who : ""), 9f, false, FAINT, 2f, r.id);
            }
            b.rule();
        }
        if (prevs != null) {
            b.keep(12f * 1.75f + 4f + 12f);
            b.rule();
            b.text(w.prevTitle, 12f, true, MUTED, 4f, "");
            if (prevs.isEmpty()) b.text(w.prevNone, 10f, false, FAINT, 2f, "", "P");
            for (Compare.Prev p : prevs) {
                String where = en
                        ? (p.areaNameEn != null && p.areaNameEn.length() > 0 ? p.areaNameEn : p.areaName)
                        : p.areaName;
                b.text((p.hadPrev ? w.prevRepeat + " · " + w.prevFrom + p.sessionName : w.prevNew)
                        + " · " + p.id + " · " + where, 10f, !p.hadPrev, p.hadPrev ? MAJ : INK, 3f, p.id, "P");
                if (p.hadPrev) {
                    b.text(w.prevSev + sevName(p.sevPrev, en) + " → " + sevName(p.sevNow, en),
                            9.5f, false, MUTED, 1f, p.id, "P");
                }
            }
        }
        // the section heading travels with its first finding, never alone at the foot of a page
        if (!findings.isEmpty()) {
            b.keep(12f * 1.75f + 4f + findingBlock(findings.get(0), b, w, en, s));
        }
        b.text(w.findsTitle, 12f, true, MUTED, 4f, "");
        if (findings.isEmpty()) {
            b.text(w.noFinds, 11f, false, MUTED, 0f, "");
            signatures(b, m, w);
            footer(b, m, w);
            return b.pages;
        }
        for (Model.Row r : findings) {
            // a finding never splits across pages: its heading, its text, its note and its time stay together
            b.keep(findingBlock(r, b, w, en, s));
            b.text(sevName(r.sev, en) + " · " + r.id, 10.5f, true, sevColor(r.sev), 7f, r.id, "F");
            b.wrapped(itemText(r, en), 11f, true, INK, 2f, r.id);
            if (r.note != null && r.note.length() > 0) b.wrapped(w.noteLabel + r.note, 10f, false, MUTED, 2f, r.id);
            if (s != null && s.audio(r.areaCode, r.id).length() > 0) {
                b.text(String.format(java.util.Locale.US, Strings.t("report.voice", en),
                        Clock.of(s.audioMs(r.areaCode, r.id))), 9.5f, false, FAINT, 2f, r.id);
            }
            b.text(areaName(r, en) + " · " + time(r.at, en), 9f, false, FAINT, 2f, r.id);
            String photo = s.photo(r.areaCode, r.id);
            if (photo.length() > 0) b.photo(photo, r.id);
        }
        photoEvidence(b, w, ex);
        actionPlan(b, w, findings, en);
        recommendations(b, w, ex);
        signatures(b, m, w);
        footer(b, m, w);
        return b.pages;
    }

    private static boolean containsWorkingTranslation(ArrayList<Model.Row> rows) {
        if (rows != null) for (Model.Row r : rows) {
            if (r.translatedByUs && r.textEn != null && !r.textEn.isEmpty()) return true;
        }
        return false;
    }

    /** How tall one finding block is: its heading, its text, its note and its time. */
    private static float findingBlock(Model.Row r, Builder b, Words w, boolean en, State s) {
        float h = 10.5f * 1.75f + 7f + b.wrappedHeight(itemText(r, en), 11f, true) + 9f * 1.75f;
        if (r.note != null && r.note.length() > 0) h += b.wrappedHeight(w.noteLabel + r.note, 10f, false);
        if (s != null && s.audio(r.areaCode, r.id).length() > 0) h += 9.5f * 1.75f + 2f;
        if (s.photo(r.areaCode, r.id).length() > 0) h += 150f;
        return h;
    }

    /**
     * One area on the report: its four states in words, with the area's own item count.
     * Written once here so the page, the harness and the session screen cannot word it differently.
     */
    public static String areaLine(String name, Model.AreaStat st) {
        return areaLine(name, st, false);
    }

    public static String areaLine(String name, Model.AreaStat st, boolean en) {
        Words w = words(en);
        if (en) {
            return name + " · OK " + num(st.ok, true) + " · Findings " + num(st.finds, true)
                    + " · N/A " + num(st.na, true) + " · Remaining " + num(st.remaining, true)
                    + " (of " + num(st.total, true) + ")";
        }
        return name + " · " + w.counterOk + " " + num(st.ok, false) + " · " + w.counterFind + " " + num(st.finds, false)
                + " · " + w.counterNa + " " + num(st.na, false) + " · " + w.counterRemain + " " + num(st.remaining, false)
                + Strings.t("report.ofParen", en) + num(st.total, false) + ")";
    }

    /** The closing lines: the coverage in words, and the formula the compliance came from. */
    private static void footer(Builder b, Meta m, Words w) {
        b.rule();
        b.text(w.coverageWord + " " + num(m.checked, m.en) + Strings.t("report.of", m.en) + num(m.totalItems, m.en)
                + (m.scoped ? Strings.t("report.scopedSuffix", m.en) : "")
                + w.items + " · " + percent(m.checked, m.totalItems, m.en), 10f, true, MUTED, 2f, "", "S");
        b.text(w.formula, 8.5f, false, FAINT, 2f, "", "S");
    }

    /**
     * The cover page: what the report is, where, when, by whom, and how many areas it covers.
     * It ends the page, so the executive summary always starts on a fresh one.
     */
    private static void cover(Builder b, Meta m, Words w, int areaCount) {
        boolean en = m.en;
        b.text("", 10f, false, INK, 130f, "", "C");   // the cover breathes: the block sits a third down
        b.text(m.name.length() > 0 ? m.name : w.title, 26f, true, INK, 0f, "", "C");
        b.text(w.coverSubtitle, 12f, false, MUTED, 8f, "", "C");
        b.rule();
        b.text(w.coverSite + (m.site.length() > 0 ? m.site : "—"), 13f, true, INK, 10f, "", "C");
        if (m.doc != null && m.doc.length() > 0) b.text(m.doc, 9.5f, false, MUTED, 4f, "", "C");
        b.text(w.coverDate + dayTime(m.start, en), 11f, false, INK, 5f, "", "C");
        b.text(w.coverInspector + (m.inspector.length() > 0 ? m.inspector : "—"), 11f, false, INK, 5f, "", "C");
        b.text(w.coverAreas + num(areaCount, en), 11f, false, INK, 5f, "", "C");
        b.rule();
        b.newPage();
    }

    /**
     * The signature block. The inspector's name is already on the cover and is printed again here;
     * the reviewer and the quality manager sign by hand, so their lines stay empty on purpose.
     */
    private static void signatures(Builder b, Meta m, Words w) {
        b.keep(100f);
        b.rule();
        b.text(w.sigTitle, 12f, true, MUTED, 4f, "", "S");
        signature(b, w.sigInspector, m.inspector, w);
        signature(b, w.sigReviewer, "", w);
        signature(b, w.sigQuality, "", w);
    }

    private static void signature(Builder b, String role, String who, Words w) {
        b.text(role + (who != null && who.length() > 0 ? ": " + who : ""), 10.5f, true, INK, 6f, "", "S");
        b.text(w.sigLine, 9.5f, false, FAINT, 2f, "", "S");
    }

    /**
     * The executive summary card: the four counters, compliance, and the critical findings a reader
     * has to see before anything else. Drawn as hairlines and type, so it survives any printer.
     */
    private static void summary(Builder b, Meta m, ArrayList<Model.Row> findings, Words w) {
        boolean en = m.en;
        b.rule();
        b.text(w.summaryTitle, 12f, true, INK, 5f, "", "S");
        b.text(w.counterOk + " " + num(m.oks, en) + " · " + w.counterFind + " " + num(m.finds, en) + " · "
                + w.counterNa + " " + num(m.na, en) + " · " + w.counterRemain + " " + num(m.remaining, en),
                11.5f, true, INK, 3f, "", "S");
        b.text(w.compliance + " " + percent(m.oks, m.inspected, en) + (en ? " of " : Strings.t("report.of", en))
                + num(m.inspected, en) + " " + w.inspectedWord + " · "
                + w.checkedOf.replace("{a}", num(m.checked, en)).replace("{b}", num(m.totalItems, en)),
                10f, false, MUTED, 2f, "", "S");
        ArrayList<Model.Row> crit = new ArrayList<Model.Row>();
        if (findings != null) {
            for (Model.Row r : findings) {
                if (r.sev != null && "Critical".equals(Model.sevKey(r.sev))) crit.add(r);
                if (crit.size() >= 5) break;
            }
        }
        if (crit.isEmpty()) {
            b.text(w.noCrit, 10f, false, FAINT, 3f, "", "S");
        } else {
            b.text(w.topCrit, 10f, true, CRIT, 4f, "", "S");
            for (Model.Row r : crit) {
                b.text(w.crit + " · " + r.id + " · " + areaName(r, en), 10f, true, CRIT, 2f, r.id, "S");
                b.text(shorten(itemText(r, en), 90), 10f, false, INK, 1f, r.id, "S");
            }
        }
        b.rule();
    }

    /** The overall rating box: one labelled band, why it landed there, and the written summary. */
    private static void ratingBlock(Builder b, Meta m, Words w, Extra ex) {
        boolean en = m.en;
        b.rule();
        b.text(w.rateTitle, 12f, true, INK, 4f, "", "R");
        b.text(Ratings.name(ex.rating, en), 20f, true, Ratings.color(ex.rating), 2f, "", "R");
        b.text(Ratings.why(ex.rating, m.inspected == 0 ? 0 : m.oks * 100 / m.inspected,
                m.totalItems == 0 ? 0 : m.checked * 100 / m.totalItems, en), 9.5f, false, MUTED, 3f, "", "R");
        if (ex.summary != null && ex.summary.length() > 0) {
            b.keep(40f);
            b.wrapped(ex.summary, 10.5f, false, INK, 6f, "");
        }
        b.rule();
    }

    /** One row per area that was inspected, with its own band. Areas not opened are absent. */
    private static void ratingTable(Builder b, Words w, Extra ex, boolean en) {
        if (ex == null || ex.ratings.isEmpty()) return;
        b.keep(60f);
        b.rule();
        b.text(w.rateTableTitle, 12f, true, MUTED, 4f, "", "T");
        b.text(w.colItems + " · " + w.colChecked + " · " + w.colComp + " · " + w.colCov, 9f, false, FAINT, 2f, "", "T");
        for (RateRow r : ex.ratings) {
            String name = en && r.nameEn != null && r.nameEn.length() > 0 ? r.nameEn : r.name;
            b.text(name, 10f, true, INK, 3f, "", "T");
            // labelled, and both percentages through the one helper: a row of bare numbers with a
            // sign on some of them is unreadable in print
            b.text(w.colItems + " " + num(r.items, en) + " · " + w.colChecked + " " + num(r.checked, en)
                    + " · " + w.colComp + " " + percent(r.oks, r.inspected, en)
                    + " · " + w.colCov + " " + percent(r.checked, r.items, en),
                    10f, false, MUTED, 1f, "", "T");
            b.text(Ratings.name(r.rating, en), 9.5f, true, Ratings.color(r.rating), 3f, "", "T");
        }
    }

    /** Findings by area and by severity, as numbers, no chart. */
    /** The four severity totals over the per-area rows: the one number the bar and the lines share. */
    public static int[] totals(java.util.LinkedHashMap<String, int[]> byArea) {
        int[] t = new int[4];
        for (java.util.Map.Entry<String, int[]> e : byArea.entrySet()) {
            int[] v = e.getValue();
            for (int i = 0; i < 4; i++) t[i] += v[i];
        }
        return t;
    }

    /** The per-area rows the distribution section prints, built once so the bar can be their sum. */
    public static java.util.LinkedHashMap<String, int[]> byArea(ArrayList<Model.Row> findings, boolean en) {
        java.util.LinkedHashMap<String, int[]> byArea = new java.util.LinkedHashMap<String, int[]>();
        if (findings == null) return byArea;
        for (Model.Row r : findings) {
            String name = en && r.areaNameEn != null && r.areaNameEn.length() > 0 ? r.areaNameEn : r.areaName;
            int[] c = byArea.get(name);
            if (c == null) {
                c = new int[4];
                byArea.put(name, c);
            }
            String k = Model.sevKey(r.sev);
            if ("Critical".equals(k)) c[0]++;
            else if ("Major".equals(k)) c[1]++;
            else if ("Minor".equals(k)) c[2]++;
            else c[3]++;
        }
        return byArea;
    }

    private static void distribution(Builder b, Words w, ArrayList<Model.Row> findings, boolean en) {
        if (findings == null || findings.isEmpty()) return;
        b.keep(50f);
        b.rule();
        b.text(w.distTitle, 12f, true, MUTED, 4f, "", "D");
        java.util.LinkedHashMap<String, int[]> byArea = byArea(findings, en);
        // one aggregation: the bar is the sum of exactly the rows printed under it, so the two can
        // never disagree on the page
        int[] totals = totals(byArea);
        b.bar(totals[0], totals[1], totals[2], totals[3]);
        for (java.util.Map.Entry<String, int[]> e : byArea.entrySet()) {
            int[] c = e.getValue();
            // only the severities that are actually there: printing «٠» next to «·» gives the page a row of
            // dots that reads as strokes at print size, and it is noise anyway
            StringBuilder line = new StringBuilder(e.getKey());
            if (c[0] > 0) line.append(" · ").append(w.crit).append(" ").append(num(c[0], en));
            if (c[1] > 0) line.append(" · ").append(w.maj).append(" ").append(num(c[1], en));
            if (c[2] > 0) line.append(" · ").append(w.min).append(" ").append(num(c[2], en));
            if (c[3] > 0) line.append(" · ").append(w.obs).append(" ").append(num(c[3], en));
            b.text(line.toString(), 10f, false, INK, 2f, "", "D");
        }
    }

    /** Up to four photos, captioned with item and area, with the previous session's photo as «قبل». */
    private static void photoEvidence(Builder b, Words w, Extra ex) {
        if (ex == null || ex.photos.isEmpty()) return;
        b.keep(170f);
        b.rule();
        b.text(w.photoTitle, 12f, true, MUTED, 4f, "", "E");
        int n = 0;
        for (PhotoPair p : ex.photos) {
            if (n >= 4) break;
            n++;
            if (p.before != null && p.before.length() > 0) {
                b.text(w.photoBefore + " · " + p.id + " · " + p.areaName, 9f, false, MUTED, 3f, p.id, "E");
                b.photo(p.before, p.id);
                b.text(w.photoAfter + " · " + p.id + " · " + p.areaName, 9f, false, MUTED, 3f, p.id, "E");
                b.photo(p.now, p.id);
            } else if (p.now != null && p.now.length() > 0) {
                b.photo(p.now, p.id);
                b.text(p.id + " · " + p.areaName, 9f, false, MUTED, 3f, p.id, "E");
            }
        }
    }

    /** The action plan: the critical findings with empty columns he fills by hand. Paper only. */
    private static void actionPlan(Builder b, Words w, ArrayList<Model.Row> findings, boolean en) {
        if (findings == null) return;
        ArrayList<Model.Row> crit = new ArrayList<Model.Row>();
        for (Model.Row r : findings) {
            if (r.sev != null && "Critical".equals(Model.sevKey(r.sev))) crit.add(r);
            if (crit.size() >= 8) break;
        }
        if (crit.isEmpty()) return;
        b.keep(60f);
        b.rule();
        b.text(w.actionTitle, 12f, true, MUTED, 4f, "", "A");
        for (Model.Row r : crit) {
            b.text(r.id + " · " + areaName(r, en), 10f, true, CRIT, 3f, r.id, "A");
            b.wrapped(shorten(itemText(r, en), 110), 9.5f, false, INK, 1f, r.id);
            b.text(w.actionCols, 8.5f, false, FAINT, 3f, r.id, "A");
        }
    }

    /** The recommendations box: his own words when he wrote them, an empty ruled space when not. */
    private static void recommendations(Builder b, Words w, Extra ex) {
        b.keep(80f);
        b.rule();
        b.text(w.recTitle, 12f, true, MUTED, 4f, "", "N");
        String t = ex == null || ex.recommendations == null ? "" : ex.recommendations.trim();
        if (t.length() == 0) b.text(w.recEmpty, 9.5f, false, FAINT, 2f, "", "N");
        else b.wrapped(t, 10.5f, false, INK, 2f, "");
    }

    /**
     * Assembles report 2.0 from the same areas, state and closed sessions the rest of the page uses.
     * One place, so the screen, the archive and the harness cannot build a different report.
     */
    public static Extra extra(ArrayList<Content.Area> areas, State s, Meta m, ArrayList<Model.Row> findings,
                              ArrayList<Sessions.Snapshot> older, int areasTotal) {
        Extra ex = new Extra();
        ex.recommendations = s == null ? "" : s.sessionNote();
        for (Content.Area a : areas) {
            if (a == null || a.error != null) continue;
            Model.AreaStat st = Model.areaStat(a, s);
            int inspected = st.ok + st.finds;
            if (inspected == 0) continue;   // an area he never opened is absent, never a zero row
            RateRow r = new RateRow();
            r.name = a.name;
            r.nameEn = a.nameEn;
            r.items = st.total;
            r.checked = st.checked;
            r.inspected = inspected;
            r.oks = st.ok;
            r.finds = st.finds;
            r.compliance = st.compliance;
            r.coverage = st.coverage;
            r.rating = Ratings.of(st.compliance, st.coverage, inspected);
            ex.ratings.add(r);
        }
        ex.rating = Ratings.of(m.inspected == 0 ? 0 : m.oks * 100 / m.inspected,
                m.totalItems == 0 ? 0 : m.checked * 100 / m.totalItems, m.inspected);
        ex.summary = Ratings.summary(m, ex.ratings, areasTotal, m.crit, m.en);
        for (Model.Row row : findings) {
            if (ex.photos.size() >= 4) break;
            String now = s == null ? "" : s.photo(row.areaCode, row.id);
            String before = "";
            if (older != null) {
                for (Sessions.Snapshot sn : older) {
                    org.json.JSONObject aj = sn.areaJson(row.areaCode);
                    org.json.JSONObject e = aj == null ? null : aj.optJSONObject(row.id);
                    String p = e == null ? "" : e.optString("photo", "");
                    if (p.length() > 0) {
                        before = p;
                        break;
                    }
                }
            }
            if (now.length() == 0 && before.length() == 0) continue;
            PhotoPair pair = new PhotoPair();
            pair.id = row.id;
            pair.areaName = areaName(row, m.en);
            pair.now = now;
            pair.before = before;
            ex.photos.add(pair);
        }
        for (Content.Area a : areas) {
            if (a == null || a.error != null) continue;
            for (Content.Item it : a.items) {
                ex.enTotal++;
                if (it.textEn != null && it.textEn.length() > 0) ex.enItems++;
            }
        }
        return ex;
    }

    /** The Arabic formula line, kept for the Arabic page and for anything that already reads it. */
    public static final String FORMULA = AR.formula;

    /** The English formula line. */
    public static final String FORMULA_EN = EN.formula;

    public static String percent(int ok, int denom) {
        return percent(ok, denom, false);
    }

    /**
     * Compliance as it is printed. A whole percent, except that a session with a few good items out of
     * thousands must not print a bare 0%: below one percent it shows one decimal, floored at 0.1%.
     */
    public static String percent(int ok, int denom, boolean en) {
        Words w = words(en);
        if (denom <= 0) return num(0, en) + w.percentSign;
        int whole = ok * 100 / denom;
        if (whole == 0 && ok > 0) {
            int tenths = (int) Math.round(ok * 1000.0 / denom);
            if (tenths < 1) tenths = 1;
            return num(tenths / 10, en) + w.decimalSep + num(tenths % 10, en) + w.percentSign;
        }
        return num(whole, en) + w.percentSign;
    }

    /** A one-line taste of a long item, so the card stays a card. */
    static String shorten(String s, int max) {
        if (s == null) return "";
        String one = s.replace('\n', ' ').trim();
        if (one.length() <= max) return one;
        return one.substring(0, max).trim() + "…";
    }

    /** How many findings the plan actually carries, read back from the headings. */
    public static int findingsOn(ArrayList<Page> pages) {
        return tagged(pages, "F");
    }

    /** How many lines of a plan carry this tag: F findings, NA not-applicable, P previous status, S fixed blocks. */
    public static int taggedOn(ArrayList<Page> pages, String tag) {
        return tagged(pages, tag);
    }

    /** The cover page of a plan: the lines the report prints before the summary. */
    public static boolean hasCover(ArrayList<Page> pages) {
        if (pages.isEmpty()) return false;
        for (Line l : pages.get(0).lines) if ("C".equals(l.tag)) return true;
        return false;
    }

    /** How many not-applicable items the plan carries. */
    public static int naOn(ArrayList<Page> pages) {
        return tagged(pages, "NA");
    }

    private static int tagged(ArrayList<Page> pages, String tag) {
        int n = 0;
        for (Page p : pages) {
            for (Line l : p.lines) {
                if (l.kind == TEXT && tag.equals(l.tag)) n++;
            }
        }
        return n;
    }
}
