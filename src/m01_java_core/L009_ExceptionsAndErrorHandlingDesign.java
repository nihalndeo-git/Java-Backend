import java.util.ArrayList;
import java.util.List;

/** L009: resources, suppressed errors, lost causes, and mapping errors at the edge. Run: ./run.sh 9 */
public class L009_ExceptionsAndErrorHandlingDesign {

    static final class Resource implements AutoCloseable {
        private final String name;
        private final List<String> events;
        private final boolean failOnClose;

        Resource(String name, List<String> events, boolean failOnClose) {
            this.name = name;
            this.events = events;
            this.failOnClose = failOnClose;
            events.add("open " + name);
        }

        @Override
        public void close() {
            events.add("close " + name);
            if (failOnClose) {
                throw new IllegalStateException("close failed: " + name);
            }
        }
    }

    // A small domain hierarchy: callers can react to the kind of failure.
    static class OrderException extends RuntimeException {
        OrderException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static final class OrderNotFound extends OrderException {
        OrderNotFound(String id) {
            super("no order " + id, null);
        }
    }

    static final class PaymentUnavailable extends OrderException {
        PaymentUnavailable(Throwable cause) {
            super("payment provider unavailable", cause);
        }
    }

    /** The one place where exceptions become HTTP responses. */
    static int statusFor(RuntimeException e) {
        if (e instanceof OrderNotFound) {
            return 404;
        }
        if (e instanceof PaymentUnavailable) {
            return 503;
        }
        if (e instanceof IllegalArgumentException) {
            return 400;
        }
        return 500;
    }

    @SuppressWarnings("finally")
    static String swallowing() {
        try {
            throw new IllegalStateException("the database is down");
        } finally {
            return "all good"; // discards the exception without a trace
        }
    }

    public static void main(String[] args) {
        System.out.println("-- try-with-resources --");
        List<String> events = new ArrayList<>();
        Throwable caught = null;
        try (var connection = new Resource("connection", events, true);
             var statement = new Resource("statement", events, false)) {
            throw new IllegalStateException("query failed");
        } catch (IllegalStateException e) {
            caught = e;
        }
        System.out.println(events);
        check(events.equals(List.of("open connection", "open statement", "close statement", "close connection")),
                "closed in reverse order, even on failure");
        check(caught.getMessage().equals("query failed"), "the real error is the one thrown");
        check(caught.getSuppressed().length == 1, "the close failure is attached as suppressed");

        System.out.println("\n-- finally can destroy an exception --");
        check(swallowing().equals("all good"), "return inside finally hid a failure");

        System.out.println("\n-- Keep the cause --");
        RuntimeException provider = new IllegalStateException("connect timed out");
        check(new PaymentUnavailable(provider).getCause() == provider, "wrapped: the trail survives");
        RuntimeException lost = new RuntimeException("payment failed"); // cause not passed
        check(lost.getCause() == null, "unwrapped: nobody will know why");

        System.out.println("\n-- Mapping at the edge --");
        check(statusFor(new OrderNotFound("9")) == 404, "missing");
        check(statusFor(new PaymentUnavailable(provider)) == 503, "dependency down");
        check(statusFor(new IllegalArgumentException("qty")) == 400, "caller's mistake");
        check(statusFor(new NullPointerException()) == 500, "our bug");

        System.out.println("\n-- What a stack trace costs --");
        long withTrace = time(() -> new RuntimeException("x"));
        long without = time(() -> new RuntimeException("x", null, false, false) {
        });
        System.out.println("100,000 exceptions: with trace " + withTrace + " ms, without " + without + " ms");
        check(withTrace > without, "capturing the stack is the expensive part");
        System.out.println("All checks passed.");
    }

    static volatile Object sink;

    static long time(java.util.function.Supplier<Object> make) {
        long start = System.nanoTime();
        for (int i = 0; i < 100_000; i++) {
            sink = make.get();
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
