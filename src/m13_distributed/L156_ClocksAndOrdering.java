import java.util.*;

/** L156: vector clocks telling concurrent from ordered, and last-write-wins losing an update. Run: ./run.sh 156 */
public class L156_ClocksAndOrdering {

    static String compare(Map<String, Integer> a, Map<String, Integer> b) {
        boolean aBigger = false, bBigger = false;
        Set<String> nodes = new HashSet<>(a.keySet());
        nodes.addAll(b.keySet());
        for (String n : nodes) {
            int x = a.getOrDefault(n, 0), y = b.getOrDefault(n, 0);
            if (x > y) aBigger = true;
            if (y > x) bBigger = true;
        }
        if (aBigger && bBigger) return "concurrent";
        if (aBigger) return "after";
        return bBigger ? "before" : "equal";
    }

    record Write(String value, long wallClock) {}

    public static void main(String[] args) {
        check(compare(Map.of("A", 1), Map.of("A", 1, "B", 1)).equals("before"), "B's event followed A's");
        check(compare(Map.of("A", 2), Map.of("A", 1, "B", 1)).equals("concurrent"), "these two never saw each other");

        Write first = new Write("first", 1_000);   // server A, correct clock
        Write second = new Write("second", 900);   // written later, on a server running 200 ms slow
        Write winner = first.wallClock() > second.wallClock() ? first : second;
        check(winner.value().equals("first"), "last-write-wins threw away the newer value");

        long start = System.nanoTime();
        check(System.nanoTime() - start >= 0, "a monotonic duration never goes negative");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
