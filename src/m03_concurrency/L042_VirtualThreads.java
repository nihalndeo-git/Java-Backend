import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

/** L042: ten thousand waiting tasks on platform and virtual threads. Run: ./run.sh 42 */
public class L042_VirtualThreads {

    static long timeMillis(ExecutorService executor, int tasks, Callable<Void> task) throws Exception {
        List<Callable<Void>> all = new ArrayList<>();
        for (int i = 0; i < tasks; i++) {
            all.add(task);
        }
        try (executor) {
            long start = System.nanoTime();
            for (var f : executor.invokeAll(all)) {
                f.get();
            }
            return (System.nanoTime() - start) / 1_000_000;
        }
    }

    static volatile double sink;

    public static void main(String[] args) throws Exception {
        Callable<Void> waits = () -> {
            Thread.sleep(Duration.ofMillis(100));
            return null;
        };

        System.out.println("-- 10,000 tasks that each wait 100 ms --");
        long pooled = timeMillis(Executors.newFixedThreadPool(200), 10_000, waits);
        long virtual = timeMillis(Executors.newVirtualThreadPerTaskExecutor(), 10_000, waits);
        System.out.println("pool of 200: " + pooled + " ms;  one virtual thread each: " + virtual + " ms");
        check(pooled >= 4_900, "10,000 / 200 x 100 ms");
        check(virtual < pooled / 3, "virtual threads wait without holding an OS thread");

        System.out.println("\n-- They do not add processors --");
        Callable<Void> computes = () -> {
            double x = 0;
            for (int i = 0; i < 2_000_000; i++) {
                x += Math.sqrt(i);
            }
            sink = x;
            return null;
        };
        int cores = Runtime.getRuntime().availableProcessors();
        timeMillis(Executors.newFixedThreadPool(cores), cores * 8, computes); // warm up first, or the JIT skews the result
        long platform = timeMillis(Executors.newFixedThreadPool(cores), cores * 8, computes);
        long many = timeMillis(Executors.newVirtualThreadPerTaskExecutor(), cores * 8, computes);
        System.out.println("computing: platform " + platform + " ms, virtual " + many + " ms");
        check(many > platform / 2, "no speed-up for CPU work");

        System.out.println("\n-- Limit the resource, not the threads --");
        Semaphore database = new Semaphore(20);
        AtomicInteger inUse = new AtomicInteger();
        AtomicInteger peak = new AtomicInteger();
        timeMillis(Executors.newVirtualThreadPerTaskExecutor(), 500, () -> {
            database.acquire();
            try {
                peak.accumulateAndGet(inUse.incrementAndGet(), Math::max);
                Thread.sleep(5);
                inUse.decrementAndGet();
            } finally {
                database.release();
            }
            return null;
        });
        check(peak.get() <= 20, "500 virtual threads, never more than 20 at the database");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
