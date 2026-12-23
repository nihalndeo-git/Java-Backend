import java.lang.management.BufferPoolMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryType;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/** L021: ask the running JVM where its memory is. Run: ./run.sh 21 */
public class L021_JVMMemoryAreas {

    static final long MB = 1024 * 1024;

    static long heapUsed() {
        return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
    }

    static long directUsed() {
        return ManagementFactory.getPlatformMXBeans(BufferPoolMXBean.class).stream()
                .filter(p -> p.getName().equals("direct"))
                .mapToLong(BufferPoolMXBean::getMemoryUsed).sum();
    }

    static int depth;

    static void recurse() {
        depth++;
        recurse();
    }

    static int depthWithStack(long bytes) throws InterruptedException {
        depth = 0;
        Thread thread = new Thread(null, () -> {
            try {
                recurse();
            } catch (StackOverflowError expected) {
                // the depth reached is what we want
            }
        }, "deep", bytes);
        thread.start();
        thread.join();
        return depth;
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("-- The pools --");
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            System.out.printf("  %-34s %-8s %6d MB used%n", pool.getName(),
                    pool.getType() == MemoryType.HEAP ? "heap" : "non-heap", pool.getUsage().getUsed() / MB);
        }
        long max = Runtime.getRuntime().maxMemory();
        System.out.println("maximum heap: " + max / MB + " MB");
        check(ManagementFactory.getMemoryPoolMXBeans().stream().anyMatch(p -> p.getName().equals("Metaspace")),
                "class metadata lives in Metaspace, outside the heap");

        System.out.println("\n-- Heap objects --");
        long before = heapUsed();
        List<byte[]> held = new ArrayList<>();
        for (int i = 0; i < 64; i++) {
            held.add(new byte[(int) MB]);
        }
        long grown = (heapUsed() - before) / MB;
        System.out.println("holding 64 arrays of 1 MB, heap grew about " + grown + " MB");
        check(held.size() == 64 && grown > 30, "the heap holds objects");

        System.out.println("\n-- Direct (off-heap) buffers --");
        long directBefore = directUsed();
        ByteBuffer buffer = ByteBuffer.allocateDirect((int) (32 * MB));
        check(directUsed() - directBefore >= 32 * MB, "32 MB used that no heap graph shows");
        check(buffer.isDirect(), "libraries such as Netty use these for IO");

        System.out.println("\n-- Each thread has its own stack --");
        int small = depthWithStack(256 * 1024);
        int large = depthWithStack(8 * MB);
        System.out.println("recursion depth: 256 KB stack " + small + ", 8 MB stack " + large);
        check(large > small * 4, "a bigger stack allows deeper calls");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
