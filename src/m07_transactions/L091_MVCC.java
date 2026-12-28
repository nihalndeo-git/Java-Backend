import java.util.*;

/** L091: a version chain with snapshots and cleanup. Run: ./run.sh 91 */
public class L091_MVCC {

    record Version(long committedAt, String value) {}

    static final List<Version> CHAIN = new ArrayList<>();
    static long clock;

    static void write(String value) {
        CHAIN.add(new Version(++clock, value));
    }

    static String read(long snapshot) {
        String seen = null;
        for (Version v : CHAIN) {
            if (v.committedAt() <= snapshot) {
                seen = v.value();
            }
        }
        return seen;
    }

    static int vacuum(long oldestSnapshot) {
        int removed = 0;
        while (CHAIN.size() > 1 && CHAIN.get(1).committedAt() <= oldestSnapshot) {
            CHAIN.remove(0);
            removed++;
        }
        return removed;
    }

    public static void main(String[] args) {
        write("100");
        long report = clock;
        write("80");
        write("70");
        check(read(report).equals("100"), "the old snapshot still sees 100 while writers go on");
        check(read(clock).equals("70"), "a new one sees the latest");
        check(vacuum(report) == 0, "the open report keeps every version alive");
        check(vacuum(clock) == 2 && CHAIN.size() == 1, "once it ends they can be removed");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
