import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/** L043: tie child tasks to their parent, and cancel the rest when one fails. Run: ./run.sh 43 */
public class L043_StructuredConcurrencyAndCancellation {

    static Callable<String> task(String name, long millis, boolean fail, AtomicBoolean finished) {
        return () -> {
            Thread.sleep(millis); // throws when interrupted
            if (fail) {
                throw new IllegalStateException(name + " failed");
            }
            finished.set(true);
            return name;
        };
    }

    /** All must succeed. The first failure cancels the others. */
    static <T> List<T> allOrNothing(List<Callable<T>> tasks) throws Exception {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var completion = new ExecutorCompletionService<T>(executor);
            List<Future<T>> futures = new ArrayList<>();
            tasks.forEach(t -> futures.add(completion.submit(t)));
            try {
                for (int i = 0; i < tasks.size(); i++) {
                    completion.take().get(); // in the order they FINISH
                }
            } catch (ExecutionException e) {
                futures.forEach(f -> f.cancel(true));
                throw (Exception) e.getCause();
            }
            List<T> results = new ArrayList<>();
            for (Future<T> f : futures) {
                results.add(f.get());
            }
            return results;
        } // close() waits for every child: none outlives this method
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- Everything succeeds --");
        var a = new AtomicBoolean();
        var b = new AtomicBoolean();
        check(allOrNothing(List.of(task("user", 50, false, a), task("orders", 30, false, b)))
                .equals(List.of("user", "orders")), "results in the order asked");

        System.out.println("\n-- One fails: stop the others --");
        var slowFinished = new AtomicBoolean();
        long start = System.nanoTime();
        String error = null;
        try {
            allOrNothing(List.of(
                    task("slow report", 2_000, false, slowFinished),
                    task("payment", 50, true, new AtomicBoolean())));
        } catch (IllegalStateException e) {
            error = e.getMessage();
        }
        long millis = (System.nanoTime() - start) / 1_000_000;
        System.out.println(error + " after " + millis + " ms");
        check(millis < 1_000, "we did not wait for the slow one");
        check(!slowFinished.get(), "and it was interrupted, not left running");

        System.out.println("\n-- A deadline for the whole group --");
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var results = executor.invokeAll(List.of(
                    task("fast", 20, false, new AtomicBoolean()),
                    task("stuck", 5_000, false, new AtomicBoolean())), 200, TimeUnit.MILLISECONDS);
            check(results.get(0).state() == Future.State.SUCCESS, "the fast one finished");
            check(results.get(1).state() == Future.State.CANCELLED, "the stuck one was cancelled at the deadline");
            boolean cancelled = false;
            try {
                results.get(1).get();
            } catch (CancellationException e) {
                cancelled = true;
            }
            check(cancelled, "asking for its result throws");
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
