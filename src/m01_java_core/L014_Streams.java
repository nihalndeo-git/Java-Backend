import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** L014: stream pipelines, laziness, collectors and the parallel trap. Run: ./run.sh 14 */
public class L014_Streams {

    record Order(String customer, String city, long amount, List<String> items) {
    }

    public static void main(String[] args) {
        List<Order> orders = List.of(
                new Order("ana", "pune", 500, List.of("pen", "book")),
                new Order("bo", "delhi", 1_500, List.of("laptop")),
                new Order("ana", "pune", 700, List.of("book")),
                new Order("cy", "delhi", 200, List.of("pen")));

        System.out.println("-- Filter, map, sort --");
        List<String> big = orders.stream()
                .filter(o -> o.amount() > 400)
                .sorted(Comparator.comparingLong(Order::amount).reversed())
                .map(Order::customer)
                .distinct()
                .toList();
        check(big.equals(List.of("bo", "ana")), "reads as what you want, not how to loop");

        System.out.println("\n-- Laziness --");
        List<String> trace = new ArrayList<>();
        Stream<Integer> pipeline = Stream.of(1, 2, 3, 4, 5)
                .filter(n -> {
                    trace.add("filter " + n);
                    return n % 2 == 0;
                })
                .map(n -> {
                    trace.add("map " + n);
                    return n * 10;
                });
        check(trace.isEmpty(), "nothing runs without a terminal operation");
        int first = pipeline.findFirst().orElseThrow();
        System.out.println(trace);
        check(first == 20 && trace.equals(List.of("filter 1", "filter 2", "map 2")),
                "element by element, stopping at the answer");
        boolean reused = false;
        try {
            pipeline.count();
        } catch (IllegalStateException e) {
            reused = true;
        }
        check(reused, "a stream can be used once");

        System.out.println("\n-- Collectors --");
        Map<String, Long> spend = orders.stream()
                .collect(Collectors.groupingBy(Order::customer, Collectors.summingLong(Order::amount)));
        check(spend.equals(Map.of("ana", 1_200L, "bo", 1_500L, "cy", 200L)), "group and sum");
        Map<Boolean, List<Order>> split = orders.stream().collect(Collectors.partitioningBy(o -> o.amount() >= 700));
        check(split.get(true).size() == 2, "partition into two");
        Map<String, Long> itemCounts = orders.stream()
                .flatMap(o -> o.items().stream())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        check(itemCounts.get("book") == 2, "flatMap flattens lists inside elements");

        boolean duplicate = false;
        try {
            orders.stream().collect(Collectors.toMap(Order::customer, Order::amount));
        } catch (IllegalStateException e) {
            duplicate = true;
        }
        check(duplicate, "toMap throws on a repeated key");
        Map<String, Long> merged = orders.stream()
                .collect(Collectors.toMap(Order::customer, Order::amount, Long::sum));
        check(merged.get("ana") == 1_200, "give it a merge function");

        System.out.println("\n-- Parallel streams and shared state --");
        int n = 100_000;
        int correct = IntStream.range(0, n).parallel().boxed().toList().size();
        check(correct == n, "collecting is safe in parallel");
        List<Integer> unsafe = new ArrayList<>();
        int lostRuns = 0;
        for (int attempt = 0; attempt < 20; attempt++) {
            unsafe.clear();
            try {
                IntStream.range(0, n).parallel().forEach(unsafe::add);
                if (unsafe.size() != n) {
                    lostRuns++;
                }
            } catch (RuntimeException e) {
                lostRuns++;
            }
        }
        System.out.println("adding to an ArrayList from parallel threads went wrong in " + lostRuns + " of 20 runs"
                + " on " + Runtime.getRuntime().availableProcessors() + " processors");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
