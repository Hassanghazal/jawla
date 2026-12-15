package com.hassan.jawla;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * The schema, and the one migration the app has had.
 *
 * Version 1 was the app before the Quality Log: per-area marks, findings, sessions, drafts, custom
 * items, a site profile. Version 2 adds the Quality Log (its issues and its categories) and a schema
 * number that is actually read on start.
 *
 * The migration is additive on purpose. Nothing in version 1 is rewritten, moved or dropped: it only
 * stamps the version and seeds the category list the first time. That is the whole reason it can be
 * proven safe on a restored copy of an old backup rather than argued about.
 */
public class Migrate {

    public static final int SCHEMA = 4;
    static final String K_SCHEMA = "schema";
    static final String K_FROM = "schema_from";
    static final String K_AT = "schema_at";

    /** What a run did, so the screen and the harness can both read it instead of guessing. */
    public static class Result {
        public int from, to;
        public boolean changed;
        public boolean seededCategories;
        /** Closed CAPA records that carried no met effectiveness check, reopened once here. */
        public int capasReopened;
        public String note = "";
    }

    /** The stored version. 0 means an install from before the number existed. */
    public static int schema(Context c) {
        return sp(c).getInt(K_SCHEMA, 0);
    }

    /** The version this build writes. */
    public static int current() {
        return SCHEMA;
    }

    static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences("jawla", Context.MODE_PRIVATE);
    }

    /**
     * Runs the migration when the stored version is behind. Safe to call on every start: a store
     * already at the current version is left alone, and a run that was interrupted mid-way is simply
     * finished by the next one, because every step is idempotent.
     */
    public static Result run(Context c) {
        Result r = new Result();
        r.from = schema(c);
        r.to = SCHEMA;
        if (r.from == SCHEMA) return r;

        // version 1 -> 2: the Quality Log arrives, and nothing that existed moves
        if (r.from < 2) {
            if (sp(c).getString(Issues.K_CATS, "").length() == 0) {
                Issues.saveCategories(c, Issues.categories(c));   // seeds his twelve
                r.seededCategories = true;
            }
        }
        // version 2 -> 3: the CAPA register arrives. A new record type needs no rewrite of the old
        // records: an empty register and an absent one read the same, and every older field is untouched.

        // version 3 -> 4: a closed CAPA always carries a met effectiveness check. A record closed by
        // an older build without one is reopened once, with the reason written into its own history.
        if (r.from < 4) {
            r.capasReopened = Capa.normaliseClosed(c);
        }

        SharedPreferences.Editor ed = sp(c).edit();
        ed.putInt(K_SCHEMA, SCHEMA);
        ed.putInt(K_FROM, r.from);
        ed.putLong(K_AT, System.currentTimeMillis());
        ed.apply();
        r.changed = true;
        r.note = "schema " + r.from + " -> " + SCHEMA
                + (r.seededCategories ? " · seeded the issue categories" : "")
                + (r.capasReopened > 0 ? " · reopened " + r.capasReopened + " CAPA closed without a met check" : "");
        return r;
    }

    /** Reads the schema out of a backup file, so a restore can migrate what it just brought in. */
    public static int schemaOf(JSONObject dump) {
        if (dump == null) return 0;
        int v = dump.optInt(K_SCHEMA, -1);
        if (v >= 0) return v;
        return dump.optInt("v", 0);
    }

    /** A short line for the backup screen: what version the file is, and what this build is. */
    public static String describe(JSONObject dump) {
        int in = schemaOf(dump);
        return Strings.t("l10n.migrate.da60bb4a0") + in + Strings.t("l10n.migrate.8c6d77f5f") + SCHEMA;
    }

    /** The categories a dump carries, so a restore does not leave the list empty. */
    static JSONArray categoriesOf(JSONObject dump) {
        return dump == null ? null : dump.optJSONArray("issueCategories");
    }
}
