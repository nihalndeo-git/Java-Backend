import java.util.*;

/** L098: a container of about thirty lines: it resolves constructors and finds cycles. Run: ./run.sh 98 */
public class L098_InversionOfControlAndTheContainer {

    interface Repository {
        String find(int id);
    }

    static final class InMemoryRepository implements Repository {
        public String find(int id) {
            return "order-" + id;
        }
    }

    static final class Service {
        final Repository repository;

        Service(Repository repository) {
            this.repository = repository;
        }
    }

    static final class Ping {
        Ping(Pong p) {}
    }

    static final class Pong {
        Pong(Ping p) {}
    }

    static final class Container {
        private final List<Class<?>> definitions;
        private final Map<Class<?>, Object> singletons = new HashMap<>();
        private final Set<Class<?>> building = new LinkedHashSet<>();

        Container(Class<?>... definitions) {
            this.definitions = List.of(definitions);
        }

        <T> T get(Class<T> wanted) {
            List<Class<?>> matches = definitions.stream().filter(wanted::isAssignableFrom).toList();
            if (matches.size() != 1) {
                throw new IllegalStateException(matches.size() + " beans for " + wanted.getSimpleName());
            }
            Class<?> type = matches.get(0);
            Object bean = singletons.get(type);
            if (bean == null) {
                if (!building.add(type)) {
                    throw new IllegalStateException("circular dependency at " + type.getSimpleName());
                }
                try {
                    var constructor = type.getDeclaredConstructors()[0];
                    Object[] args = Arrays.stream(constructor.getParameterTypes()).map(this::get).toArray();
                    constructor.setAccessible(true);
                    bean = constructor.newInstance(args);
                    singletons.put(type, bean);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                } finally {
                    building.remove(type);
                }
            }
            return wanted.cast(bean);
        }
    }

    static String error(Runnable r) {
        try {
            r.run();
            return "";
        } catch (IllegalStateException e) {
            return e.getMessage();
        }
    }

    public static void main(String[] args) {
        Container c = new Container(Service.class, InMemoryRepository.class);
        Service service = c.get(Service.class);
        check(service.repository.find(7).equals("order-7"), "the dependency was built and handed in");
        check(c.get(Service.class) == service, "one instance, reused");
        check(new Service(id -> "fake").repository.find(1).equals("fake"), "a test needs no container");
        check(error(() -> new Container(Service.class).get(Service.class)).startsWith("0 beans"), "missing bean fails early");
        check(error(() -> new Container(Ping.class, Pong.class).get(Ping.class)).startsWith("circular"), "cycle detected");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
