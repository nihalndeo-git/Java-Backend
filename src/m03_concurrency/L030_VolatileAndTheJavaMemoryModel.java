import java.util.concurrent.atomic.AtomicBoolean;

/** L030: visibility, happens-before and what volatile does not do. Run: ./run.sh 30 */
public class L030_VolatileAndTheJavaMemoryModel {

    static boolean plainStop;
    static volatile boolean volatileStop;
    static volatile int volatileCount;

    static int data;
    static volatile boolean ready;

    /** Returns whether the spinning thread noticed the stop flag within a second. */
    static boolean stops(Runnable loop, Runnable requestStop) throws InterruptedException {
        Thread thread = new Thread(loop);
        thread.setDaemon(true);
        thread.start();
        Thread.sleep(200); // long enough for the JIT to optimise the loop
        requestStop.run();
        thread.join(1_000);
        return !thread.isAlive();
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("-- Visibility --");
        boolean plainStopped = stops(() -> {
            while (!plainStop) {
                // nothing here forces a fresh read
            }
        }, () -> plainStop = true);
        System.out.println("plain flag:    thread stopped = " + plainStopped + " (not guaranteed either way)");
        check(stops(() -> {
            while (!volatileStop) {
            }
        }, () -> volatileStop = true), "volatile: the write is guaranteed to become visible");

        System.out.println("\n-- Publication: what happens-before buys --");
        boolean alwaysSeen = true;
        for (int i = 1; i <= 2_000; i++) {
            ready = false;
            data = 0;
            int expected = i;
            int[] observed = new int[1];
            Thread reader = new Thread(() -> {
                while (!ready) {
                    Thread.onSpinWait();
                }
                observed[0] = data;
            });
            reader.start();
            data = expected;  // ordinary write
            ready = true;     // volatile write publishes everything before it
            reader.join();
            alwaysSeen &= observed[0] == expected;
        }
        check(alwaysSeen, "a reader that sees ready == true also sees data");

        System.out.println("\n-- volatile is not atomic --");
        Thread[] threads = new Thread[8];
        for (int t = 0; t < threads.length; t++) {
            threads[t] = new Thread(() -> {
                for (int i = 0; i < 100_000; i++) {
                    volatileCount++; // still read, add, write
                }
            });
            threads[t].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        System.out.println("volatile counter after 800,000 increments: " + volatileCount);
        check(volatileCount <= 800_000, "visibility does not prevent lost updates");

        System.out.println("\n-- One-time action --");
        AtomicBoolean started = new AtomicBoolean();
        check(started.compareAndSet(false, true) && !started.compareAndSet(false, true),
                "for check-and-set, use an atomic, not a volatile");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
