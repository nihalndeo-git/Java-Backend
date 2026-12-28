import java.util.*;

/** L117: round trips with and without batching. Run: ./run.sh 117 */
public class L117_BatchingAndPerformance {

    static int roundTrips;

    static void insert(int rows, int batchSize, boolean identity, int sequenceAllocation) {
        roundTrips = 0;
        if (identity) {
            roundTrips = rows; // every insert must return its id at once
            return;
        }
        roundTrips += (rows + sequenceAllocation - 1) / sequenceAllocation; // fetching ids
        roundTrips += (rows + batchSize - 1) / batchSize;
    }

    public static void main(String[] args) {
        insert(10_000, 50, true, 50);
        check(roundTrips == 10_000, "identity ids: batching is off");
        insert(10_000, 1, false, 1);
        check(roundTrips == 20_000, "a sequence without allocation: two trips per row");
        insert(10_000, 50, false, 50);
        check(roundTrips == 400, "batch 50 and allocation 50: 400");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
