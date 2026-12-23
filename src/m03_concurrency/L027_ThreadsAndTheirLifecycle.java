import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/** L027: start, run, join, interrupt and what happens to exceptions. Run: ./run.sh 27 */
public class L027_ThreadsAndTheirLifecycle {

    static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("-- start() against run() --");
        AtomicReference<String> ranOn = new AtomicReference<>();
        Thread worker = new Thread(() -> ranOn.set(Thread.currentThread().getName()), "worker");
        check(worker.getState() == Thread.State.NEW, "created, not started");
        worker.run();
        check(ranOn.get().equals("main"), "run() is an ordinary call on the current thread");
        worker.start();
        worker.join();
        check(ranOn.get().equals("worker"), "start() runs it on a new thread");
        check(worker.getState() == Thread.State.TERMINATED, "and it cannot be restarted");
        boolean refused = false;
        try {
            worker.start();
        } catch (IllegalThreadStateException e) {
            refused = true;
        }
        check(refused, "a second start() throws");

        System.out.println("\n-- Running in parallel --");
        long start = System.nanoTime();
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Thread t = new Thread(() -> sleep(100));
            t.start();
            threads.add(t);
        }
        for (Thread t : threads) {
            t.join();
        }
        long millis = (System.nanoTime() - start) / 1_000_000;
        System.out.println("five 100 ms waits took " + millis + " ms");
        check(millis < 300, "they waited at the same time");

        System.out.println("\n-- Interrupt is a polite request --");
        AtomicReference<String> outcome = new AtomicReference<>();
        Thread sleeper = new Thread(() -> {
            try {
                Thread.sleep(10_000);
            } catch (InterruptedException e) {
                outcome.set("interrupted, flag now " + Thread.currentThread().isInterrupted());
            }
        });
        sleeper.start();
        sleeper.interrupt();
        sleeper.join(2_000);
        System.out.println(outcome.get());
        check(outcome.get().endsWith("false"), "catching InterruptedException CLEARS the flag");

        Thread polite = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                Thread.onSpinWait();
            }
        });
        polite.start();
        polite.interrupt();
        polite.join(2_000);
        check(!polite.isAlive(), "a loop stops only because it checks the flag");

        System.out.println("\n-- Exceptions do not cross threads --");
        AtomicReference<Throwable> caught = new AtomicReference<>();
        Thread failing = new Thread(() -> {
            throw new IllegalStateException("boom");
        });
        failing.setUncaughtExceptionHandler((t, e) -> caught.set(e));
        try {
            failing.start();
        } catch (IllegalStateException e) {
            caught.set(null);
        }
        failing.join();
        check(caught.get() != null && caught.get().getMessage().equals("boom"),
                "the starter never sees it; only the handler does");

        System.out.println("\n-- Daemon threads --");
        Thread background = new Thread(() -> sleep(60_000));
        background.setDaemon(true);
        background.start();
        check(background.isAlive() && background.isDaemon(), "the JVM will not wait for this one");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
