import java.io.Writer;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;

/** L007: records, sealed types and pattern matching, including what the compiler catches. Run: ./run.sh 7 */
public class L007_RecordsSealedTypesAndPatternMatching {

    record Money(long paise, String currency) {
        Money { // compact constructor: runs before the fields are assigned
            if (paise < 0) {
                throw new IllegalArgumentException("negative money");
            }
            currency = currency.toUpperCase(Locale.ROOT);
        }

        Money plus(Money other) {
            if (!currency.equals(other.currency)) {
                throw new IllegalArgumentException("mixed currencies");
            }
            return new Money(Math.addExact(paise, other.paise), currency);
        }
    }

    record LeakyOrder(String id, List<String> items) {
    }

    record Order(String id, List<String> items) {
        Order {
            items = List.copyOf(items);
        }
    }

    record Blob(byte[] data) {
    }

    sealed interface PaymentResult permits Approved, Declined, Pending {
    }

    record Approved(String reference) implements PaymentResult {
    }

    record Declined(String reason, boolean retryable) implements PaymentResult {
    }

    record Pending(Duration checkAfter) implements PaymentResult {
    }

    static String describe(PaymentResult result) {
        return switch (result) { // no default: the compiler knows every case
            case Approved(var reference) -> "paid " + reference;
            case Declined(var reason, var retryable) when retryable -> "try again: " + reason;
            case Declined(var reason, var retryable) -> "failed: " + reason;
            case Pending(var wait) -> "check in " + wait.toSeconds() + "s";
        };
    }

    /** NAIVE: statuses as strings. A new one slips silently into default. */
    static String describeByString(String status) {
        return switch (status) {
            case "APPROVED" -> "paid";
            case "PENDING" -> "waiting";
            default -> "failed";
        };
    }

    /** Compiles a snippet against a sealed type S with two subtypes A and B. */
    static boolean compiles(String member) throws Exception {
        String source = "class Demo { sealed interface S permits A, B {} record A() implements S {} "
                + "record B() implements S {} " + member + " }";
        var file = new SimpleJavaFileObject(URI.create("string:///Demo.java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return source;
            }
        };
        Path out = Files.createTempDirectory("l007");
        return ToolProvider.getSystemJavaCompiler()
                .getTask(Writer.nullWriter(), null, diagnostic -> {
                }, List.of("-d", out.toString()), null, List.of(file))
                .call();
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- Records --");
        Money a = new Money(500, "inr");
        Money b = new Money(500, "INR");
        System.out.println(a);
        check(a.equals(b) && a.hashCode() == b.hashCode(), "equality by components, after normalising");
        check(a.plus(b).paise() == 1000, "methods are allowed");
        check(rejects(() -> new Money(-1, "INR")), "an invalid record cannot exist");

        List<String> items = new ArrayList<>(List.of("pen"));
        LeakyOrder leaky = new LeakyOrder("o1", items);
        Order safe = new Order("o1", items);
        items.add("laptop");
        check(leaky.items().size() == 2, "a record is only SHALLOWLY immutable");
        check(safe.items().size() == 1, "copying in the constructor fixes it");
        check(!new Blob(new byte[] {1}).equals(new Blob(new byte[] {1})), "array components compare by identity");

        System.out.println("\n-- Sealed types and switch --");
        for (PaymentResult r : List.of(new Approved("TX9"), new Declined("timeout", true),
                new Declined("stolen card", false), new Pending(Duration.ofSeconds(30)))) {
            System.out.println("  " + describe(r));
        }
        check(describe(new Declined("x", true)).startsWith("try again"), "the guard picks the first matching case");
        check(describeByString("REFUNDED").equals("failed"), "strings: a refund is reported as a failure");

        System.out.println("\n-- What the compiler catches --");
        check(compiles("int f(S s) { return switch (s) { case A a -> 1; case B b -> 2; }; }"),
                "covering both subtypes compiles without default");
        check(!compiles("int f(S s) { return switch (s) { case A a -> 1; }; }"),
                "forgetting a subtype is a COMPILE error");

        Object value = a;
        if (value instanceof Money(var paise, var currency) && paise > 100) {
            check(currency.equals("INR"), "instanceof can take a record apart");
        }
        System.out.println("All checks passed.");
    }

    static boolean rejects(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
