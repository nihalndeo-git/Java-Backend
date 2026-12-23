import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/** L037: composing asynchronous work: thenApply, thenCompose, thenCombine, errors and timeouts. Run: ./run.sh 37 */
public class L037_CompletableFuture {

    static <T> Supplier<T> slow(T value, long millis) {
        return () -> {
            try {
                Thread.sleep(millis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return value;
        };
    }

    public static void main(String[] args) throws Exception {
        try (var io = Executors.newFixedThreadPool(8)) {
            System.out.println("-- Independent calls together --");
            long start = System.nanoTime();
            var user = CompletableFuture.supplyAsync(slow("ana", 100), io);
            var orders = CompletableFuture.supplyAsync(slow(3, 100), io);
            String summary = user.thenCombine(orders, (u, n) -> u + " has " + n + " orders").join();
            long millis = (System.nanoTime() - start) / 1_000_000;
            System.out.println(summary + " in " + millis + " ms");
            check(millis < 190, "about the slower one, not the sum");

            System.out.println("\n-- thenApply against thenCompose --");
            CompletableFuture<String> upper = user.thenApply(String::toUpperCase);
            CompletableFuture<CompletableFuture<Integer>> nested =
                    user.thenApply(u -> CompletableFuture.supplyAsync(slow(u.length(), 10), io));
            CompletableFuture<Integer> flat =
                    user.thenCompose(u -> CompletableFuture.supplyAsync(slow(u.length(), 10), io));
            check(upper.join().equals("ANA") && flat.join() == 3, "compose flattens a future-returning step");
            check(nested.join().join() == 3, "apply would leave a future inside a future");

            System.out.println("\n-- Errors --");
            CompletableFuture<String> failing = CompletableFuture.supplyAsync(() -> {
                throw new IllegalStateException("recommendations down");
            }, io);
            String shown = failing.thenApply(String::toUpperCase)
                    .exceptionally(e -> "no recommendations")
                    .join();
            check(shown.equals("no recommendations"), "a failure skips later steps until handled");
            Throwable cause = null;
            try {
                failing.join();
            } catch (CompletionException e) {
                cause = e.getCause();
            }
            check(cause instanceof IllegalStateException, "join wraps the real cause");

            System.out.println("\n-- Timeouts --");
            String fallback = CompletableFuture.supplyAsync(slow("late", 500), io)
                    .completeOnTimeout("default", 50, TimeUnit.MILLISECONDS).join();
            check(fallback.equals("default"), "a default after 50 ms");

            System.out.println("\n-- All and any --");
            var parts = List.of("a", "b", "c").stream()
                    .map(p -> CompletableFuture.supplyAsync(slow(p, 50), io)).toList();
            CompletableFuture.allOf(parts.toArray(CompletableFuture[]::new)).join();
            check(parts.stream().map(CompletableFuture::join).toList().equals(List.of("a", "b", "c")),
                    "allOf waits; you collect the values yourself");
            Object first = CompletableFuture.anyOf(
                    CompletableFuture.supplyAsync(slow("slow replica", 300), io),
                    CompletableFuture.supplyAsync(slow("fast replica", 20), io)).join();
            check(first.equals("fast replica"), "anyOf takes the first to finish");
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
