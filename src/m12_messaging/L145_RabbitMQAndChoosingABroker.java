import java.util.*;
import java.util.function.*;

/** L145: topic exchange routing with * and # wildcards. Run: ./run.sh 145 */
public class L145_RabbitMQAndChoosingABroker {

    static boolean matches(String pattern, String key) {
        return match(pattern.split("\\."), 0, key.split("\\."), 0);
    }

    static boolean match(String[] p, int i, String[] k, int j) {
        if (i == p.length) return j == k.length;
        if (p[i].equals("#")) return match(p, i + 1, k, j) || (j < k.length && match(p, i, k, j + 1));
        return j < k.length && (p[i].equals("*") || p[i].equals(k[j])) && match(p, i + 1, k, j + 1);
    }

    public static void main(String[] args) {
        Map<String, String> bindings = new LinkedHashMap<>();
        bindings.put("billing", "order.*.paid");
        bindings.put("audit", "order.#");
        bindings.put("alerts", "#.failed");

        Function<String, List<String>> route = key -> bindings.entrySet().stream()
                .filter(b -> matches(b.getValue(), key)).map(Map.Entry::getKey).toList();

        check(route.apply("order.eu.paid").equals(List.of("billing", "audit")), "paid orders reach billing and audit");
        check(route.apply("order.eu.de.paid").equals(List.of("audit")), "* matches exactly one word");
        check(route.apply("payment.card.failed").equals(List.of("alerts")), "failures reach alerts");
        check(route.apply("order").equals(List.of("audit")), "# also matches nothing");
        check(route.apply("user.signup").isEmpty(), "an unmatched message goes nowhere");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
