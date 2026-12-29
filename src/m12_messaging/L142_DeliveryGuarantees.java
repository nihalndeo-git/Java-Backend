import java.util.*;

/** L142: the same crash under both commit orders, then with deduplication. Run: ./run.sh 142 */
public class L142_DeliveryGuarantees {

    static final List<String> messages = List.of("m1", "m2", "m3", "m4");

    /** Runs a consumer that crashes once during the third message, then restarts. */
    static List<String> run(boolean commitFirst, Set<String> processed) {
        List<String> effects = new ArrayList<>();
        int offset = 0;
        boolean crashed = false;
        while (offset < messages.size()) {
            String m = messages.get(offset);
            boolean crashNow = m.equals("m3") && !crashed;
            if (commitFirst) {
                offset++;
                if (crashNow) {
                    crashed = true;
                    continue; // died before doing the work
                }
            }
            if (processed == null || processed.add(m)) effects.add(m);
            if (!commitFirst) {
                if (crashNow) {
                    crashed = true;
                    continue; // died before committing
                }
                offset++;
            }
        }
        return effects;
    }

    public static void main(String[] args) {
        List<String> atMost = run(true, null);
        check(atMost.equals(List.of("m1", "m2", "m4")), "commit first: m3 is lost");
        List<String> atLeast = run(false, null);
        check(atLeast.equals(List.of("m1", "m2", "m3", "m3", "m4")), "commit after: m3 happens twice");
        List<String> effective = run(false, new HashSet<>());
        check(effective.equals(messages), "commit after plus deduplication: each effect once");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
