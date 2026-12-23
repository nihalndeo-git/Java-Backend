import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.ref.Cleaner;
import java.lang.ref.WeakReference;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** L022: reachability, cycles, generations and clean-up. Run: ./run.sh 22 */
public class L022_GarbageCollectionBasics {

    static class Node {
        Node other;
        final byte[] payload = new byte[1024];
    }

    static WeakReference<Node> orphanedCycle() {
        Node a = new Node();
        Node b = new Node();
        a.other = b;
        b.other = a; // they reference each other, and nothing else will
        return new WeakReference<>(a);
    }

    static boolean collected(WeakReference<?> reference) throws InterruptedException {
        for (int i = 0; i < 50 && reference.get() != null; i++) {
            System.gc();
            Thread.sleep(10);
        }
        return reference.get() == null;
    }

    static long collections() {
        return ManagementFactory.getGarbageCollectorMXBeans().stream()
                .mapToLong(GarbageCollectorMXBean::getCollectionCount).sum();
    }

    static Object sink;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("-- Reachability, not reference counting --");
        check(collected(orphanedCycle()), "a cycle nobody can reach is garbage");

        Node kept = new Node();
        WeakReference<Node> weak = new WeakReference<>(kept);
        check(!collected(weak), "reachable from a local variable: it stays");
        check(kept != null, "(kept is still in use here)");
        kept = null;
        check(collected(weak), "the last path removed: collected");

        System.out.println("\n-- Churning short-lived objects --");
        long before = collections();
        long start = System.nanoTime();
        for (int i = 0; i < 5_000_000; i++) {
            sink = new byte[1024]; // immediately replaced
        }
        long millis = (System.nanoTime() - start) / 1_000_000;
        System.out.println("about 5 GB allocated in " + millis + " ms with " + (collections() - before) + " collections");
        check(collections() > before, "young collections kept up, without running out of memory");

        System.out.println("\n-- Clean-up that does not use finalize --");
        var cleaned = new CountDownLatch(1);
        Cleaner cleaner = Cleaner.create();
        cleaner.register(new Object(), cleaned::countDown);
        boolean ran = false;
        for (int i = 0; i < 50 && !ran; i++) {
            System.gc();
            ran = cleaned.await(10, TimeUnit.MILLISECONDS);
        }
        check(ran, "a Cleaner runs some time after the object is unreachable");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
