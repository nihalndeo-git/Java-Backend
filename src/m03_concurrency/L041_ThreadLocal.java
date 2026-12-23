import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** L041: per-thread values, request context, and the leak into the next task. Run: ./run.sh 41 */
public class L041_ThreadLocal {

    static final ThreadLocal<String> currentUser = new ThreadLocal<>();
    static final ThreadLocal<SimpleDateFormat> formatter =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));
    static final InheritableThreadLocal<String> traceId = new InheritableThreadLocal<>();

    static String handle(String user) {
        if (user != null) {
            currentUser.set(user);
        }
        return currentUser.get(); // an anonymous request forgets to set it
    }

    static String handleSafely(String user) {
        try {
            if (user != null) {
                currentUser.set(user);
            }
            return currentUser.get();
        } finally {
            currentUser.remove();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- Each thread has its own copy --");
        currentUser.set("main-user");
        String[] other = new String[1];
        Thread thread = new Thread(() -> {
            other[0] = String.valueOf(currentUser.get());
            currentUser.set("other-user");
        });
        thread.start();
        thread.join();
        check(other[0].equals("null") && currentUser.get().equals("main-user"), "no sharing, so no locking");
        currentUser.remove();

        AtomicInteger distinct = new AtomicInteger();
        List<Object> seen = new ArrayList<>();
        try (var pool = Executors.newFixedThreadPool(3)) {
            for (int i = 0; i < 30; i++) {
                pool.submit(() -> {
                    Object f = formatter.get();
                    synchronized (seen) {
                        if (!seen.contains(f)) {
                            seen.add(f);
                            distinct.incrementAndGet();
                        }
                    }
                });
            }
        }
        System.out.println("formatters created for 30 tasks: " + distinct.get());
        check(distinct.get() <= 3, "one non-thread-safe object per thread, not per task");

        System.out.println("\n-- The leak into the next request --");
        try (var pool = Executors.newSingleThreadExecutor()) {
            pool.submit(() -> handle("ana")).get();
            String anonymous = pool.submit(() -> handle(null)).get();
            check("ana".equals(anonymous), "the anonymous request is treated as ana: a security hole");
            pool.submit(currentUser::remove).get();
            pool.submit(() -> handleSafely("ana")).get();
            check(pool.submit(() -> handleSafely(null)).get() == null, "remove() in finally fixes it");
        }

        System.out.println("\n-- Inheritance stops at pools --");
        try (var pool = Executors.newSingleThreadExecutor()) {
            pool.submit(() -> {
            }).get(); // the pool thread now exists
            traceId.set("trace-42");
            check(pool.submit(traceId::get).get() == null, "an existing pool thread inherits nothing");
            String[] child = new String[1];
            Thread fresh = new Thread(() -> child[0] = traceId.get());
            fresh.start();
            fresh.join();
            check("trace-42".equals(child[0]), "a newly created thread does");
        }
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
