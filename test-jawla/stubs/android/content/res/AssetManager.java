package android.content.res;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

/** Test stand-in backed by a real directory: the app's assets folder. */
public class AssetManager {

    /** Directory that plays the role of the APK's assets/. */
    public static File ROOT;

    public InputStream open(String path) throws IOException {
        return new FileInputStream(new File(ROOT, path));
    }

    public String[] list(String path) throws IOException {
        String[] names = new File(ROOT, path).list();
        if (names == null) return new String[0];
        Arrays.sort(names);
        return names;
    }
}
