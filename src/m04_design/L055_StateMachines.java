import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/** L055: make forbidden situations impossible. Run: ./run.sh 55 */
public class L055_StateMachines {

    // ---------- BEFORE: one boolean per event ----------
    static final class FlagOrder {
        boolean paid;
        boolean shipped;
        boolean cancelled;

        void pay() { paid = true; }

        void ship() { shipped = true; }

        void cancel() { cancelled = true; }
    }

    // ---------- AFTER: one state and a table of what is allowed ----------
    enum Status { CREATED, PAID, SHIPPED, DELIVERED, CANCELLED }

    static final Map<Status, Set<Status>> ALLOWED = new EnumMap<>(Map.of(
            Status.CREATED, EnumSet.of(Status.PAID, Status.CANCELLED),
            Status.PAID, EnumSet.of(Status.SHIPPED, Status.CANCELLED),
            Status.SHIPPED, EnumSet.of(Status.DELIVERED),
            Status.DELIVERED, EnumSet.noneOf(Status.class),
            Status.CANCELLED, EnumSet.noneOf(Status.class)));

    static final class IllegalTransition extends RuntimeException {
        IllegalTransition(Status from, Status to) {
            super(from + " -> " + to);
        }
    }

    static final class Order {
        private final AtomicReference<Status> status = new AtomicReference<>(Status.CREATED);
        final List<String> history = new ArrayList<>();

        /** @return false if the order was already there (a repeated message), true if it moved. */
        boolean moveTo(Status to) {
            while (true) {
                Status from = status.get();
                if (from == to) {
                    return false;
                }
                if (!ALLOWED.get(from).contains(to)) {
                    throw new IllegalTransition(from, to);
                }
                if (status.compareAndSet(from, to)) { // in a database: UPDATE ... WHERE status = :from
                    synchronized (history) {
                        history.add(from + "->" + to);
                    }
                    return true;
                }
            }
        }

        Status status() {
            return status.get();
        }
    }

    // ---------- ALTERNATIVE: states as types, each with its own data ----------
    sealed interface Parcel permits Packed, Sent, Received {}

    record Packed(String address) implements Parcel {
        Sent send(String trackingId) {
            return new Sent(address, trackingId);
        }
    }

    record Sent(String address, String trackingId) implements Parcel {
        Received receive(String signature) {
            return new Received(trackingId, signature);
        }
    }

    record Received(String trackingId, String signature) implements Parcel {}

    static String describe(Parcel p) {
        return switch (p) { // no default: a new state gives a compile error here
            case Packed x -> "waiting in the warehouse";
            case Sent x -> "on its way, " + x.trackingId();
            case Received x -> "signed by " + x.signature();
        };
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- Flags allow nonsense --");
        var bad = new FlagOrder();
        bad.cancel();
        bad.ship();
        check(bad.cancelled && bad.shipped && !bad.paid, "cancelled, shipped and never paid: nobody complained");

        System.out.println("\n-- One status and a table --");
        var order = new Order();
        order.moveTo(Status.PAID);
        order.moveTo(Status.SHIPPED);
        check(order.history.equals(List.of("CREATED->PAID", "PAID->SHIPPED")), "history: " + order.history);
        String refused = "";
        try {
            order.moveTo(Status.CANCELLED);
        } catch (IllegalTransition e) {
            refused = e.getMessage();
        }
        check(refused.equals("SHIPPED -> CANCELLED") && order.status() == Status.SHIPPED, "refused, state unchanged");
        check(!order.moveTo(Status.SHIPPED) && order.history.size() == 2, "the same message twice does nothing");

        System.out.println("\n-- The table can be examined --");
        Set<Status> reachable = EnumSet.of(Status.CREATED);
        while (true) {
            var more = EnumSet.copyOf(reachable);
            reachable.forEach(s -> more.addAll(ALLOWED.get(s)));
            if (more.equals(reachable)) {
                break;
            }
            reachable = more;
        }
        check(reachable.equals(EnumSet.allOf(Status.class)), "every state is reachable");
        check(ALLOWED.values().stream().filter(Set::isEmpty).count() == 2, "exactly two final states");

        System.out.println("\n-- Ship and cancel at the same moment, 2000 times --");
        var broken = new AtomicInteger();
        try (var pool = Executors.newFixedThreadPool(2)) {
            for (int i = 0; i < 2_000; i++) {
                var o = new Order();
                o.moveTo(Status.PAID);
                var done = new CountDownLatch(2);
                var winners = new AtomicInteger();
                for (Status to : List.of(Status.SHIPPED, Status.CANCELLED)) {
                    pool.submit(() -> {
                        try {
                            if (o.moveTo(to)) {
                                winners.incrementAndGet();
                            }
                        } catch (IllegalTransition expected) {
                            // the other one was faster
                        } finally {
                            done.countDown();
                        }
                    });
                }
                done.await();
                if (winners.get() != 1) {
                    broken.incrementAndGet();
                }
            }
        }
        check(broken.get() == 0, "ship or cancel: always exactly one wins");

        System.out.println("\n-- States as types --");
        Parcel parcel = new Packed("Main St 1").send("T-77").receive("Ada");
        check(describe(parcel).equals("signed by Ada"), "a Packed parcel has no receive() method at all");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
