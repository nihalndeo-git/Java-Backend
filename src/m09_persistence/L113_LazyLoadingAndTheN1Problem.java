import java.util.*;

/** L113: counting queries: lazy loop, join and batching. Run: ./run.sh 113 */
public class L113_LazyLoadingAndTheN1Problem {

    static int queries;
    static final int ORDERS = 100;

    static List<Integer> loadOrders() {
        queries++;
        return java.util.stream.IntStream.range(0, ORDERS).boxed().toList();
    }

    static String loadCustomer(int order) {
        queries++;
        return "c" + order;
    }

    static Map<Integer, String> loadCustomers(List<Integer> orders) {
        queries++;
        Map<Integer, String> out = new HashMap<>();
        orders.forEach(o -> out.put(o, "c" + o));
        return out;
    }

    public static void main(String[] args) {
        queries = 0;
        loadOrders().forEach(o -> loadCustomer(o));
        check(queries == 101, "lazy access in a loop: 101 queries");

        queries = 0;
        List<Integer> orders = loadOrders();
        for (int i = 0; i < orders.size(); i += 25) {
            loadCustomers(orders.subList(i, i + 25));
        }
        check(queries == 5, "batch size 25: 5 queries");

        queries = 0;
        queries++; // one select ... join fetch
        check(queries == 1, "fetch join: one");

        int itemsPerOrder = 3;
        check(ORDERS * itemsPerOrder == 300, "but joining a collection returns 300 rows for 100 orders");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
