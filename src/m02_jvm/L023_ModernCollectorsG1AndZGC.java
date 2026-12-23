import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.ToolProvider;

/** L023: run one allocation-heavy program under four collectors and compare. Run: ./run.sh 23 */
public class L023_ModernCollectorsG1AndZGC {

    static final String WORKLOAD = """
            import java.lang.management.*;
            import java.util.*;
            public class Workload {
                public static void main(String[] args) {
                    List<byte[]> live = new ArrayList<>();
                    for (int i = 0; i < 80_000; i++) live.add(new byte[1024]);   // about 80 MB that stays
                    Random random = new Random(1);
                    long worst = 0, start = System.nanoTime(), last = start;
                    for (int i = 0; i < 2_000_000; i++) {
                        byte[] fresh = new byte[1024];
                        if (i % 20 == 0) live.set(random.nextInt(live.size()), fresh); // old objects die too
                        long now = System.nanoTime();
                        worst = Math.max(worst, now - last);
                        last = now;
                    }
                    StringBuilder names = new StringBuilder();
                    long collections = 0;
                    for (var gc : ManagementFactory.getGarbageCollectorMXBeans()) {
                        names.append(gc.getName()).append(';');
                        collections += gc.getCollectionCount();
                    }
                    System.out.printf("%d|%d|%d|%s%n", (last - start) / 1_000_000, worst / 1_000_000,
                            collections, names);
                }
            }
            """;

    record Result(long totalMs, long worstStallMs, long collections, String collectors) {
    }

    static Result run(Path classes, String flag) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        var process = new ProcessBuilder(java, flag, "-Xms512m", "-Xmx512m", "-cp", classes.toString(), "Workload")
                .redirectErrorStream(true).start();
        String output = new String(process.getInputStream().readAllBytes()).trim();
        if (process.waitFor() != 0) {
            throw new IllegalStateException(output);
        }
        String[] p = output.substring(output.lastIndexOf('\n') + 1).split("\\|");
        return new Result(Long.parseLong(p[0]), Long.parseLong(p[1]), Long.parseLong(p[2]), p[3]);
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("l023");
        Path source = dir.resolve("Workload.java");
        Files.writeString(source, WORKLOAD);
        ToolProvider.getSystemJavaCompiler().run(null, null, null, "-d", dir.toString(), source.toString());

        String[][] collectors = {
                {"-XX:+UseSerialGC", "Copy"},
                {"-XX:+UseParallelGC", "PS"},
                {"-XX:+UseG1GC", "G1"},
                {"-XX:+UseZGC", "ZGC"}};
        System.out.println("collector            total ms   worst stall ms   collections");
        for (String[] c : collectors) {
            Result r = run(dir, c[0]);
            System.out.printf("%-20s %8d %16d %13d%n", c[0].replace("-XX:+Use", ""),
                    r.totalMs(), r.worstStallMs(), r.collections());
            check(r.collectors().contains(c[1]), c[0] + " really was in use");
        }
        System.out.println("Numbers depend on the machine; compare the shape, and measure your own service.");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
