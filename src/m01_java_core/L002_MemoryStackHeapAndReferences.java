import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/** L002: stack, heap and references, and the aliasing bug they cause. Run: ./run.sh 2 */
public class L002_MemoryStackHeapAndReferences {

    static final class Account {
        int balance;

        Account(int balance) {
            this.balance = balance;
        }
    }

    // --- Three versions of a class that owns a list ---------------------------------------

    /** NAIVE: keeps the caller's list and hands out its own. Anyone can change the order. */
    static final class NaiveOrder {
        private final List<String> items;

        NaiveOrder(List<String> items) {
            this.items = items;
        }

        List<String> items() {
            return items;
        }
    }

    /** BETTER: the getter returns a copy. The constructor still keeps the caller's list. */
    static final class BetterOrder {
        private final List<String> items;

        BetterOrder(List<String> items) {
            this.items = items;
        }

        List<String> items() {
            return new ArrayList<>(items);
        }
    }

    /** PRODUCTION: copy on the way in, unmodifiable on the way out. */
    static final class SafeOrder {
        private final List<String> items;

        SafeOrder(List<String> items) {
            this.items = List.copyOf(items); // a private, unmodifiable snapshot
        }

        List<String> items() {
            return items; // safe to share: nobody can change it
        }
    }

    public static void main(String[] args) {
        javaPassesValues();
        identityAndEquality();
        theAliasingBug();
        theStackIsSmall();
        garbageIsWhatCannotBeReached();
        System.out.println("All checks passed.");
    }

    static void javaPassesValues() {
        System.out.println("-- Pass by value --");
        Account a = new Account(100);
        Account b = new Account(500);

        swap(a, b);
        System.out.println("after swap: a=" + a.balance + " b=" + b.balance);
        check(a.balance == 100 && b.balance == 500, "swapping parameters swaps only the copies");

        deposit(a, 50);
        check(a.balance == 150, "the copy points at the same object, so changing the object is visible");

        reassign(a);
        check(a.balance == 150, "pointing the parameter elsewhere changes nothing for the caller");
    }

    static void swap(Account x, Account y) {
        Account temp = x;
        x = y;
        y = temp;
    }

    static void deposit(Account account, int amount) {
        account.balance += amount;
    }

    static void reassign(Account account) {
        account = new Account(0);
    }

    static void identityAndEquality() {
        System.out.println("\n-- == compares what the variable holds --");
        String built = new StringBuilder("pay").append("ment").toString();
        check(built != "payment", "two separate objects");
        check(built.equals("payment"), "with the same content");

        Integer small1 = 127, small2 = 127;
        Integer big1 = 128, big2 = 128;
        check(small1 == small2, "127 == 127: both come from the Integer cache");
        check(big1 != big2, "128 != 128 with ==: two boxes (default cache limit)");
        check(big1.equals(big2), "equals compares the numbers");
    }

    static void theAliasingBug() {
        System.out.println("\n-- Aliasing: two names, one object --");

        List<String> cart = new ArrayList<>(List.of("book"));
        NaiveOrder naive = new NaiveOrder(cart);
        cart.add("laptop");              // the order was "placed" already
        naive.items().add("phone");      // and a reader can edit it too
        System.out.println("naive : " + naive.items());
        check(naive.items().size() == 3, "NAIVE: the order changed from outside, twice");

        cart = new ArrayList<>(List.of("book"));
        BetterOrder better = new BetterOrder(cart);
        better.items().add("phone");
        check(better.items().size() == 1, "BETTER: editing the returned copy is harmless");
        cart.add("laptop");
        check(better.items().size() == 2, "BETTER: but the caller's list still edits the order");

        cart = new ArrayList<>(List.of("book"));
        SafeOrder safe = new SafeOrder(cart);
        cart.add("laptop");
        check(safe.items().equals(List.of("book")), "SAFE: later changes to the cart do not leak in");
        boolean rejected = false;
        try {
            safe.items().add("phone");
        } catch (UnsupportedOperationException e) {
            rejected = true;
        }
        check(rejected, "SAFE: the returned list cannot be modified");
    }

    static void theStackIsSmall() {
        System.out.println("\n-- Every call takes a stack frame --");
        int[] depth = {0};
        try {
            recurse(depth);
        } catch (StackOverflowError e) {
            System.out.println("StackOverflowError after " + depth[0] + " calls");
        }
        check(depth[0] > 1_000, "recursion depth is limited by the thread's stack size");
    }

    static void recurse(int[] depth) {
        depth[0]++;
        recurse(depth);
    }

    static void garbageIsWhatCannotBeReached() {
        System.out.println("\n-- Reachability --");
        Object session = new Object();
        WeakReference<Object> watcher = new WeakReference<>(session); // does not keep it alive

        System.gc();
        check(watcher.get() != null && session != null, "a strongly referenced object survives GC");

        session = null;
        for (int i = 0; i < 50 && watcher.get() != null; i++) {
            System.gc(); // only a request, hence the loop
        }
        check(watcher.get() == null, "once unreachable, it can be collected");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
