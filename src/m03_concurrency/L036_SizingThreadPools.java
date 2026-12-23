import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

/** L036: how pool size changes throughput for waiting work and for computing work. Run: ./run.sh 36 */
public class L036_SizingThreadPools {

    static volatile double sink;

    static long run(int threads, int tasks, Callable<Void> work) throws Exception {
        List<Callable<Void>> all = new ArrayList<>();
        for (int i = 0; i < tasks; i++) {
            all.add(work);
        }
        try (var pool = Executors.newFixedThreadPool(threads)) {
            long start = System.nanoTime();
            for (var future : pool.invokeAll(all)) {
                future.get();
            }
            return (System.nanoTime() - start) / 1_000_000;
        }
    }

    public static void main(String[] args) throws Exception {
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("processors: " + cores);

        System.out.println("\n-- Waiting work: 200 tasks of 100 ms --");
        Callable<Void> waiting = () -> {
            Thread.sleep(100);
            return null;
        };
        long few = run(cores, 200, waiting);
        long many = run(200, 200, waiting);
        System.out.println(cores + " threads: " + few + " ms;  200 threads: " + many + " ms");
        check(many * 3 < few, "waiting threads use no CPU, so more of them help");

        System.out.println("\n-- Computing work --");
        Callable<Void> computing = () -> {
            double x = 0;
            for (int i = 0; i < 3_000_000; i++) {
                x += Math.sqrt(i);
            }
            sink = x;
            return null;
        };
        run(cores, cores * 4, computing); // warm up
        long atCores = run(cores, cores * 16, computing);
        long wayOver = run(cores * 8, cores * 16, computing);
        System.out.println(cores + " threads: " + atCores + " ms;  " + cores * 8 + " threads: " + wayOver + " ms");
        check(wayOver > atCores / 2, "extra threads cannot create extra processors");

        System.out.println("\n-- The formula --");
        double waitMs = 90;
        double computeMs = 10;
        long suggested = Math.round(8 * 0.8 * (1 + waitMs / computeMs));
        System.out.println("8 cores at 80%, 90 ms waiting, 10 ms computing -> " + suggested + " threads");
        check(suggested == 64, "cores x target x (1 + wait/compute)");

        System.out.println("\n-- But the database has its own limit --");
        Semaphore connections = new Semaphore(10);
        long throttled = run(200, 200, () -> {
            connections.acquire();
            try {
                Thread.sleep(20);
            } finally {
                connections.release();
            }
            return null;
        });
        System.out.println("200 threads but 10 connections: " + throttled + " ms");
        check(throttled >= 350, "the smallest limit decides: 200 / 10 x 20 ms");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
