import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/** L040: cause a deadlock safely, then fix it two ways. Run: ./run.sh 40 */
public class L040_DeadlockLivelockAndStarvation {

    static final class Account {
        final int id;
        long balance = 10_000;
        final ReentrantLock lock = new ReentrantLock();

        Account(int id) {
            this.id = id;
        }
    }

    /** NAIVE order (from, then to). Waits at most 200 ms so the demonstration can end. */
    static boolean naive(Account from, Account to, CountDownLatch bothHoldFirst) {
        from.lock.lock();
        try {
            bothHoldFirst.countDown();
            bothHoldFirst.await();
            if (!to.lock.tryLock(200, TimeUnit.MILLISECONDS)) {
                return false; // with lock() instead, this would wait for ever
            }
            to.lock.unlock();
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            from.lock.unlock();
        }
    }

    static void move(Account from, Account to, long amount) {
        from.balance -= amount;
        to.balance += amount;
    }

    /** FIX 1: everyone locks in the same global order. */
    static void ordered(Account from, Account to, long amount) {
        Account first = from.id < to.id ? from : to;
        Account second = first == from ? to : from;
        first.lock.lock();
        try {
            second.lock.lock();
            try {
                move(from, to, amount);
            } finally {
                second.lock.unlock();
            }
        } finally {
            first.lock.unlock();
        }
    }

    /** FIX 2: take what you can, give it all back if not, wait a random moment. */
    static void backingOff(Account from, Account to, long amount) {
        while (true) {
            if (from.lock.tryLock()) {
                try {
                    if (to.lock.tryLock()) {
                        try {
                            move(from, to, amount);
                            return;
                        } finally {
                            to.lock.unlock();
                        }
                    }
                } finally {
                    from.lock.unlock();
                }
            }
            try {
                Thread.sleep(0, ThreadLocalRandom.current().nextInt(1_000, 50_000)); // randomness avoids livelock
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    interface Transfer {
        void apply(Account from, Account to, long amount);
    }

    static boolean opposite(Transfer transfer, Account a, Account b) throws InterruptedException {
        Thread one = new Thread(() -> {
            for (int i = 0; i < 2_000; i++) {
                transfer.apply(a, b, 1);
            }
        });
        Thread two = new Thread(() -> {
            for (int i = 0; i < 2_000; i++) {
                transfer.apply(b, a, 1);
            }
        });
        one.setDaemon(true);
        two.setDaemon(true);
        one.start();
        two.start();
        one.join(20_000);
        two.join(20_000);
        return !one.isAlive() && !two.isAlive();
    }

    public static void main(String[] args) throws InterruptedException {
        Account a = new Account(1);
        Account b = new Account(2);

        System.out.println("-- Opposite transfers, each locking its source first --");
        var latch = new CountDownLatch(2);
        boolean[] ok = new boolean[2];
        Thread one = new Thread(() -> ok[0] = naive(a, b, latch));
        Thread two = new Thread(() -> ok[1] = naive(b, a, latch));
        one.start();
        two.start();
        one.join();
        two.join();
        check(!ok[0] || !ok[1], "at least one could never get its second lock");

        System.out.println("\n-- Lock ordering --");
        check(opposite(L040_DeadlockLivelockAndStarvation::ordered, a, b), "4,000 opposite transfers finished");
        check(a.balance + b.balance == 20_000, "money conserved");

        System.out.println("\n-- tryLock with random back-off --");
        check(opposite(L040_DeadlockLivelockAndStarvation::backingOff, a, b), "also finished");
        check(a.balance + b.balance == 20_000, "money conserved");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
