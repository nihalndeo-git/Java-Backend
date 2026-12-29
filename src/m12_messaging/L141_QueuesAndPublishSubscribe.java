import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** L141: the same messages on a work queue and on publish-subscribe. Run: ./run.sh 141 */
public class L141_QueuesAndPublishSubscribe {

    public static void main(String[] args) throws Exception {
        System.out.println("-- Queue: workers share --");
        BlockingQueue<Integer> queue = new LinkedBlockingQueue<>();
        for (int i = 1; i <= 100; i++) queue.add(i);
        Set<Integer> done = ConcurrentHashMap.newKeySet();
        AtomicInteger handled = new AtomicInteger();
        try (var pool = Executors.newFixedThreadPool(4)) {
            for (int w = 0; w < 4; w++) {
                pool.submit(() -> {
                    Integer job;
                    while ((job = queue.poll()) != null) {
                        done.add(job);
                        handled.incrementAndGet();
                    }
                });
            }
        }
        check(handled.get() == 100 && done.size() == 100, "each job handled by exactly one worker");

        System.out.println("\n-- Publish-subscribe: everyone hears --");
        Map<String, List<String>> inboxes = new LinkedHashMap<>();
        for (String name : List.of("email", "analytics", "warehouse")) inboxes.put(name, new ArrayList<>());
        inboxes.values().forEach(inbox -> inbox.add("OrderPlaced:42"));
        check(inboxes.values().stream().allMatch(i -> i.size() == 1), "three subscribers, three copies");

        BlockingQueue<Integer> bounded = new ArrayBlockingQueue<>(10);
        int refused = 0;
        for (int i = 0; i < 25; i++) if (!bounded.offer(i)) refused++;
        check(refused == 15, "a bounded queue pushes back instead of filling memory");
        check(100 * 0.05 == 5.0, "100 a second at 50 ms each keeps 5 workers busy");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
