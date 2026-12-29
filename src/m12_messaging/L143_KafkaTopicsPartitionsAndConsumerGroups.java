import java.util.*;
import java.util.stream.IntStream;

/** L143: partitioning by key and sharing partitions within a group. Run: ./run.sh 143 */
public class L143_KafkaTopicsPartitionsAndConsumerGroups {

    record Event(String key, String what) {}

    static int partition(String key, int count) {
        return Math.floorMod(key.hashCode(), count);
    }

    static Map<String, List<Integer>> assign(List<String> consumers, int partitions) {
        Map<String, List<Integer>> result = new LinkedHashMap<>();
        consumers.forEach(c -> result.put(c, new ArrayList<>()));
        for (int p = 0; p < partitions; p++) result.get(consumers.get(p % consumers.size())).add(p);
        return result;
    }

    public static void main(String[] args) {
        List<List<Event>> log = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        for (String what : List.of("created", "paid", "shipped")) {
            for (int order = 1; order <= 10; order++) {
                String key = "order-" + order;
                log.get(partition(key, 3)).add(new Event(key, what));
            }
        }
        List<String> seen = log.get(partition("order-7", 3)).stream()
                .filter(e -> e.key().equals("order-7")).map(Event::what).toList();
        check(seen.equals(List.of("created", "paid", "shipped")), "one order's events stay in order");

        var two = assign(List.of("c1", "c2"), 3);
        check(two.get("c1").size() == 2 && two.get("c2").size() == 1, "two consumers share three partitions");
        var four = assign(List.of("c1", "c2", "c3", "c4"), 3);
        check(four.get("c4").isEmpty(), "the fourth consumer is idle");

        long moved = IntStream.rangeClosed(1, 1000).filter(i -> partition("order-" + i, 3) != partition("order-" + i, 4)).count();
        System.out.println(moved + " of 1000 keys change partition when going from 3 to 4");
        check(moved > 500, "adding partitions moves most keys");
        check(log.stream().mapToInt(List::size).sum() == 30, "reading removes nothing");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
