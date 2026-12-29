import java.util.*;
import java.security.MessageDigest;

/** L167: content-addressed commits, a branch as a pointer, and binary search for a bug. Run: ./run.sh 167 */
public class L167_GitForTeams {

    record Commit(String parent, String content) {
        String id() {
            try {
                byte[] d = MessageDigest.getInstance("SHA-1").digest((parent + "|" + content).getBytes());
                return HexFormat.of().formatHex(d).substring(0, 10);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }
    }

    public static void main(String[] args) {
        var a = new Commit("", "start");
        var b = new Commit(a.id(), "add cart");
        check(new Commit(a.id(), "add cart").id().equals(b.id()), "same content and parent, same id");
        var other = new Commit("", "start, edited");
        var rebased = new Commit(other.id(), "add cart");
        check(!rebased.id().equals(b.id()), "a new parent gives a new commit: that is what rebase does");

        Map<String, String> branches = new HashMap<>(Map.of("main", a.id()));
        branches.put("feature", branches.get("main"));
        branches.put("feature", b.id());
        check(branches.get("main").equals(a.id()), "moving one branch leaves the other");

        int bad = 700, low = 0, high = 1000, steps = 0; // commit 0 is good, commit 1000 is bad
        while (high - low > 1) {
            int mid = (low + high) / 2;
            steps++;
            if (mid >= bad) high = mid;
            else low = mid;
        }
        check(high == bad && steps <= 10, "bisect finds the culprit among 1,000 in at most 10 tests");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
