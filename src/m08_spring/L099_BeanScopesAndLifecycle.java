import java.util.*;

/** L099: singleton against prototype, lifecycle order and shared state. Run: ./run.sh 99 */
public class L099_BeanScopesAndLifecycle {

    static final List<String> EVENTS = new ArrayList<>();

    static final class Cache {
        Cache() {
            EVENTS.add("construct");
        }

        void init() {
            EVENTS.add("postConstruct");
        }

        void close() {
            EVENTS.add("preDestroy");
        }
    }

    static final class Greeting {
        private String user; // shared by every thread

        String greet(String name, Runnable otherRequest) {
            user = name;
            otherRequest.run(); // another thread gets in here
            return "hello " + user;
        }
    }

    static final class Helper {}

    public static void main(String[] args) {
        Cache cache = new Cache();
        cache.init();
        cache.close();
        check(EVENTS.equals(List.of("construct", "postConstruct", "preDestroy")), "lifecycle order");

        Greeting singleton = new Greeting();
        String asha = singleton.greet("asha", () -> singleton.greet("ben", () -> {}));
        check(asha.equals("hello ben"), "asha is greeted with another user's name");

        java.util.function.Supplier<Helper> provider = Helper::new;
        Helper injectedOnce = provider.get();
        Helper a = injectedOnce;
        Helper b = injectedOnce;
        check(a == b, "a prototype injected once stays the same");
        check(provider.get() != provider.get(), "a provider gives a new one each time");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
