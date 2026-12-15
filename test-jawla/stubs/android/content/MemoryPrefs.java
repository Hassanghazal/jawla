package android.content;

import java.util.LinkedHashMap;
import java.util.Map;

/** In-memory SharedPreferences for the harness. Survives a simulated process restart, dies with wipeAll(). */
final class MemoryPrefs implements SharedPreferences {

    private final LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();

    public Map<String, ?> getAll() {
        return new LinkedHashMap<String, Object>(map);
    }

    public String getString(String key, String defValue) {
        Object v = map.get(key);
        return v == null ? defValue : String.valueOf(v);
    }

    public long getLong(String key, long defValue) {
        Object v = map.get(key);
        return v instanceof Number ? ((Number) v).longValue() : defValue;
    }

    public int getInt(String key, int defValue) {
        Object v = map.get(key);
        return v instanceof Number ? ((Number) v).intValue() : defValue;
    }

    public boolean getBoolean(String key, boolean defValue) {
        Object v = map.get(key);
        return v instanceof Boolean ? ((Boolean) v).booleanValue() : defValue;
    }

    public float getFloat(String key, float defValue) {
        Object v = map.get(key);
        return v instanceof Number ? ((Number) v).floatValue() : defValue;
    }

    public boolean contains(String key) {
        return map.containsKey(key);
    }

    public Editor edit() {
        return new Edit(this, new LinkedHashMap<String, Object>(map));
    }

    private void commit(LinkedHashMap<String, Object> next) {
        map.clear();
        map.putAll(next);
    }

    private static final class Edit implements Editor {
        private final MemoryPrefs owner;
        private final LinkedHashMap<String, Object> pending;

        Edit(MemoryPrefs owner, LinkedHashMap<String, Object> pending) {
            this.owner = owner;
            this.pending = pending;
        }

        public Editor putString(String k, String v) { pending.put(k, v); return this; }
        public Editor putLong(String k, long v) { pending.put(k, Long.valueOf(v)); return this; }
        public Editor putInt(String k, int v) { pending.put(k, Integer.valueOf(v)); return this; }
        public Editor putBoolean(String k, boolean v) { pending.put(k, Boolean.valueOf(v)); return this; }
        public Editor putFloat(String k, float v) { pending.put(k, Float.valueOf(v)); return this; }
        public Editor remove(String k) { pending.remove(k); return this; }
        public Editor clear() { pending.clear(); return this; }
        public boolean commit() { owner.commit(pending); return true; }
        public void apply() { owner.commit(pending); }
    }
}
