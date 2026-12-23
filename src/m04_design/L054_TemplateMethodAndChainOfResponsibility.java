import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** L054: a fixed skeleton with open steps; a chain in which each link may stop. Run: ./run.sh 54 */
public class L054_TemplateMethodAndChainOfResponsibility {

    // ---------- 1. Template Method ----------
    abstract static class Importer {
        final List<String> steps = new ArrayList<>();

        /** The skeleton. final: subclasses fill in steps, they do not change the order. */
        final int run(String raw) {
            steps.add("open");
            try {
                List<String> rows = parse(raw);
                int saved = 0;
                for (String row : rows) {
                    if (isValid(row)) {
                        saved++;
                    }
                }
                steps.add("save " + saved);
                return saved;
            } finally {
                steps.add("close"); // no subclass can forget this
            }
        }

        abstract List<String> parse(String raw); // must be filled in

        boolean isValid(String row) { // hook: may be changed
            return !row.isBlank();
        }
    }

    static final class CsvImporter extends Importer {
        List<String> parse(String raw) {
            return List.of(raw.split(",", -1));
        }
    }

    static final class NumberLinesImporter extends Importer {
        List<String> parse(String raw) {
            return raw.lines().toList();
        }

        @Override
        boolean isValid(String row) {
            return row.matches("\\d+");
        }
    }

    /** The same idea without inheritance: pass the open step as a function. */
    static int runWith(String raw, Function<String, List<String>> parse, List<String> steps) {
        steps.add("open");
        try {
            return parse.apply(raw).size();
        } finally {
            steps.add("close");
        }
    }

    // ---------- 2. Chain of Responsibility, in the style of servlet filters ----------
    record Request(String path, Map<String, String> headers) {}

    record Response(int status, String body) {}

    interface Handler {
        Response handle(Request r);
    }

    interface Filter {
        Response apply(Request r, Handler next); // call next, or answer yourself
    }

    static Handler chain(List<Filter> filters, Handler end) {
        Handler current = end;
        for (int i = filters.size() - 1; i >= 0; i--) { // build from the inside out
            Filter f = filters.get(i);
            Handler next = current;
            current = r -> f.apply(r, next);
        }
        return current;
    }

    public static void main(String[] args) {
        System.out.println("-- Template method --");
        var csv = new CsvImporter();
        check(csv.run("a,b,,c") == 3, "csv: 3 of 4 cells are not blank");
        var numbers = new NumberLinesImporter();
        check(numbers.run("1\nx\n22") == 2, "own hook: only numbers count");
        check(csv.steps.equals(List.of("open", "save 3", "close")), "the skeleton is the same: " + csv.steps);

        var broken = new Importer() {
            List<String> parse(String raw) {
                throw new IllegalStateException("bad file");
            }
        };
        try {
            broken.run("?");
        } catch (IllegalStateException e) {
            System.out.println("  import failed: " + e.getMessage());
        }
        check(broken.steps.equals(List.of("open", "close")), "closed although the subclass threw an exception");
        var steps = new ArrayList<String>();
        check(runWith("a b", s -> List.of(s.split(" ")), steps) == 2 && steps.size() == 2, "the same with a lambda, no subclass");

        System.out.println("\n-- Chain of responsibility --");
        var log = new ArrayList<String>();
        Filter logging = (r, next) -> {
            log.add("log in");
            Response response = next.handle(r);
            log.add("log out " + response.status());
            return response;
        };
        Filter auth = (r, next) -> {
            log.add("auth");
            return r.headers().containsKey("Authorization") ? next.handle(r) : new Response(401, "who are you?");
        };
        Handler controller = r -> {
            log.add("controller");
            return new Response(200, "hello");
        };

        Handler app = chain(List.of(logging, auth), controller);
        check(app.handle(new Request("/me", Map.of("Authorization", "x"))).status() == 200, "allowed");
        check(log.equals(List.of("log in", "auth", "controller", "log out 200")), "in, in, controller, out: " + log);

        log.clear();
        check(app.handle(new Request("/me", Map.of())).status() == 401, "refused");
        check(log.equals(List.of("log in", "auth", "log out 401")), "auth stopped the chain; the controller never ran");

        log.clear();
        chain(List.of(auth, logging), controller).handle(new Request("/me", Map.of()));
        check(log.equals(List.of("auth")), "other order: refused requests no longer appear in the log");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
