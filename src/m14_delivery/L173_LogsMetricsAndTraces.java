import java.util.*;
import java.util.stream.Collectors;

/** L173: spans with a shared trace id, redacted logs and label cardinality. Run: ./run.sh 173 */
public class L173_LogsMetricsAndTraces {

    record Span(String trace, String name, String parent, int millis) {}

    static String log(String trace, String message) {
        String safe = message.replaceAll("(password|token)=\\S+", "$1=***");
        return "{\"traceId\":\"" + trace + "\",\"msg\":\"" + safe + "\"}";
    }

    public static void main(String[] args) {
        String trace = "4bf92f35";
        List<Span> spans = List.of(
                new Span(trace, "gateway", null, 520),
                new Span(trace, "orders", "gateway", 500),
                new Span(trace, "db.query", "orders", 470),
                new Span(trace, "render", "orders", 10));
        Set<String> parents = spans.stream().map(Span::parent).filter(Objects::nonNull).collect(Collectors.toSet());
        Span slowest = spans.stream().filter(s -> !parents.contains(s.name()))
                .max(Comparator.comparingInt(Span::millis)).orElseThrow();
        check(slowest.name().equals("db.query"), "the trace points at the query");

        String line = log(trace, "login failed password=hunter2 user=7");
        System.out.println(line);
        check(!line.contains("hunter2") && line.contains(trace), "redacted, and still joinable");

        Set<String> byRoute = new HashSet<>(), byUser = new HashSet<>();
        for (int i = 0; i < 100_000; i++) {
            byRoute.add("route=/r" + i % 20);
            byUser.add("user=" + i);
        }
        check(byRoute.size() == 20 && byUser.size() == 100_000, "a user label makes 100,000 series");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
