import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/** L028: lost updates and check-then-act, the two races you will meet. Run: ./run.sh 28 */
public class L028_RaceConditions {

    static int plain;
    static final AtomicInteger atomic = new AtomicInteger();

    static void together(int threads, Runnable task) throws InterruptedException {
        var go = new CountDownLatch(1);
        Thread[] all = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            all[i] = new Thread(() -> {
                try {
                    go.await();
                } catch (InterruptedException e) {
                    return;
                }
                task.run();
            });
            all[i].start();
        }
        go.countDown();
        for (Thread t : all) {
            t.join();
        }
    }

    static int stock;

    static void pause() {
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("-- Lost updates --");
        together(8, () -> {
            for (int i = 0; i < 100_000; i++) {
                plain++; // read, add, write: three steps
                atomic.incrementAndGet();
            }
        });
        System.out.println("expected 800000, plain int " + plain + ", AtomicInteger " + atomic.get());
        check(atomic.get() == 800_000, "atomic: nothing lost");
        check(plain <= 800_000, "plain: updates can only be lost, never invented");

        System.out.println("\n-- Check then act --");
        stock = 1;
        AtomicInteger sold = new AtomicInteger();
        together(10, () -> {
            if (stock > 0) {       // check
                pause();           // the gap (here made visible)
                stock--;           // act
                sold.incrementAndGet();
            }
        });
        System.out.println("1 item in stock, sold " + sold.get() + " times, stock now " + stock);
        check(sold.get() > 1, "several threads passed the check before anyone acted");

        stock = 1;
        sold.set(0);
        Object lock = new Object();
        together(10, () -> {
            synchronized (lock) { // check and act as ONE step
                if (stock > 0) {
                    pause();
                    stock--;
                    sold.incrementAndGet();
                }
            }
        });
        check(sold.get() == 1 && stock == 0, "with a lock: sold exactly once");

        System.out.println("\n-- The same race with a thread-safe map --");
        var map = new ConcurrentHashMap<String, Integer>();
        AtomicInteger creations = new AtomicInteger();
        together(10, () -> {
            if (!map.containsKey("user")) { // each call is safe, the pair is not
                pause();
                map.put("user", creations.incrementAndGet());
            }
        });
        check(creations.get() > 1, "created several times");
        map.clear();
        creations.set(0);
        together(10, () -> map.computeIfAbsent("user", k -> creations.incrementAndGet()));
        check(creations.get() == 1, "one atomic method does it once");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
