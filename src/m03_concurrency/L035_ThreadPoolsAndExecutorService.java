import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** L035: how ThreadPoolExecutor really grows, rejects, hides exceptions and shuts down. Run: ./run.sh 35 */
public class L035_ThreadPoolsAndExecutorService {

    static Runnable waitFor(CountDownLatch latch) {
        return () -> {
            try {
                latch.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- core 2, max 4, queue 2 --");
        var pool = new ThreadPoolExecutor(2, 4, 1, TimeUnit.SECONDS, new ArrayBlockingQueue<>(2));
        var release = new CountDownLatch(1);
        List<String> trace = new ArrayList<>();
        boolean rejected = false;
        for (int task = 1; task <= 7; task++) {
            try {
                pool.execute(waitFor(release));
                trace.add(task + ": threads=" + pool.getPoolSize() + " queued=" + pool.getQueue().size());
            } catch (RejectedExecutionException e) {
                trace.add(task + ": REJECTED");
                rejected = true;
            }
        }
        trace.forEach(line -> System.out.println("  task " + line));
        check(trace.get(1).equals("2: threads=2 queued=0"), "first: create up to core");
        check(trace.get(3).equals("4: threads=2 queued=2"), "then: fill the queue");
        check(trace.get(5).equals("6: threads=4 queued=2"), "only then: grow to max");
        check(rejected, "then: reject");
        release.countDown();
        pool.shutdown();
        check(pool.awaitTermination(5, TimeUnit.SECONDS), "shutdown finishes queued work");

        System.out.println("\n-- Make the caller do the work when full --");
        var callerRuns = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1),
                new ThreadPoolExecutor.CallerRunsPolicy());
        var gate = new CountDownLatch(1);
        callerRuns.execute(waitFor(gate));
        callerRuns.execute(() -> {
        });
        String[] ranOn = new String[1];
        callerRuns.execute(() -> ranOn[0] = Thread.currentThread().getName());
        check(ranOn[0].equals("main"), "the submitter slows down: built-in backpressure");
        gate.countDown();
        callerRuns.shutdown();

        System.out.println("\n-- Exceptions hide in Futures --");
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Future<?> broken = executor.submit(() -> {
            throw new IllegalStateException("job failed");
        });
        String cause = null;
        try {
            broken.get();
        } catch (ExecutionException e) {
            cause = e.getCause().getMessage();
        }
        check("job failed".equals(cause), "submit keeps it silent until get()");

        System.out.println("\n-- Stopping now --");
        var never = new CountDownLatch(1);
        executor.submit(waitFor(never));
        executor.submit(waitFor(never));
        executor.submit(waitFor(never));
        Thread.sleep(50);
        List<Runnable> neverStarted = executor.shutdownNow();
        check(neverStarted.size() == 1, "shutdownNow returns tasks that never ran");
        check(executor.awaitTermination(2, TimeUnit.SECONDS), "and interrupts the running ones");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
