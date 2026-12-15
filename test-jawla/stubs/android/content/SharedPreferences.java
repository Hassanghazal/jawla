package android.content;

import java.util.Map;

/** Test stand-in: the slice of SharedPreferences that jawla's storage layer uses. */
public interface SharedPreferences {

    Map<String, ?> getAll();

    String getString(String key, String defValue);

    long getLong(String key, long defValue);

    int getInt(String key, int defValue);

    boolean getBoolean(String key, boolean defValue);

    boolean contains(String key);

    float getFloat(String key, float defValue);

    Editor edit();

    interface Editor {
        Editor putString(String key, String value);

        Editor putLong(String key, long value);

        Editor putInt(String key, int value);

        Editor putBoolean(String key, boolean value);

        Editor putFloat(String key, float value);

        Editor remove(String key);

        Editor clear();

        boolean commit();

        void apply();
    }
}
