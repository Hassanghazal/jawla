package com.hassan.jawla;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Field-level history for a record: what changed, from what to what, when, and by whom where a name
 * exists. One entry per field that actually changed, so a save that touched nothing writes nothing.
 *
 * The array is bounded: past MAX entries the oldest are dropped and the record keeps a count of what
 * was dropped, so the file cannot grow without limit and the truncation is visible on the screen
 * rather than silent.
 */
public final class Audit {

    public static final int MAX = 200;

    /** Values are cut to this length in the entry: a field can be long, a history line cannot. */
    static final int VALUE_MAX = 160;

    private Audit() { }

    public static void diff(Issues.Issue now, Issues.Issue before, String by) {
        if (now == null || before == null) return;
        append(now.audit, issueFields(now), issueFields(before), by);
        now.auditDropped = trim(now.audit, now.auditDropped);
    }

    public static void diff(Capa.Rec now, Capa.Rec before, String by) {
        if (now == null || before == null) return;
        append(now.audit, capaFields(now), capaFields(before), by);
        now.auditDropped = trim(now.audit, now.auditDropped);
    }

    /** The label for a field key, so the screen never prints a raw key. */
    public static String label(String field) {
        if (field == null) return "";
        switch (field) {
            case "title": return Strings.t("l10n.issueactivity.baffa49c7");
            case "area": return Strings.t("l10n.issueactivity.89b68742c");
            case "category": return Strings.t("l10n.issueactivity.59de6a8f1");
            case "severity": return Strings.t("l10n.issueactivity.43db29b39");
            case "desc": return Strings.t("l10n.issueactivity.a9965b94a");
            case "correction": return Strings.t("l10n.issueactivity.e6a7cd1ea");
            case "owner": return Strings.t("l10n.issueactivity.e4641409a");
            case "due": return Strings.t("l10n.issueactivity.05f003132");
            case "line": return Strings.t("l10n.issueactivity.bbe1ca8b1");
            case "equipment": return Strings.t("l10n.issueactivity.da020d509");
            case "product": return Strings.t("l10n.issueactivity.e91b56f11");
            case "batch": return Strings.t("l10n.issueactivity.540309812");
            case "containment": return Strings.t("l10n.issueactivity.ed6e312bb");
            case "impact": return Strings.t("l10n.issueactivity.b66e84d04");
            case "reportedBy": return Strings.t("l10n.issueactivity.f4d57ddbc");
            case "inspection": return Strings.t("l10n.issueactivity.5a790af17");
            case "capa": return Strings.t("l10n.issueactivity.5a4baa3f5");
            case "corrective": return Strings.t("record.corrective");
            case "notes": return Strings.t("record.notes");
            case "problem": return Strings.t("l10n.capaeditactivity.2a252ae14");
            case "riskSeverity": return Strings.t("audit.riskSeverity");
            case "riskLikelihood": return Strings.t("audit.riskLikelihood");
            case "riskNote": return Strings.t("audit.riskNote");
            case "investigation": return Strings.t("l10n.capaeditactivity.adee3df68");
            case "investigationDone": return Strings.t("audit.investigationDone");
            case "rootCause": return Strings.t("audit.rootCause");
            case "responsible": return Strings.t("l10n.capaeditactivity.53da28bba");
            case "evidence": return Strings.t("l10n.capaeditactivity.ed630af50");
            case "verification": return Strings.t("l10n.capaeditactivity.db94cf89d");
            case "effCriteria": return Strings.t("l10n.capaeditactivity.18acf2799");
            case "effResult": return Strings.t("audit.effResult");
            case "effDate": return Strings.t("audit.effDate");
            case "reviewedBy": return Strings.t("l10n.capaeditactivity.ebd284541");
            case "closureNotes": return Strings.t("l10n.capaeditactivity.ffbe4ad2e");
            case "actionsCorrective": return Strings.t("audit.actionsCorrective");
            case "actionsPreventive": return Strings.t("audit.actionsPreventive");
            case "whys": return Strings.t("audit.whys");
            case "fishbone": return Strings.t("audit.fishbone");
            case "source": return Strings.t("audit.source");
            case "status": return Strings.t("audit.status");
            default: return field;
        }
    }

    /** One rendered line for the history list: the field, the change, the time and who made it. */
    public static String line(JSONObject e) {
        if (e == null) return "";
        String field = label(e.optString("field", ""));
        String from = e.optString("from", "");
        String to = e.optString("to", "");
        String by = e.optString("by", "");
        StringBuilder sb = new StringBuilder(field);
        if (from.length() > 0 || to.length() > 0) {
            sb.append(": ").append(from.length() == 0 ? Strings.t("audit.empty") : from)
                    .append(" → ").append(to.length() == 0 ? Strings.t("audit.empty") : to);
        }
        if (by.length() > 0) sb.append(" · ").append(Strings.f("audit.by", by));
        return sb.toString();
    }

    private static void append(JSONArray audit, LinkedHashMap<String, String> now,
                               LinkedHashMap<String, String> before, String by) {
        long at = System.currentTimeMillis();
        for (Map.Entry<String, String> e : now.entrySet()) {
            String was = before.get(e.getKey());
            String is = e.getValue();
            if (was == null) was = "";
            if (is == null) is = "";
            if (was.equals(is)) continue;
            try {
                JSONObject row = new JSONObject();
                row.put("at", at);
                row.put("field", e.getKey());
                row.put("from", cut(was));
                row.put("to", cut(is));
                if (by != null && by.length() > 0) row.put("by", by);
                audit.put(row);
            } catch (Throwable t) {
            }
        }
    }

    private static int trim(JSONArray audit, int dropped) {
        while (audit.length() > MAX) {
            audit.remove(0);
            dropped++;
        }
        return dropped;
    }

    private static String cut(String v) {
        if (v == null) return "";
        v = v.replace('\n', ' ').trim();
        return v.length() <= VALUE_MAX ? v : v.substring(0, VALUE_MAX) + "…";
    }

    private static LinkedHashMap<String, String> issueFields(Issues.Issue i) {
        LinkedHashMap<String, String> f = new LinkedHashMap<String, String>();
        f.put("title", nz(i.title));
        f.put("area", nz(i.areaCode) + (nz(i.areaName).isEmpty() ? "" : " · " + nz(i.areaName)));
        f.put("category", nz(i.category));
        f.put("severity", nz(i.sev));
        f.put("desc", nz(i.desc));
        f.put("correction", nz(i.correction));
        f.put("owner", nz(i.owner));
        f.put("due", nz(i.due));
        f.put("line", nz(i.line));
        f.put("equipment", nz(i.equipment));
        f.put("product", nz(i.product));
        f.put("batch", nz(i.batch));
        f.put("containment", nz(i.containment));
        f.put("corrective", nz(i.corrective));
        f.put("impact", nz(i.impact));
        f.put("reportedBy", nz(i.reportedBy));
        f.put("inspection", nz(i.inspection));
        f.put("capa", nz(i.capa));
        f.put("notes", nz(i.notes));
        return f;
    }

    private static LinkedHashMap<String, String> capaFields(Capa.Rec r) {
        LinkedHashMap<String, String> f = new LinkedHashMap<String, String>();
        f.put("problem", nz(r.problem));
        f.put("riskSeverity", String.valueOf(r.riskSev));
        f.put("riskLikelihood", String.valueOf(r.riskLik));
        f.put("riskNote", nz(r.riskNote));
        f.put("containment", nz(r.containment));
        f.put("correction", nz(r.correction));
        f.put("investigation", nz(r.investigation));
        f.put("investigationDone", r.investigationDone ? "1" : "0");
        f.put("rootCause", nz(r.rootCause));
        f.put("responsible", nz(r.responsible));
        f.put("due", nz(r.due));
        f.put("evidence", nz(r.evidence));
        f.put("verification", nz(r.verification));
        f.put("effCriteria", nz(r.effCriteria));
        f.put("effResult", nz(r.effResult));
        f.put("effDate", nz(r.effDate));
        f.put("reviewedBy", nz(r.reviewedBy));
        f.put("closureNotes", nz(r.closureNotes));
        f.put("actionsCorrective", actions(r.corrective));
        f.put("actionsPreventive", actions(r.preventive));
        f.put("whys", whys(r));
        f.put("fishbone", fishbone(r));
        f.put("source", nz(r.srcType) + (nz(r.srcId).isEmpty() ? "" : " · " + nz(r.srcId)));
        return f;
    }

    private static String actions(java.util.ArrayList<Capa.Action> list) {
        StringBuilder sb = new StringBuilder();
        for (Capa.Action a : list) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append(nz(a.text)).append(" · ").append(nz(a.owner)).append(" · ").append(nz(a.due));
        }
        return sb.toString();
    }

    private static String whys(Capa.Rec r) {
        StringBuilder sb = new StringBuilder();
        for (Capa.Why w : r.whys) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append(nz(w.q)).append(" → ").append(nz(w.a));
        }
        return sb.toString();
    }

    private static String fishbone(Capa.Rec r) {
        StringBuilder sb = new StringBuilder();
        for (String[] row : r.fishbone) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append(row[0]).append(": ").append(row[1]);
        }
        return sb.toString();
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
