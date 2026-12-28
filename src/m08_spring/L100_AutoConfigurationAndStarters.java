import java.util.*;

/** L100: conditional configuration with a report. Run: ./run.sh 100 */
public class L100_AutoConfigurationAndStarters {

    record Env(Set<String> classpath, Map<String, String> properties) {}

    static final List<String> REPORT = new ArrayList<>();

    static void configure(Env env, Map<String, String> beans) {
        if (!env.classpath().contains("DataSource")) {
            REPORT.add("dataSource: library not on classpath");
        } else if (!env.properties().containsKey("app.db.url")) {
            REPORT.add("dataSource: app.db.url missing");
        } else if (beans.containsKey("dataSource")) {
            REPORT.add("dataSource: you defined one, backing off");
        } else {
            beans.put("dataSource", "auto:" + env.properties().get("app.db.url"));
            REPORT.add("dataSource: created");
        }
    }

    public static void main(String[] args) {
        Env full = new Env(Set.of("DataSource"), Map.of("app.db.url", "jdbc:x"));
        Map<String, String> beans = new HashMap<>();
        configure(full, beans);
        check(beans.get("dataSource").equals("auto:jdbc:x"), "default bean created");

        Map<String, String> mine = new HashMap<>(Map.of("dataSource", "mine"));
        configure(full, mine);
        check(mine.get("dataSource").equals("mine"), "your bean wins");

        Map<String, String> none = new HashMap<>();
        configure(new Env(Set.of(), Map.of()), none);
        configure(new Env(Set.of("DataSource"), Map.of()), none);
        check(none.isEmpty(), "no library or no property: nothing");
        REPORT.forEach(line -> System.out.println("  " + line));
        check(REPORT.size() == 4, "every decision is explained");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
