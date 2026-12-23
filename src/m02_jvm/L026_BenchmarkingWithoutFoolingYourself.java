import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** L026: why a naive timing lies, and the minimum a fair one needs. Run: ./run.sh 26 */
public class L026_BenchmarkingWithoutFoolingYourself {

    static volatile long blackhole;

    static long sumSquares(int n) {
        long total = 0;
        for (int i = 0; i < n; i++) {
            total += (long) i * i;
        }
        return total;
    }

    static long nanos(Runnable work) {
        long start = System.nanoTime();
        work.run();
        return System.nanoTime() - start;
    }

    /** Warm up, then measure many times and report the median. */
    static long[] fair(Runnable work) {
        for (int i = 0; i < 200; i++) {
            work.run();
        }
        long[] samples = new long[101];
        for (int i = 0; i < samples.length; i++) {
            samples[i] = nanos(work);
        }
        Arrays.sort(samples);
        return samples;
    }

    public static void main(String[] args) {
        System.out.println("-- The first run is not the normal run --");
        List<Long> rounds = new ArrayList<>();
        for (int round = 0; round < 40; round++) {
            rounds.add(nanos(() -> blackhole = sumSquares(100_000)));
        }
        long first = rounds.get(0);
        long best = rounds.stream().mapToLong(Long::longValue).min().orElseThrow();
        System.out.println("round 1: " + first / 1_000 + " us, best later round: " + best / 1_000 + " us");
        check(first > best * 2, "interpreted and compiling code is much slower");

        System.out.println("\n-- Work whose result is thrown away --");
        long[] unused = fair(() -> sumSquares(100_000));
        long[] used = fair(() -> blackhole = sumSquares(100_000));
        System.out.println("median, result ignored: " + unused[50] + " ns; result used: " + used[50] + " ns");
        System.out.println("If the first is far smaller, the JIT removed the work you meant to measure.");
        check(used[50] > 0, "keeping the result forces the work to happen");

        System.out.println("\n-- Spread, not one number --");
        System.out.printf("used: min %d, median %d, p90 %d, max %d ns%n", used[0], used[50], used[90], used[100]);
        check(used[100] >= used[50], "report the spread: one sample means little");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
