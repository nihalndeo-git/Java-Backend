import java.util.*;

/** L104: collecting all violations without repeating the values. Run: ./run.sh 104 */
public class L104_Validation {

    record CreateUser(String email, String password, int age) {}

    static List<String> validate(CreateUser u) {
        List<String> errors = new ArrayList<>();
        if (u.email() == null || !u.email().matches("[^@\\s]+@[^@\\s]+")) {
            errors.add("email: must be an e-mail address");
        }
        if (u.password() == null || u.password().length() < 12 || u.password().length() > 128) {
            errors.add("password: must be 12 to 128 characters");
        }
        if (u.age() < 13) {
            errors.add("age: must be at least 13");
        }
        return errors;
    }

    public static void main(String[] args) {
        check(validate(new CreateUser("a@x.com", "correct horse battery", 30)).isEmpty(), "valid input passes");
        List<String> errors = validate(new CreateUser("nope", "hunter2", 9));
        errors.forEach(e -> System.out.println("  " + e));
        check(errors.size() == 3, "all problems at once");
        check(!errors.toString().contains("hunter2"), "the password is not echoed");
        check(validate(new CreateUser(null, null, 20)).size() == 2, "null is rejected explicitly");
        check(validate(new CreateUser("a@x.com", "x".repeat(10_000), 20)).size() == 1, "length has an upper limit");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
