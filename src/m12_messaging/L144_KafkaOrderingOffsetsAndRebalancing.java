import java.util.*;
import java.util.concurrent.*;
import java.util.stream.IntStream;

/** L144: resuming from committed offsets after a consumer dies. Run: ./run.sh 144 */
public class L144_KafkaOrderingOffsetsAndRebalancing {

    public static void main(String[] args) throws Exception {
        List<Integer> partition = IntStream.range(0, 20).boxed().toList();
        List<Integer> processed = new ArrayList<>();
        int committed = 0;

        for (int offset = 0; offset < 13; offset++) { // first consumer dies after offset 12
            processed.add(partition.get(offset));
            if ((offset + 1) % 5 == 0) committed = offset + 1;
        }
        check(committed == 10, "the last commit covers offsets 0 to 9");
        check(partition.size() - committed == 10, "lag is ten");

        for (int offset = committed; offset < partition.size(); offset++) processed.add(partition.get(offset));
        check(processed.size() == 23, "three messages were processed twice");
        check(new HashSet<>(processed).size() == 20, "none was missed");

        System.out.println("\n-- Parallel by key, serial within a key --");
        Map<String, List<Integer>> byKey = new ConcurrentHashMap<>();
        var lanes = new ArrayList<ExecutorService>();
        for (int i = 0; i < 4; i++) lanes.add(Executors.newSingleThreadExecutor());
        for (int i = 0; i < 1000; i++) {
            String key = "acct-" + (i % 7);
            int seq = i;
            lanes.get(Math.floorMod(key.hashCode(), 4))
                    .submit(() -> byKey.computeIfAbsent(key, k -> new ArrayList<>()).add(seq));
        }
        lanes.forEach(ExecutorService::close);
        check(byKey.values().stream().allMatch(l -> l.stream().sorted().toList().equals(l)),
                "every account saw its events in order");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
