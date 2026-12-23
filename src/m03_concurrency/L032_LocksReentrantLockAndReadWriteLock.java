import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.locks.StampedLock;

/** L032: tryLock, interruptible waiting, read/write locks and optimistic reads. Run: ./run.sh 32 */
public class L032_LocksReentrantLockAndReadWriteLock {

    static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Starts a thread that takes the lock and keeps it until released. */
    static CountDownLatch hold(ReentrantLock lock) throws InterruptedException {
        var taken = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        new Thread(() -> {
            lock.lock();
            try {
                taken.countDown();
                release.await();
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } finally {
                lock.unlock(); // always in finally
            }
        }).start();
        taken.await();
        return release;
    }

    static long fourReaders(Runnable read) throws InterruptedException {
        long start = System.nanoTime();
        Thread[] threads = new Thread[4];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(read);
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("-- Give up instead of waiting forever --");
        ReentrantLock lock = new ReentrantLock();
        CountDownLatch release = hold(lock);
        check(!lock.tryLock(), "tryLock returns at once");
        check(!lock.tryLock(100, TimeUnit.MILLISECONDS), "or waits a limited time");

        boolean[] interrupted = {false};
        Thread waiter = new Thread(() -> {
            try {
                lock.lockInterruptibly();
                lock.unlock();
            } catch (InterruptedException e) {
                interrupted[0] = true;
            }
        });
        waiter.start();
        sleep(50);
        waiter.interrupt();
        waiter.join(1_000);
        check(interrupted[0], "a thread waiting for this lock can be cancelled");
        release.countDown();
        sleep(20);

        lock.lock();
        lock.lock();
        check(lock.getHoldCount() == 2, "reentrant: unlock as many times as you lock");
        lock.unlock();
        lock.unlock();

        System.out.println("\n-- Many readers --");
        ReentrantLock exclusive = new ReentrantLock();
        ReentrantReadWriteLock readWrite = new ReentrantReadWriteLock();
        long oneAtATime = fourReaders(() -> {
            exclusive.lock();
            try {
                sleep(100);
            } finally {
                exclusive.unlock();
            }
        });
        long together = fourReaders(() -> {
            readWrite.readLock().lock();
            try {
                sleep(100);
            } finally {
                readWrite.readLock().unlock();
            }
        });
        System.out.println("exclusive " + oneAtATime + " ms, read lock " + together + " ms");
        check(oneAtATime >= 390 && together < 300, "readers share, so they run together");

        readWrite.readLock().lock();
        check(!readWrite.writeLock().tryLock(), "a read lock cannot be upgraded to a write lock");
        readWrite.readLock().unlock();

        System.out.println("\n-- StampedLock: read without locking, then check --");
        StampedLock stamped = new StampedLock();
        Map<String, Integer> prices = new HashMap<>(Map.of("pen", 10));
        long stamp = stamped.tryOptimisticRead();
        int seen = prices.get("pen");
        check(stamped.validate(stamp) && seen == 10, "no writer in between: the read is good");
        stamp = stamped.tryOptimisticRead();
        long write = stamped.writeLock();
        prices.put("pen", 12);
        stamped.unlockWrite(write);
        check(!stamped.validate(stamp), "a writer came: read again under a read lock");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
