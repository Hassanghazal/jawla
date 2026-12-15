package com.hassan.jawla;

import java.util.ArrayList;

/**
 * The Quality Summary Report: his Phase 8 list, as a document.
 *
 * Every block is one of the items the board already computed, so the report and the screen can never
 * disagree. Each block carries the period and the denominator it was computed on, and the
 * recommendations are labelled as recommendations inside the document itself, not only on the screen
 * that made it: a reader who only sees the PDF must be able to tell a measured number from advice.
 */
public class Summary {

    public static class Block {
        public String heading = "", headingEn = "";
        public String body = "";
        public String period = "", denominator = "";
        public boolean recommendation;
    }

    public static class Doc {
        public boolean en = Strings.en();
        public String title = Strings.t("l10n.summary.f56c7519e");
        public String site = "", inspector = "", today = "", filter = "";
        public ArrayList<Block> blocks = new ArrayList<Block>();
        public ArrayList<String> recommendations = new ArrayList<String>();

        public String text() {
            StringBuilder sb = new StringBuilder();
            sb.append(title).append("\n");
            if (site.length() > 0) sb.append(site).append("\n");
            sb.append(Strings.t("l10n.summary.10ec47149", en)).append(today).append("\n");
            sb.append(Strings.t("l10n.summary.51f040999", en)).append(filter).append("\n\n");
            for (Block b : blocks) {
                sb.append("— ").append(b.heading).append("\n");
                sb.append(b.body).append("\n");
                if (b.denominator.length() > 0) sb.append(Strings.t("l10n.summary.4c527613e", en)).append(b.denominator).append("\n");
                if (b.period.length() > 0) sb.append(Strings.t("l10n.summary.c58d553ab", en)).append(b.period).append("\n");
                sb.append("\n");
            }
            return sb.toString();
        }
    }

    /** Arabic-Indic digits are the document's one convention: a date and a count must not differ. */
    public static String digits(String s) {
        if (s == null) return "";
        if (Strings.en()) return s;
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            sb.append(c >= '0' && c <= '9' ? (char) ('\u0660' + (c - '0')) : c);
        }
        return sb.toString();
    }

    /** An LTR run inside an RTL line, isolated so the bidi algorithm cannot reorder it. */
    public static String iso(String s) {
        if (s == null || s.length() == 0) return "";
        StringBuilder sb = new StringBuilder(s.length() + 8);
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            boolean ltr = (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')
                    || Character.isDigit(c);
            if (!ltr) {
                sb.append(c);
                i++;
                continue;
            }
            int j = i;
            while (j < s.length()) {
                char d = s.charAt(j);
                boolean inRun = (d >= 'A' && d <= 'Z') || (d >= 'a' && d <= 'z')
                        || Character.isDigit(d) || d == '-' || d == '_' || d == '.' || d == ':'
                        || d == '%' || d == '\u066a' || d == '\u066b' || d == '/';
                if (!inRun) break;
                j++;
            }
            sb.append('\u2066').append(s, i, j).append('\u2069');
            i = j;
        }
        return sb.toString();
    }

    /** Builds the document from the same board the screen draws. */
    public static Doc build(Intel.Board board, String site, String inspector, String today) {
        Doc d = new Doc();
        d.site = site == null ? "" : site;
        d.inspector = inspector == null ? "" : inspector;
        d.today = digits(today);
        d.filter = digits(board.filter.describe());

        // the executive summary has no item of its own: it is written from the numbers below it
        Block exec = new Block();
        exec.heading = Strings.t("l10n.summary.981d5897b");
        exec.headingEn = "Executive summary";
        exec.denominator = digits(Strings.t("l10n.summary.f0a307e9e") + Ui.number(board.issues + board.capas));
        exec.period = board.filter.describe();
        d.blocks.add(exec);

        block(d, board, "severity", Strings.t("l10n.summary.bb0a33c23"), "Total issues and severity distribution");
        block(d, board, "openclosed", Strings.t("l10n.summary.9c841d9cf"), "Open and closed issues");
        block(d, board, "overdue", Strings.t("l10n.summary.75d13d747"), "Overdue actions");
        block(d, board, "recurring", Strings.t("l10n.summary.97eabebd9"), "Recurring issues");
        block(d, board, "capaeff", Strings.t("l10n.summary.8cbe6dda2"), "CAPA status");
        block(d, board, "monthly", Strings.t("l10n.summary.903aa88d9"), "Trends");

        // the executive summary is written last, from the numbers above it
        exec.body = digits(Strings.t("l10n.summary.d63679d4c") + Ui.number(board.issues) + Strings.t("l10n.summary.cdc9db9ac") + Ui.number(board.capas)
                + Strings.t("l10n.summary.b4500ea4d") + Ui.number(board.sessions) + "."
                + (board.issues == 0 && board.capas == 0
                ? Strings.t("l10n.summary.7af0e13ea") : ""));

        recommendations(d, board);
        return d;
    }

    static void block(Doc d, Intel.Board board, String key, String heading, String headingEn) {
        for (Intel.Item it : board.items) {
            if (!it.key.equals(key)) continue;
            Block b = new Block();
            b.heading = heading;
            b.headingEn = headingEn;
            b.body = digits(("openclosed".equals(key) ? "" : it.value + " · ") + it.note
                    + ("monthly".equals(key) && !it.chart ? "\n" + it.whyNot : ""));
            b.period = digits(it.period);
            b.denominator = digits(it.denominator);
            d.blocks.add(b);
            return;
        }
    }

    /**
     * The recommendations, each marked as a recommendation in its own words. They are derived from the
     * counts, never from a claim about why a number is what it is: the app does not know the cause, and
     * the document must not pretend that it does.
     */
    static void recommendations(Doc d, Intel.Board board) {
        ArrayList<String> out = new ArrayList<String>();
        Intel.Item pareto = item(board, "pareto");
        Intel.Item overdue = item(board, "overdue");
        Intel.Item capa = item(board, "capaeff");
        Intel.Item monthly = item(board, "monthly");
        Intel.Item recurring = item(board, "recurring");

        if (board.issues == 0 && board.capas == 0) {
            out.add(Strings.t("l10n.summary.a79eddd71"));
        } else {
            if (pareto != null && pareto.chart && pareto.bars.size() > 0) {
                out.add(Strings.t("l10n.summary.9828a06c0") + pareto.bars.get(0).label + Strings.t("l10n.summary.a7d838db7") + Ui.percent(pareto.bars.get(0).pct)
                        + Strings.t("l10n.summary.9aecea016"));
            }
            if (overdue != null && overdue.count > 0) {
                out.add(Strings.t("l10n.summary.3714e52ab") + overdue.value + Strings.t("l10n.summary.765013285"));
            }
            if (capa != null) {
                int failed = capa.count;
                if (failed > 0) {
                    out.add(Strings.t("l10n.summary.79a132733") + Ui.number(failed) + Strings.t("l10n.summary.4a89aa485")
                            + Strings.t("l10n.summary.21749dd20"));
                }
            }
            if (monthly != null && !monthly.chart) {
                out.add(Strings.t("l10n.summary.1d557d7ab") + monthly.whyNot + Strings.t("l10n.summary.0a644038c"));
            }
            if (recurring != null && recurring.chart && !recurring.bars.isEmpty()) {
                out.add(Strings.t("l10n.summary.20f09833d") + recurring.bars.get(0).label + Strings.t("l10n.summary.876978a95")
                        + Ui.number(recurring.bars.get(0).value) + Strings.t("l10n.summary.5f810e6cd"));
            }
        }

        Block b = new Block();
        b.heading = Strings.t("l10n.summary.106f32e90");
        b.headingEn = "Recommendations (not measured results)";
        b.recommendation = true;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < out.size(); i++) {
            sb.append(Strings.t("l10n.summary.57c3e7807")).append(Ui.number(i + 1)).append(": ").append(out.get(i));
            if (i < out.size() - 1) sb.append("\n");
        }
        b.body = sb.toString();
        b.period = Strings.t("l10n.summary.8b8e086cf");
        b.denominator = Strings.t("l10n.summary.5abe9fd48");
        d.blocks.add(b);
        d.recommendations = out;
    }

    static Intel.Item item(Intel.Board board, String key) {
        for (Intel.Item it : board.items) if (it.key.equals(key)) return it;
        return null;
    }

    /** The document as report pages, using the same print colours and line types as the session report. */
    public static ArrayList<Report.Page> pages(Doc d) {
        return Strings.inLanguage(d.en, () -> pagePlan(d));
    }

    private static ArrayList<Report.Page> pagePlan(Doc d) {
        ArrayList<Report.Page> pages = new ArrayList<Report.Page>();
        Report.Page p = new Report.Page();
        pages.add(p);

        p.lines.add(line(d.title, 18f, true, Report.INK));
        if (d.site.length() > 0) p.lines.add(line(d.site, 11f, false, Report.MUTED));
        p.lines.add(line(Strings.t("l10n.summary.10ec47149") + d.today + " · " + d.inspector, 9.5f, false, Report.MUTED));
        p.lines.add(line(Strings.t("l10n.summary.51f040999") + d.filter, 9.5f, false, Report.MUTED));
        p.lines.add(rule());

        for (Block b : d.blocks) {
            p.lines.add(line(b.heading, 12f, true, b.recommendation ? Report.MAJ : Report.INK));
            for (String part : b.body.split("\n")) {
                if (part.trim().length() > 0) p.lines.add(line(part, 10f, false, Report.INK));
            }
            if (b.denominator.length() > 0) p.lines.add(line(Strings.t("l10n.summary.4c527613e") + b.denominator, 8.5f, false, Report.FAINT));
            if (b.period.length() > 0) p.lines.add(line(Strings.t("l10n.summary.c58d553ab") + b.period, 8.5f, false, Report.FAINT));
            p.lines.add(rule());
        }

        p.lines.add(line(Strings.t("l10n.summary.e538f020d")
                + Strings.t("l10n.summary.60bee79d1"), 8.5f, false, Report.FAINT));
        return pages;
    }

    static Report.Line line(String text, float size, boolean bold, int color) {
        Report.Line l = new Report.Line();
        l.kind = Report.TEXT;
        l.text = Strings.en() ? text : iso(digits(text));
        l.size = size;
        l.bold = bold;
        l.color = color;
        // the page model reserves the room the paragraph needs, so the next line cannot land on it
        l.lines = Report.wrappedLines(text, size, Report.TEXT_W);
        return l;
    }

    static Report.Line rule() {
        Report.Line l = new Report.Line();
        l.kind = Report.RULE;
        l.color = 0xFFD8DEDB;
        return l;
    }
}
