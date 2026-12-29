import java.util.*;
import java.util.concurrent.*;

/** L136: the ideas behind sorted sets, bitmaps and atomic counters. Run: ./run.sh 136 */
public class L136_RedisDataStructures {

    static final class Leaderboard {
        record Row(int score, String name) {}

        private final Map<String, Integer> scores = new HashMap<>();
        private final TreeSet<Row> order = new TreeSet<>(
                Comparator.comparingInt(Row::score).reversed().thenComparing(Row::name));

        void add(String name, int delta) { // like ZINCRBY
            Integer old = scores.get(name);
            if (old != null) order.remove(new Row(old, name));
            int next = (old == null ? 0 : old) + delta;
            scores.put(name, next);
            order.add(new Row(next, name));
        }

        List<String> top(int n) {
            return order.stream().limit(n).map(Row::name).toList();
        }
    }

    public static void main(String[] args) {
        var board = new Leaderboard();
        board.add("asha", 50);
        board.add("ben", 70);
        board.add("mia", 60);
        check(board.top(2).equals(List.of("ben", "mia")), "top two by score");
        board.add("asha", 40);
        check(board.top(1).equals(List.of("asha")), "an update moves the player up");
        check(board.order.size() == 3, "one entry per member");

        BitSet activeToday = new BitSet();
        BitSet activeYesterday = new BitSet();
        for (int id : new int[] {5, 9, 1_000_000, 9}) activeToday.set(id);
        for (int id : new int[] {9, 7}) activeYesterday.set(id);
        check(activeToday.cardinality() == 3, "three unique users, repeats ignored");
        BitSet both = (BitSet) activeToday.clone();
        both.and(activeYesterday);
        check(both.cardinality() == 1, "one user came on both days");

        var counter = new ConcurrentHashMap<String, Integer>();
        java.util.stream.IntStream.range(0, 10_000).parallel().forEach(i -> counter.merge("hits", 1, Integer::sum));
        check(counter.get("hits") == 10_000, "an atomic increment loses nothing");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
