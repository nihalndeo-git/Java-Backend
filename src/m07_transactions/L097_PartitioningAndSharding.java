import java.util.*;

/** L097: range against hash placement, and a hot shard. Run: ./run.sh 97 */
public class L097_PartitioningAndSharding {

    static int[] load(java.util.function.IntUnaryOperator shardOf, int from, int to) {
        int[] count = new int[4];
        for (int id = from; id < to; id++) {
            count[shardOf.applyAsInt(id)]++;
        }
        return count;
    }

    public static void main(String[] args) {
        int[] byRange = load(id -> Math.min(id / 2_500, 3), 9_000, 10_000); // the newest ids
        int[] byHash = load(id -> Math.floorMod(Integer.hashCode(id * 0x9E3779B1), 4), 9_000, 10_000);
        System.out.println("  newest writes, range " + Arrays.toString(byRange) + " hash " + Arrays.toString(byHash));
        check(byRange[3] == 1_000, "range: all new writes hit the last shard");
        check(Arrays.stream(byHash).max().getAsInt() < 400, "hash: spread evenly");

        long moved = java.util.stream.IntStream.range(0, 10_000).filter(id -> id % 4 != id % 5).count();
        check(moved == 8_000, "modulo 4 to modulo 5 moves 80 percent of rows");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
