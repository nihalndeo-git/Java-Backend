import java.util.*;

/** L166: percentiles against averages, and a stall that a closed-loop test hides. Run: ./run.sh 166 */
public class L166_LoadTesting {

    static long percentile(List<Long> values, double p) {
        List<Long> sorted = values.stream().sorted().toList();
        return sorted.get((int) Math.ceil(p / 100 * sorted.size()) - 1);
    }

    /** One request every 10 ms is wanted; the server freezes from t=1000 to t=2000 and otherwise takes 5 ms. */
    static List<Long> run(boolean fixedRate) {
        List<Long> latencies = new ArrayList<>();
        long clientFree = 0;
        for (int i = 0; i < 1000; i++) {
            long intended = i * 10L;
            long sent = fixedRate ? intended : Math.max(intended, clientFree);
            long done = (sent >= 1000 && sent < 2000) ? 2005 : sent + 5;
            latencies.add(done - sent);
            clientFree = done;
        }
        return latencies;
    }

    public static void main(String[] args) {
        List<Long> closed = run(false), open = run(true);
        System.out.println("closed loop p95 " + percentile(closed, 95) + " ms, fixed rate p95 " + percentile(open, 95) + " ms");
        check(percentile(closed, 95) == 5, "waiting for replies, the stall vanishes from p95");
        check(percentile(open, 95) > 400, "at a fixed arrival rate it shows");
        double average = open.stream().mapToLong(Long::longValue).average().orElseThrow();
        check(average < 100 && percentile(open, 99) > 800, "the average looks mild while 1% wait most of a second");
        check(200 * 0.250 == 50.0, "Little's law: 200 a second at 250 ms is 50 in flight");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
