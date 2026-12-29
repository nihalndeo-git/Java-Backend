import java.util.*;

/** L164: a stub, a spy and a fake, and a mistake that only the real thing would catch. Run: ./run.sh 164 */
public class L164_TheTestPyramidAndTestDoubles {

    interface Gateway {
        boolean charge(String card, int amount);
    }

    static final class Checkout {
        final Gateway gateway;
        final Map<String, Integer> orders;

        Checkout(Gateway gateway, Map<String, Integer> orders) {
            this.gateway = gateway;
            this.orders = orders;
        }

        boolean pay(String id, String card, int amount) {
            if (amount <= 0 || !gateway.charge(card, amount)) return false;
            orders.put(id, amount);
            return true;
        }
    }

    public static void main(String[] args) {
        Map<String, Integer> fakeStore = new HashMap<>();
        var declined = new Checkout((card, amount) -> false, fakeStore); // stub
        check(!declined.pay("o1", "card", 50) && fakeStore.isEmpty(), "a declined payment saves nothing");

        List<Integer> charged = new ArrayList<>();
        var approved = new Checkout((card, amount) -> charged.add(amount), fakeStore); // spy
        check(approved.pay("o2", "card", 50) && fakeStore.get("o2") == 50, "state: the order was stored");
        check(charged.equals(List.of(50)), "interaction: charged once, for the right amount");
        check(!approved.pay("o3", "card", 0) && charged.size() == 1, "zero never reaches the gateway");

        Gateway wantsPaise = (card, amount) -> amount >= 100;
        var real = new Checkout(wantsPaise, new HashMap<>());
        check(!real.pay("o4", "card", 50), "the real service counts in paise, which the stub never told us");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
