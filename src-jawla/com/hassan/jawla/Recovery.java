package com.hassan.jawla;

import android.content.Context;

import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;

/**
 * What on this phone cannot be read, and what can.
 *
 * Nothing here deletes or repairs: the screen shows what is damaged, what is intact, and the
 * automatic backups it can restore from. A broken area file or a truncated backup must never take
 * the app down and must never disappear quietly, so every reader in the app goes through the same
 * "did it parse" question this class asks.
 */
public class Recovery {

    public static class Damage {
        /** "area", "backup" or "session". */
        public String kind = "", name = "", detail = "";
    }

    public static class Report {
        public ArrayList<Damage> damaged = new ArrayList<Damage>();
        /** The automatic copies that do parse, newest first, as restore points. */
        public ArrayList<File> backups = new ArrayList<File>();
        public int areasOk, sessionsOk;

        public boolean any() {
            return !damaged.isEmpty();
        }
    }

    public static Report scan(Context c) {
        Report r = new Report();
        try {
            for (Content.Area a : Content.areas(c)) {
                if (a.error != null) {
                    Damage d = new Damage();
                    d.kind = "area";
                    d.name = a.code == null || a.code.length() == 0 ? a.file : a.code;
                    d.detail = a.error;
                    r.damaged.add(d);
                } else {
                    r.areasOk++;
                }
            }
        } catch (Throwable t) {
            Damage d = new Damage();
            d.kind = "area";
            d.name = "areas";
            d.detail = Strings.t("l10n.recovery.28c1814d8");
            r.damaged.add(d);
        }
        try {
            for (File f : Backup.locals(c)) {
                JSONObject o = Backup.read(f);
                if (o == null || o.optJSONObject("areas") == null) {
                    Damage d = new Damage();
                    d.kind = "backup";
                    d.name = f.getName();
                    d.detail = o == null ? Strings.t("l10n.recovery.653587044") : Strings.t("l10n.recovery.f22f2a03d");
                    r.damaged.add(d);
                } else {
                    r.backups.add(f);
                }
            }
        } catch (Throwable t) {
            Damage d = new Damage();
            d.kind = "backup";
            d.name = "backups";
            d.detail = Strings.t("l10n.recovery.7962174d2");
            r.damaged.add(d);
        }
        try {
            for (Sessions.Info i : Sessions.list(c)) {
                if (Sessions.get(c, i.id) == null) {
                    Damage d = new Damage();
                    d.kind = "session";
                    d.name = i.name == null || i.name.length() == 0 ? i.id : i.name;
                    d.detail = Strings.t("l10n.recovery.63bfa9af2");
                    r.damaged.add(d);
                } else {
                    r.sessionsOk++;
                }
            }
        } catch (Throwable t) {
            Damage d = new Damage();
            d.kind = "session";
            d.name = "sessions";
            d.detail = Strings.t("l10n.recovery.235eba68c");
            r.damaged.add(d);
        }
        return r;
    }

    /** What kind of thing it is, in words the screen can print. */
    public static String kindAr(String kind) {
        if ("area".equals(kind)) return Strings.t("l10n.recovery.dcda0468e");
        if ("backup".equals(kind)) return Strings.t("l10n.recovery.94837638a");
        if ("session".equals(kind)) return Strings.t("l10n.recovery.1be0f226d");
        return Strings.t("l10n.recovery.ae56c3a54");
    }
}
