import java.util.*;

/** L115: turning method names into filters, and failing early on typos. Run: ./run.sh 115 */
public class L115_SpringDataRepositories {

    record Order(long id, String status, int total) {}

    static java.util.function.BiPredicate<Order, Object[]> derive(String name) {
        if (!name.startsWith("findBy")) {
            throw new IllegalArgumentException("not a query method: " + name);
        }
        java.util.function.BiPredicate<Order, Object[]> all = (o, a) -> true;
        String[] parts = name.substring(6).split("And");
        for (int i = 0; i < parts.length; i++) {
            int arg = i;
            java.util.function.BiPredicate<Order, Object[]> next = switch (parts[i]) {
                case "Status" -> (o, a) -> o.status().equals(a[arg]);
                case "TotalGreaterThan" -> (o, a) -> o.total() > (Integer) a[arg];
                default -> throw new IllegalArgumentException("no property in " + parts[i]);
            };
            all = all.and(next);
        }
        return all;
    }

    public static void main(String[] args) {
        List<Order> table = List.of(new Order(1, "NEW", 50), new Order(2, "NEW", 500), new Order(3, "PAID", 900));
        var query = derive("findByStatusAndTotalGreaterThan");
        List<Long> ids = table.stream().filter(o -> query.test(o, new Object[] {"NEW", 100}))
                .map(Order::id).toList();
        check(ids.equals(List.of(2L)), "built from the method name");
        boolean failed = false;
        try {
            derive("findByStatsu");
        } catch (IllegalArgumentException e) {
            failed = true;
        }
        check(failed, "a typo fails when the repository is built, not at three in the morning");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
