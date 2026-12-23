import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.Phaser;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** L039: limiting, waiting for events and meeting at a point. Run: ./run.sh 39 */
public class L039_SemaphoresLatchesAndBarriers {

    static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- Semaphore: at most 3 at a time --");
        Semaphore permits = new Semaphore(3);
        AtomicInteger inside = new AtomicInteger();
        AtomicInteger peak = new AtomicInteger();
        try (var pool = Executors.newFixedThreadPool(10)) {
            for (int i = 0; i < 20; i++) {
                pool.submit(() -> {
                    permits.acquireUninterruptibly();
                    try {
                        peak.accumulateAndGet(inside.incrementAndGet(), Math::max);
                        sleep(20);
                        inside.decrementAndGet();
                    } finally {
                        permits.release();
                    }
                });
            }
        }
        check(peak.get() == 3, "never more than three inside");
        permits.release();
        check(permits.availablePermits() == 4, "careless release ADDS a permit: nobody checks ownership");

        System.out.println("\n-- CountDownLatch: wait for N things --");
        CountDownLatch ready = new CountDownLatch(3);
        for (int i = 0; i < 3; i++) {
            new Thread(() -> {
                sleep(30);
                ready.countDown();
            }).start();
        }
        check(ready.await(2, TimeUnit.SECONDS), "all three services reported ready");
        ready.countDown();
        check(ready.getCount() == 0, "one shot: it cannot be reset");

        System.out.println("\n-- CyclicBarrier: wait for each other, repeatedly --");
        AtomicInteger rounds = new AtomicInteger();
        CyclicBarrier barrier = new CyclicBarrier(3, rounds::incrementAndGet);
        Thread[] workers = new Thread[3];
        for (int i = 0; i < 3; i++) {
            workers[i] = new Thread(() -> {
                try {
                    for (int round = 0; round < 4; round++) {
                        barrier.await();
                    }
                } catch (InterruptedException | BrokenBarrierException e) {
                    throw new IllegalStateException(e);
                }
            });
            workers[i].start();
        }
        for (Thread w : workers) {
            w.join(2_000);
        }
        check(rounds.get() == 4, "reused four times");

        System.out.println("\n-- Phaser: parties may come and go --");
        Phaser phaser = new Phaser(1);
        phaser.register();
        check(phaser.getRegisteredParties() == 2, "register at run time");
        phaser.arriveAndDeregister();
        phaser.arriveAndAwaitAdvance();
        check(phaser.getPhase() == 1, "phase advanced with the remaining party");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
