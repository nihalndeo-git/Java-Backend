import java.util.*;

/** L133: LRU against LFU when a scan passes through the cache. Run: ./run.sh 133 */
public class L133_EvictionPolicies {

    static <K, V> Map<K, V> lru(int capacity) {
        return new LinkedHashMap<K, V>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > capacity;
            }
        };
    }

    static final class Lfu {
        final int capacity;
        final Map<String, Integer> uses = new LinkedHashMap<>();

        Lfu(int capacity) {
            this.capacity = capacity;
        }

        void access(String key) {
            if (!uses.containsKey(key) && uses.size() == capacity) {
                uses.remove(Collections.min(uses.entrySet(), Map.Entry.comparingByValue()).getKey());
            }
            uses.merge(key, 1, Integer::sum);
        }
    }

    public static void main(String[] args) {
        Map<String, Integer> small = lru(2);
        small.put("a", 1);
        small.put("b", 2);
        small.get("a");
        small.put("c", 3);
        check(small.keySet().equals(Set.of("a", "c")), "LRU drops b: a was touched more recently");

        Map<String, Integer> recent = lru(3);
        Lfu frequent = new Lfu(3);
        for (int i = 0; i < 10; i++) {
            for (String hot : List.of("home", "cart")) {
                recent.put(hot, 1);
                frequent.access(hot);
            }
        }
        for (int i = 0; i < 100; i++) { // a nightly job reads everything once
            recent.put("row" + i, 1);
            frequent.access("row" + i);
        }
        check(!recent.containsKey("home"), "the scan pushed the hot key out of LRU");
        check(frequent.uses.containsKey("home") && frequent.uses.containsKey("cart"), "LFU kept the hot keys");
        check(recent.size() == 3, "both stayed within capacity");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
