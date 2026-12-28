import java.util.*;

/** L106: a real JDK proxy, and the self-call that slips past it. Run: ./run.sh 106 */
public class L106_AOPAndProxies {

    interface Orders {
        void first();

        void second();
    }

    static final class Service implements Orders {
        final List<String> log = new ArrayList<>();

        public void first() {
            log.add("first");
            second(); // this.second(): no proxy
        }

        public void second() {
            log.add("second");
        }
    }

    static Orders proxy(Service target, List<String> advised) {
        return (Orders) java.lang.reflect.Proxy.newProxyInstance(
                Orders.class.getClassLoader(), new Class<?>[] {Orders.class},
                (p, method, args) -> {
                    advised.add(method.getName());
                    return method.invoke(target, args);
                });
    }

    public static void main(String[] args) {
        Service target = new Service();
        List<String> advised = new ArrayList<>();
        Orders bean = proxy(target, advised);
        bean.first();
        check(target.log.equals(List.of("first", "second")), "both methods ran");
        check(advised.equals(List.of("first")), "the advice ran once: the inner call skipped it");
        bean.second();
        check(advised.equals(List.of("first", "second")), "called from outside, it is advised");
        check(bean != (Object) target, "the caller holds the proxy, not the object");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
