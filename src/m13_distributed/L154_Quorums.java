import java.util.*;

/** L154: checking by exhaustion that overlapping quorums always see the latest write. Run: ./run.sh 154 */
public class L154_Quorums {

    static boolean alwaysFresh(int n, int w, int r) {
        for (int writeSet = 0; writeSet < 1 << n; writeSet++) {
            if (Integer.bitCount(writeSet) != w) continue;
            for (int readSet = 0; readSet < 1 << n; readSet++) {
                if (Integer.bitCount(readSet) == r && (writeSet & readSet) == 0) return false;
            }
        }
        return true;
    }

    public static void main(String[] args) {
        check(alwaysFresh(3, 2, 2), "N=3 W=2 R=2 always overlaps");
        check(!alwaysFresh(3, 1, 1), "W=1 R=1 can miss the write");
        check(alwaysFresh(3, 3, 1), "write all, read one");
        boolean ruleHolds = true;
        for (int n = 1; n <= 7; n++)
            for (int w = 1; w <= n; w++)
                for (int r = 1; r <= n; r++)
                    ruleHolds &= alwaysFresh(n, w, r) == (r + w > n);
        check(ruleHolds, "for every N up to 7, fresh exactly when R + W > N");
        check((3 - 1) / 2 == 1 && (4 - 1) / 2 == 1 && (5 - 1) / 2 == 2, "a fourth node adds no tolerance");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
