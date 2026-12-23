import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicStampedReference;
import java.util.concurrent.atomic.LongAdder;

/** L031: compare-and-swap, retry loops, the ABA problem and LongAdder. Run: ./run.sh 31 */
public class L031_AtomicsAndCompareAndSwap {

    static final AtomicLong retries = new AtomicLong();

    /** What incrementAndGet does, written out. */
    static int increment(AtomicInteger value) {
        while (true) {
            int current = value.get();
            int next = current + 1;
            if (value.compareAndSet(current, next)) {
                return next;
            }
            retries.incrementAndGet(); // somebody else got there first
        }
    }

    record Range(int low, int high) { // two values that must change together
    }

    static boolean raiseLow(AtomicReference<Range> range, int low) {
        Range current;
        Range next;
        do {
            current = range.get();
            if (low > current.high()) {
                return false;
            }
            next = new Range(low, current.high());
        } while (!range.compareAndSet(current, next));
        return true;
    }

    static void inThreads(int threads, Runnable work) throws InterruptedException {
        Thread[] all = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            all[i] = new Thread(work);
            all[i].start();
        }
        for (Thread t : all) {
            t.join();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("-- compareAndSet --");
        AtomicInteger value = new AtomicInteger(5);
        check(value.compareAndSet(5, 6), "expected value matched: swapped");
        check(!value.compareAndSet(5, 7) && value.get() == 6, "stale expectation: refused");

        System.out.println("\n-- A retry loop under contention --");
        AtomicInteger counter = new AtomicInteger();
        inThreads(8, () -> {
            for (int i = 0; i < 100_000; i++) {
                increment(counter);
            }
        });
        System.out.println("800,000 increments, " + retries.get() + " retries, no locks");
        check(counter.get() == 800_000, "nothing lost");

        System.out.println("\n-- Several fields: swap one immutable object --");
        AtomicReference<Range> range = new AtomicReference<>(new Range(0, 10));
        check(raiseLow(range, 4) && !raiseLow(range, 11), "the rule low <= high holds");
        check(range.get().equals(new Range(4, 10)), "both values change in one step");

        System.out.println("\n-- The ABA problem --");
        String a = "A";
        AtomicReference<String> top = new AtomicReference<>(a);
        String seen = top.get();
        top.set("B");
        top.set(a); // changed and changed back
        check(top.compareAndSet(seen, "C"), "plain CAS cannot tell anything happened");
        AtomicStampedReference<String> stamped = new AtomicStampedReference<>(a, 0);
        int stamp = stamped.getStamp();
        stamped.set("B", 1);
        stamped.set(a, 2);
        check(!stamped.compareAndSet(a, "C", stamp, stamp + 1), "a version number reveals the change");

        System.out.println("\n-- LongAdder for heavy counting --");
        AtomicLong single = new AtomicLong();
        LongAdder adder = new LongAdder();
        long start = System.nanoTime();
        inThreads(8, () -> {
            for (int i = 0; i < 1_000_000; i++) {
                single.incrementAndGet();
            }
        });
        long atomicMs = (System.nanoTime() - start) / 1_000_000;
        start = System.nanoTime();
        inThreads(8, () -> {
            for (int i = 0; i < 1_000_000; i++) {
                adder.increment();
            }
        });
        long adderMs = (System.nanoTime() - start) / 1_000_000;
        System.out.println("AtomicLong " + atomicMs + " ms, LongAdder " + adderMs + " ms");
        check(adder.sum() == 8_000_000 && single.get() == 8_000_000, "both exact once the threads finish");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
