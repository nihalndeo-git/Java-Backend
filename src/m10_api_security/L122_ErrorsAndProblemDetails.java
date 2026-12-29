import java.util.*;

/** L122: domain exceptions mapped to problem details without leaking internals. Run: ./run.sh 122 */
public class L122_ErrorsAndProblemDetails {

    static final class InsufficientFunds extends RuntimeException {
        InsufficientFunds(String message) { super(message); }
    }

    static final class Invalid extends RuntimeException {
        final Map<String, String> fields;
        Invalid(Map<String, String> fields) { this.fields = fields; }
    }

    record Problem(String type, int status, String detail) {}

    static Problem toProblem(Exception e, String traceId) {
        return switch (e) {
            case InsufficientFunds f -> new Problem("insufficient-funds", 409, f.getMessage());
            case Invalid i -> new Problem("validation", 422, i.fields.toString());
            default -> new Problem("internal", 500, "Something failed. Quote trace id " + traceId);
        };
    }

    static void validate(String email, int age) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (!email.contains("@")) errors.put("email", "not an address");
        if (age < 18) errors.put("age", "must be 18 or over");
        if (!errors.isEmpty()) throw new Invalid(errors);
    }

    public static void main(String[] args) {
        Problem funds = toProblem(new InsufficientFunds("Balance 30, price 50"), "a1");
        check(funds.status() == 409 && funds.type().equals("insufficient-funds"), "a domain error gets its own type");

        Problem invalid = null;
        try {
            validate("nobody", 12);
        } catch (Invalid e) {
            invalid = toProblem(e, "a2");
        }
        check(invalid.detail().contains("email") && invalid.detail().contains("age"), "both errors in one response");

        Problem bug = toProblem(new RuntimeException("password=hunter2 at db-prod-1:5432"), "a3");
        System.out.println(bug);
        check(bug.status() == 500, "unknown errors are a 500");
        check(!bug.detail().contains("hunter2") && !bug.detail().contains("db-prod"), "no internals reach the caller");
        check(bug.detail().contains("a3"), "the caller has an id to report");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
