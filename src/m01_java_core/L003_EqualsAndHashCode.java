import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/** L003: the equals/hashCode contract, broken three ways and then fixed. Run: ./run.sh 3 */
public class L003_EqualsAndHashCode {

    /** NAIVE: overrides nothing, so equality means "the very same object". */
    static class NaiveSku {
        final String code;

        NaiveSku(String code) {
            this.code = code;
        }
    }

    /** HALF DONE: equals without hashCode. */
    static class HalfSku {
        final String code;

        HalfSku(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof HalfSku sku && code.equals(sku.code);
        }
    }

    /** TRAP: correct today, broken the moment the field changes. */
    static class MutableSku {
        String code;

        MutableSku(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof MutableSku sku && Objects.equals(code, sku.code);
        }

        @Override
        public int hashCode() {
            return Objects.hash(code);
        }
    }

    /** PRODUCTION: immutable; the compiler writes equals, hashCode and toString. */
    record Sku(String code) {
        Sku {
            Objects.requireNonNull(code, "code");
        }
    }

    /** Every instance has the same hash: legal, and a disaster for performance. */
    record BadHash(int id) {
        static int comparisons = 0;

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object other) {
            comparisons++;
            return other instanceof BadHash b && id == b.id;
        }
    }

    public static void main(String[] args) {
        System.out.println("-- 1. Nothing overridden --");
        Set<NaiveSku> naive = new HashSet<>();
        naive.add(new NaiveSku("A1"));
        naive.add(new NaiveSku("A1"));
        check(naive.size() == 2, "NAIVE: the same product is stored twice");
        check(!naive.contains(new NaiveSku("A1")), "NAIVE: and cannot be looked up");

        System.out.println("\n-- 2. equals only --");
        HalfSku x = new HalfSku("A1");
        HalfSku y = new HalfSku("A1");
        System.out.println("hashes: " + x.hashCode() + " and " + y.hashCode());
        check(x.equals(y), "HALF: equal by equals");
        Set<HalfSku> half = new HashSet<>();
        half.add(x);
        half.add(y);
        // Identity hashes are effectively random, so this is what happens in practice.
        check(half.size() == 2, "HALF: the set still keeps both, because their hashes differ");

        System.out.println("\n-- 3. A key that changes --");
        MutableSku key = new MutableSku("A1");
        Set<MutableSku> set = new HashSet<>();
        set.add(key);
        key.code = "B2";
        check(!set.contains(key), "MUTABLE: the set cannot find the very object it holds");
        check(!set.contains(new MutableSku("A1")), "MUTABLE: nor find it by its old value");
        check(!set.remove(key), "MUTABLE: nor remove it (a leak)");
        check(set.size() == 1, "MUTABLE: yet it is still in there");

        System.out.println("\n-- 4. A record --");
        Set<Sku> good = new HashSet<>();
        good.add(new Sku("A1"));
        good.add(new Sku("A1"));
        check(good.size() == 1, "RECORD: one product, stored once");
        check(good.contains(new Sku("A1")), "RECORD: found by value");

        System.out.println("\n-- 5. Legal but slow --");
        Set<BadHash> clumped = new HashSet<>();
        for (int i = 0; i < 1_000; i++) {
            clumped.add(new BadHash(i));
        }
        System.out.println("equals calls to insert 1000 items: " + BadHash.comparisons);
        check(clumped.size() == 1_000, "still correct");
        check(BadHash.comparisons > 1_000, "but each insert had to compare with others");

        System.out.println("\n-- 6. BigDecimal: equals is not compareTo --");
        BigDecimal a = new BigDecimal("2.0");
        BigDecimal b = new BigDecimal("2.00");
        check(a.compareTo(b) == 0, "compareTo says the same number");
        check(!a.equals(b), "equals says different: the scale differs");
        Set<BigDecimal> hashed = new HashSet<>();
        Set<BigDecimal> sorted = new TreeSet<>();
        for (BigDecimal n : new BigDecimal[] {a, b}) {
            hashed.add(n);
            sorted.add(n);
        }
        check(hashed.size() == 2 && sorted.size() == 1, "HashSet keeps 2, TreeSet keeps 1");

        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
