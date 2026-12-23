import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.DelayQueue;
import java.util.concurrent.Delayed;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/** L034: bounded queues, backpressure, poison pills and the special queues. Run: ./run.sh 34 */
public class L034_ProducerAndConsumerWithBlockingQueue {

    static final int STOP = -1; // the "poison pill"

    record Delayed_(String name, long readyAt) implements Delayed {
        public long getDelay(TimeUnit unit) {
            return unit.convert(readyAt - System.nanoTime(), TimeUnit.NANOSECONDS);
        }

        public int compareTo(Delayed other) {
            return Long.compare(getDelay(TimeUnit.NANOSECONDS), other.getDelay(TimeUnit.NANOSECONDS));
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("-- Four ways to add to a full queue --");
        BlockingQueue<Integer> full = new ArrayBlockingQueue<>(1);
        full.put(1);
        check(!full.offer(2), "offer: returns false");
        check(!full.offer(2, 50, TimeUnit.MILLISECONDS), "timed offer: waits, then false");
        boolean threw = false;
        try {
            full.add(2);
        } catch (IllegalStateException e) {
            threw = true;
        }
        check(threw, "add: throws (and put would block)");

        System.out.println("\n-- Backpressure --");
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(100);
        AtomicLong total = new AtomicLong();
        Thread[] consumers = new Thread[3];
        for (int i = 0; i < consumers.length; i++) {
            consumers[i] = new Thread(() -> {
                try {
                    for (int item = queue.take(); item != STOP; item = queue.take()) {
                        total.addAndGet(item);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            consumers[i].start();
        }
        int largest = 0;
        for (int i = 1; i <= 100_000; i++) {
            queue.put(i); // blocks while the queue is full
            largest = Math.max(largest, queue.size());
        }
        for (int i = 0; i < consumers.length; i++) {
            queue.put(STOP); // one pill per consumer
        }
        for (Thread t : consumers) {
            t.join(10_000);
        }
        check(total.get() == 100_000L * 100_001 / 2, "everything processed before stopping");
        check(largest <= 100, "the producer could never run ahead by more than 100");

        System.out.println("\n-- Special queues --");
        check(!new SynchronousQueue<Integer>().offer(1), "SynchronousQueue has no room: it hands over directly");
        var byPriority = new PriorityBlockingQueue<Integer>();
        byPriority.add(5);
        byPriority.add(1);
        byPriority.add(3);
        check(byPriority.take() == 1, "PriorityBlockingQueue: smallest first (and unbounded)");
        var delayed = new DelayQueue<Delayed_>();
        delayed.add(new Delayed_("later", System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(100)));
        check(delayed.poll() == null, "DelayQueue: not available before its time");
        check(delayed.take().name().equals("later"), "take() waits until it is due");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
