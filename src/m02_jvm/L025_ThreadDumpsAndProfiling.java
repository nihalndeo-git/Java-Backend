import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.locks.LockSupport;

/** L025: thread states, finding a deadlock and finding the thread that burns CPU. Run: ./run.sh 25 */
public class L025_ThreadDumpsAndProfiling {

    static final Object ACCOUNTS = new Object();
    static final Object AUDIT = new Object();

    static Thread daemon(String name, Runnable work) {
        Thread thread = new Thread(work, name);
        thread.setDaemon(true); // lets the program exit although some threads never finish
        thread.start();
        return thread;
    }

    static void lockBoth(Object first, Object second, CountDownLatch bothHoldOne) {
        synchronized (first) {
            bothHoldOne.countDown();
            try {
                bothHoldOne.await();
            } catch (InterruptedException e) {
                return;
            }
            synchronized (second) {
                System.out.println("never printed");
            }
        }
    }

    static volatile double sink;

    public static void main(String[] args) throws InterruptedException {
        var latch = new CountDownLatch(2);
        Thread transfer = daemon("transfer-worker", () -> lockBoth(ACCOUNTS, AUDIT, latch));
        Thread report = daemon("report-worker", () -> lockBoth(AUDIT, ACCOUNTS, latch));
        Thread sleeper = daemon("sleeper", () -> LockSupport.parkNanos(60_000_000_000L));
        Thread waiter = daemon("waiter", LockSupport::park);
        Thread busy = daemon("busy-loop", () -> {
            double x = 0;
            while (true) {
                x += Math.sqrt(x + 1);
                sink = x;
            }
        });
        Thread.sleep(500);

        System.out.println("-- States --");
        for (Thread t : new Thread[] {transfer, report, sleeper, waiter, busy}) {
            System.out.printf("  %-16s %s%n", t.getName(), t.getState());
        }
        check(transfer.getState() == Thread.State.BLOCKED, "BLOCKED: waiting for a monitor");
        check(sleeper.getState() == Thread.State.TIMED_WAITING, "TIMED_WAITING: waiting with a time limit");
        check(waiter.getState() == Thread.State.WAITING, "WAITING: until someone wakes it");
        check(busy.getState() == Thread.State.RUNNABLE, "RUNNABLE: running or ready to run");

        System.out.println("\n-- Deadlock detection --");
        ThreadMXBean threads = ManagementFactory.getThreadMXBean();
        long[] deadlocked = threads.findDeadlockedThreads();
        check(deadlocked != null && deadlocked.length == 2, "the JVM can name the cycle");
        for (ThreadInfo info : threads.getThreadInfo(deadlocked, true, true)) {
            System.out.println("  " + info.getThreadName() + " waits for a lock held by " + info.getLockOwnerName());
        }

        System.out.println("\n-- Which thread is using the CPU? --");
        long busyNanos = threads.getThreadCpuTime(busy.threadId());
        long sleeperNanos = threads.getThreadCpuTime(sleeper.threadId());
        System.out.println("busy-loop " + busyNanos / 1_000_000 + " ms of CPU, sleeper "
                + sleeperNanos / 1_000_000 + " ms");
        check(busyNanos > sleeperNanos * 10, "sampling CPU per thread finds the hot one");
        check(Arrays.stream(threads.getThreadInfo(new long[] {busy.threadId()}, 5))
                .allMatch(i -> i.getStackTrace().length > 0), "and its stack says where it is");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
