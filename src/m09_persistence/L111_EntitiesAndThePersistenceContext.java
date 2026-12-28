import java.util.*;

/** L111: a tiny persistence context: identity map and dirty checking. Run: ./run.sh 111 */
public class L111_EntitiesAndThePersistenceContext {

    static final class Order {
        final long id;
        String status;

        Order(long id, String status) {
            this.id = id;
            this.status = status;
        }
    }

    static final Map<Long, String> TABLE = new HashMap<>(Map.of(1L, "NEW"));
    static final List<String> SQL = new ArrayList<>();

    static final class Context {
        private final Map<Long, Order> managed = new HashMap<>();
        private final Map<Long, String> snapshot = new HashMap<>();

        Order find(long id) {
            return managed.computeIfAbsent(id, k -> {
                SQL.add("select " + k);
                snapshot.put(k, TABLE.get(k));
                return new Order(k, TABLE.get(k));
            });
        }

        void flush() {
            managed.forEach((id, o) -> {
                if (!o.status.equals(snapshot.get(id))) {
                    SQL.add("update " + id);
                    TABLE.put(id, o.status);
                    snapshot.put(id, o.status);
                }
            });
        }
    }

    public static void main(String[] args) {
        Context context = new Context();
        Order order = context.find(1);
        check(context.find(1) == order && SQL.size() == 1, "same object, one select");
        order.status = "SHIPPED";
        check(TABLE.get(1L).equals("NEW"), "no SQL at the moment of the change");
        context.flush();
        check(TABLE.get(1L).equals("SHIPPED") && SQL.get(1).equals("update 1"), "dirty checking wrote it");
        context.flush();
        check(SQL.size() == 2, "nothing changed: no second update");

        Order detached = order; // the context ends here
        context = new Context();
        detached.status = "CANCELLED";
        context.flush();
        check(TABLE.get(1L).equals("SHIPPED"), "a detached object is not tracked");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
