import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** L045: a working dependency injection container in about sixty lines. Run: ./run.sh 45 */
public class L045_DependencyInjectionFromScratch {

    @Retention(RetentionPolicy.RUNTIME)
    @interface Component {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Prototype { // a new object each time instead of one shared object
    }

    static final class Container {
        private final Set<Class<?>> known = new LinkedHashSet<>();
        private final Map<Class<?>, Object> singletons = new HashMap<>();
        private final Set<Class<?>> beingBuilt = new LinkedHashSet<>();
        final List<String> created = new ArrayList<>();

        Container(Class<?>... candidates) {
            for (Class<?> c : candidates) {
                if (c.isAnnotationPresent(Component.class)) {
                    known.add(c);
                }
            }
        }

        <T> T get(Class<T> wanted) {
            List<Class<?>> matches = known.stream().filter(wanted::isAssignableFrom).toList();
            if (matches.isEmpty()) {
                throw new IllegalStateException("no component for " + wanted.getSimpleName());
            }
            if (matches.size() > 1) {
                throw new IllegalStateException("more than one component for " + wanted.getSimpleName());
            }
            Class<?> type = matches.get(0);
            if (type.isAnnotationPresent(Prototype.class)) {
                return wanted.cast(build(type));
            }
            Object existing = singletons.get(type);
            if (existing == null) {
                existing = build(type);
                singletons.put(type, existing);
            }
            return wanted.cast(existing);
        }

        private Object build(Class<?> type) {
            if (!beingBuilt.add(type)) {
                throw new IllegalStateException("circular dependency: "
                        + beingBuilt.stream().map(Class::getSimpleName).toList() + " -> " + type.getSimpleName());
            }
            try {
                Constructor<?> constructor = type.getDeclaredConstructors()[0];
                constructor.setAccessible(true);
                Object[] arguments = Arrays.stream(constructor.getParameterTypes())
                        .map(this::get)          // the recursion that builds the whole graph
                        .toArray();
                Object made = constructor.newInstance(arguments);
                created.add(type.getSimpleName());
                return made;
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                throw new IllegalStateException("cannot create " + type.getSimpleName(), e);
            } finally {
                beingBuilt.remove(type);
            }
        }
    }

    // ---------- An application that knows nothing about the container ----------
    interface Clock {
        int hour();
    }

    @Component
    static final class FixedClock implements Clock {
        public int hour() {
            return 9;
        }
    }

    @Component
    static final class Repository {
        String nameOf(int id) {
            return "user-" + id;
        }
    }

    @Component
    static final class Greeter {
        private final Repository repository;
        private final Clock clock;

        Greeter(Repository repository, Clock clock) {
            this.repository = repository;
            this.clock = clock;
        }

        String greet(int id) {
            return (clock.hour() < 12 ? "Good morning, " : "Hello, ") + repository.nameOf(id);
        }
    }

    @Component
    @Prototype
    static final class RequestContext {
    }

    @Component
    static final class Chicken {
        Chicken(Egg egg) {
        }
    }

    @Component
    static final class Egg {
        Egg(Chicken chicken) {
        }
    }

    @Component
    static final class OtherClock implements Clock {
        public int hour() {
            return 20;
        }
    }

    static String messageOf(Runnable action) {
        try {
            action.run();
            return "no error";
        } catch (IllegalStateException e) {
            return e.getMessage();
        }
    }

    public static void main(String[] args) {
        System.out.println("-- Ask for one object, get the graph --");
        var container = new Container(Greeter.class, FixedClock.class, Repository.class, RequestContext.class);
        check(container.get(Greeter.class).greet(7).equals("Good morning, user-7"), "dependencies found and passed in");
        System.out.println("creation order: " + container.created);
        check(container.created.equals(List.of("Repository", "FixedClock", "Greeter")), "dependencies are built first");

        System.out.println("\n-- Scopes --");
        check(container.get(Repository.class) == container.get(Repository.class), "singleton: one shared object");
        check(container.get(RequestContext.class) != container.get(RequestContext.class), "prototype: a new one each time");

        System.out.println("\n-- The three famous errors --");
        String missing = messageOf(() -> new Container(Greeter.class, FixedClock.class).get(Greeter.class));
        String ambiguous = messageOf(() -> new Container(FixedClock.class, OtherClock.class).get(Clock.class));
        String circular = messageOf(() -> new Container(Chicken.class, Egg.class).get(Chicken.class));
        System.out.println(missing + "\n" + ambiguous + "\n" + circular);
        check(missing.contains("no component for Repository"), "nothing to inject");
        check(ambiguous.contains("more than one"), "two candidates");
        check(circular.contains("[Chicken, Egg] -> Chicken"), "a cycle");

        System.out.println("\n-- And no container at all --");
        Greeter byHand = new Greeter(new Repository(), () -> 15);
        check(byHand.greet(1).equals("Hello, user-1"), "in a test, just call the constructor");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
