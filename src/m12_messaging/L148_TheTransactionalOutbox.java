import java.util.*;

/** L148: the dual write losing an event, and an outbox that does not. Run: ./run.sh 148 */
public class L148_TheTransactionalOutbox {

    static final List<Integer> orders = new ArrayList<>();
    static final List<String> broker = new ArrayList<>();
    static final Deque<String> outbox = new ArrayDeque<>();

    static void dualWrite(int id, boolean crash) {
        orders.add(id);
        if (crash) return;
        broker.add("placed:" + id);
    }

    static void withOutbox(int id) {
        orders.add(id); // one transaction: both rows or neither
        outbox.add("placed:" + id);
    }

    static void relay(boolean crashBeforeMarking) {
        while (!outbox.isEmpty()) {
            broker.add(outbox.peek());
            if (crashBeforeMarking) return;
            outbox.poll();
        }
    }

    public static void main(String[] args) {
        dualWrite(1, true);
        check(orders.contains(1) && broker.isEmpty(), "the order exists and nobody was told");

        orders.clear();
        withOutbox(2);
        check(broker.isEmpty() && outbox.size() == 1, "after a crash the event is still in the table");
        relay(false);
        check(broker.equals(List.of("placed:2")) && outbox.isEmpty(), "the relay delivers it");

        broker.clear();
        withOutbox(3);
        relay(true);
        relay(false);
        check(broker.equals(List.of("placed:3", "placed:3")), "a relay crash can publish twice");
        check(new LinkedHashSet<>(broker).size() == 1, "an idempotent consumer sees one");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
