import java.util.*;

/** L093: detecting a cycle in the wait-for graph. Run: ./run.sh 93 */
public class L093_DatabaseDeadlocks {

    static boolean hasCycle(Map<String, String> waitsFor) {
        for (String start : waitsFor.keySet()) {
            Set<String> seen = new HashSet<>();
            for (String at = start; at != null; at = waitsFor.get(at)) {
                if (!seen.add(at)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Both transactions want rows 1 and 2; returns who waits for whom after each took its first row. */
    static Map<String, String> run(int[] orderA, int[] orderB) {
        Map<Integer, String> owner = new HashMap<>();
        Map<String, String> waits = new HashMap<>();
        for (int step = 0; step < 2; step++) {
            for (var tx : Map.of("A", orderA, "B", orderB).entrySet().stream()
                    .sorted(Map.Entry.comparingByKey()).toList()) {
                if (waits.containsKey(tx.getKey())) {
                    continue;
                }
                String holder = owner.putIfAbsent(tx.getValue()[step], tx.getKey());
                if (holder != null && !holder.equals(tx.getKey())) {
                    waits.put(tx.getKey(), holder);
                }
            }
        }
        return waits;
    }

    public static void main(String[] args) {
        check(hasCycle(run(new int[] {1, 2}, new int[] {2, 1})), "opposite order: A and B wait for each other");
        Map<String, String> ordered = run(new int[] {1, 2}, new int[] {1, 2});
        check(!hasCycle(ordered) && ordered.equals(Map.of("B", "A")), "same order: B just waits for A");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
