import java.util.*;

/** L124: a small breaking-change detector for request and response schemas. Run: ./run.sh 124 */
public class L124_OpenAPIAndContractFirst {

    record Field(String type, boolean required) {}

    static List<String> breaking(Map<String, Field> before, Map<String, Field> after, boolean request) {
        List<String> problems = new ArrayList<>();
        after.forEach((name, field) -> {
            Field old = before.get(name);
            if (request && field.required() && (old == null || !old.required())) {
                problems.add("now required: " + name);
            }
            if (old != null && !old.type().equals(field.type())) problems.add("type changed: " + name);
        });
        if (!request) {
            before.keySet().stream().filter(n -> !after.containsKey(n))
                    .forEach(n -> problems.add("removed: " + n));
        }
        return problems;
    }

    public static void main(String[] args) {
        var v1 = Map.of("id", new Field("integer", true), "note", new Field("string", false));
        var added = Map.of("id", new Field("integer", true), "note", new Field("string", false),
                "coupon", new Field("string", false));
        var required = Map.of("id", new Field("integer", true), "note", new Field("string", false),
                "coupon", new Field("string", true));
        var removed = Map.of("id", new Field("integer", true));
        var retyped = Map.of("id", new Field("string", true), "note", new Field("string", false));

        check(breaking(v1, added, true).isEmpty(), "a new optional request field is safe");
        check(breaking(v1, required, true).equals(List.of("now required: coupon")), "a new required one is not");
        check(breaking(v1, required, false).isEmpty(), "the same field in a response is safe");
        check(breaking(v1, removed, false).equals(List.of("removed: note")), "removing from a response breaks");
        check(breaking(v1, removed, true).isEmpty(), "dropping a request field the server ignores is fine");
        check(breaking(v1, retyped, false).equals(List.of("type changed: id")), "a type change always breaks");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
