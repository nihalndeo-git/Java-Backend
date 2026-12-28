import java.util.*;

/** L094: crash recovery from a write-ahead log. Run: ./run.sh 94 */
public class L094_WriteAheadLoggingAndDurability {

    static Map<String, String> recover(List<String> log) {
        Set<String> committed = new HashSet<>();
        for (String record : log) {
            if (record.endsWith(" COMMIT")) {
                committed.add(record.split(" ")[0]);
            }
        }
        Map<String, String> data = new HashMap<>();
        for (String record : log) {
            String[] p = record.split(" ");
            if (p.length == 3 && committed.contains(p[0])) {
                data.put(p[1], p[2]);
            }
        }
        return data;
    }

    public static void main(String[] args) {
        List<String> log = List.of("tx1 x 5", "tx2 y 9", "tx1 COMMIT", "tx2 x 7");
        Map<String, String> data = recover(log);
        check(data.equals(Map.of("x", "5")), "committed work survives, the rest does not appear");
        check(recover(log).equals(data), "replaying again gives the same result");
        check(recover(log.subList(0, 2)).isEmpty(), "crash before the commit record: nothing happened");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
