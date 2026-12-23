import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/** L051: add behaviour by wrapping, not by inheriting. Run: ./run.sh 51 */
public class L051_Decorator {

    interface PriceSource {
        int priceOf(String sku);
    }

    /** The real thing: slow and sometimes unavailable. */
    static final class RemotePrices implements PriceSource {
        int calls;
        int failuresLeft;

        RemotePrices(int failuresAtStart) {
            this.failuresLeft = failuresAtStart;
        }

        public int priceOf(String sku) {
            calls++;
            if (failuresLeft > 0) {
                failuresLeft--;
                throw new IllegalStateException("timeout");
            }
            return sku.length() * 100;
        }
    }

    // ---------- Decorators: same interface outside, same interface inside ----------
    static final class Caching implements PriceSource {
        private final PriceSource inner;
        private final Map<String, Integer> cache = new HashMap<>();

        Caching(PriceSource inner) {
            this.inner = inner;
        }

        public int priceOf(String sku) {
            return cache.computeIfAbsent(sku, inner::priceOf);
        }
    }

    static final class Retrying implements PriceSource {
        private final PriceSource inner;
        private final int attempts;

        Retrying(PriceSource inner, int attempts) {
            this.inner = inner;
            this.attempts = attempts;
        }

        public int priceOf(String sku) {
            for (int i = 1; ; i++) {
                try {
                    return inner.priceOf(sku);
                } catch (IllegalStateException e) {
                    if (i == attempts) {
                        throw e;
                    }
                }
            }
        }
    }

    static final class Counting implements PriceSource {
        private final PriceSource inner;
        int seen;

        Counting(PriceSource inner) {
            this.inner = inner;
        }

        public int priceOf(String sku) {
            seen++;
            return inner.priceOf(sku);
        }
    }

    public static void main(String[] args) throws IOException {
        System.out.println("-- Stack the layers you need --");
        var remote = new RemotePrices(2);
        PriceSource prices = new Caching(new Retrying(remote, 3));
        check(prices.priceOf("ABC") == 300, "two timeouts, the third attempt succeeds");
        check(remote.calls == 3, "the remote system saw 3 calls");
        for (int i = 0; i < 100; i++) {
            prices.priceOf("ABC");
        }
        check(remote.calls == 3, "100 more requests came from the cache");

        System.out.println("\n-- The order of the layers matters --");
        var outside = new Counting(new Caching(new RemotePrices(0)));
        var inside = new Counting(new RemotePrices(0));
        var cacheOutside = new Caching(inside);
        for (int i = 0; i < 10; i++) {
            outside.priceOf("ABC");
            cacheOutside.priceOf("ABC");
        }
        check(outside.seen == 10, "counter outside the cache: counts requests");
        check(inside.seen == 1, "counter inside the cache: counts cache misses");

        System.out.println("\n-- Inheritance would need one class per combination --");
        int features = 4;
        check((1 << features) - 1 == 15, "4 optional features: 15 subclasses, or 4 decorators");

        System.out.println("\n-- You already use this pattern: java.io --");
        var bytes = new ByteArrayOutputStream();
        try (var out = new GZIPOutputStream(bytes)) { // a stream that wraps a stream
            out.write("hello ".repeat(1_000).getBytes(StandardCharsets.UTF_8));
        }
        check(bytes.size() < 200, "6000 bytes compressed to " + bytes.size() + " by one wrapper");
        try (var in = new BufferedReader(new InputStreamReader(
                new GZIPInputStream(new ByteArrayInputStream(bytes.toByteArray())), StandardCharsets.UTF_8))) {
            check(in.readLine().startsWith("hello hello"), "three wrappers to read it back");
        }

        System.out.println("\n-- The trap: a wrapper is not the object it wraps --");
        PriceSource wrapped = new Caching(remote);
        check(!(wrapped instanceof RemotePrices) && !wrapped.equals(remote), "instanceof and equals see the wrapper");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
