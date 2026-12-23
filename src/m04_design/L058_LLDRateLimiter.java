import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/** L058: four algorithms behind one interface, one limiter per user. Run: ./run.sh 58 */
public class L058_LLDRateLimiter {

    record Decision(boolean allowed, long retryAfterMs) {
        static final Decision YES = new Decision(true, 0);

        static Decision no(long retryAfterMs) {
            return new Decision(false, retryAfterMs);
        }
    }

    /** One limiter guards one key. Implementations are NOT thread-safe; the registry below takes care of that. */
    interface Limiter {
        Decision tryAcquire(long now);

        /** true if forgetting this limiter would change nothing. */
        boolean isIdle(long now);
    }

    // ---------- 1. Fixed window ----------
    static final class FixedWindow implements Limiter {
        private final int limit;
        private final long windowMs;
        private long window = -1;
        private int count;

        FixedWindow(int limit, long windowMs) {
            this.limit = limit;
            this.windowMs = windowMs;
        }

        public Decision tryAcquire(long now) {
            if (now / windowMs != window) {
                window = now / windowMs;
                count = 0;
            }
            if (count < limit) {
                count++;
                return Decision.YES;
            }
            return Decision.no((window + 1) * windowMs - now);
        }

        public boolean isIdle(long now) {
            return now / windowMs != window;
        }
    }

    // ---------- 2. Sliding log: exact, but remembers every request ----------
    static final class SlidingLog implements Limiter {
        private final int limit;
        private final long windowMs;
        final Deque<Long> log = new ArrayDeque<>();

        SlidingLog(int limit, long windowMs) {
            this.limit = limit;
            this.windowMs = windowMs;
        }

        public Decision tryAcquire(long now) {
            dropOld(now);
            if (log.size() < limit) {
                log.addLast(now);
                return Decision.YES;
            }
            return Decision.no(log.peekFirst() + windowMs - now);
        }

        private void dropOld(long now) {
            while (!log.isEmpty() && log.peekFirst() <= now - windowMs) {
                log.removeFirst();
            }
        }

        public boolean isIdle(long now) {
            dropOld(now);
            return log.isEmpty();
        }
    }

    // ---------- 3. Sliding window counter: two numbers, a good estimate ----------
    static final class SlidingCounter implements Limiter {
        private final int limit;
        private final long windowMs;
        private long window = -1;
        private int previous;
        private int current;

        SlidingCounter(int limit, long windowMs) {
            this.limit = limit;
            this.windowMs = windowMs;
        }

        public Decision tryAcquire(long now) {
            long w = now / windowMs;
            if (w != window) {
                previous = w == window + 1 ? current : 0;
                current = 0;
                window = w;
            }
            double shareOfPrevious = 1 - (double) (now % windowMs) / windowMs;
            if (previous * shareOfPrevious + current + 1 <= limit) {
                current++;
                return Decision.YES;
            }
            return Decision.no(windowMs - now % windowMs); // an estimate: old requests may still count then
        }

        public boolean isIdle(long now) {
            return now / windowMs > window + 1;
        }
    }

    // ---------- 4. Token bucket: allows bursts, limits the average ----------
    static final class TokenBucket implements Limiter {
        private final int capacity;
        private final long msPerToken;
        private long tokens;
        private long lastRefill;

        TokenBucket(int capacity, long msPerToken, long now) {
            this.capacity = capacity;
            this.msPerToken = msPerToken;
            this.tokens = capacity;
            this.lastRefill = now;
        }

        private void refill(long now) { // computed on access: no timer thread per user
            long fresh = (now - lastRefill) / msPerToken;
            if (fresh > 0) {
                tokens = Math.min(capacity, tokens + fresh);
                lastRefill += fresh * msPerToken; // keep the remainder; "= now" would lose it
            }
        }

        public Decision tryAcquire(long now) {
            refill(now);
            if (tokens > 0) {
                tokens--;
                return Decision.YES;
            }
            return Decision.no(lastRefill + msPerToken - now);
        }

        public boolean isIdle(long now) {
            refill(now);
            return tokens == capacity;
        }
    }

    // ---------- The registry: one limiter per key, thread-safe, forgets idle users ----------
    static final class RateLimiter {
        private final Map<String, Limiter> perKey = new ConcurrentHashMap<>();
        private final Supplier<Limiter> factory;
        private final LongSupplier clock;

        RateLimiter(Supplier<Limiter> factory, LongSupplier clock) {
            this.factory = factory;
            this.clock = clock;
        }

        Decision tryAcquire(String key) {
            var result = new Decision[1];
            perKey.compute(key, (k, limiter) -> { // compute() locks this key only, not the whole map
                Limiter l = limiter == null ? factory.get() : limiter;
                result[0] = l.tryAcquire(clock.getAsLong());
                return l;
            });
            return result[0];
        }

        void evictIdle() { // call it now and then, e.g. once a minute
            for (String key : perKey.keySet()) {
                perKey.computeIfPresent(key, (k, l) -> l.isIdle(clock.getAsLong()) ? null : l);
            }
        }

        int trackedKeys() {
            return perKey.size();
        }
    }

    static int allowed(Limiter l, int requests, long at) {
        int n = 0;
        for (int i = 0; i < requests; i++) {
            if (l.tryAcquire(at).allowed()) {
                n++;
            }
        }
        return n;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- Limit 10 per second; 10 requests at 990 ms and 10 at 1010 ms --");
        var fixed = new FixedWindow(10, 1_000);
        check(allowed(fixed, 10, 990) + allowed(fixed, 10, 1_010) == 20, "fixed window: 20 within 20 ms, twice the limit");
        var log = new SlidingLog(10, 1_000);
        check(allowed(log, 10, 990) + allowed(log, 10, 1_010) == 10, "sliding log: exactly 10");
        var counter = new SlidingCounter(10, 1_000);
        check(allowed(counter, 10, 990) + allowed(counter, 10, 1_010) == 10, "sliding counter: 10 as well, with two numbers instead of a list");
        check(log.log.size() == 10, "the log has to remember every permitted request");

        System.out.println("\n-- Token bucket: capacity 5, one token per 100 ms --");
        var bucket = new TokenBucket(5, 100, 0);
        check(allowed(bucket, 8, 0) == 5, "a burst of 5 passes");
        Decision no = bucket.tryAcquire(30);
        check(!no.allowed() && no.retryAfterMs() == 70, "refused, with an honest \"try again in 70 ms\"");
        check(!bucket.tryAcquire(99).allowed() && bucket.tryAcquire(100).allowed(), "and exactly then it works");
        check(allowed(bucket, 100, 1_000_000) == 5, "after a long break: 5, not 10000 saved up");

        var steady = new TokenBucket(1, 100, 0);
        int passed = 0;
        for (long t = 0; t < 10_000; t += 30) { // asks every 30 ms, remainders matter
            passed += steady.tryAcquire(t).allowed() ? 1 : 0;
        }
        check(passed == 100, "10 s at 10 per second: " + passed + ", no token lost to rounding");

        System.out.println("\n-- One limiter per user, 16 threads --");
        var now = new AtomicLong();
        var limiter = new RateLimiter(() -> new TokenBucket(100, 1_000, now.get()), now::get);
        var ok = new ConcurrentHashMap<String, AtomicInteger>();
        try (var pool = Executors.newFixedThreadPool(16)) {
            for (int i = 0; i < 4_000; i++) {
                String user = "user" + i % 4;
                pool.submit(() -> {
                    if (limiter.tryAcquire(user).allowed()) {
                        ok.computeIfAbsent(user, u -> new AtomicInteger()).incrementAndGet();
                    }
                });
            }
        }
        check(ok.size() == 4 && ok.values().stream().allMatch(n -> n.get() == 100), "1000 requests per user: exactly 100 allowed for each");

        System.out.println("\n-- Forget idle users --");
        limiter.evictIdle();
        check(limiter.trackedKeys() == 4, "empty buckets must stay, otherwise the user would get a new full one");
        now.set(100_000);
        limiter.evictIdle();
        check(limiter.trackedKeys() == 0, "full again = same as new: may be deleted");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
