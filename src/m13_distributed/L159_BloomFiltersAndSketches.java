import java.util.*;
import java.util.stream.IntStream;

/** L159: a Bloom filter with measured false positives. Run: ./run.sh 159 */
public class L159_BloomFiltersAndSketches {

    static final class Bloom {
        final BitSet bits;
        final int size, hashes;

        Bloom(int size, int hashes) {
            this.bits = new BitSet(size);
            this.size = size;
            this.hashes = hashes;
        }

        int slot(String item, int i) {
            long h = item.hashCode() * 0x9E3779B97F4A7C15L;
            h ^= h >>> 29;
            h *= 0xBF58476D1CE4E5B9L;
            h ^= h >>> 32;
            int a = (int) h, b = (int) (h >>> 32) | 1;
            return Math.floorMod(a + i * b, size);
        }

        void add(String item) {
            for (int i = 0; i < hashes; i++) bits.set(slot(item, i));
        }

        boolean mightContain(String item) {
            for (int i = 0; i < hashes; i++) if (!bits.get(slot(item, i))) return false;
            return true;
        }
    }

    static double falsePositives(Bloom f) {
        int wrong = 0;
        for (int i = 0; i < 100_000; i++) if (f.mightContain("https://other.example/" + i)) wrong++;
        return wrong / 100_000.0;
    }

    public static void main(String[] args) {
        var filter = new Bloom(100_000, 7);
        for (int i = 0; i < 10_000; i++) filter.add("https://site.example/" + i);
        boolean allFound = IntStream.range(0, 10_000).allMatch(i -> filter.mightContain("https://site.example/" + i));
        check(allFound, "no false negatives");
        double rate = falsePositives(filter);
        System.out.println("false positive rate " + rate);
        check(rate < 0.02, "about 1% at ten bits per item");

        for (int i = 10_000; i < 60_000; i++) filter.add("https://site.example/" + i);
        check(falsePositives(filter) > 0.5, "six times over capacity, most answers are yes");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
