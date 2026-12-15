package com.hassan.jawla;

import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;

/** Backup and restore. Text state only: marks, findings, notes, locks, day titles. Photos stay on the phone. */
public class Backup {

    public static File dir(Context c) {
        File d = new File(c.getFilesDir(), "backups");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static String stamp() {
        return new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date());
    }

    public static JSONObject snapshot(Context c) {
        return new State(c).dump();
    }

    public static int countEntries(JSONObject o) {
        int n = 0;
        JSONObject areas = o.optJSONObject("areas");
        if (areas == null) return 0;
        for (java.util.Iterator<String> it = areas.keys(); it.hasNext(); ) {
            JSONObject a = areas.optJSONObject(it.next());
            if (a != null) n += a.length();
        }
        return n;
    }

    /** The automatic local copy: auto.json plus one dated file per day, last 7 days kept. */
    /** What the last backup or restore did, so the screen can say it instead of a toast that vanished. */
    public static void setLastOp(Context c, String what) {
        c.getApplicationContext().getSharedPreferences("jawla", Context.MODE_PRIVATE)
                .edit().putString("last_op", what + "\u0001" + System.currentTimeMillis()).apply();
    }

    public static String lastOp(Context c) {
        String raw = c.getApplicationContext().getSharedPreferences("jawla", Context.MODE_PRIVATE)
                .getString("last_op", "");
        int cut = raw.indexOf('\u0001');
        if (cut < 0) return "";
        long at = 0;
        try {
            at = Long.parseLong(raw.substring(cut + 1));
        } catch (Throwable t) {
        }
        String what = raw.substring(0, cut);
        String[] OP_LABELS = {"l10n.backup.253bce433", "l10n.backup.d4ff950da", "l10n.backup.4077a4db0"};
        for (String op : OP_LABELS) if (what.equals(op) || what.equals(Strings.t(op, false)) || what.equals(Strings.t(op, true))) {
            what = Strings.t(op);
            break;
        }
        return what + " · " + Ui.when(at);
    }

    public static File writeAuto(Context c) {
        try {
            File d = dir(c);
            String json = snapshot(c).toString();
            File latest = new File(d, "auto.json");
            write(latest, json);
            File day = new File(d, "day-" + new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date()) + ".json");
            write(day, json);
            prune(d, 7);
            return latest;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void write(File f, String s) throws Exception {
        FileOutputStream fo = new FileOutputStream(f);
        fo.write(s.getBytes("UTF-8"));
        fo.close();
    }

    private static void prune(File d, int keepDays) {
        File[] fs = d.listFiles();
        if (fs == null) return;
        ArrayList<File> days = new ArrayList<File>();
        for (File f : fs) if (f.getName().startsWith("day-")) days.add(f);
        if (days.size() <= keepDays) return;
        Collections.sort(days, new Comparator<File>() {
            public int compare(File a, File b) { return a.getName().compareTo(b.getName()); }
        });
        for (int i = 0; i < days.size() - keepDays; i++) days.get(i).delete();
    }

    /** Local copies, newest first: auto.json then the dated ones. */
    public static ArrayList<File> locals(Context c) {
        ArrayList<File> out = new ArrayList<File>();
        File[] fs = dir(c).listFiles();
        if (fs == null) return out;
        ArrayList<File> rest = new ArrayList<File>();
        for (File f : fs) {
            if (!f.getName().endsWith(".json")) continue;
            if (f.getName().equals("auto.json")) out.add(f);
            else rest.add(f);
        }
        Collections.sort(rest, new Comparator<File>() {
            public int compare(File a, File b) { return b.getName().compareTo(a.getName()); }
        });
        out.addAll(rest);
        return out;
    }

    public static JSONObject read(File f) {
        try {
            java.io.FileInputStream in = new java.io.FileInputStream(f);
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
            in.close();
            return new JSONObject(new String(bos.toByteArray(), "UTF-8"));
        } catch (Throwable t) {
            return null;
        }
    }

    public static JSONObject readUri(Context c, Uri uri) {
        try {
            InputStream in = c.getContentResolver().openInputStream(uri);
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
            in.close();
            return new JSONObject(new String(bos.toByteArray(), "UTF-8"));
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Writes a shareable copy and opens the share sheet.
     * withPhotos writes one zip holding backup.json and the photos folder; without, the same JSON
     * on its own, which is small and quick but carries no pictures.
     */
    public static void share(Context c, boolean withPhotos) {
        JSONObject o = snapshot(c);
        String name = "jawla-backup-" + stamp() + (withPhotos ? ".zip" : ".json");
        Uri uri = null;
        int photos = 0;
        try {
            File d = new File(c.getFilesDir(), "exports");
            if (!d.exists()) d.mkdirs();
            File out = new File(d, name);
            if (withPhotos) {
                photos = writeZip(c, o, out);
            } else {
                write(out, o.toString());
            }
            uri = Photos.exportUri(name);
        } catch (Throwable t) {
            uri = null;
        }
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType(withPhotos ? "application/zip" : "application/json");
        i.putExtra(Intent.EXTRA_SUBJECT, name);
        i.putExtra(Intent.EXTRA_TEXT, withPhotos
                ? Strings.t("l10n.backup.9bcdda3f1") + Ui.number(countEntries(o)) + Strings.t("l10n.backup.cfabf4376") + Ui.number(photos) + Strings.t("l10n.backup.b0473ea79")
                : Strings.t("l10n.backup.808cdc632") + Ui.number(countEntries(o)) + Strings.t("l10n.backup.22ae08c22"));
        if (uri != null) {
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.setClipData(ClipData.newUri(c.getContentResolver(), name, uri));
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        setLastOp(c, withPhotos ? "l10n.backup.253bce433" : "l10n.backup.d4ff950da");
        c.startActivity(Intent.createChooser(i, Strings.t("l10n.backup.d71cbb49c")));
    }

    /** backup.json plus every photo, in one zip. Returns how many photos went in. */
    public static int writeZip(Context c, JSONObject o, File out) throws Exception {
        java.util.zip.ZipOutputStream z = new java.util.zip.ZipOutputStream(new java.io.FileOutputStream(out));
        int photos = 0;
        try {
            z.putNextEntry(new java.util.zip.ZipEntry("backup.json"));
            z.write(o.toString().getBytes("UTF-8"));
            z.closeEntry();
            File dir = new File(c.getFilesDir(), "photos");
            File[] fs = dir.listFiles();
            if (fs != null) {
                Arrays.sort(fs);
                for (File f : fs) {
                    if (f == null || !f.isFile() || f.length() == 0) continue;
                    z.putNextEntry(new java.util.zip.ZipEntry("photos/" + f.getName()));
                    copy(f, z);
                    z.closeEntry();
                    photos++;
                }
            }
            File audio = new File(c.getFilesDir(), "audio");
            File[] vs = audio.listFiles();
            if (vs != null) {
                Arrays.sort(vs);
                for (File f : vs) {
                    if (f == null || !f.isFile() || f.length() == 0) continue;
                    z.putNextEntry(new java.util.zip.ZipEntry("audio/" + f.getName()));
                    copy(f, z);
                    z.closeEntry();
                }
            }
        } finally {
            z.close();
        }
        return photos;
    }

    private static void copy(File f, java.io.OutputStream out) throws Exception {
        java.io.FileInputStream in = new java.io.FileInputStream(f);
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
        in.close();
    }

    /** The entry names inside a backup zip, so the screen and the harness can say what it carries. */
    public static ArrayList<String> zipEntries(File f) {
        ArrayList<String> out = new ArrayList<String>();
        try {
            java.util.zip.ZipInputStream z = new java.util.zip.ZipInputStream(new java.io.FileInputStream(f));
            java.util.zip.ZipEntry e;
            while ((e = z.getNextEntry()) != null) out.add(e.getName());
            z.close();
        } catch (Throwable t) {
        }
        return out;
    }

    /**
     * What a restore would do, worked out before anything on the phone changes.
     * Counts are read from the incoming file; the photo counts are checked against the files here.
     */
    public static class Preview {
        /** The schema the file was written with, and the one this build reads. */
        public int schemaIn, schemaNow;
        /** Records whose shape was checked, and the names of any that did not hold up. */
        public int issues, capas, mediaChecked;
        public String bad = "";
        public boolean valid;
        public String problem = "";
        public int areas, marks, findings, nas, drafts, sessions, custom, titles, follows;
        public int photosInFile, photosPresent, photosMissing;
    }

    public static Preview preview(Context c, JSONObject o) {
        return validate(c, o, null);
    }

    /**
     * The whole check a file has to pass before anything on this phone is replaced: it parses, it is
     * ours, its schema is not from a newer build, the structures the app reads are there and the right
     * shape, every issue and CAPA record holds together, and (for an archive) the photo and audio names
     * it points at are inside the file. media == null means a bare JSON file, which carries no media.
     */
    public static Preview validate(Context c, JSONObject o, Bundle media) {
        Preview p = new Preview();
        p.schemaNow = Migrate.current();
        if (o == null) {
            p.problem = Strings.t("l10n.backup.653587044");
            return p;
        }
        String app = o.optString("app", "jawla");
        if (!"jawla".equals(app)) {
            p.problem = Strings.t("l10n.backup.e2bb72352");
            return p;
        }
        p.schemaIn = Migrate.schemaOf(o);
        if (p.schemaIn > p.schemaNow) {
            p.problem = Strings.f("backup.newerSchema", String.valueOf(p.schemaIn), String.valueOf(p.schemaNow));
            return p;
        }
        JSONObject areas = o.optJSONObject("areas");
        JSONObject sessions = o.optJSONObject("sessions");
        boolean anyIssues = o.optJSONArray("issues") != null;
        boolean anyCapas = o.optJSONArray("capas") != null;
        if (areas == null && sessions == null && !anyIssues && !anyCapas) {
            p.problem = Strings.t("l10n.backup.10d7c1d6c");
            return p;
        }
        for (String key : new String[]{"areas", "sessions", "drafts", "custom", "titles", "follows", "extras", "overlay"}) {
            if (o.has(key) && !(o.opt(key) instanceof JSONObject)) {
                p.problem = Strings.f("backup.badStructure", key);
                return p;
            }
        }
        for (String key : new String[]{"issues", "capas", "issueCategories"}) {
            if (o.has(key) && !(o.opt(key) instanceof JSONArray)) {
                p.problem = Strings.f("backup.badStructure", key);
                return p;
            }
        }
        // the records: an id that is there and unique, a status the app knows, arrays where arrays go
        java.util.HashSet<String> ids = new java.util.HashSet<String>();
        JSONArray issues = o.optJSONArray("issues");
        if (issues != null) {
            p.issues = issues.length();
            for (int i = 0; i < issues.length(); i++) {
                JSONObject r = issues.optJSONObject(i);
                String bad = recordProblem(r, Issues.STATUS, ids);
                if (bad.length() > 0) {
                    p.problem = Strings.f("backup.badRecord", "issue #" + (i + 1) + " " + bad);
                    return p;
                }
            }
        }
        JSONArray capas = o.optJSONArray("capas");
        if (capas != null) {
            p.capas = capas.length();
            for (int i = 0; i < capas.length(); i++) {
                JSONObject r = capas.optJSONObject(i);
                String bad = recordProblem(r, Capa.STATUS, ids);
                if (bad.length() > 0) {
                    p.problem = Strings.f("backup.badRecord", "CAPA #" + (i + 1) + " " + bad);
                    return p;
                }
            }
        }
        if (areas != null) {
            p.areas = areas.length();
            java.util.HashSet<String> photos = new java.util.HashSet<String>();
            for (java.util.Iterator<String> it = areas.keys(); it.hasNext(); ) {
                JSONObject a = areas.optJSONObject(it.next());
                if (a == null) continue;
                for (java.util.Iterator<String> itemIds = a.keys(); itemIds.hasNext(); ) {
                    JSONObject e = a.optJSONObject(itemIds.next());
                    if (e == null) continue;
                    boolean ok = e.optBoolean("ok", false);
                    boolean na = e.optBoolean("na", false);
                    String sev = e.optString("sev", "");
                    if (ok || na || sev.length() > 0) p.marks++;
                    if (sev.length() > 0) p.findings++;
                    if (na) p.nas++;
                    String ph = e.optString("photo", "");
                    if (ph.length() > 0) photos.add(ph);
                }
            }
            p.photosInFile = photos.size();
            File dir = new File(c.getFilesDir(), "photos");
            for (String name : photos) {
                if (new File(dir, name).exists()) p.photosPresent++;
                else p.photosMissing++;
            }
            if (media != null && media.archive) {
                int missing = 0;
                for (String name : photos) {
                    p.mediaChecked++;
                    if (!media.photos.containsKey(name)) missing++;
                }
                for (String name : audioNames(areas)) {
                    p.mediaChecked++;
                    if (!media.audio.containsKey(name)) missing++;
                }
                if (missing > 0) {
                    p.problem = Strings.f("backup.missingMedia", Ui.number(missing));
                    return p;
                }
            }
        }
        JSONObject drafts = o.optJSONObject("drafts");
        if (drafts != null) p.drafts = drafts.length();
        if (sessions != null) p.sessions = sessions.length();
        JSONObject custom = o.optJSONObject("custom");
        if (custom != null) p.custom = custom.length();
        JSONObject titles = o.optJSONObject("titles");
        if (titles != null) p.titles = titles.length();
        JSONObject follows = o.optJSONObject("follows");
        if (follows != null) {
            for (java.util.Iterator<String> it = follows.keys(); it.hasNext(); ) {
                org.json.JSONArray a = follows.optJSONArray(it.next());
                if (a != null) p.follows += a.length();
            }
        }
        // a file that carries only Quality Log or CAPA records is not empty: it used to be refused
        if (p.marks == 0 && p.sessions == 0 && p.custom == 0 && p.drafts == 0 && p.issues == 0 && p.capas == 0) {
            p.problem = Strings.t("l10n.backup.c86d558c3");
            return p;
        }
        p.valid = true;
        return p;
    }

    /** "" when the record holds together, or the part that does not. */
    static String recordProblem(JSONObject r, String[] statuses, java.util.HashSet<String> ids) {
        if (r == null) return "is not an object";
        String id = r.optString("id", "");
        if (id.trim().length() == 0) return "has no id";
        if (!ids.add(id)) return "repeats the id " + id;
        String status = r.optString("status", "");
        if (status.length() == 0) return "has no status";
        boolean known = "archived".equals(status) || "deleted".equals(status);
        for (String k : statuses) if (k.equals(status)) known = true;
        if (!known) return "has an unknown status: " + status;
        if (r.has("log") && !(r.opt("log") instanceof JSONArray)) return "has a broken history";
        if (r.has("audit") && !(r.opt("audit") instanceof JSONArray)) return "has a broken field history";
        return "";
    }

    /** Every voice-note name the file points at, so an archive can be checked for them. */
    static java.util.HashSet<String> audioNames(JSONObject areas) {
        java.util.HashSet<String> out = new java.util.HashSet<String>();
        if (areas == null) return out;
        for (java.util.Iterator<String> it = areas.keys(); it.hasNext(); ) {
            JSONObject a = areas.optJSONObject(it.next());
            if (a == null) continue;
            for (java.util.Iterator<String> ids = a.keys(); ids.hasNext(); ) {
                JSONObject e = a.optJSONObject(ids.next());
                if (e == null) continue;
                String name = e.optString("audio", "");
                if (name.length() > 0) out.add(name);
            }
        }
        return out;
    }

    /**
     * The preview as the restore dialog words it: what the file carries and what a restore does.
     * Written once here so the screen and the harness cannot say different things about one file.
     */
    public static String previewText(Preview p) {
        StringBuilder m = new StringBuilder();
        m.append(Strings.t("l10n.backup.6b5abad53"));
        m.append("• ").append(Ui.number(p.marks)).append(Strings.t("l10n.backup.e02915704"));
        m.append("• ").append(Ui.number(p.findings)).append(" finding\n");
        m.append("• ").append(Ui.number(p.nas)).append(Strings.t("l10n.backup.5f286ff99"));
        m.append("• ").append(Ui.number(p.sessions)).append(Strings.t("l10n.backup.3a2967df8"));
        if (p.drafts > 0) m.append("• ").append(Ui.number(p.drafts)).append(Strings.t("l10n.backup.ef75f3fcf"));
        if (p.custom > 0) m.append("• ").append(Ui.number(p.custom)).append(Strings.t("l10n.backup.deff7bdae"));
        if (p.titles > 0) m.append("• ").append(Ui.number(p.titles)).append(Strings.t("l10n.backup.6dc5458cd"));
        if (p.issues > 0) m.append("• ").append(Ui.number(p.issues)).append(Strings.t("backup.issuesInFile"));
        if (p.capas > 0) m.append("• ").append(Ui.number(p.capas)).append(Strings.t("backup.capasInFile"));
        if (p.photosInFile > 0) {
            m.append("• ").append(Ui.number(p.photosInFile)).append(Strings.t("l10n.backup.e9f556f37"))
                    .append(Ui.number(p.photosPresent)).append(Strings.t("l10n.backup.61c264dd2"))
                    .append(p.photosMissing > 0 ? Strings.t("l10n.backup.5825a0124") + Ui.number(p.photosMissing) + Strings.t("l10n.backup.71c12130b") : "")
                    .append('\n');
        }
        m.append(Strings.t("l10n.backup.3acee5b4a")
                + Strings.t("l10n.backup.6ad4e58b9"));
        return m.toString();
    }

    /** A picked file, opened: the backup JSON and any photos that came with it, still in memory. */
    public static class Bundle {
        public JSONObject json;
        public java.util.LinkedHashMap<String, byte[]> photos = new java.util.LinkedHashMap<String, byte[]>();
        /** Voice notes travel in the same file, under their own folder, so a restore keeps the audio. */
        public java.util.LinkedHashMap<String, byte[]> audio = new java.util.LinkedHashMap<String, byte[]>();
        public String problem = "";
        /** True when this came out of a zip, so a media name it points at has to be inside it. */
        public boolean archive;
    }

    /**
     * Validates the incoming file completely, keeps an automatic copy of what is on the phone now,
     * then swaps. Nothing is touched when the file is not a whole backup.
     * Returns "" on success, or the reason it refused.
     */
    public static String restore(Context c, Bundle b) {
        if (b == null) return Strings.t("l10n.backup.653587044");
        Preview p = validate(c, b.json, b);
        if (!p.valid) return p.problem;
        JSONObject current = snapshot(c);
        // the safety copy comes first: without it there is no way back, so there is no restore
        File safety = writePreRestore(c, current);
        if (safety == null) return Strings.t("backup.noSafety");

        File stage = new File(c.getFilesDir(), ".restore-" + System.currentTimeMillis());
        File stagedPhotos = new File(stage, "photos"), stagedAudio = new File(stage, "audio");
        File swapped = new File(stage, "replaced");
        try {
            if (!stagedPhotos.exists() && !stagedPhotos.mkdirs()) return Strings.t("backup.stageFailed");
            if (!stagedAudio.exists() && !stagedAudio.mkdirs()) return Strings.t("backup.stageFailed");
            for (java.util.Map.Entry<String, byte[]> e : b.photos.entrySet()) write(new File(stagedPhotos, e.getKey()), e.getValue());
            for (java.util.Map.Entry<String, byte[]> e : b.audio.entrySet()) write(new File(stagedAudio, e.getKey()), e.getValue());
        } catch (Throwable t) {
            deleteTree(stage);
            return Strings.t("backup.stageFailed");
        }

        // files next: an existing file with the same name is moved aside, never overwritten blindly
        boolean filesSwapped = false;
        try {
            if (!swapped.exists() && !swapped.mkdirs()) return Strings.t("backup.stageFailed");
            moveInto(stagedPhotos, new File(c.getFilesDir(), "photos"), new File(swapped, "photos"));
            moveInto(stagedAudio, new File(c.getFilesDir(), "audio"), new File(swapped, "audio"));
            filesSwapped = true;
        } catch (Throwable t) {
            restoreSwapped(swapped, c);
            deleteTree(stage);
            return Strings.t("l10n.backup.1d647a323");
        }

        // then the one preferences commit that replaces the records
        try {
            new State(c).restore(b.json);
            Migrate.run(c);
        } catch (Throwable t) {
            new State(c).restore(current);
            try {
                Migrate.run(c);
            } catch (Throwable ignored) {
            }
            if (filesSwapped) restoreSwapped(swapped, c);
            deleteTree(stage);
            return Strings.t("backup.rolledBack");
        }
        deleteTree(stage);
        setLastOp(c, "l10n.backup.4077a4db0");
        return "";
    }

    /** Moves the staged files in, keeping whatever was already there under the same name. */
    private static void moveInto(File from, File to, File keep) throws Exception {
        if (!from.isDirectory()) return;
        if (!to.exists() && !to.mkdirs()) throw new Exception("no dir");
        File[] fs = from.listFiles();
        if (fs == null) return;
        for (File f : fs) {
            if (f == null || !f.isFile()) continue;
            File target = new File(to, f.getName());
            if (target.exists()) {
                if (!keep.exists() && !keep.mkdirs()) throw new Exception("no keep");
                File copy = new File(keep, f.getName());
                copyBytes(target, copy);
            }
            copyBytes(f, target);
        }
    }

    /** Puts back the files the restore moved aside, so a failure leaves the phone as it was. */
    private static void restoreSwapped(File swapped, Context c) {
        File photos = new File(swapped, "photos"), audio = new File(swapped, "audio");
        try {
            if (photos.isDirectory()) {
                File[] fs = photos.listFiles();
                if (fs != null) for (File f : fs) if (f != null && f.isFile())
                    copyBytes(f, new File(new File(c.getFilesDir(), "photos"), f.getName()));
            }
            if (audio.isDirectory()) {
                File[] fs = audio.listFiles();
                if (fs != null) for (File f : fs) if (f != null && f.isFile())
                    copyBytes(f, new File(new File(c.getFilesDir(), "audio"), f.getName()));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void copyBytes(File from, File to) throws Exception {
        java.io.FileInputStream in = new java.io.FileInputStream(from);
        try {
            java.io.FileOutputStream out = new java.io.FileOutputStream(to);
            try {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
                out.flush();
            } finally {
                out.close();
            }
        } finally {
            in.close();
        }
    }

    private static void deleteTree(File f) {
        if (f == null || !f.exists()) return;
        File[] fs = f.listFiles();
        if (fs != null) for (File one : fs) deleteTree(one);
        f.delete();
    }

    /** The automatic copy taken just before a restore, so a wrong file can be undone. */
    public static File writePreRestore(Context c, JSONObject current) {
        try {
            File d = dir(c);
            File f = new File(d, "pre-restore-" + stamp() + ".json");
            write(f, current.toString());
            return f;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Reads a picked file: a JSON backup, or a zip holding backup.json and photos/. */
    public static Bundle readBundle(Context c, Uri uri) {
        Bundle b = new Bundle();
        try {
            InputStream in = c.getContentResolver().openInputStream(uri);
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
            in.close();
            byte[] all = bos.toByteArray();
            if (all.length > 3 && all[0] == 'P' && all[1] == 'K') {
                b.archive = true;
                java.util.zip.ZipInputStream z = new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(all));
                java.util.zip.ZipEntry e;
                while ((e = z.getNextEntry()) != null) {
                    String name = e.getName();
                    java.io.ByteArrayOutputStream one = new java.io.ByteArrayOutputStream();
                    int r;
                    while ((r = z.read(buf)) != -1) one.write(buf, 0, r);
                    byte[] data = one.toByteArray();
                    if (name.equals("backup.json")) {
                        b.json = new JSONObject(new String(data, "UTF-8"));
                    } else if (name.startsWith("photos/") && data.length > 0) {
                        String base = name.substring("photos/".length());
                        if (base.length() > 0 && base.indexOf('/') < 0) b.photos.put(base, data);
                    } else if (name.startsWith("audio/") && data.length > 0) {
                        String base = name.substring("audio/".length());
                        if (base.length() > 0 && base.indexOf('/') < 0) b.audio.put(base, data);
                    }
                    z.closeEntry();
                }
                z.close();
                if (b.json == null) b.problem = Strings.t("l10n.backup.80467911c");
            } else {
                b.json = new JSONObject(new String(all, "UTF-8"));
            }
        } catch (Throwable t) {
            b.problem = Strings.t("l10n.backup.653587044");
        }
        return b;
    }

    /** A picked backup is either the JSON or the zip; both come back as the same object. */
    public static JSONObject readUriObject(Context c, Uri uri, boolean[] hadPhotos) {
        try {
            InputStream in = c.getContentResolver().openInputStream(uri);
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
            in.close();
            byte[] all = bos.toByteArray();
            if (all.length > 3 && all[0] == 'P' && all[1] == 'K') {
                return readZip(c, all, hadPhotos);
            }
            return new JSONObject(new String(all, "UTF-8"));
        } catch (Throwable t) {
            return null;
        }
    }

    /** Pulls backup.json out of the zip and puts its photos back where the app expects them. */
    private static JSONObject readZip(Context c, byte[] all, boolean[] hadPhotos) {
        try {
            java.util.zip.ZipInputStream z = new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(all));
            java.util.zip.ZipEntry e;
            JSONObject json = null;
            File photos = new File(c.getFilesDir(), "photos");
            if (!photos.exists()) photos.mkdirs();
            int n = 0;
            while ((e = z.getNextEntry()) != null) {
                String name = e.getName();
                java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int r;
                while ((r = z.read(buf)) != -1) bos.write(buf, 0, r);
                byte[] data = bos.toByteArray();
                if (name.equals("backup.json")) {
                    json = new JSONObject(new String(data, "UTF-8"));
                } else if (name.startsWith("photos/") && data.length > 0) {
                    String base = name.substring("photos/".length());
                    if (base.indexOf('/') >= 0 || base.length() == 0) continue;
                    write(new File(photos, base), data);
                    n++;
                } else if (name.startsWith("audio/") && data.length > 0) {
                    String base = name.substring("audio/".length());
                    if (base.indexOf('/') >= 0 || base.length() == 0) continue;
                    File audioDir = new File(c.getFilesDir(), "audio");
                    if (!audioDir.exists()) audioDir.mkdirs();
                    write(new File(audioDir, base), data);
                }
                z.closeEntry();
            }
            z.close();
            if (hadPhotos != null) hadPhotos[0] = n > 0;
            return json;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void write(File f, byte[] data) throws Exception {
        FileOutputStream fo = new FileOutputStream(f);
        fo.write(data);
        fo.close();
    }

    public static String describe(File f) {
        JSONObject o = read(f);
        if (o == null) return Strings.t("l10n.backup.d587b7ebd");
        String when = new SimpleDateFormat("d MMM · HH:mm", new Locale("ar", "EG"))
                .format(new Date(f.lastModified()));
        return when + " · " + Ui.number(countEntries(o)) + Strings.t("l10n.backup.2cb3fff87");
    }
}
