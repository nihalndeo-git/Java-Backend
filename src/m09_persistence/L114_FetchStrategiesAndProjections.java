import java.util.*;

/** L114: full objects against projections, measured. Run: ./run.sh 114 */
public class L114_FetchStrategiesAndProjections {

    record Order(long id, String customer, int total, String notes, String address) {}

    record Row(long id, int total) {}

    public static void main(String[] args) {
        List<Order> table = new ArrayList<>();
        for (int i = 0; i < 1_000; i++) {
            table.add(new Order(i, "c" + i, i % 50, "n".repeat(500), "a".repeat(200)));
        }
        long full = table.stream().mapToLong(o -> 8 + o.customer().length() + 4 + o.notes().length()
                + o.address().length()).sum();
        List<Row> rows = table.stream().map(o -> new Row(o.id(), o.total())).toList();
        long projected = rows.size() * 12L;
        System.out.println("  full " + full + " bytes, projected " + projected);
        check(full > projected * 50, "a list page needs a small part of the data");
        check(table.stream().filter(o -> o.total() > 48).count() == rows.stream().filter(r -> r.total() > 48).count(),
                "the answer is the same");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
