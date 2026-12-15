package android.content;

import java.io.File;
import java.util.HashMap;

/** Test stand-in for android.content.Context: only what jawla's storage, content and backup layers call. */
public class Context {

    public static final int MODE_PRIVATE = 0;

    private static final HashMap<String, MemoryPrefs> PREFS = new HashMap<String, MemoryPrefs>();

    /** Where getFilesDir() points for this scenario (photos, backups, exports). */
    public static File FILES_DIR;

    /** The real assets directory, so the harness parses the shipped checklist content. */
    public static android.content.res.AssetManager ASSETS;

    public Context getApplicationContext() {
        return this;
    }

    public SharedPreferences getSharedPreferences(String name, int mode) {
        MemoryPrefs p = PREFS.get(name);
        if (p == null) {
            p = new MemoryPrefs();
            PREFS.put(name, p);
        }
        return p;
    }

    public File getFilesDir() {
        return FILES_DIR;
    }

    public android.content.res.AssetManager getAssets() {
        return ASSETS;
    }

    /** Wipes every preference, the way clearing the app's data would. Files on disk stay. */
    public static void wipeAll() {
        PREFS.clear();
    }

    /** Number of preference files currently held, for sanity checks. */
    public static int prefFiles() {
        return PREFS.size();
    }
}
