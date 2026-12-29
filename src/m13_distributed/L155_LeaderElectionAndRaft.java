import java.util.*;
import java.util.stream.IntStream;

/** L155: voting by term, and why only the majority side can elect a leader. Run: ./run.sh 155 */
public class L155_LeaderElectionAndRaft {

    static final class Node {
        final int id;
        int term = 0;
        int votedInTerm = 0;

        Node(int id) {
            this.id = id;
        }

        boolean requestVote(int candidateTerm) {
            if (candidateTerm <= votedInTerm) return false;
            term = votedInTerm = candidateTerm;
            return true;
        }
    }

    static boolean elect(Node candidate, List<Node> reachable, int clusterSize) {
        int newTerm = candidate.term + 1;
        long votes = reachable.stream().filter(n -> n.requestVote(newTerm)).count();
        return votes > clusterSize / 2;
    }

    public static void main(String[] args) {
        List<Node> all = IntStream.range(0, 5).mapToObj(Node::new).toList();
        check(elect(all.get(0), all, 5), "node 0 wins term 1");
        check(!all.get(1).requestVote(1), "nobody votes twice in a term");

        List<Node> minority = all.subList(0, 2), majority = all.subList(2, 5);
        check(elect(majority.get(0), majority, 5), "three of five can elect a leader");
        check(majority.get(0).term > all.get(0).term, "its term is higher, so the cut-off old leader is stale");
        check(!elect(minority.get(1), minority, 5), "two of five cannot");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
