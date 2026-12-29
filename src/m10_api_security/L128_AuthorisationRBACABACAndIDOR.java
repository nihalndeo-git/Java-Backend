import java.util.*;

/** L128: IDOR and mass assignment, and the checks that stop them. Run: ./run.sh 128 */
public class L128_AuthorisationRBACABACAndIDOR {

    record User(String name, String tenant, String role, int approvalLimit) {}

    record Invoice(int id, String tenant, int amount) {}

    static final Map<Integer, Invoice> DB = Map.of(
            1001, new Invoice(1001, "acme", 500),
            1002, new Invoice(1002, "globex", 90_000),
            1003, new Invoice(1003, "acme", 20_000));

    static final Map<String, Set<String>> ROLES = Map.of(
            "viewer", Set.of("invoice:read"),
            "manager", Set.of("invoice:read", "invoice:approve"));

    static Invoice naiveGet(int id) {
        return DB.get(id);
    }

    static Optional<Invoice> get(User user, int id) {
        if (!ROLES.getOrDefault(user.role(), Set.of()).contains("invoice:read")) return Optional.empty();
        return Optional.ofNullable(DB.get(id)).filter(i -> i.tenant().equals(user.tenant()));
    }

    static boolean mayApprove(User user, int id) {
        return ROLES.getOrDefault(user.role(), Set.of()).contains("invoice:approve")
                && get(user, id).filter(i -> i.amount() <= user.approvalLimit()).isPresent();
    }

    static Map<String, String> update(Map<String, String> profile, Map<String, String> request) {
        Map<String, String> result = new HashMap<>(profile);
        request.forEach((k, v) -> {
            if (Set.of("name", "phone").contains(k)) result.put(k, v);
        });
        return result;
    }

    public static void main(String[] args) {
        User ben = new User("ben", "acme", "viewer", 0);
        User mia = new User("mia", "acme", "manager", 10_000);

        check(naiveGet(1002).tenant().equals("globex"), "without a check, Ben reads another company's invoice");
        check(get(ben, 1002).isEmpty(), "with an ownership check it is simply not found");
        check(get(ben, 1001).isPresent(), "his own company's invoice works");
        check(!mayApprove(ben, 1001), "a viewer cannot approve");
        check(mayApprove(mia, 1001), "a manager approves within the limit");
        check(!mayApprove(mia, 1003), "but not above it");
        check(!mayApprove(mia, 1002), "and never another tenant's");

        var changed = update(Map.of("name", "Ben", "role", "viewer"), Map.of("name", "Benny", "role", "admin"));
        check(changed.get("name").equals("Benny") && changed.get("role").equals("viewer"),
                "the role field in the request was ignored");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
