import java.util.*;

/** L132: cache-aside, write-through and write-behind, counting database work. Run: ./run.sh 132 */
public class L132_CachingStrategies {

    static final Map<String, String> db = new HashMap<>();
    static final Map<String, String> cache = new HashMap<>();
    static int reads = 0, writes = 0;

    static String cacheAside(String key) {
        return cache.computeIfAbsent(key, k -> {
            reads++;
            return db.get(k);
        });
    }

    static void save(String key, String value) {
        writes++;
        db.put(key, value);
    }

    public static void main(String[] args) {
        db.put("p1", "lamp");
        for (int i = 0; i < 100; i++) cacheAside("p1");
        check(reads == 1, "100 reads, one trip to the database");

        save("p1", "desk lamp");
        check(cacheAside("p1").equals("lamp"), "without invalidation the cache is now stale");
        cache.remove("p1");
        check(cacheAside("p1").equals("desk lamp"), "deleting the key fixes it");

        System.out.println("\n-- Write-behind --");
        writes = 0;
        Map<String, String> pending = new LinkedHashMap<>();
        for (int i = 1; i <= 50; i++) {
            cache.put("views", "" + i);
            pending.put("views", "" + i);
        }
        check(writes == 0, "the database has seen nothing yet");
        pending.forEach(L132_CachingStrategies::save);
        check(writes == 1 && db.get("views").equals("50"), "50 updates became one write");

        cache.put("views", "51");
        pending.put("views", "51");
        cache.clear();
        pending.clear(); // the process crashes before the flush
        check(db.get("views").equals("50"), "the unflushed update is gone");

        double latency = 0.9 * 1 + 0.1 * 51;
        check(Math.abs(latency - 6.0) < 1e-9, "90% hits: 6 ms on average instead of 50");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
