import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

/** L072: deadlines, cancellation and the unknown outcome. Run: ./run.sh 72 */
public class L072_Timeouts {

    /** Time left until the deadline, never negative. */
    static long remaining(long deadline, long now) {
        return Math.max(0, deadline - now);
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println("-- deadline budget --");
        long deadline = 1_000;
        check(remaining(deadline, 300) == 700, "after a 300 ms call the next one gets 700");
        check(remaining(deadline, 1_200) == 0, "no time left: do not start the call at all");

        System.out.println("\n-- giving up is not stopping --");
        try (var pool = Executors.newCachedThreadPool()) {
            AtomicBoolean charged = new AtomicBoolean();
            CountDownLatch answer = new CountDownLatch(1);
            Future<?> payment = pool.submit(() -> {
                charged.set(true);          // the work is done
                try {
                    answer.await();         // but the reply never arrives
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            boolean timedOut = false;
            try {
                payment.get(200, TimeUnit.MILLISECONDS);
            } catch (TimeoutException e) {
                timedOut = true;
            }
            check(timedOut, "the caller gave up");
            check(charged.get(), "the charge happened anyway");
            check(!payment.isDone(), "and the task is still occupying a thread");
            payment.cancel(true);
            pool.shutdown();
            check(pool.awaitTermination(2, TimeUnit.SECONDS), "cancel with interrupt frees it");
        }

        System.out.println("\n-- retries multiply --");
        int calls = 1;
        for (int layer = 0; layer < 3; layer++) {
            calls *= 3;
        }
        check(calls == 27, "three layers, three tries each: 27 calls on a struggling service");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
