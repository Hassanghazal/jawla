package com.hassan.jawla;

import java.util.ArrayList;

/**
 * The overall rating and the written summary of a report, both computed from the same state the
 * rest of the page is built from. Nothing here is typed by hand and nothing is stored: given the
 * numbers, the words follow.
 *
 * The thresholds, and why:
 *   coverage floor 60%  - an area where we looked at less than three fifths of the items cannot be
 *                         called good, however clean the part we saw was.
 *   GOOD        compliance 90% or more, and coverage at or above the floor
 *   ACCEPTABLE  compliance 70% or more, or compliance 90%+ but coverage under the floor
 *   POOR        compliance under 70%
 *   no rating   nothing was inspected: the area is absent from the table, never a zero row.
 */
public class Ratings {

    public static final int NONE = 0, GOOD = 1, ACCEPTABLE = 2, POOR = 3;
    public static final int COVERAGE_FLOOR = 60;
    public static final int GOOD_COMPLIANCE = 90;
    public static final int ACCEPTABLE_COMPLIANCE = 70;

    public static int of(int compliance, int coverage, int inspected) {
        if (inspected <= 0) return NONE;
        if (compliance >= GOOD_COMPLIANCE && coverage >= COVERAGE_FLOOR) return GOOD;
        if (compliance >= ACCEPTABLE_COMPLIANCE) return ACCEPTABLE;
        return POOR;
    }

    public static String name(int rating, boolean en) {
        if (en) {
            if (rating == GOOD) return "Good";
            if (rating == ACCEPTABLE) return "Acceptable";
            if (rating == POOR) return "Poor";
            return "Not rated";
        }
        if (rating == GOOD) return Strings.t("l10n.ratings.c4242fc2e", false);
        if (rating == ACCEPTABLE) return Strings.t("l10n.ratings.2355d8cdf", false);
        if (rating == POOR) return Strings.t("l10n.ratings.34b1b176a", false);
        return Strings.t("l10n.ratings.1a8dda0d8", false);
    }

    public static int color(int rating) {
        if (rating == GOOD) return Report.OK_GREEN;
        if (rating == ACCEPTABLE) return Report.MAJ;
        if (rating == POOR) return Report.CRIT;
        return Report.MUTED;
    }

    /** One line under the box saying how the band was reached, so the rating is never a mystery. */
    public static String why(int rating, int compliance, int coverage, boolean en) {
        if (en) {
            if (rating == GOOD) {
                return "Compliance " + compliance + "% with coverage " + coverage
                        + "%, at or above the " + GOOD_COMPLIANCE + "% / " + COVERAGE_FLOOR + "% line.";
            }
            if (rating == ACCEPTABLE) {
                if (compliance >= GOOD_COMPLIANCE) {
                    return "Compliance " + compliance + "% but only " + coverage
                            + "% of the items were inspected, so it is not called good.";
                }
                return "Compliance " + compliance + "%, under the " + GOOD_COMPLIANCE + "% line.";
            }
            if (rating == POOR) {
                return "Compliance " + compliance + "%, under the " + ACCEPTABLE_COMPLIANCE + "% line.";
            }
            return "Nothing was inspected, so there is no rating.";
        }
        if (rating == GOOD) {
            return Strings.t("l10n.ratings.cb0142bca", false) + Ui.ar(compliance) + Strings.t("l10n.ratings.72d35911b", false) + Ui.ar(coverage) + Strings.t("l10n.ratings.555349463", false)
                    + Ui.ar(GOOD_COMPLIANCE) + Strings.t("l10n.ratings.a49dc24cc", false) + Ui.ar(COVERAGE_FLOOR) + Strings.t("l10n.ratings.9a01beb3a", false);
        }
        if (rating == ACCEPTABLE) {
            if (compliance >= GOOD_COMPLIANCE) {
                return Strings.t("l10n.ratings.cb0142bca", false) + Ui.ar(compliance) + Strings.t("l10n.ratings.6060dd06e", false) + Ui.ar(coverage)
                        + Strings.t("l10n.ratings.6e49a9651", false);
            }
            return Strings.t("l10n.ratings.cb0142bca", false) + Ui.ar(compliance) + Strings.t("l10n.ratings.74a364c56", false) + Ui.ar(GOOD_COMPLIANCE) + Strings.t("l10n.ratings.9a01beb3a", false);
        }
        if (rating == POOR) {
            return Strings.t("l10n.ratings.cb0142bca", false) + Ui.ar(compliance) + Strings.t("l10n.ratings.74a364c56", false) + Ui.ar(ACCEPTABLE_COMPLIANCE) + Strings.t("l10n.ratings.9a01beb3a", false);
        }
        return Strings.t("l10n.ratings.40b21c7c9", false);
    }

    /**
     * The written summary: a paragraph built from the numbers, never a claim the data does not make.
     * Areas are named only when they were actually inspected, and the worst ones are the lowest
     * compliance among those, with their coverage so a thin visit cannot read as a bad factory.
     */
    public static String summary(Report.Meta m, ArrayList<Report.RateRow> ratings, int areasTotal,
                                 int criticals, boolean en) {
        if (en) return summaryEn(m, ratings, areasTotal, criticals);
        StringBuilder b = new StringBuilder();
        int covered = ratings.size();
        if (m.inspected == 0) {
            b.append(Strings.t("l10n.ratings.751cd6ddd", false));
            if (m.na > 0) {
                b.append(Strings.t("l10n.ratings.0f376a649", false)).append(Ui.ar(m.na)).append(Strings.t("l10n.ratings.e1c8b4f67", false));
            }
            b.append(Strings.t("l10n.ratings.55e42b544", false)).append(Ui.ar(covered)).append(Strings.t("l10n.ratings.5b41fc65a", false)).append(Ui.ar(areasTotal)).append(Strings.t("l10n.ratings.7e09272d0", false));
            return b.toString();
        }
        b.append(Strings.t("l10n.ratings.9529932aa", false)).append(Ui.ar(covered)).append(Strings.t("l10n.ratings.5b41fc65a", false)).append(Ui.ar(areasTotal)).append(Strings.t("l10n.ratings.6df388dfb", false));
        b.append(Strings.t("l10n.ratings.79f3b427a", false)).append(Ui.ar(m.inspected)).append(Strings.t("l10n.ratings.2e98860f1", false)).append(Ui.ar(m.totalItems))
                .append(" (").append(Report.percent(m.inspected, m.totalItems)).append("). ");
        b.append(Strings.t("l10n.ratings.cb0142bca", false)).append(Report.percent(m.oks, m.inspected))
                .append(Strings.t("l10n.ratings.a09de1bb7", false)).append(Report.percent(m.checked, m.totalItems)).append(". ");
        if (m.finds == 0) {
            b.append(Strings.t("l10n.ratings.da90c263b", false));
        } else {
            b.append(Strings.t("l10n.ratings.4fa113533", false)).append(Ui.ar(m.finds)).append(Strings.t("l10n.ratings.c0f2b347a", false)).append(Ui.ar(m.crit))
                    .append(Strings.t("l10n.ratings.4a4bec501", false));
        }
        ArrayList<Report.RateRow> worst = new ArrayList<Report.RateRow>();
        for (Report.RateRow r : ratings) {
            if (r.inspected == 0) continue;
            if (worst.size() < 3) {
                worst.add(r);
            } else {
                int at = -1;
                for (int i = 0; i < worst.size(); i++) {
                    if (worst.get(i).compliance > r.compliance) {
                        at = i;
                        break;
                    }
                }
                if (at >= 0) worst.set(at, r);
            }
        }
        if (!worst.isEmpty() && m.finds > 0) {
            java.util.Collections.sort(worst, new java.util.Comparator<Report.RateRow>() {
                public int compare(Report.RateRow a, Report.RateRow b) {
                    return a.compliance == b.compliance ? 0 : (a.compliance < b.compliance ? -1 : 1);
                }
            });
            b.append(Strings.t("l10n.ratings.033c78292", false));
            for (int i = 0; i < worst.size(); i++) {
                Report.RateRow r = worst.get(i);
                if (i > 0) b.append(i == worst.size() - 1 ? Strings.t("l10n.ratings.6d4d0edbe", false) : Strings.t("l10n.ratings.8715d7bc5", false));
                b.append(r.name).append(Strings.t("l10n.ratings.0bb96c1af", false)).append(Report.percent(r.oks, r.inspected))
                        .append(Strings.t("l10n.ratings.9176182fe", false)).append(Report.percent(r.checked, r.items)).append(")");
            }
            b.append(".");
        }
        return b.toString();
    }

    private static String summaryEn(Report.Meta m, ArrayList<Report.RateRow> ratings, int areasTotal, int criticals) {
        StringBuilder b = new StringBuilder();
        int covered = ratings.size();
        if (m.inspected == 0) {
            b.append("No item was inspected in this session, so there is no compliance figure and no rating.");
            if (m.na > 0) b.append(" ").append(m.na).append(" items were marked not applicable with a written reason.");
            b.append(" ").append(covered).append(" of ").append(areasTotal).append(" areas were covered.");
            return b.toString();
        }
        b.append(covered).append(" of ").append(areasTotal).append(" areas were covered, and ")
                .append(m.inspected).append(" of ").append(m.totalItems).append(" items were inspected (")
                .append(Report.percent(m.inspected, m.totalItems, true)).append("). ");
        b.append("Compliance is ").append(Report.percent(m.oks, m.inspected, true))
                .append(" of what was inspected, with coverage at ")
                .append(Report.percent(m.checked, m.totalItems, true)).append(". ");
        if (m.finds == 0) {
            b.append("No findings were recorded in this session. ");
        } else {
            b.append(m.finds).append(" findings were recorded, ").append(m.crit).append(" of them critical. ");
        }
        ArrayList<Report.RateRow> worst = new ArrayList<Report.RateRow>();
        for (Report.RateRow r : ratings) {
            if (r.inspected == 0) continue;
            worst.add(r);
        }
        if (!worst.isEmpty() && m.finds > 0) {
            java.util.Collections.sort(worst, new java.util.Comparator<Report.RateRow>() {
                public int compare(Report.RateRow a, Report.RateRow b) {
                    return a.compliance == b.compliance ? 0 : (a.compliance < b.compliance ? -1 : 1);
                }
            });
            b.append("The weakest areas were ");
            for (int i = 0; i < worst.size() && i < 3; i++) {
                Report.RateRow r = worst.get(i);
                if (i > 0) b.append(i == Math.min(worst.size(), 3) - 1 ? " and " : ", ");
                b.append(r.name).append(" (compliance ").append(Report.percent(r.oks, r.inspected, true))
                        .append(" at ").append(Report.percent(r.checked, r.items, true)).append(" coverage)");
            }
            b.append(".");
        }
        return b.toString();
    }
}
