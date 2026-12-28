import java.util.*;

/** L110: testing with a fake gateway and a fixed clock. Run: ./run.sh 110 */
public class L110_TestingSpringApplications {

    interface Gateway {
        boolean charge(int cents);
    }

    static final class Checkout {
        private final Gateway gateway;
        private final java.time.Clock clock;

        Checkout(Gateway gateway, java.time.Clock clock) {
            this.gateway = gateway;
            this.clock = clock;
        }

        String pay(int cents, java.time.Instant expires) {
            if (!clock.instant().isBefore(expires)) {
                return "expired";
            }
            return gateway.charge(cents) ? "paid" : "declined";
        }
    }

    public static void main(String[] args) {
        var now = java.time.Instant.parse("2026-01-01T10:00:00Z");
        var clock = java.time.Clock.fixed(now, java.time.ZoneOffset.UTC);
        List<Integer> charged = new ArrayList<>();
        Checkout ok = new Checkout(c -> charged.add(c), clock);
        check(ok.pay(500, now.plusSeconds(1)).equals("paid") && charged.equals(List.of(500)), "happy path with a fake");
        check(ok.pay(500, now).equals("expired"), "exactly at the limit counts as expired");
        check(charged.size() == 1, "and nothing was charged");
        check(new Checkout(c -> false, clock).pay(1, now.plusSeconds(9)).equals("declined"), "a declining gateway");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
