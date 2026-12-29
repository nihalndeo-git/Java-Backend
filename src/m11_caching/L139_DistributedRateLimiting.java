import java.util.*;
import java.util.stream.*;

/** L139: the fixed-window burst, a token bucket, and per-instance counting. Run: ./run.sh 139 */
public class L139_DistributedRateLimiting {

    static final class Window {
        final int limit;
        final Map<Long, Integer> counts = new HashMap<>();

        Window(int limit) {
            this.limit = limit;
        }

        boolean allow(long second) {
            return counts.merge(second / 60, 1, Integer::sum) <= limit;
        }
    }

    static final class Bucket {
        final double capacity, perSecond;
        double tokens;
        long last = 0;

        Bucket(double capacity, double perSecond) {
            this.capacity = capacity;
            this.perSecond = perSecond;
            this.tokens = capacity;
        }

        synchronized boolean allow(long second) {
            tokens = Math.min(capacity, tokens + (second - last) * perSecond);
            last = second;
            if (tokens < 1) return false;
            tokens -= 1;
            return true;
        }
    }

    static long allowed(int requests, java.util.function.IntPredicate attempt) {
        return IntStream.range(0, requests).filter(attempt).count();
    }

    public static void main(String[] args) {
        var fixed = new Window(100);
        long burst = allowed(100, i -> fixed.allow(59)) + allowed(100, i -> fixed.allow(60));
        check(burst == 200, "fixed window: 200 requests within two seconds");

        var bucket = new Bucket(100, 100.0 / 60);
        long first = allowed(100, i -> bucket.allow(59));
        long second = allowed(100, i -> bucket.allow(60));
        check(first == 100 && second == 1, "token bucket: the burst, then only what has refilled");
        check(bucket.allow(120), "tokens return with time");

        List<Window> instances = IntStream.range(0, 10).mapToObj(i -> new Window(100)).toList();
        long perInstance = allowed(5_000, i -> instances.get(i % 10).allow(0));
        check(perInstance == 1_000, "ten separate counters allow ten times the limit");
        var shared = new Window(100);
        check(allowed(5_000, i -> shared.allow(0)) == 100, "one shared counter holds it");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
