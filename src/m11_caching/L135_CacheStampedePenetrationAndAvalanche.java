import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** L135: fifty threads missing one key, with and without single flight. Run: ./run.sh 135 */
public class L135_CacheStampedePenetrationAndAvalanche {

    static final AtomicInteger loads = new AtomicInteger();

    static String load() {
        loads.incrementAndGet();
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
        return "report";
    }

    public static void main(String[] args) throws Exception {
        var cache = new ConcurrentHashMap<String, String>();
        var flights = new ConcurrentHashMap<String, CompletableFuture<String>>();
        CyclicBarrier together = new CyclicBarrier(50);

        try (var pool = Executors.newFixedThreadPool(50)) {
            Callable<String> naive = () -> {
                String value = cache.get("k");
                together.await();
                if (value == null) {
                    value = load();
                    cache.put("k", value);
                }
                return value;
            };
            for (var f : pool.invokeAll(Collections.nCopies(50, naive))) f.get();
            check(loads.get() == 50, "a stampede: 50 identical loads");

            loads.set(0);
            Callable<String> singleFlight = () -> {
                together.await();
                return flights.computeIfAbsent("k", k -> CompletableFuture.supplyAsync(L135_CacheStampedePenetrationAndAvalanche::load)).join();
            };
            for (var f : pool.invokeAll(Collections.nCopies(50, singleFlight))) f.get();
            check(loads.get() == 1, "single flight: one load shared by all");
        }

        System.out.println("\n-- Keys that do not exist --");
        Map<Integer, Optional<String>> users = new HashMap<>();
        int[] queries = {0};
        for (int i = 0; i < 100; i++) {
            users.computeIfAbsent(999, id -> {
                queries[0]++;
                return Optional.empty();
            });
        }
        check(queries[0] == 1, "the absence is cached");

        System.out.println("\n-- Expiry --");
        Random random = new Random(1);
        Set<Integer> fixed = new HashSet<>(), jittered = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            fixed.add(600);
            jittered.add(600 + random.nextInt(60));
        }
        check(fixed.size() == 1 && jittered.size() == 60, "jitter spreads one expiry second over sixty");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
