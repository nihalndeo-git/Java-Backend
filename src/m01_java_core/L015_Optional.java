import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

/** L015: Optional as a return type that says "maybe nothing", and how it gets misused. Run: ./run.sh 15 */
public class L015_Optional {

    record Address(String city) {
    }

    record User(String name, Address address) {
    }

    static final Map<String, User> USERS = Map.of(
            "u1", new User("ana", new Address("pune")),
            "u2", new User("bo", null));

    static Optional<User> find(String id) {
        return Optional.ofNullable(USERS.get(id));
    }

    static String cityOf(String id) {
        return find(id)
                .map(User::address)   // a null result becomes empty
                .map(Address::city)
                .orElse("unknown");
    }

    static int defaultsBuilt;

    static User buildDefault() {
        defaultsBuilt++;
        return new User("guest", null);
    }

    public static void main(String[] args) {
        System.out.println("-- A chain without null checks --");
        check(cityOf("u1").equals("pune"), "value present all the way");
        check(cityOf("u2").equals("unknown"), "missing address");
        check(cityOf("nobody").equals("unknown"), "missing user");

        System.out.println("\n-- orElse against orElseGet --");
        find("u1").orElse(buildDefault());
        check(defaultsBuilt == 1, "orElse builds the default although the user exists");
        find("u1").orElseGet(L015_Optional::buildDefault);
        check(defaultsBuilt == 1, "orElseGet builds it only when needed");

        System.out.println("\n-- Unwrapping --");
        check(throwsType(() -> find("nobody").get(), NoSuchElementException.class), "get() on empty throws");
        check(throwsType(() -> find("nobody").orElseThrow(() -> new IllegalArgumentException("no user")),
                IllegalArgumentException.class), "orElseThrow says what went wrong");
        check(throwsType(() -> Optional.of(null), NullPointerException.class), "of(null) throws: use ofNullable");
        check(find("u1").filter(u -> u.name().startsWith("a")).isPresent(), "filter keeps or drops");

        System.out.println("\n-- Many lookups --");
        List<String> names = List.of("u1", "nobody", "u2").stream()
                .map(L015_Optional::find)
                .flatMap(Optional::stream)
                .map(User::name)
                .toList();
        check(names.equals(List.of("ana", "bo")), "flatMap(Optional::stream) drops the empties");

        System.out.println("\n-- Guarding arguments --");
        check(throwsType(() -> Objects.requireNonNull(null, "id is required"), NullPointerException.class),
                "fail at the door, with a message");
        System.out.println("All checks passed.");
    }

    static boolean throwsType(Runnable action, Class<? extends Throwable> expected) {
        try {
            action.run();
            return false;
        } catch (RuntimeException e) {
            return expected.isInstance(e);
        }
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
