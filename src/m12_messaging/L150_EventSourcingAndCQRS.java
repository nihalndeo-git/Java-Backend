import java.util.*;

/** L150: state folded from events, an expected-version check, and a new projection. Run: ./run.sh 150 */
public class L150_EventSourcingAndCQRS {

    sealed interface Event permits Deposited, Withdrawn {}

    record Deposited(int amount) implements Event {}

    record Withdrawn(int amount) implements Event {}

    static final List<Event> stream = new ArrayList<>();

    static int balance(List<Event> events) {
        int total = 0;
        for (Event e : events) {
            total += switch (e) {
                case Deposited d -> d.amount();
                case Withdrawn w -> -w.amount();
            };
        }
        return total;
    }

    static boolean append(int expectedVersion, Event event) {
        if (stream.size() != expectedVersion) return false;
        stream.add(event);
        return true;
    }

    public static void main(String[] args) {
        check(append(0, new Deposited(100)), "first event");
        int seen = stream.size();
        check(append(seen, new Withdrawn(80)), "writer one withdraws 80");
        check(!append(seen, new Withdrawn(80)), "writer two decided on old state and is refused");
        check(balance(stream) == 20, "the balance is derived from the events");
        check(balance(stream.subList(0, 1)) == 100, "and so is the balance yesterday");

        append(stream.size(), new Deposited(5));
        long withdrawals = stream.stream().filter(e -> e instanceof Withdrawn).count();
        check(withdrawals == 1, "a report nobody planned for comes from replay");
        check(stream.size() == 3, "history is never edited");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
