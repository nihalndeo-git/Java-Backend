import java.util.ArrayList;
import java.util.List;

/** L010: what generics check, what erasure removes, and PECS. Run: ./run.sh 10 */
public class L010_GenericsWildcardsAndTypeErasure {

    static <T extends Comparable<? super T>> T max(List<? extends T> items) {
        T best = items.get(0);
        for (T item : items) {
            if (item.compareTo(best) > 0) {
                best = item;
            }
        }
        return best;
    }

    /** PRODUCER: we only read Numbers out of it, so "extends". */
    static double sum(List<? extends Number> source) {
        double total = 0;
        for (Number n : source) {
            total += n.doubleValue();
        }
        return total;
    }

    /** CONSUMER: we only put Integers into it, so "super". */
    static void fill(List<? super Integer> sink, int count) {
        for (int i = 0; i < count; i++) {
            sink.add(i);
        }
    }

    /** A type token: hand the erased type in as a value. */
    static <T> List<T> onlyOfType(List<?> items, Class<T> type) {
        return items.stream().filter(type::isInstance).map(type::cast).toList();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void pollute(List<String> names) {
        List raw = names;
        raw.add(42); // compiles with only a warning
    }

    public static void main(String[] args) {
        System.out.println("-- Erasure --");
        List<String> strings = new ArrayList<>();
        List<Integer> integers = new ArrayList<>();
        check(strings.getClass() == integers.getClass(), "at run time both are just ArrayList");

        System.out.println("\n-- Heap pollution --");
        List<String> names = new ArrayList<>(List.of("ana"));
        pollute(names);
        check(names.size() == 2, "the Integer got in without any error");
        boolean failed = false;
        try {
            for (String name : names) { // the compiler inserted a cast here
                name.length();
            }
        } catch (ClassCastException e) {
            failed = true;
        }
        check(failed, "it blows up later, far from the line that caused it");

        System.out.println("\n-- Arrays check at run time, generics at compile time --");
        Object[] array = new String[1]; // legal: arrays are covariant
        boolean storeFailed = false;
        try {
            array[0] = 42;
        } catch (ArrayStoreException e) {
            storeFailed = true;
        }
        check(storeFailed, "the array refuses at run time");
        // List<Object> objects = new ArrayList<String>();   // does not compile: generics are invariant

        System.out.println("\n-- PECS --");
        check(sum(List.of(1, 2, 3)) == 6.0, "a List<Integer> can be read as Numbers");
        check(sum(List.of(1.5, 2.5)) == 4.0, "so can a List<Double>");
        List<Number> numbers = new ArrayList<>();
        fill(numbers, 3);
        List<Object> objects = new ArrayList<>();
        fill(objects, 2);
        check(numbers.size() == 3 && objects.size() == 2, "Integers fit into a list of any supertype");

        System.out.println("\n-- Bounded generic methods and type tokens --");
        check(max(List.of(3, 9, 4)) == 9, "max of integers");
        check(max(List.of("pear", "apple")).equals("pear"), "same code for strings");
        List<Object> mixed = List.of("a", 1, "b", 2.0);
        check(onlyOfType(mixed, String.class).equals(List.of("a", "b")), "Class<T> carries the type to run time");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
