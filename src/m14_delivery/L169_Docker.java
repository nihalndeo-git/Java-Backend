import java.util.*;

/** L169: how instruction order decides what the layer cache can reuse. Run: ./run.sh 169 */
public class L169_Docker {

    static List<String> build(List<String> instructions, Map<String, String> files, Set<String> cache) {
        List<String> rebuilt = new ArrayList<>();
        String chain = "";
        for (String step : instructions) {
            String input = step.startsWith("COPY") ? files.get(step.substring(5)) : "";
            chain = Objects.hash(chain, step, input) + "";
            if (cache.add(chain)) rebuilt.add(step);
        }
        return rebuilt;
    }

    public static void main(String[] args) {
        var good = List.of("FROM jdk", "COPY pom", "RUN deps", "COPY src", "RUN package");
        var bad = List.of("FROM jdk", "COPY all", "RUN deps", "RUN package");
        Map<String, String> files = new HashMap<>(Map.of("pom", "p1", "src", "s1", "all", "p1s1"));
        Set<String> goodCache = new HashSet<>(), badCache = new HashSet<>();
        build(good, files, goodCache);
        build(bad, files, badCache);
        check(build(good, files, goodCache).isEmpty(), "nothing changed, everything is cached");

        files.put("src", "s2"); // edit one source file
        files.put("all", "p1s2");
        check(build(good, files, goodCache).equals(List.of("COPY src", "RUN package")), "dependencies are reused");
        check(build(bad, files, badCache).contains("RUN deps"), "copying everything first downloads them again");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
