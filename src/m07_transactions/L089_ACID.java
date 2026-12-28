import java.util.*;

/** L089: atomicity with an undo log. Run: ./run.sh 89 */
public class L089_ACID {

    static final class Bank {
        final Map<String, Integer> balance = new HashMap<>(Map.of("asha", 100, "ben", 0));
        private final Deque<Runnable> undo = new ArrayDeque<>();

        void set(String who, int value) {
            int before = balance.get(who);
            undo.push(() -> balance.put(who, before));
            balance.put(who, value);
        }

        boolean transfer(int amount, boolean crashInTheMiddle) {
            undo.clear();
            try {
                set("ben", balance.get("ben") + amount);
                if (crashInTheMiddle) {
                    throw new IllegalStateException("crash");
                }
                if (balance.get("asha") < amount) {
                    throw new IllegalStateException("insufficient funds");
                }
                set("asha", balance.get("asha") - amount);
                return true;
            } catch (IllegalStateException e) {
                while (!undo.isEmpty()) {
                    undo.pop().run();
                }
                return false;
            }
        }
    }

    public static void main(String[] args) {
        Bank bank = new Bank();
        check(!bank.transfer(50, true), "the transfer fails half way");
        check(bank.balance.get("ben") == 0, "the credit was undone");
        check(!bank.transfer(500, false), "a rule is violated");
        check(bank.balance.get("asha") == 100, "nothing changed");
        check(bank.transfer(60, false) && bank.balance.get("asha") + bank.balance.get("ben") == 100,
                "money is moved, never created");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
