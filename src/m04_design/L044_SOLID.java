import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** L044: one class that breaks every principle, then the same feature in small parts. Run: ./run.sh 44 */
public class L044_SOLID {

    record Order(String customer, String type, int amount) {
    }

    // ---------- BEFORE: pricing, storage and mail in one class ----------
    static final class OrderManager {
        final List<String> sideEffects = new ArrayList<>();

        int place(Order order) {
            int price = order.amount();
            if (order.type().equals("STUDENT")) {        // a new type means editing this method
                price = price * 80 / 100;
            } else if (order.type().equals("STAFF")) {
                price = price * 50 / 100;
            }
            sideEffects.add("INSERT order " + price);    // tied to one database
            sideEffects.add("SMTP to " + order.customer()); // and one mail server
            return price;
        }
    }

    // ---------- AFTER ----------
    interface Discount {                     // O: add behaviour by adding a class
        int apply(int amount);
    }

    interface OrderStore {                   // I: small interfaces
        void save(Order order, int price);
    }

    interface Notifier {
        void send(String to, String text);
    }

    static final class OrderService {        // S: only the steps of placing an order
        private final Map<String, Discount> discounts;
        private final OrderStore store;      // D: depends on abstractions it is given
        private final Notifier notifier;

        OrderService(Map<String, Discount> discounts, OrderStore store, Notifier notifier) {
            this.discounts = discounts;
            this.store = store;
            this.notifier = notifier;
        }

        int place(Order order) {
            int price = discounts.getOrDefault(order.type(), a -> a).apply(order.amount());
            store.save(order, price);
            notifier.send(order.customer(), "paid " + price);
            return price;
        }
    }

    // ---------- Liskov ----------
    static class Rectangle {
        protected int width;
        protected int height;

        void setWidth(int w) {
            width = w;
        }

        void setHeight(int h) {
            height = h;
        }

        int area() {
            return width * height;
        }
    }

    static final class Square extends Rectangle {
        @Override
        void setWidth(int w) {
            width = height = w;
        }

        @Override
        void setHeight(int h) {
            width = height = h;
        }
    }

    /** Correct for every Rectangle, according to Rectangle's own promise. */
    static int stretch(Rectangle r) {
        r.setWidth(5);
        r.setHeight(4);
        return r.area();
    }

    public static void main(String[] args) {
        System.out.println("-- Before --");
        OrderManager manager = new OrderManager();
        check(manager.place(new Order("ana", "STUDENT", 100)) == 80, "it works...");
        check(manager.sideEffects.size() == 2, "...but a price check cannot run without a database and mail");

        System.out.println("\n-- After: test with simple fakes --");
        List<Integer> saved = new ArrayList<>();
        List<String> sent = new ArrayList<>();
        Map<String, Discount> discounts = Map.of("STUDENT", a -> a * 80 / 100, "STAFF", a -> a * 50 / 100);
        var service = new OrderService(discounts, (o, p) -> saved.add(p), (to, text) -> sent.add(to + ":" + text));
        check(service.place(new Order("ana", "STUDENT", 100)) == 80, "same behaviour");
        check(saved.equals(List.of(80)) && sent.equals(List.of("ana:paid 80")), "every collaborator is replaceable");

        System.out.println("\n-- Open for extension --");
        var extended = new OrderService(Map.of("BLACK_FRIDAY", a -> a - 30), (o, p) -> { }, (to, t) -> { });
        check(extended.place(new Order("bo", "BLACK_FRIDAY", 100)) == 70, "a new discount without touching OrderService");

        System.out.println("\n-- Liskov substitution --");
        check(stretch(new Rectangle()) == 20, "a rectangle keeps its promise");
        check(stretch(new Square()) == 16, "a Square is-a Rectangle in maths, but not in behaviour");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
