import java.util.*;

/** L146: backoff with jitter, a dead letter queue, and retry amplification. Run: ./run.sh 146 */
public class L146_RetriesBackoffAndDeadLetterQueues {

    static final class Transient extends RuntimeException {}

    static long delay(int attempt, long base, long cap, Random random) {
        return (long) (random.nextDouble() * Math.min(cap, base << attempt));
    }

    static int calls = 0;

    static boolean deliver(Runnable handler, int maxAttempts, List<String> dead, String message) {
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            try {
                calls++;
                handler.run();
                return true;
            } catch (Transient e) {
                // a real consumer would wait delay(attempt, ...) here
            } catch (IllegalArgumentException e) {
                break; // retrying bad input cannot help
            }
        }
        dead.add(message);
        return false;
    }

    static int layers(int depth) {
        if (depth == 0) return 1;
        int total = 0;
        for (int i = 0; i < 3; i++) total += layers(depth - 1);
        return total;
    }

    public static void main(String[] args) {
        List<String> dead = new ArrayList<>();
        int[] failures = {2};
        check(deliver(() -> {
            if (failures[0]-- > 0) throw new Transient();
        }, 5, dead, "a") && calls == 3, "succeeds on the third attempt");

        calls = 0;
        deliver(() -> { throw new Transient(); }, 5, dead, "b");
        check(calls == 5 && dead.contains("b"), "after five attempts it is set aside");
        calls = 0;
        deliver(() -> { throw new IllegalArgumentException(); }, 5, dead, "c");
        check(calls == 1 && dead.contains("c"), "bad input goes straight to the dead letter queue");

        Random random = new Random(7);
        Set<Long> delays = new HashSet<>();
        for (int client = 0; client < 1000; client++) delays.add(delay(3, 100, 10_000, random));
        check(delays.stream().allMatch(d -> d < 800), "attempt 3 waits under 800 ms");
        check(delays.size() > 500, "and the clients are spread out");
        check(layers(3) == 27, "three layers of three attempts make 27 calls");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
