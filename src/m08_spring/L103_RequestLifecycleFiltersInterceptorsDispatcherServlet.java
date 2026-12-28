import java.util.*;

/** L103: a filter chain: order, short-circuit and cleanup. Run: ./run.sh 103 */
public class L103_RequestLifecycleFiltersInterceptorsDispatcherServlet {

    interface Filter {
        void apply(Map<String, String> request, List<String> trace, Runnable next);
    }

    static final ThreadLocal<String> CONTEXT = new ThreadLocal<>();

    static List<String> run(List<Filter> filters, Map<String, String> request) {
        List<String> trace = new ArrayList<>();
        step(filters, 0, request, trace);
        return trace;
    }

    static void step(List<Filter> filters, int i, Map<String, String> request, List<String> trace) {
        if (i == filters.size()) {
            trace.add("controller");
        } else {
            filters.get(i).apply(request, trace, () -> step(filters, i + 1, request, trace));
        }
    }

    public static void main(String[] args) {
        Filter logging = (req, trace, next) -> {
            CONTEXT.set(req.get("id"));
            trace.add("log-in");
            try {
                next.run();
                trace.add("log-out");
            } finally {
                CONTEXT.remove();
            }
        };
        Filter auth = (req, trace, next) -> {
            if (!req.containsKey("token")) {
                trace.add("401");
                return;
            }
            next.run();
        };
        List<Filter> chain = List.of(logging, auth);
        check(run(chain, Map.of("id", "r1", "token", "t")).equals(List.of("log-in", "controller", "log-out")),
                "in, controller, out");
        check(run(chain, Map.of("id", "r2")).equals(List.of("log-in", "401", "log-out")),
                "rejected before the controller, still logged");
        check(run(List.of(auth, logging), Map.of("id", "r3")).equals(List.of("401")), "wrong order: not logged");
        check(CONTEXT.get() == null, "nothing left on the thread for the next request");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
