import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** L048: named optional parameters, validation in build(), and safe copies. Run: ./run.sh 48 */
public class L048_Builder {

    static final class Request {
        final String method;
        final String url;
        final Map<String, String> headers;
        final String body;
        final Duration timeout;

        private Request(Builder b) {
            this.method = b.method;
            this.url = b.url;
            this.headers = Map.copyOf(b.headers); // a copy: later changes to the builder cannot reach us
            this.body = b.body;
            this.timeout = b.timeout;
        }

        static Builder to(String url) { // the required value is asked for first
            return new Builder(url);
        }

        Builder toBuilder() {
            Builder b = new Builder(url).method(method).timeout(timeout);
            b.headers.putAll(headers);
            b.body = body;
            return b;
        }

        static final class Builder {
            private final String url;
            private String method = "GET"; // defaults live in one place
            private final Map<String, String> headers = new LinkedHashMap<>();
            private String body;
            private Duration timeout = Duration.ofSeconds(5);

            private Builder(String url) {
                this.url = url;
            }

            Builder method(String value) {
                method = value;
                return this;
            }

            Builder header(String name, String value) {
                headers.put(name, value);
                return this;
            }

            Builder body(String value) {
                body = value;
                return this;
            }

            Builder timeout(Duration value) {
                timeout = value;
                return this;
            }

            Request build() { // the only place where all fields can be judged together
                List<String> problems = new ArrayList<>();
                if (url == null || !url.startsWith("http")) {
                    problems.add("url must start with http");
                }
                if (body != null && method.equals("GET")) {
                    problems.add("GET must not have a body");
                }
                if (timeout.isNegative() || timeout.isZero()) {
                    problems.add("timeout must be positive");
                }
                if (!problems.isEmpty()) {
                    throw new IllegalStateException(String.join("; ", problems));
                }
                return new Request(this);
            }
        }
    }

    // A record needs no builder until it has many optional parts. "Withers" cover small changes.
    record Page(int number, int size, String sort) {
        Page {
            if (size < 1 || size > 100) {
                throw new IllegalArgumentException("size must be 1..100");
            }
        }

        static Page first() {
            return new Page(0, 20, "id");
        }

        Page withSize(int newSize) {
            return new Page(number, newSize, sort);
        }
    }

    public static void main(String[] args) {
        System.out.println("-- Reads like a sentence --");
        Request request = Request.to("https://api.example.com/orders")
                .method("POST")
                .header("Accept", "application/json")
                .body("{}")
                .build();
        check(request.method.equals("POST") && request.timeout.toSeconds() == 5, "set what you need, defaults for the rest");

        System.out.println("\n-- Rules across fields, reported together --");
        String error = "";
        try {
            Request.to("ftp://x").body("{}").timeout(Duration.ZERO).build();
        } catch (IllegalStateException e) {
            error = e.getMessage();
        }
        System.out.println(error);
        check(error.split(";").length == 3, "three mistakes in one message; no invalid object was ever created");

        System.out.println("\n-- The result is independent of the builder --");
        var builder = Request.to("https://a.example").header("X", "1");
        Request first = builder.build();
        Request second = builder.header("X", "2").build();
        check(first.headers.get("X").equals("1") && second.headers.get("X").equals("2"), "copied, not shared");

        System.out.println("\n-- Change one thing --");
        Request patient = request.toBuilder().timeout(Duration.ofSeconds(30)).build();
        check(patient.timeout.toSeconds() == 30 && patient.body.equals("{}") && request.timeout.toSeconds() == 5,
                "a modified copy; the original is untouched");
        check(Page.first().withSize(50).equals(new Page(0, 50, "id")), "for small records, a 'wither' is enough");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
