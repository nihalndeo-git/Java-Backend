import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;

/** L011: pick a collection by the operations you need, and the traps of each. Run: ./run.sh 11 */
public class L011_CollectionsChoosingListSetMapAndQueue {

    public static void main(String[] args) {
        System.out.println("-- contains: list against set --");
        List<Integer> list = new ArrayList<>();
        Set<Integer> set = new HashSet<>();
        for (int i = 0; i < 100_000; i++) {
            list.add(i);
            set.add(i);
        }
        long listMicros = time(() -> {
            for (int i = 0; i < 2_000; i++) {
                list.contains(99_000 + i % 1_000);
            }
        });
        long setMicros = time(() -> {
            for (int i = 0; i < 2_000; i++) {
                set.contains(99_000 + i % 1_000);
            }
        });
        System.out.println("2,000 lookups: ArrayList " + listMicros + " us, HashSet " + setMicros + " us");
        check(listMicros > setMicros * 5, "a list scans; a hash set jumps");

        System.out.println("\n-- Order guarantees --");
        check(List.copyOf(new LinkedHashSet<>(List.of("b", "a", "b"))).equals(List.of("b", "a")),
                "LinkedHashSet removes duplicates and keeps first-seen order");
        TreeMap<Integer, String> tiers = new TreeMap<>(Map.of(0, "bronze", 100, "silver", 500, "gold"));
        check(tiers.floorEntry(250).getValue().equals("silver"), "TreeMap answers 'largest key <= x'");

        System.out.println("\n-- An LRU cache from LinkedHashMap --");
        Map<String, Integer> lru = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
                return size() > 2;
            }
        };
        lru.put("a", 1);
        lru.put("b", 2);
        lru.get("a");
        lru.put("c", 3);
        check(lru.keySet().toString().equals("[a, c]"), "b was least recently used");

        System.out.println("\n-- Queues --");
        ArrayDeque<Integer> stack = new ArrayDeque<>();
        stack.push(1);
        stack.push(2);
        check(stack.pop() == 2, "ArrayDeque as a stack");
        stack.offer(3);
        stack.offer(4);
        check(stack.poll() == 1, "and as a queue");
        PriorityQueue<Integer> heap = new PriorityQueue<>(List.of(5, 1, 4, 2));
        check(heap.poll() == 1 && heap.poll() == 2, "poll gives the smallest");
        System.out.println("iteration order of the heap: " + heap);

        System.out.println("\n-- Traps --");
        List<Integer> numbers = new ArrayList<>(List.of(10, 20, 30));
        numbers.remove(1); // the INDEX 1
        check(numbers.equals(List.of(10, 30)), "remove(int) removes by position");
        numbers.remove(Integer.valueOf(10)); // the VALUE 10
        check(numbers.equals(List.of(30)), "remove(Object) removes by value");

        List<String> names = new ArrayList<>(List.of("a", "bb", "c", "dd"));
        boolean threw = false;
        try {
            for (String name : names) {
                if (name.length() == 1) {
                    names.remove(name);
                }
            }
        } catch (ConcurrentModificationException e) {
            threw = true;
        }
        check(threw, "changing a list while looping over it fails fast");
        names.removeIf(n -> n.length() == 1);
        check(names.equals(List.of("bb", "dd")), "removeIf is the right way");

        check(throwsUnsupported(() -> List.of(1).add(2)), "List.of cannot change");
        String[] backing = {"x", "y"};
        List<String> view = Arrays.asList(backing);
        backing[0] = "z";
        check(view.get(0).equals("z") && throwsUnsupported(() -> view.add("w")),
                "Arrays.asList is a fixed-size VIEW of the array");
        System.out.println("All checks passed.");
    }

    static long time(Runnable work) {
        long start = System.nanoTime();
        work.run();
        return (System.nanoTime() - start) / 1_000;
    }

    static boolean throwsUnsupported(Runnable action) {
        try {
            action.run();
            return false;
        } catch (UnsupportedOperationException e) {
            return true;
        }
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
