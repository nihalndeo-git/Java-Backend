import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** L050: tell others that something happened, without knowing them. Run: ./run.sh 50 */
public class L050_Observer {

    record OrderPlaced(String orderId, int cents) {}

    record OrderCancelled(String orderId) {}

    // ---------- BEFORE: the publisher iterates over a plain list and trusts every listener ----------
    static final class NaivePublisher {
        final List<Consumer<OrderPlaced>> listeners = new ArrayList<>();

        void publish(OrderPlaced event) {
            for (Consumer<OrderPlaced> l : listeners) {
                l.accept(event);
            }
        }
    }

    // ---------- AFTER: a small event bus ----------
    interface Subscription extends AutoCloseable {
        @Override
        void close(); // no checked exception
    }

    static final class EventBus {
        private final Map<Class<?>, List<Consumer<Object>>> listeners = new ConcurrentHashMap<>();
        final List<String> failures = new CopyOnWriteArrayList<>();

        <E> Subscription subscribe(Class<E> type, Consumer<? super E> listener) {
            Consumer<Object> wrapped = e -> listener.accept(type.cast(e));
            var list = listeners.computeIfAbsent(type, t -> new CopyOnWriteArrayList<>());
            list.add(wrapped);
            return () -> list.remove(wrapped);
        }

        void publish(Object event) {
            for (Consumer<Object> l : listeners.getOrDefault(event.getClass(), List.of())) {
                try {
                    l.accept(event);
                } catch (RuntimeException e) { // one bad listener must not stop the others
                    failures.add(e.getMessage());
                }
            }
        }

        int listenerCount(Class<?> type) {
            return listeners.getOrDefault(type, List.of()).size();
        }
    }

    public static void main(String[] args) {
        System.out.println("-- The naive publisher --");
        var naive = new NaivePublisher();
        var mails = new ArrayList<String>();
        naive.listeners.add(e -> { throw new IllegalStateException("analytics is down"); });
        naive.listeners.add(e -> mails.add(e.orderId()));
        boolean broke = false;
        try {
            naive.publish(new OrderPlaced("o1", 500));
        } catch (IllegalStateException e) {
            broke = true;
        }
        check(broke && mails.isEmpty(), "analytics failed, so the customer got no mail and the order call failed too");

        var once = new NaivePublisher();
        once.listeners.add(new Consumer<>() {
            public void accept(OrderPlaced e) {
                once.listeners.remove(this); // "only tell me once"
            }
        });
        once.listeners.add(e -> {});
        once.listeners.add(e -> {});
        boolean cme = false;
        try {
            once.publish(new OrderPlaced("o1", 500));
        } catch (ConcurrentModificationException e) {
            cme = true;
        }
        check(cme, "a listener that unsubscribes while being called breaks the loop");

        System.out.println("\n-- The event bus --");
        var bus = new EventBus();
        var revenue = new int[1];
        bus.subscribe(OrderPlaced.class, e -> { throw new IllegalStateException("analytics is down"); });
        bus.subscribe(OrderPlaced.class, e -> mails.add(e.orderId()));
        bus.subscribe(OrderPlaced.class, e -> revenue[0] += e.cents());
        bus.publish(new OrderPlaced("o2", 700));
        check(mails.equals(List.of("o2")) && revenue[0] == 700, "the healthy listeners were called");
        check(bus.failures.equals(List.of("analytics is down")), "the failure was recorded, not swallowed");

        bus.publish(new OrderCancelled("o2"));
        check(mails.size() == 1, "listeners get only the event type they asked for");

        System.out.println("\n-- Unsubscribing --");
        int before = bus.listenerCount(OrderPlaced.class);
        for (int i = 0; i < 1_000; i++) {
            bus.subscribe(OrderPlaced.class, e -> {}); // for example one per opened screen, never closed
        }
        check(bus.listenerCount(OrderPlaced.class) == before + 1_000, "forgotten listeners stay reachable: a memory leak");
        var second = new EventBus();
        try (Subscription s = second.subscribe(OrderPlaced.class, e -> {})) {
            check(second.listenerCount(OrderPlaced.class) == 1, "subscribed inside the block");
        }
        check(second.listenerCount(OrderPlaced.class) == 0, "try-with-resources unsubscribes");

        System.out.println("\n-- Synchronous means: same thread --");
        var thread = new String[1];
        second.subscribe(OrderPlaced.class, e -> thread[0] = Thread.currentThread().getName());
        second.publish(new OrderPlaced("o3", 1));
        check(thread[0].equals(Thread.currentThread().getName()), "a slow listener makes the publisher slow");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
