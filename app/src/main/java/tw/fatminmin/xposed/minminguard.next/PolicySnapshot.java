package tw.fatminmin.xposed.minminguard.next;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Serialize only SharedPreferences-compatible types; never copy UI settings. */
final class PolicySnapshot {
    static final String GROUP = "ModSettings-api100-v1";
    static final String READY = "__mmg_api100_published_v1";
    private PolicySnapshot() {}
    static HashMap<String, Object> publish(Map<String, ?> local) {
        HashMap<String, Object> result = new HashMap<>();
        for (Map.Entry<String, ?> entry : local.entrySet()) {
            Object v = entry.getValue();
            if (v instanceof String || v instanceof Boolean || v instanceof Integer ||
                    v instanceof Float || v instanceof Long) result.put(entry.getKey(), v);
            else if (v instanceof Set<?>) {
                HashSet<String> set = new HashSet<>();
                boolean valid = true;
                for (Object item : (Set<?>) v) {
                    if (!(item instanceof String)) { valid = false; break; }
                    set.add((String) item);
                }
                if (valid) result.put(entry.getKey(), set);
            }
        }
        result.put(READY, true);
        return result;
    }
    static HashSet<String> deletions(Map<String, ?> remote, Map<String, ?> next) {
        HashSet<String> keys = new HashSet<>(remote.keySet());
        keys.removeAll(next.keySet());
        return keys;
    }
}
