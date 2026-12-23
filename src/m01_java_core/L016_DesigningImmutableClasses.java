import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/** L016: what it takes to make a class truly unchangeable. Run: ./run.sh 16 */
public class L016_DesigningImmutableClasses {

    /** Looks immutable: final fields, no setters. It is not. */
    static final class LeakyBooking {
        private final Date when;
        private final List<String> guests;

        LeakyBooking(Date when, List<String> guests) {
            this.when = when;
            this.guests = guests;
        }

        Date when() {
            return when;
        }

        List<String> guests() {
            return guests;
        }
    }

    static final class Booking {
        private final Date when;
        private final List<String> guests;

        Booking(Date when, List<String> guests) {
            this.when = new Date(when.getTime());  // copy IN
            this.guests = List.copyOf(guests);     // copy IN, unmodifiable
        }

        Date when() {
            return new Date(when.getTime());       // copy OUT, Date is mutable
        }

        List<String> guests() {
            return guests;                         // safe to share
        }

        Booking withGuest(String guest) {
            var more = new ArrayList<>(guests);
            more.add(guest);
            return new Booking(when, more);
        }
    }

    record Config(int timeoutMs, List<String> hosts) {
        Config {
            hosts = List.copyOf(hosts);
        }
    }

    public static void main(String[] args) {
        System.out.println("-- final fields are not enough --");
        Date date = new Date(1_000);
        List<String> guests = new ArrayList<>(List.of("ana"));
        LeakyBooking leaky = new LeakyBooking(date, guests);
        date.setTime(999_999);
        guests.add("intruder");
        leaky.guests().add("another");
        check(leaky.when().getTime() == 999_999, "the caller's Date changed the booking");
        check(leaky.guests().size() == 3, "so did the caller's list and the getter");

        System.out.println("\n-- Defensive copies --");
        date = new Date(1_000);
        guests = new ArrayList<>(List.of("ana"));
        Booking booking = new Booking(date, guests);
        date.setTime(999_999);
        guests.add("intruder");
        booking.when().setTime(5);
        check(booking.when().getTime() == 1_000, "the date is private again");
        check(booking.guests().equals(List.of("ana")), "and the list");
        Booking bigger = booking.withGuest("bo");
        check(booking.guests().size() == 1 && bigger.guests().size() == 2, "a change makes a new object");

        System.out.println("\n-- Swapping a whole configuration --");
        AtomicReference<Config> current = new AtomicReference<>(new Config(100, List.of("a")));
        Config inUse = current.get();
        current.set(new Config(500, List.of("b", "c")));
        check(inUse.timeoutMs() == 100 && inUse.hosts().equals(List.of("a")),
                "a request in progress keeps a consistent old view");
        check(current.get().timeoutMs() == 500, "new requests see the new one, all at once");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
