import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** L121: a double charge from check-then-act, fixed by claiming the key atomically. Run: ./run.sh 121 */
public class L121_Idempotency {

    static final AtomicInteger charges = new AtomicInteger();
    static final Set<String> seen = ConcurrentHashMap.newKeySet();

    static void naive(String key, CyclicBarrier both) throws Exception {
        boolean isNew = !seen.contains(key);
        both.await(); // both requests have now checked
        if (isNew) {
            charges.incrementAndGet();
            seen.add(key);
        }
    }

    record Entry(String fingerprint, CompletableFuture<String> response) {}

    static final Map<String, Entry> store = new ConcurrentHashMap<>();

    static String pay(String key, String body) {
        Entry mine = new Entry(body, new CompletableFuture<>());
        Entry earlier = store.putIfAbsent(key, mine); // the claim is one atomic step
        if (earlier != null) {
            if (!earlier.fingerprint().equals(body)) return "422 key reused with a different request";
            return earlier.response().join();
        }
        String receipt = "receipt-" + charges.incrementAndGet();
        mine.response().complete(receipt);
        return receipt;
    }

    public static void main(String[] args) throws Exception {
        try (var pool = Executors.newFixedThreadPool(2)) {
            System.out.println("-- Check, then act --");
            CyclicBarrier both = new CyclicBarrier(2);
            Callable<Void> request = () -> {
                naive("k1", both);
                return null;
            };
            for (var f : pool.invokeAll(List.of(request, request))) f.get();
            check(charges.get() == 2, "the customer was charged twice");

            System.out.println("\n-- Claim atomically --");
            charges.set(0);
            Callable<String> safe = () -> pay("k2", "amount=500");
            Set<String> receipts = new HashSet<>();
            for (var f : pool.invokeAll(Collections.nCopies(20, safe))) receipts.add(f.get());
            check(charges.get() == 1, "20 retries, one charge");
            check(receipts.size() == 1, "every retry got the same receipt");
            check(pay("k2", "amount=900").startsWith("422"), "a different body under the same key is refused");
        }
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
