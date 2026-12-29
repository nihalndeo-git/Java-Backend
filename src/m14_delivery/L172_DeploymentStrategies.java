import java.util.*;
import java.util.stream.IntStream;

/** L172: a canary with sticky assignment and an automatic rollback gate. Run: ./run.sh 172 */
public class L172_DeploymentStrategies {

    static boolean isCanary(int user, int percent) {
        return Math.floorMod(Integer.hashCode(user * 0x9E3779B9) >>> 8, 100) < percent;
    }

    static String rollout(double newErrorRate) {
        for (int percent : new int[] {1, 10, 50, 100}) {
            int canary = 0, errors = 0;
            for (int user = 0; user < 100_000; user++) {
                if (isCanary(user, percent)) {
                    canary++;
                    if (user % 1000 < newErrorRate * 1000) errors++;
                }
            }
            if ((double) errors / canary > 0.01) return "rolled back at " + percent + "%";
        }
        return "released";
    }

    public static void main(String[] args) {
        long share = IntStream.range(0, 100_000).filter(u -> isCanary(u, 10)).count();
        check(share > 9_000 && share < 11_000, "about ten percent of users");
        check(IntStream.range(0, 100_000).filter(u -> isCanary(u, 1)).allMatch(u -> isCanary(u, 10)),
                "a user in the 1% stays in as the canary grows");
        check(rollout(0.001).equals("released"), "a healthy version goes all the way");
        check(rollout(0.20).equals("rolled back at 1%"), "a bad one stops at the first step");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
