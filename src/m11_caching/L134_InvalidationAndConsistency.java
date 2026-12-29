import java.util.*;
import java.util.function.*;

/** L134: the slow-reader race that leaves a cache stale, and a version check that stops it. Run: ./run.sh 134 */
public class L134_InvalidationAndConsistency {

    record Value(String data, int version) {}

    public static void main(String[] args) {
        Map<String, Value> db = new HashMap<>(Map.of("price", new Value("10", 1)));
        Map<String, Value> cache = new HashMap<>();

        System.out.println("-- Delete on write, unlucky timing --");
        Value readEarly = db.get("price");          // reader misses and reads v1
        db.put("price", new Value("12", 2));        // writer commits v2
        cache.remove("price");                      // and invalidates
        cache.put("price", readEarly);              // reader fills late
        check(cache.get("price").data().equals("10"), "the cache is stale");
        check(db.get("price").data().equals("12"), "although the database is right");

        System.out.println("\n-- Versioned cache --");
        cache.clear();
        BinaryOperator<Value> newest = (old, next) -> next.version() > old.version() ? next : old;
        db.put("price", new Value("10", 1));
        readEarly = db.get("price");
        db.put("price", new Value("12", 2));
        cache.merge("price", new Value(null, 2), newest); // invalidate: leave a marker for v2
        cache.merge("price", readEarly, newest);          // the late fill is older, so it loses
        check(cache.get("price").data() == null, "the old value was refused");

        cache.merge("price", new Value("12", 3), newest); // the next reader fills with fresh data
        check(cache.get("price").data().equals("12"), "and the next read is correct");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
