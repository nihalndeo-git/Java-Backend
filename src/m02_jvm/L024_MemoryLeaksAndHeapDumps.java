import com.sun.management.HotSpotDiagnosticMXBean;
import java.lang.management.ManagementFactory;
import java.lang.ref.WeakReference;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.Executors;

/** L024: four ways to leak in a garbage-collected language, and how to get a heap dump. Run: ./run.sh 24 */
public class L024_MemoryLeaksAndHeapDumps {

    static final Map<Integer, byte[]> requestCache = new HashMap<>(); // static: lives as long as the program
    static final List<Runnable> listeners = new ArrayList<>();
    static final ThreadLocal<byte[]> perRequest = new ThreadLocal<>();

    static class Screen {
        final byte[] data = new byte[1024 * 1024];

        void refresh() {
        }
    }

    static boolean collected(WeakReference<?> reference) throws InterruptedException {
        for (int i = 0; i < 50 && reference.get() != null; i++) {
            System.gc();
            Thread.sleep(10);
        }
        return reference.get() == null;
    }

    static WeakReference<Screen> register() {
        Screen screen = new Screen();
        listeners.add(screen::refresh); // the list now holds the screen
        return new WeakReference<>(screen);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- 1. A static map that only grows --");
        byte[] value = new byte[1024];
        requestCache.put(1, value);
        WeakReference<byte[]> cached = new WeakReference<>(value);
        value = null;
        check(!collected(cached), "the request is over, the entry is not");
        requestCache.remove(1);
        check(collected(cached), "removing it (or bounding the map) frees it");

        System.out.println("\n-- 2. A listener never removed --");
        WeakReference<Screen> screen = register();
        check(!collected(screen), "one method reference keeps the whole object");
        listeners.clear();
        check(collected(screen), "unregistering releases it");

        System.out.println("\n-- 3. ThreadLocal on a pooled thread --");
        var pool = Executors.newSingleThreadExecutor();
        var holder = new ArrayList<WeakReference<byte[]>>();
        pool.submit(() -> {
            byte[] big = new byte[1024 * 1024];
            perRequest.set(big);
            holder.add(new WeakReference<>(big));
        }).get();
        check(!collected(holder.get(0)), "the task ended, the thread and its value live on");
        check(pool.submit(() -> perRequest.get() != null).get(), "and the NEXT request can see it");
        pool.submit(perRequest::remove).get();
        check(collected(holder.get(0)), "remove() in a finally block fixes both");
        pool.shutdown();

        System.out.println("\n-- 4. WeakHashMap whose value points at its key --");
        Map<Object, Object[]> weakMap = new WeakHashMap<>();
        Object key = new Object();
        weakMap.put(key, new Object[] {key});
        WeakReference<Object> weakKey = new WeakReference<>(key);
        key = null;
        check(!collected(weakKey), "the value keeps the key alive, so the entry never goes");

        System.out.println("\n-- Taking a heap dump from code --");
        Path dump = Files.createTempDirectory("l024").resolve("heap.hprof");
        ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class).dumpHeap(dump.toString(), true);
        System.out.println("dump size: " + Files.size(dump) / 1024 + " KB");
        check(Files.size(dump) > 0, "open such a file in Eclipse MAT or VisualVM");
        Files.delete(dump);
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
