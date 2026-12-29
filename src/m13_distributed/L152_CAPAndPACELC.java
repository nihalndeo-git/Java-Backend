import java.util.*;

/** L152: a partition handled both ways: refuse, or diverge and repair. Run: ./run.sh 152 */
public class L152_CAPAndPACELC {

    static final class Node {
        final Set<String> cart = new TreeSet<>();
    }

    static boolean addCp(Node node, Node peer, boolean partitioned, String item) {
        if (partitioned) return false; // cannot reach a majority
        node.cart.add(item);
        peer.cart.add(item);
        return true;
    }

    static boolean addAp(Node node, Node peer, boolean partitioned, String item) {
        node.cart.add(item);
        if (!partitioned) peer.cart.add(item);
        return true;
    }

    public static void main(String[] args) {
        Node east = new Node(), west = new Node();
        check(!addCp(east, west, true, "pen"), "CP refuses the write");
        check(east.cart.equals(west.cart), "and the copies never disagree");

        check(addAp(east, west, true, "pen") && addAp(west, east, true, "ink"), "AP accepts on both sides");
        check(!east.cart.equals(west.cart), "so the copies diverge");

        Set<String> merged = new TreeSet<>(east.cart);
        merged.addAll(west.cart);
        east.cart.addAll(merged);
        west.cart.addAll(merged);
        check(east.cart.equals(Set.of("ink", "pen")), "after healing, a set union keeps both");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
