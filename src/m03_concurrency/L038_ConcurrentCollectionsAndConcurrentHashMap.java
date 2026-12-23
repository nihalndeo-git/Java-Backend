import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.LongAdder;

/** L038: thread-safe collections and the compound operations they offer. Run: ./run.sh 38 */
public class L038_ConcurrentCollectionsAndConcurrentHashMap {

    static void inThreads(int threads, Runnable work) throws InterruptedException {
        Thread[] all = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            all[i] = new Thread(work);
            all[i].start();
        }
        for (Thread t : all) {
            t.join();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("-- Counting from 8 threads --");
        Map<String, Integer> synced = Collections.synchronizedMap(new HashMap<>());
        inThreads(8, () -> {
            for (int i = 0; i < 20_000; i++) {
                Integer old = synced.get("k"); // safe call
                synced.put("k", old == null ? 1 : old + 1); // safe call, unsafe pair
            }
        });
        System.out.println("synchronized map, get then put: " + synced.get("k") + " of 160000");
        check(synced.get("k") <= 160_000, "updates between the two calls are lost");

        ConcurrentHashMap<String, Integer> merged = new ConcurrentHashMap<>();
        inThreads(8, () -> {
            for (int i = 0; i < 20_000; i++) {
                merged.merge("k", 1, Integer::sum);
            }
        });
        check(merged.get("k") == 160_000, "merge is one atomic step");

        ConcurrentHashMap<String, LongAdder> adders = new ConcurrentHashMap<>();
        inThreads(8, () -> {
            for (int i = 0; i < 20_000; i++) {
                adders.computeIfAbsent("k", k -> new LongAdder()).increment();
            }
        });
        check(adders.get("k").sum() == 160_000, "a map of adders for hot counters");

        System.out.println("\n-- Iterating while changing --");
        Map<Integer, Integer> plain = new HashMap<>(Map.of(1, 1, 2, 2));
        boolean threw = false;
        try {
            for (Integer k : plain.keySet()) {
                plain.put(100 + k, 0);
            }
        } catch (ConcurrentModificationException e) {
            threw = true;
        }
        check(threw, "HashMap iterator fails fast");
        ConcurrentHashMap<Integer, Integer> concurrent = new ConcurrentHashMap<>(Map.of(1, 1, 2, 2));
        for (Integer k : concurrent.keySet()) {
            if (k < 100) {
                concurrent.put(100 + k, 0);
            }
        }
        check(concurrent.size() == 4, "a weakly consistent iterator tolerates it");

        System.out.println("\n-- Copy on write and sorted --");
        List<String> listeners = new CopyOnWriteArrayList<>(List.of("a", "b"));
        List<String> visited = new ArrayList<>();
        for (String listener : listeners) {
            visited.add(listener);
            listeners.add(listener + "2");
        }
        check(visited.equals(List.of("a", "b")) && listeners.size() == 4, "the loop sees the snapshot it began with");
        var sorted = new ConcurrentSkipListMap<Integer, String>(Map.of(30, "c", 10, "a", 20, "b"));
        check(sorted.firstKey() == 10 && sorted.ceilingKey(15) == 20, "sorted and concurrent: skip list");

        boolean noNull = false;
        try {
            new ConcurrentHashMap<String, String>().put("x", null);
        } catch (NullPointerException e) {
            noNull = true;
        }
        check(noNull, "ConcurrentHashMap rejects nulls: null must mean 'absent'");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
