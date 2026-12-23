/** L029: what synchronized locks, reentrancy, and what two methods can or cannot do at once. Run: ./run.sh 29 */
public class L029_SynchronizedAndMonitors {

    static final class Account {
        private long balance;

        synchronized void deposit(long amount) {
            balance += amount;
        }

        synchronized void depositTwice(long amount) {
            deposit(amount); // already holding this lock: reentrant
            deposit(amount);
        }

        synchronized long balance() {
            return balance;
        }
    }

    static final class Slow {
        synchronized void instanceWork() {
            sleep(150);
        }

        static synchronized void classWork() {
            sleep(150);
        }

        private final Object stats = new Object();

        void statsWork() {
            synchronized (stats) {
                sleep(150);
            }
        }
    }

    static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Runs both at once and returns the total time in ms. */
    static long both(Runnable a, Runnable b) throws InterruptedException {
        long start = System.nanoTime();
        Thread ta = new Thread(a);
        Thread tb = new Thread(b);
        ta.start();
        tb.start();
        ta.join();
        tb.join();
        return (System.nanoTime() - start) / 1_000_000;
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("-- Mutual exclusion and reentrancy --");
        Account account = new Account();
        both(() -> {
            for (int i = 0; i < 100_000; i++) {
                account.deposit(1);
            }
        }, () -> {
            for (int i = 0; i < 100_000; i++) {
                account.deposit(1);
            }
        });
        check(account.balance() == 200_000, "one thread at a time, nothing lost");
        account.depositTwice(5);
        check(account.balance() == 200_010, "a thread may re-enter a lock it holds");

        System.out.println("\n-- Which lock is it? --");
        Slow one = new Slow();
        Slow two = new Slow();
        long sameObject = both(one::instanceWork, one::instanceWork);
        long twoObjects = both(one::instanceWork, two::instanceWork);
        long instanceAndClass = both(one::instanceWork, Slow::classWork);
        long differentLocks = both(one::instanceWork, one::statsWork);
        long classOnTwo = both(Slow::classWork, Slow::classWork);
        System.out.println("same object " + sameObject + ", two objects " + twoObjects + ", instance+static "
                + instanceAndClass + ", different locks " + differentLocks + ", static+static " + classOnTwo);
        check(sameObject >= 290, "same monitor: one after the other");
        check(twoObjects < 290, "different objects: in parallel");
        check(instanceAndClass < 290, "static locks the Class object, a different monitor");
        check(differentLocks < 290, "a private lock object guards separate state");
        check(classOnTwo >= 290, "static synchronized methods share one monitor");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
