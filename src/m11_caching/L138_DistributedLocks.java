import java.util.*;

/** L138: an expired lock, a wrong release, and a fencing token that saves the data. Run: ./run.sh 138 */
public class L138_DistributedLocks {

    static long now = 0;
    static String owner = null;
    static long expiresAt = 0;
    static long token = 0;
    static long highestSeen = 0;
    static final List<String> writes = new ArrayList<>();

    static long acquire(String who, long ttl) {
        if (owner != null && now < expiresAt) return -1;
        owner = who;
        expiresAt = now + ttl;
        return ++token;
    }

    static boolean release(String who) {
        if (!who.equals(owner)) return false;
        owner = null;
        return true;
    }

    static boolean write(String who, long fencing) {
        if (fencing < highestSeen) return false;
        highestSeen = fencing;
        writes.add(who);
        return true;
    }

    public static void main(String[] args) {
        long a = acquire("A", 30);
        check(a == 1 && acquire("B", 30) == -1, "while A holds it, B cannot");

        now = 45; // A was paused for longer than the lock lives
        long b = acquire("B", 30);
        check(b == 2, "the lock expired and B took it");
        check(write("B", b), "B writes");
        check(!write("A", a), "A wakes up and is refused: its token is older");
        check(writes.equals(List.of("B")), "the data was not overwritten");

        check(!release("A"), "A cannot release B's lock");
        check(release("B"), "B can");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
