import java.util.*;

/** L109: health groups and a tagged counter. Run: ./run.sh 109 */
public class L109_Actuator {

    record Component(String name, boolean up, boolean external) {}

    static boolean liveness(List<Component> parts) {
        return parts.stream().filter(c -> !c.external()).allMatch(Component::up);
    }

    static boolean readiness(List<Component> parts) {
        return parts.stream().allMatch(Component::up);
    }

    static final Map<String, Integer> SERIES = new HashMap<>();

    static void count(String metric, String tag) {
        SERIES.merge(metric + "{" + tag + "}", 1, Integer::sum);
    }

    public static void main(String[] args) {
        List<Component> dbDown = List.of(new Component("process", true, false), new Component("db", false, true));
        check(liveness(dbDown), "the database is down, but do not restart the application");
        check(!readiness(dbDown), "stop sending it traffic");

        for (int i = 0; i < 10_000; i++) {
            count("orders.placed", "channel=" + (i % 2 == 0 ? "web" : "app"));
        }
        check(SERIES.size() == 2, "a small set of tag values: two series");
        for (int i = 0; i < 10_000; i++) {
            count("orders.by_user", "user=" + i);
        }
        check(SERIES.size() == 10_002, "a user tag: one series per user");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
