import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntBinaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/** L013: behaviour as a value: the core interfaces, method references and capture. Run: ./run.sh 13 */
public class L013_LambdasAndFunctionalInterfaces {

    record User(String name, int age, String city) {
    }

    @FunctionalInterface
    interface Discount {
        long apply(long amount);
    }

    static int expensiveCalls;

    static String expensive() {
        expensiveCalls++;
        return "expensive text";
    }

    static void debugEager(boolean enabled, String message) {
    }

    static void debugLazy(boolean enabled, Supplier<String> message) {
        if (enabled) {
            message.get();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- Before and after --");
        List<User> users = new ArrayList<>(List.of(
                new User("meera", 31, "pune"), new User("arun", 25, "delhi"), new User("zoya", 25, "pune")));
        Comparator<User> old = new Comparator<User>() {
            @Override
            public int compare(User a, User b) {
                return Integer.compare(a.age(), b.age());
            }
        };
        Comparator<User> modern = Comparator.comparingInt(User::age).thenComparing(User::name);
        users.sort(modern);
        check(users.get(0).name().equals("arun") && users.get(1).name().equals("zoya"), "by age, then name");
        check(old.compare(users.get(0), users.get(1)) == 0, "the old comparator only knew age");

        System.out.println("\n-- The shapes you will meet --");
        Predicate<User> adult = u -> u.age() >= 18;
        Function<User, String> name = User::name;
        Supplier<List<User>> empty = ArrayList::new;
        UnaryOperator<String> shout = String::toUpperCase;
        BiFunction<String, String, Boolean> same = String::equalsIgnoreCase;
        IntBinaryOperator add = Integer::sum;
        check(adult.and(u -> u.city().equals("pune")).test(users.get(2)), "predicates combine");
        check(name.andThen(shout).apply(users.get(0)).equals("ARUN"), "functions chain");
        check(empty.get().isEmpty() && same.apply("a", "A") && add.applyAsInt(2, 3) == 5, "references fit by shape");

        Discount tenPercent = amount -> amount - amount / 10;
        Discount flat = amount -> Math.max(0, amount - 50);
        Discount both = amount -> flat.apply(tenPercent.apply(amount));
        check(both.apply(1_000) == 850, "behaviour passed around and composed");

        System.out.println("\n-- Capture --");
        List<Supplier<Integer>> suppliers = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            int copy = i; // i changes, so a lambda cannot capture it
            suppliers.add(() -> copy);
        }
        check(suppliers.get(0).get() == 0 && suppliers.get(2).get() == 2, "each lambda kept its own value");
        List<String> seen = new ArrayList<>();
        Runnable record = () -> seen.add("ran"); // the reference is fixed, the object is not
        record.run();
        check(seen.size() == 1, "captured objects can still be changed");

        System.out.println("\n-- Laziness --");
        debugEager(false, expensive());
        check(expensiveCalls == 1, "an argument is computed even when unused");
        debugLazy(false, () -> expensive());
        check(expensiveCalls == 1, "a Supplier is only run when needed");

        System.out.println("\n-- Checked exceptions --");
        Callable<String> mayThrow = () -> {
            throw new java.io.IOException("disk");
        };
        boolean caught = false;
        try {
            mayThrow.call();
        } catch (java.io.IOException e) {
            caught = true;
        }
        check(caught, "Callable declares throws; Function and Supplier do not");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
