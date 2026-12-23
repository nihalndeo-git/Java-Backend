import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/** L033: a bounded buffer twice, with wait/notify and with two Conditions. Run: ./run.sh 33 */
public class L033_WaitNotifyAndConditions {

    interface Buffer {
        void put(int item) throws InterruptedException;

        int take() throws InterruptedException;
    }

    static final class MonitorBuffer implements Buffer {
        private final Queue<Integer> items = new ArrayDeque<>();
        private final int capacity;
        int largest;

        MonitorBuffer(int capacity) {
            this.capacity = capacity;
        }

        public synchronized void put(int item) throws InterruptedException {
            while (items.size() == capacity) { // while, never if
                wait();                        // releases the monitor while waiting
            }
            items.add(item);
            largest = Math.max(largest, items.size());
            notifyAll();
        }

        public synchronized int take() throws InterruptedException {
            while (items.isEmpty()) {
                wait();
            }
            int item = items.remove();
            notifyAll();
            return item;
        }
    }

    static final class ConditionBuffer implements Buffer {
        private final Queue<Integer> items = new ArrayDeque<>();
        private final int capacity;
        private final ReentrantLock lock = new ReentrantLock();
        private final Condition notFull = lock.newCondition();
        private final Condition notEmpty = lock.newCondition();

        ConditionBuffer(int capacity) {
            this.capacity = capacity;
        }

        public void put(int item) throws InterruptedException {
            lock.lock();
            try {
                while (items.size() == capacity) {
                    notFull.await();
                }
                items.add(item);
                notEmpty.signal(); // wake exactly one consumer
            } finally {
                lock.unlock();
            }
        }

        public int take() throws InterruptedException {
            lock.lock();
            try {
                while (items.isEmpty()) {
                    notEmpty.await();
                }
                int item = items.remove();
                notFull.signal();
                return item;
            } finally {
                lock.unlock();
            }
        }
    }

    /** 4 producers, 4 consumers, 40,000 items. Returns the sum consumed. */
    static long exercise(Buffer buffer) throws InterruptedException {
        long[] sums = new long[4];
        Thread[] threads = new Thread[8];
        for (int w = 0; w < 4; w++) {
            int id = w;
            threads[w] = new Thread(() -> {
                try {
                    for (int i = 1; i <= 10_000; i++) {
                        buffer.put(i);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            threads[4 + w] = new Thread(() -> {
                try {
                    for (int i = 0; i < 10_000; i++) {
                        sums[id] += buffer.take();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        for (Thread t : threads) {
            t.start();
        }
        for (Thread t : threads) {
            t.join(20_000);
        }
        return sums[0] + sums[1] + sums[2] + sums[3];
    }

    public static void main(String[] args) throws InterruptedException {
        long expected = 4 * (10_000L * 10_001 / 2);
        MonitorBuffer monitor = new MonitorBuffer(10);
        check(exercise(monitor) == expected, "wait/notifyAll: every item consumed once");
        check(monitor.largest <= 10, "producers were held back at the capacity");
        check(exercise(new ConditionBuffer(10)) == expected, "two conditions: the same result");

        boolean refused = false;
        try {
            new Object().wait();
        } catch (IllegalMonitorStateException e) {
            refused = true;
        }
        check(refused, "wait() without holding the monitor throws");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
