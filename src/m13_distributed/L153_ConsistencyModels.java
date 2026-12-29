import java.util.*;

/** L153: stale replica reads, and a session token that fixes read-your-writes. Run: ./run.sh 153 */
public class L153_ConsistencyModels {

    static final List<String> primary = new ArrayList<>(List.of("v0"));
    static final int[] replicated = {1, 1}; // how much of the log each replica has applied

    static String read(int replica) {
        return primary.get(replicated[replica] - 1);
    }

    static int write(String value) {
        primary.add(value);
        return primary.size(); // the log position the client can remember
    }

    static String readAtLeast(int position) {
        for (int r = 0; r < replicated.length; r++) {
            if (replicated[r] >= position) return read(r);
        }
        return primary.get(primary.size() - 1);
    }

    public static void main(String[] args) {
        int token = write("v1");
        replicated[0] = 2; // replica 0 caught up, replica 1 is lagging

        check(read(1).equals("v0"), "my own write is missing on a lagging replica");
        String first = read(0), second = read(1);
        check(first.equals("v1") && second.equals("v0"), "and time appears to run backwards");
        check(readAtLeast(token).equals("v1"), "asking for my position gives read-your-writes");

        replicated[0] = 1;
        check(readAtLeast(token).equals("v1"), "if no replica is current, the primary answers");
        replicated[0] = replicated[1] = primary.size();
        check(read(0).equals(read(1)), "with no new writes, replicas converge");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
