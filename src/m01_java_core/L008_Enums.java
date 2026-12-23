import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** L008: enums as real classes, a state machine, and the ordinal trap. Run: ./run.sh 8 */
public class L008_Enums {

    enum OrderStatus {
        CREATED, PAID, SHIPPED, DELIVERED, CANCELLED;

        Set<OrderStatus> next() {
            return switch (this) {
                case CREATED -> EnumSet.of(PAID, CANCELLED);
                case PAID -> EnumSet.of(SHIPPED, CANCELLED);
                case SHIPPED -> EnumSet.of(DELIVERED);
                case DELIVERED, CANCELLED -> EnumSet.noneOf(OrderStatus.class);
            };
        }

        OrderStatus moveTo(OrderStatus target) {
            if (!next().contains(target)) {
                throw new IllegalStateException(this + " cannot become " + target);
            }
            return target;
        }
    }

    /** Each constant has a stable code for storage and its own data. */
    enum Plan {
        FREE("F", 100), PRO("P", 10_000), ENTERPRISE("E", 1_000_000);

        private static final Map<String, Plan> BY_CODE = new HashMap<>();
        static {
            for (Plan plan : values()) {
                BY_CODE.put(plan.code, plan);
            }
        }

        final String code;
        final int requestsPerDay;

        Plan(String code, int requestsPerDay) {
            this.code = code;
            this.requestsPerDay = requestsPerDay;
        }

        static Optional<Plan> fromCode(String code) {
            return Optional.ofNullable(BY_CODE.get(code));
        }
    }

    enum Operation {
        ADD {
            long apply(long a, long b) {
                return a + b;
            }
        },
        MULTIPLY {
            long apply(long a, long b) {
                return a * b;
            }
        };

        abstract long apply(long a, long b);
    }

    // The same enum in two releases of a service.
    enum StatusV1 { CREATED, PAID, SHIPPED }

    enum StatusV2 { CREATED, AWAITING_PAYMENT, PAID, SHIPPED }

    public static void main(String[] args) {
        System.out.println("-- State machine --");
        OrderStatus status = OrderStatus.CREATED.moveTo(OrderStatus.PAID).moveTo(OrderStatus.SHIPPED);
        check(status == OrderStatus.SHIPPED, "a legal path");
        check(fails(() -> OrderStatus.SHIPPED.moveTo(OrderStatus.CANCELLED)), "cannot cancel after shipping");
        check(OrderStatus.DELIVERED.next().isEmpty(), "DELIVERED is final");

        System.out.println("\n-- The ordinal trap --");
        int stored = StatusV1.PAID.ordinal(); // saved by the old release
        StatusV2 readBack = StatusV2.values()[stored];
        System.out.println("stored " + stored + " meant PAID, now reads as " + readBack);
        check(readBack == StatusV2.AWAITING_PAYMENT, "a paid order is now unpaid");
        check(StatusV2.valueOf(StatusV1.PAID.name()) == StatusV2.PAID, "storing the name survives");

        System.out.println("\n-- Data, lookup and unknown input --");
        check(Plan.fromCode("P").orElseThrow() == Plan.PRO, "lookup by stable code");
        check(Plan.fromCode("Z").isEmpty(), "unknown code is handled, not thrown");
        check(fails(() -> OrderStatus.valueOf("REFUNDED")), "valueOf throws on unknown text");
        check(Operation.MULTIPLY.apply(6, 7) == 42, "behaviour per constant");

        System.out.println("\n-- Enum collections --");
        Map<OrderStatus, Integer> counts = new EnumMap<>(OrderStatus.class);
        counts.put(OrderStatus.SHIPPED, 3);
        counts.put(OrderStatus.CREATED, 9);
        System.out.println(counts);
        check(counts.keySet().iterator().next() == OrderStatus.CREATED, "EnumMap iterates in declaration order");
        check(OrderStatus.values() != OrderStatus.values(), "values() returns a new array every call");
        System.out.println("All checks passed.");
    }

    static boolean fails(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalStateException | IllegalArgumentException e) {
            return true;
        }
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
