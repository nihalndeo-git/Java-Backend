import java.util.*;
import java.util.function.*;

/** L171: a pipeline that stops at the first failure and promotes one artifact. Run: ./run.sh 171 */
public class L171_CIAndCD {

    record Stage(String name, int minutes, BooleanSupplier run) {}

    static List<String> pipeline(List<Stage> stages) {
        List<String> ran = new ArrayList<>();
        for (Stage s : stages) {
            ran.add(s.name());
            if (!s.run().getAsBoolean()) break;
        }
        return ran;
    }

    public static void main(String[] args) {
        BooleanSupplier pass = () -> true, fail = () -> false;
        var broken = List.of(new Stage("lint", 1, pass), new Stage("unit", 2, fail),
                new Stage("integration", 8, pass), new Stage("production", 3, pass));
        check(pipeline(broken).equals(List.of("lint", "unit")), "a unit failure stops the line at minute three");

        String artifact = "app@sha256:" + Integer.toHexString("source-v2".hashCode());
        Map<String, String> environments = new LinkedHashMap<>();
        for (String env : List.of("staging", "production")) environments.put(env, artifact);
        check(new HashSet<>(environments.values()).size() == 1, "both environments run the same build");

        Set<String> flags = new HashSet<>();
        Supplier<String> checkout = () -> flags.contains("new-checkout") ? "new" : "old";
        check(checkout.get().equals("old"), "deployed but not released");
        flags.add("new-checkout");
        check(checkout.get().equals("new"), "released without deploying");
        flags.remove("new-checkout");
        check(checkout.get().equals("old"), "and rolled back the same way");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
