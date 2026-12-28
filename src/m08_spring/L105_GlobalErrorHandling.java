import java.util.*;

/** L105: mapping exceptions to responses without leaking details. Run: ./run.sh 105 */
public class L105_GlobalErrorHandling {

    static final class NotFound extends RuntimeException {
        NotFound(String m) {
            super(m);
        }
    }

    static final class OutOfStock extends RuntimeException {
        OutOfStock(String m) {
            super(m);
        }
    }

    record Problem(int status, String detail) {}

    static final List<String> LOG = new ArrayList<>();

    static Problem handle(Runnable endpoint) {
        try {
            endpoint.run();
            return new Problem(200, "");
        } catch (NotFound e) {
            return new Problem(404, e.getMessage());
        } catch (OutOfStock e) {
            return new Problem(409, e.getMessage());
        } catch (RuntimeException e) {
            String id = "err-" + (LOG.size() + 1);
            LOG.add(id + " " + e);
            return new Problem(500, "something went wrong, reference " + id);
        }
    }

    public static void main(String[] args) {
        check(handle(() -> { throw new NotFound("no order 9"); }).status() == 404, "not found");
        check(handle(() -> { throw new OutOfStock("only 2 left"); }).status() == 409, "conflict");
        Problem p = handle(() -> { throw new IllegalStateException("password=abc at db:5432"); });
        System.out.println("  " + p);
        check(p.status() == 500 && !p.detail().contains("abc"), "the client sees no internals");
        check(LOG.get(0).contains("db:5432") && p.detail().contains("err-1"), "the log has them, found by reference");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
