import java.util.*;

/** L092: optimistic updates with retry against a lock. Run: ./run.sh 92 */
public class L092_PessimisticAndOptimisticLocking {

    record Row(int value, int version) {}

    static final java.util.concurrent.atomic.AtomicReference<Row> ROW =
            new java.util.concurrent.atomic.AtomicReference<>(new Row(0, 0));

    static boolean update(Row read, int newValue) {
        return ROW.compareAndSet(read, new Row(newValue, read.version() + 1));
    }

    public static void main(String[] args) throws InterruptedException {
        Row asha = ROW.get();
        Row ben = ROW.get();
        check(update(asha, 5), "first save wins");
        check(!update(ben, 7), "second save is based on an old version: rejected");

        ROW.set(new Row(0, 0));
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            threads.add(Thread.ofVirtual().start(() -> {
                Row r;
                do {
                    r = ROW.get();
                } while (!update(r, r.value() + 1));
            }));
        }
        for (Thread t : threads) {
            t.join();
        }
        check(ROW.get().value() == 200 && ROW.get().version() == 200, "with retry nothing is lost");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
