import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;

/** L047: static factory methods, a registry factory and an abstract factory. Run: ./run.sh 47 */
public class L047_FactoryAndAbstractFactory {

    // ---------- 1. Static factory methods ----------
    record Money(long cents, String currency) {
        private static final Money ZERO_EUR = new Money(0, "EUR");

        static Money ofCents(long cents) {
            return cents == 0 ? ZERO_EUR : new Money(cents, "EUR"); // may reuse an object
        }

        static Money parse(String text) { // the name says what it does; a constructor cannot
            String[] parts = text.split(" ");
            return new Money(Math.round(Double.parseDouble(parts[0]) * 100), parts[1]);
        }
    }

    // ---------- 2. Factory: choose an implementation from data ----------
    interface Payment {
        String pay(int amount);
    }

    record Card(String number) implements Payment {
        public String pay(int amount) {
            return "card ..." + number.substring(number.length() - 4) + " " + amount;
        }
    }

    record Wallet(String id) implements Payment {
        public String pay(int amount) {
            return "wallet " + id + " " + amount;
        }
    }

    static final class PaymentFactory {
        private final Map<String, Function<String, Payment>> creators;

        PaymentFactory(Map<String, Function<String, Payment>> creators) {
            this.creators = Map.copyOf(creators);
        }

        Payment create(String type, String detail) {
            Function<String, Payment> creator = creators.get(type);
            if (creator == null) {
                throw new IllegalArgumentException("unknown payment type '" + type + "', expected one of " + types());
            }
            return creator.apply(detail);
        }

        Set<String> types() {
            return new TreeSet<>(creators.keySet());
        }
    }

    // ---------- 3. Abstract factory: families that must match ----------
    interface Queue {
        String publish(String message);
    }

    interface Storage {
        String save(String file);
    }

    interface Cloud {
        Queue queue();

        Storage storage();
    }

    static final class Production implements Cloud {
        public Queue queue() {
            return m -> "broker<-" + m;
        }

        public Storage storage() {
            return f -> "bucket/" + f;
        }
    }

    static final class Local implements Cloud {
        public Queue queue() {
            return m -> "memory<-" + m;
        }

        public Storage storage() {
            return f -> "/tmp/" + f;
        }
    }

    static List<String> uploadReport(Cloud cloud) { // knows no concrete class
        return List.of(cloud.storage().save("report.pdf"), cloud.queue().publish("report ready"));
    }

    public static void main(String[] args) {
        System.out.println("-- Static factory methods --");
        check(Money.parse("12.50 USD").equals(new Money(1250, "USD")), "a name that explains");
        check(Money.ofCents(0) == Money.ofCents(0), "may return a cached object; 'new' never can");

        System.out.println("\n-- A factory driven by data --");
        var factory = new PaymentFactory(Map.of("CARD", Card::new, "WALLET", Wallet::new));
        check(factory.create("CARD", "4111111111111111").pay(50).equals("card ...1111 50"), "type from the request");
        String error = "";
        try {
            factory.create("CASH", "");
        } catch (IllegalArgumentException e) {
            error = e.getMessage();
        }
        System.out.println(error);
        check(error.contains("[CARD, WALLET]"), "an unknown type fails with a helpful message");

        System.out.println("\n-- Abstract factory --");
        check(uploadReport(new Production()).equals(List.of("bucket/report.pdf", "broker<-report ready")), "production family");
        check(uploadReport(new Local()).equals(List.of("/tmp/report.pdf", "memory<-report ready")),
                "local family: no way to mix a real queue with fake storage");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
