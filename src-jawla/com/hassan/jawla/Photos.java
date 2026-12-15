package com.hassan.jawla;

import android.content.ContentProvider;
import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.util.ArrayList;

/** Serves photos from files/photos so the camera app can write them without any permission. */
public class Photos extends ContentProvider {

    public static final String AUTH = "com.hassan.jawla.photos";

    public static Uri uriFor(String name) {
        return Uri.parse("content://" + AUTH + "/p/" + name);
    }

    public static Uri exportUri(String name) {
        return Uri.parse("content://" + AUTH + "/x/" + name);
    }

    /**
     * Rewrites a captured photo at a sane size: the long edge capped, JPEG at the given quality.
     * Returns {before, after} in bytes, or null when the file could not be read or written.
     */
    public static long[] compress(File f, int maxDim, int quality) {
        try {
            if (f == null || !f.exists() || f.length() == 0) return null;
            BitmapFactory.Options probe = new BitmapFactory.Options();
            probe.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(f.getAbsolutePath(), probe);
            if (probe.outWidth <= 0 || probe.outHeight <= 0) return null;
            int sample = 1;
            while (probe.outWidth / (sample * 2) >= maxDim || probe.outHeight / (sample * 2) >= maxDim) {
                sample *= 2;
                if (sample > 16) break;
            }
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = sample;
            Bitmap bm = BitmapFactory.decodeFile(f.getAbsolutePath(), o);
            if (bm == null) return null;
            int w = bm.getWidth(), h = bm.getHeight();
            float k = Math.min(1f, Math.min((float) maxDim / w, (float) maxDim / h));
            Bitmap scaled = k < 1f
                    ? Bitmap.createScaledBitmap(bm, Math.max(1, (int) (w * k)), Math.max(1, (int) (h * k)), true)
                    : bm;
            File tmp = new File(f.getParentFile(), f.getName() + ".tmp");
            FileOutputStream fo = new FileOutputStream(tmp);
            scaled.compress(Bitmap.CompressFormat.JPEG, Math.max(40, Math.min(95, quality)), fo);
            fo.close();
            if (scaled != bm) scaled.recycle();
            bm.recycle();
            long before = f.length();
            long after = tmp.length();
            if (after > 0 && after < before) {
                f.delete();
                if (!tmp.renameTo(f)) {
                    tmp.delete();
                    return new long[]{before, before};
                }
                return new long[]{before, after};
            }
            tmp.delete();
            return new long[]{before, before};
        } catch (Throwable t) {
            return null;
        }
    }

    /** {count, bytes} for every photo file on the phone. */
    public static long[] usage(Context c) {
        File d = new File(c.getFilesDir(), "photos");
        File[] fs = d.listFiles();
        long n = 0, bytes = 0;
        if (fs != null) {
            for (File f : fs) {
                if (f == null || !f.isFile()) continue;
                n++;
                bytes += f.length();
            }
        }
        return new long[]{n, bytes};
    }

    /**
     * Every photo name the app still refers to: a mark or finding in the live session, or any closed
     * session. Anything else is an orphan.
     */
    public static java.util.HashSet<String> referenced(Context c, State s, ArrayList<Content.Area> areas) {
        java.util.HashSet<String> out = new java.util.HashSet<String>();
        for (Content.Area a : areas) {
            if (a.error != null) continue;
            for (Content.Item it : a.items) {
                String p = s.photo(a.code, it.id);
                if (p.length() > 0) out.add(p);
            }
        }
        for (Issues.Issue i : Issues.all(c)) if(i.photo!=null&&!i.photo.isEmpty()) out.add(i.photo);
        for (Capa.Rec r : Capa.all(c)) {
            if (r.photo != null && r.photo.length() > 0) out.add(r.photo);
        }
        for (Sessions.Snapshot sn : Sessions.snapshots(c)) {
            org.json.JSONObject all = sn.json == null ? null : sn.json.optJSONObject("areas");
            if (all == null) continue;
            for (java.util.Iterator<String> it = all.keys(); it.hasNext(); ) {
                org.json.JSONObject a = all.optJSONObject(it.next());
                if (a == null) continue;
                for (java.util.Iterator<String> ids = a.keys(); ids.hasNext(); ) {
                    org.json.JSONObject e = a.optJSONObject(ids.next());
                    if (e == null) continue;
                    String p = e.optString("photo", "");
                    if (p.length() > 0) out.add(p);
                }
            }
        }
        return out;
    }

    /** Remove only photos from purged records for which no live or archived record remains. */
    static void removeTrashPhotos(Context c,java.util.Set<String> candidates) {
        if(candidates.isEmpty()) return;
        State state=new State(c);
        java.util.Set<String> live=referenced(c,state,Content.areas(c));
        org.json.JSONObject areas=state.dump().optJSONObject("areas");
        if(areas!=null) for(java.util.Iterator<String> it=areas.keys();it.hasNext();) {
            org.json.JSONObject a=areas.optJSONObject(it.next());if(a==null)continue;
            for(java.util.Iterator<String> j=a.keys();j.hasNext();) {
                org.json.JSONObject e=a.optJSONObject(j.next());if(e!=null)live.add(e.optString("photo",""));
            }
        }
        for(String n:candidates) {
            if(live.contains(n) || !n.matches("[A-Za-z0-9_.-]+") || ".".equals(n)||"..".equals(n))continue;
            try {
                File f=state.photoFile(n);
                if(f.isFile()&&f.getCanonicalFile().equals(f.getAbsoluteFile())) f.delete();
            } catch(java.io.IOException ignored) { }
        }
    }

    /**
     * What a cleanup would remove, worked out before anything is deleted: {orphans, bytes, kept}.
     * A photo any mark, finding or closed session points at is counted as kept and never touched.
     */
    public static long[] orphans(Context c, State s, ArrayList<Content.Area> areas) {
        java.util.HashSet<String> keep = referenced(c, s, areas);
        File d = new File(c.getFilesDir(), "photos");
        File[] fs = d.listFiles();
        long n = 0, bytes = 0, kept = 0;
        if (fs == null) return new long[]{0, 0, keep.size()};
        for (File f : fs) {
            if (f == null || !f.isFile()) continue;
            if (keep.contains(f.getName())) {
                kept++;
                continue;
            }
            n++;
            bytes += f.length();
        }
        return new long[]{n, bytes, kept};
    }

    /**
     * Deletes only the photos nothing refers to. A photo attached to any mark, finding or closed
     * session is never touched. Returns {deleted, bytesFreed, kept}.
     */
    public static long[] cleanup(Context c, State s, ArrayList<Content.Area> areas) {
        java.util.HashSet<String> keep = referenced(c, s, areas);
        File d = new File(c.getFilesDir(), "photos");
        File[] fs = d.listFiles();
        long deleted = 0, bytes = 0, kept = 0;
        if (fs == null) return new long[]{0, 0, keep.size()};
        for (File f : fs) {
            if (f == null || !f.isFile()) continue;
            if (keep.contains(f.getName())) {
                kept++;
                continue;
            }
            long len = f.length();
            if (f.delete()) {
                deleted++;
                bytes += len;
            }
        }
        return new long[]{deleted, bytes, kept};
    }

    private File file(Uri uri) {
        java.util.List<String> seg = uri.getPathSegments();
        String dir = seg.size() > 1 && "x".equals(seg.get(0)) ? "exports" : "photos";
        return new File(new File(getContext().getFilesDir(), dir), uri.getLastPathSegment());
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File f = file(uri);
        File d = f.getParentFile();
        if (d != null && !d.exists()) d.mkdirs();
        return ParcelFileDescriptor.open(f,
                ParcelFileDescriptor.MODE_READ_WRITE | ParcelFileDescriptor.MODE_CREATE);
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String sel, String[] args, String sort) {
        File f = file(uri);
        String[] cols = {OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        MatrixCursor c = new MatrixCursor(cols, 1);
        c.addRow(new Object[]{f.getName(), Long.valueOf(f.length())});
        return c;
    }

    @Override
    public String getType(Uri uri) {
        String n = uri.getLastPathSegment();
        String lower = n == null ? "" : n.toLowerCase();
        if (lower.endsWith(".json")) return "application/json";
        if (lower.endsWith(".zip")) return "application/zip";
        if (lower.endsWith(".pdf")) return "application/pdf";
        if (lower.endsWith(".csv")) return "text/csv";
        return "image/jpeg";
    }

    @Override
    public Uri insert(Uri uri, ContentValues v) {
        return null;
    }

    @Override
    public int delete(Uri uri, String s, String[] a) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues v, String s, String[] a) {
        return 0;
    }
}
