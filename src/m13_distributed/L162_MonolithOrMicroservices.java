import java.util.*;

/** L162: finding dependency cycles and the cost of synchronous chains. Run: ./run.sh 162 */
public class L162_MonolithOrMicroservices {

    static boolean cycle(Map<String, List<String>> deps) {
        Set<String> done = new HashSet<>(), path = new HashSet<>();
        return deps.keySet().stream().anyMatch(n -> visit(n, deps, done, path));
    }

    static boolean visit(String n, Map<String, List<String>> deps, Set<String> done, Set<String> path) {
        if (path.contains(n)) return true;
        if (!done.add(n)) return false;
        path.add(n);
        for (String next : deps.getOrDefault(n, List.of())) {
            if (visit(next, deps, done, path)) return true;
        }
        path.remove(n);
        return false;
    }

    public static void main(String[] args) {
        Map<String, List<String>> clean = Map.of(
                "orders", List.of("catalogue", "payments"),
                "payments", List.of("ledger"),
                "catalogue", List.of());
        check(!cycle(clean), "one-way dependencies can be split apart");

        Map<String, List<String>> tangled = new HashMap<>(clean);
        tangled.put("ledger", List.of("orders"));
        check(cycle(tangled), "a cycle means these modules must change and deploy together");

        double inProcess = 4 * 0.001, overNetwork = 4 * 2.0;
        check(overNetwork / inProcess > 1000, "four hops cost milliseconds instead of microseconds");
        check(Math.pow(0.999, 4) < 0.9961, "and the chain is less available than any single service");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
