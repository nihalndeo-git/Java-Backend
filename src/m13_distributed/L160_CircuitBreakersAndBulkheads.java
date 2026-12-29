import java.util.*;
import java.util.concurrent.Semaphore;

/** L160: a circuit breaker state machine and a bulkhead. Run: ./run.sh 160 */
public class L160_CircuitBreakersAndBulkheads {

    static final class Breaker {
        enum State { CLOSED, OPEN, HALF_OPEN }

        State state = State.CLOSED;
        int failures = 0, calls = 0;
        long openedAt;

        String call(long now, boolean dependencyUp) {
            if (state == State.OPEN) {
                if (now - openedAt < 30) return "fallback";
                state = State.HALF_OPEN;
            }
            calls++;
            if (dependencyUp) {
                state = State.CLOSED;
                failures = 0;
                return "ok";
            }
            failures++;
            if (state == State.HALF_OPEN || failures >= 3) {
                state = State.OPEN;
                openedAt = now;
            }
            return "fallback";
        }
    }

    public static void main(String[] args) {
        var b = new Breaker();
        for (int t = 0; t < 3; t++) b.call(t, false);
        check(b.state == Breaker.State.OPEN, "three failures open it");
        for (int t = 3; t < 30; t++) b.call(t, false);
        check(b.calls == 3, "while open, the dependency is not touched");
        b.call(33, false);
        check(b.state == Breaker.State.OPEN && b.calls == 4, "one trial fails and it reopens");
        check(b.call(70, true).equals("ok") && b.state == Breaker.State.CLOSED, "a good trial closes it");

        Semaphore reports = new Semaphore(2), checkout = new Semaphore(2);
        reports.tryAcquire();
        reports.tryAcquire(); // both report slots are stuck on a slow dependency
        check(!reports.tryAcquire(), "a third report is turned away at once");
        check(checkout.tryAcquire(), "checkout still has its own capacity");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
