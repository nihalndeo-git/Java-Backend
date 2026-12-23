import java.util.ArrayList;
import java.util.List;

/** L006: interfaces, abstract classes, default-method conflicts and composing behaviour. Run: ./run.sh 6 */
public class L006_InterfacesAbstractClassesAndComposition {

    interface Sender {
        String send(String message);
    }

    /** Fails a set number of times, then works. Stands for an unreliable provider. */
    static final class FlakySender implements Sender {
        int failuresLeft;
        int calls;

        FlakySender(int failures) {
            this.failuresLeft = failures;
        }

        public String send(String message) {
            calls++;
            if (failuresLeft-- > 0) {
                throw new IllegalStateException("provider unavailable");
            }
            return "sent: " + message;
        }
    }

    // Each feature is one small class that wraps any Sender.
    record Retrying(Sender next, int attempts) implements Sender {
        public String send(String message) {
            IllegalStateException last = null;
            for (int i = 0; i < attempts; i++) {
                try {
                    return next.send(message);
                } catch (IllegalStateException e) {
                    last = e;
                }
            }
            throw last;
        }
    }

    record Logging(Sender next, List<String> log) implements Sender {
        public String send(String message) {
            log.add("sending " + message);
            return next.send(message);
        }
    }

    record Signing(Sender next) implements Sender {
        public String send(String message) {
            return next.send(message + " [signed]");
        }
    }

    /** An abstract class: shared state plus a fixed skeleton with one hole in it. */
    abstract static class ReportJob {
        private final String name;
        final List<String> trace = new ArrayList<>();

        ReportJob(String name) {
            this.name = name;
        }

        final String run() { // final: subclasses cannot skip the steps
            trace.add("start");
            String body = build();
            trace.add("done");
            return name + ": " + body;
        }

        protected abstract String build();
    }

    static final class SalesReport extends ReportJob {
        SalesReport() {
            super("sales");
        }

        @Override
        protected String build() {
            return "42 orders";
        }
    }

    // --- Default method conflicts --------------------------------------------------------

    interface Auditable {
        default String tag() {
            return "audit";
        }
    }

    interface Traceable {
        default String tag() {
            return "trace";
        }
    }

    interface DetailedAudit extends Auditable {
        @Override
        default String tag() {
            return "detailed";
        }
    }

    static class Base {
        public String tag() {
            return "class";
        }
    }

    static class ClassAndInterface extends Base implements Auditable {
    }

    static class SubAndSuper implements Auditable, DetailedAudit {
    }

    static class TwoUnrelated implements Auditable, Traceable {
        @Override
        public String tag() { // required: the compiler will not choose for you
            return Auditable.super.tag() + "+" + Traceable.super.tag();
        }
    }

    public static void main(String[] args) {
        System.out.println("-- Composing behaviour --");
        List<String> log = new ArrayList<>();
        FlakySender provider = new FlakySender(2);
        Sender sender = new Logging(new Retrying(new Signing(provider), 3), log);
        String result = sender.send("hello");
        System.out.println(result + " after " + provider.calls + " calls, " + log.size() + " log line");
        check(result.equals("sent: hello [signed]"), "signed, retried and delivered");
        check(provider.calls == 3 && log.size() == 1, "logging outside retry logs the request once");

        List<String> attemptLog = new ArrayList<>();
        new Retrying(new Logging(new FlakySender(2), attemptLog), 3).send("hello");
        check(attemptLog.size() == 3, "logging inside retry logs every attempt: order matters");

        int features = 5;
        System.out.println(features + " optional features: " + (1 << features)
                + " subclasses by inheritance, " + features + " wrappers by composition");
        check((1 << features) == 32, "combinations double with each feature");

        System.out.println("\n-- Abstract class --");
        ReportJob job = new SalesReport();
        check(job.run().equals("sales: 42 orders"), "the subclass filled only the hole");
        check(job.trace.equals(List.of("start", "done")), "the parent kept control of the steps");

        System.out.println("\n-- Which default wins --");
        check(new ClassAndInterface().tag().equals("class"), "a class method beats a default");
        check(new SubAndSuper().tag().equals("detailed"), "the more specific interface wins");
        check(new TwoUnrelated().tag().equals("audit+trace"), "unrelated defaults must be resolved by hand");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
