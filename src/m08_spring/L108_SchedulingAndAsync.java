import java.util.*;

/** L108: a bounded executor and what happens when it is full. Run: ./run.sh 108 */
public class L108_SchedulingAndAsync {

    public static void main(String[] args) throws Exception {
        var executor = new java.util.concurrent.ThreadPoolExecutor(1, 1, 0, java.util.concurrent.TimeUnit.SECONDS,
                new java.util.concurrent.ArrayBlockingQueue<>(1),
                new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());
        var release = new java.util.concurrent.CountDownLatch(1);
        List<String> ranOn = Collections.synchronizedList(new ArrayList<>());
        ThreadLocal<String> user = new ThreadLocal<>();
        user.set("asha");

        executor.execute(() -> {
            ranOn.add("worker sees user=" + user.get());
            try {
                release.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        executor.execute(() -> ranOn.add("queued"));
        String caller = Thread.currentThread().getName();
        String[] third = new String[1];
        executor.execute(() -> third[0] = Thread.currentThread().getName());
        check(caller.equals(third[0]), "pool and queue full: the caller does the work, so it slows down");
        release.countDown();
        executor.shutdown();
        executor.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS);
        check(ranOn.contains("worker sees user=null"), "thread-local context does not follow the task");
        check(ranOn.contains("queued"), "the queued task ran");

        int job = 7;
        int period = 5;
        check(job + period == 12, "fixedDelay: starts every 12 s");
        check(Math.max(job, period) == 7, "fixedRate on one thread: runs back to back, every 7 s");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
