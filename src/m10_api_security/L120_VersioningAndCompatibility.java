import java.util.*;
import java.util.function.*;

/** L120: why a rename breaks old clients, and how expand-contract avoids it. Run: ./run.sh 120 */
public class L120_VersioningAndCompatibility {

    static String oldClient(Map<String, Object> response) {
        Object name = response.get("name");
        if (name == null) throw new IllegalStateException("field 'name' is missing");
        return name.toString();
    }

    static String strictClient(Map<String, Object> response) {
        if (!response.keySet().equals(Set.of("name"))) throw new IllegalStateException("unexpected fields");
        return response.get("name").toString();
    }

    static boolean fails(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalStateException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        Map<String, Object> v1 = Map.of("name", "Asha");
        Map<String, Object> renamed = Map.of("fullName", "Asha");
        Map<String, Object> expanded = Map.of("name", "Asha", "fullName", "Asha");

        check(oldClient(v1).equals("Asha"), "the old client works today");
        check(fails(() -> oldClient(renamed)), "a rename breaks it");
        check(oldClient(expanded).equals("Asha"), "sending both fields keeps it working");
        check(fails(() -> strictClient(expanded)), "a strict reader breaks even on an added field");

        System.out.println("\n-- One model inside, adapters at the edge --");
        Function<Map<String, Object>, Map<String, Object>> toV1 =
                current -> Map.of("name", current.get("fullName"));
        check(oldClient(toV1.apply(renamed)).equals("Asha"), "v1 is produced from the current shape");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
