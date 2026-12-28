import java.util.*;

/** L096: replica lag and reading your own writes. Run: ./run.sh 96 */
public class L096_Replication {

    static final List<String> LOG = new ArrayList<>();
    static int applied; // how far the replica has got

    static int write(String value) {
        LOG.add(value);
        return LOG.size();
    }

    static String leader() {
        return LOG.get(LOG.size() - 1);
    }

    static String replica() {
        return applied == 0 ? null : LOG.get(applied - 1);
    }

    /** Use the replica only if it has reached what this user already wrote. */
    static String read(int myPosition) {
        return applied >= myPosition ? replica() : leader();
    }

    public static void main(String[] args) {
        write("old name");
        applied = 1;
        int mine = write("new name");
        check(replica().equals("old name"), "the replica lags: the user would see the old value");
        check(read(mine).equals("new name"), "the writer is sent to the leader");
        check(read(0).equals("old name"), "others may read slightly stale data");
        check(LOG.size() - applied == 1, "one entry would be lost if the leader died now");
        applied = LOG.size();
        check(read(mine).equals("new name") && replica().equals("new name"), "caught up: replica is fine");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
