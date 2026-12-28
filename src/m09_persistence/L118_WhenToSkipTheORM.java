import java.util.*;

/** L118: a bulk update behind the back of a cache. Run: ./run.sh 118 */
public class L118_WhenToSkipTheORM {

    static final Map<Integer, Integer> TABLE = new HashMap<>();
    static final Map<Integer, Integer> CONTEXT = new HashMap<>();
    static int statements;

    static int find(int id) {
        return CONTEXT.computeIfAbsent(id, k -> {
            statements++;
            return TABLE.get(k);
        });
    }

    public static void main(String[] args) {
        for (int i = 0; i < 1_000; i++) {
            TABLE.put(i, 100);
        }
        for (int i = 0; i < 1_000; i++) {
            find(i);
            statements++; // one update each
        }
        check(statements == 2_000, "entity by entity: 2,000 statements");

        TABLE.replaceAll((id, price) -> price + 10); // UPDATE product SET price = price + 10
        statements = 1;
        check(find(5) == 100, "the context still holds the old price");
        CONTEXT.clear();
        check(find(5) == 110, "after clear it is read again");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
