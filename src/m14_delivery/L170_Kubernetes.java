import java.util.*;

/** L170: a reconcile loop and scheduling by resource requests. Run: ./run.sh 170 */
public class L170_Kubernetes {

    static final class Cluster {
        final Map<String, Integer> freeMemory = new LinkedHashMap<>();
        final Map<String, String> pods = new LinkedHashMap<>(); // pod -> node, or "Pending"
        int created = 0;

        void reconcile(int replicas, int request) {
            pods.values().removeIf(node -> !node.equals("Pending") && !freeMemory.containsKey(node));
            while (pods.size() < replicas) pods.put("web-" + ++created, "Pending");
            pods.replaceAll((pod, node) -> {
                if (!node.equals("Pending")) return node;
                for (var n : freeMemory.entrySet()) {
                    if (n.getValue() >= request) {
                        n.setValue(n.getValue() - request);
                        return n.getKey();
                    }
                }
                return "Pending";
            });
        }

        long running() {
            return pods.values().stream().filter(n -> !n.equals("Pending")).count();
        }
    }

    public static void main(String[] args) {
        var c = new Cluster();
        c.freeMemory.put("node-a", 1024);
        c.freeMemory.put("node-b", 1024);
        c.reconcile(3, 512);
        check(c.running() == 3, "three replicas are placed");
        c.reconcile(3, 512);
        check(c.created == 3, "reconciling again changes nothing");

        c.freeMemory.remove("node-a");
        c.reconcile(3, 512);
        check(c.pods.size() == 3 && c.created == 5, "lost pods are replaced");
        check(c.running() == 2, "but one stays Pending: no room for its request");
        c.freeMemory.put("node-c", 1024);
        c.reconcile(3, 512);
        check(c.running() == 3, "a new node lets it run");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
