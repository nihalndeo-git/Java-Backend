import java.util.*;

/** L161: a registry with heartbeats and a thin gateway routing to healthy instances. Run: ./run.sh 161 */
public class L161_ServiceDiscoveryAndAPIGateways {

    static final Map<String, Map<String, Long>> registry = new HashMap<>(); // service -> instance -> last heartbeat
    static int turn = 0;

    static void heartbeat(String service, String instance, long now) {
        registry.computeIfAbsent(service, s -> new TreeMap<>()).put(instance, now);
    }

    static Optional<String> pick(String service, long now) {
        List<String> healthy = registry.getOrDefault(service, Map.of()).entrySet().stream()
                .filter(e -> now - e.getValue() <= 10).map(Map.Entry::getKey).toList();
        return healthy.isEmpty() ? Optional.empty() : Optional.of(healthy.get(turn++ % healthy.size()));
    }

    static String gateway(String path, String token, long now) {
        if (token == null) return "401";
        String service = path.split("/")[1];
        return pick(service, now).map(i -> "200 from " + i).orElse("503");
    }

    public static void main(String[] args) {
        heartbeat("orders", "orders-1", 0);
        heartbeat("orders", "orders-2", 0);
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 4; i++) seen.add(gateway("/orders/1", "t", 5));
        check(seen.size() == 2, "requests spread over both instances");

        heartbeat("orders", "orders-2", 20);
        for (int i = 0; i < 4; i++)
            check(gateway("/orders/1", "t", 25).equals("200 from orders-2"), "the silent instance is skipped");
        check(gateway("/orders/1", null, 25).equals("401"), "no token stops at the front door");
        check(gateway("/billing/1", "t", 25).equals("503"), "no healthy instance gives 503");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
