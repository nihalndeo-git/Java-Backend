import java.util.*;

/** L090: lost update and write skew, step by step. Run: ./run.sh 90 */
public class L090_IsolationLevelsAndAnomalies {

    public static void main(String[] args) {
        System.out.println("-- lost update --");
        Map<String, Integer> db = new HashMap<>(Map.of("stock", 10));
        int a = db.get("stock");
        int b = db.get("stock");
        db.put("stock", a - 1);
        db.put("stock", b - 1);
        check(db.get("stock") == 9, "two sales, stock fell by one");
        db.put("stock", 10);
        db.compute("stock", (k, v) -> v - 1);
        db.compute("stock", (k, v) -> v - 1);
        check(db.get("stock") == 8, "an atomic update loses nothing");

        System.out.println("\n-- write skew: at least one doctor must stay on call --");
        Map<String, Boolean> onCall = new HashMap<>(Map.of("asha", true, "ben", true));
        Map<String, Boolean> snapshotA = Map.copyOf(onCall);
        Map<String, Boolean> snapshotB = Map.copyOf(onCall);
        if (snapshotA.values().stream().filter(v -> v).count() >= 2) {
            onCall.put("asha", false);
        }
        if (snapshotB.values().stream().filter(v -> v).count() >= 2) {
            onCall.put("ben", false);
        }
        check(!onCall.containsValue(true), "both checked, both left: nobody is on call");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
