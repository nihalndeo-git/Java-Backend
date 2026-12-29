import java.util.*;
import java.util.function.*;

/** L147: deduplicating in the same transaction as the change. Run: ./run.sh 147 */
public class L147_IdempotentConsumers {

    static final class Database {
        int balance = 100;
        final Set<String> processed = new HashSet<>();

        /** All or nothing, like one SQL transaction. */
        boolean apply(String id, int amount, boolean crash) {
            int newBalance = balance - amount;
            if (processed.contains(id)) return false;
            if (crash) throw new IllegalStateException("crashed before commit");
            processed.add(id);
            balance = newBalance;
            return true;
        }
    }

    public static void main(String[] args) {
        int naive = 100;
        for (String id : List.of("evt-9", "evt-9")) naive -= 10;
        check(naive == 80, "a redelivery charged twice");

        var db = new Database();
        check(db.apply("evt-9", 10, false), "first delivery applies");
        check(!db.apply("evt-9", 10, false) && db.balance == 90, "the second changes nothing");

        try {
            db.apply("evt-10", 10, true);
        } catch (IllegalStateException e) {
            System.out.println("  " + e.getMessage());
        }
        check(db.balance == 90 && !db.processed.contains("evt-10"), "a crash leaves neither half");
        check(db.apply("evt-10", 10, false) && db.balance == 80, "so the retry works");

        Map<String, Integer> version = new HashMap<>();
        Map<String, String> address = new HashMap<>();
        BiConsumer<Integer, String> update = (v, a) -> {
            if (v > version.getOrDefault("u1", 0)) {
                version.put("u1", v);
                address.put("u1", a);
            }
        };
        update.accept(2, "new street");
        update.accept(1, "old street");
        check(address.get("u1").equals("new street"), "a late older event is ignored");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
