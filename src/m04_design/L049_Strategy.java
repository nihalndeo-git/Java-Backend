import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.IntUnaryOperator;

/** L049: replaceable algorithms, chosen at run time. Run: ./run.sh 49 */
public class L049_Strategy {

    // ---------- BEFORE ----------
    static int shippingWithIfs(String method, int grams) {
        if (method.equals("STANDARD")) {
            return 300 + grams / 100 * 10;
        } else if (method.equals("EXPRESS")) {
            return 900 + grams / 100 * 25;
        } else if (method.equals("PICKUP")) {
            return 0;
        }
        throw new IllegalArgumentException(method);
    }

    // ---------- AFTER ----------
    interface ShippingStrategy {
        int cost(int grams);

        default boolean canCarry(int grams) {
            return true;
        }
    }

    record PerWeight(int base, int perHundredGrams) implements ShippingStrategy { // a strategy with settings
        public int cost(int grams) {
            return base + grams / 100 * perHundredGrams;
        }
    }

    static final class Drone implements ShippingStrategy { // a strategy with its own rules
        public int cost(int grams) {
            return 1_500;
        }

        @Override
        public boolean canCarry(int grams) {
            return grams <= 2_000;
        }
    }

    static final class Checkout {
        private final Map<String, ShippingStrategy> strategies;

        Checkout(Map<String, ShippingStrategy> strategies) {
            this.strategies = strategies;
        }

        int shipping(String method, int grams) {
            ShippingStrategy s = strategies.get(method);
            if (s == null || !s.canCarry(grams)) {
                throw new IllegalArgumentException(method + " is not available for " + grams + " g");
            }
            return s.cost(grams);
        }

        /** Because strategies are objects, we can also compare them. */
        String cheapest(int grams) {
            return strategies.entrySet().stream()
                    .filter(e -> e.getValue().canCarry(grams))
                    .min(Comparator.<Map.Entry<String, ShippingStrategy>>comparingInt(e -> e.getValue().cost(grams))
                            .thenComparing(Map.Entry::getKey))
                    .orElseThrow().getKey();
        }
    }

    public static void main(String[] args) {
        var checkout = new Checkout(Map.of(
                "STANDARD", new PerWeight(300, 10),
                "EXPRESS", new PerWeight(900, 25),
                "DRONE", new Drone()));

        System.out.println("-- Same answers as the if-chain --");
        for (int grams : new int[] {0, 100, 2_500, 10_000}) {
            check(checkout.shipping("STANDARD", grams) == shippingWithIfs("STANDARD", grams)
                    && checkout.shipping("EXPRESS", grams) == shippingWithIfs("EXPRESS", grams), grams + " g agrees");
        }

        System.out.println("\n-- Things the if-chain could not do --");
        check(checkout.cheapest(1_000).equals("STANDARD"), "ask every strategy and choose");
        boolean refused = false;
        try {
            checkout.shipping("DRONE", 5_000);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check(refused, "each strategy carries its own rules");

        System.out.println("\n-- You already use this pattern --");
        var words = List.of("pear", "fig", "banana");
        check(words.stream().sorted(Comparator.comparingInt(String::length)).toList()
                .equals(List.of("fig", "pear", "banana")), "a Comparator is a sorting strategy");
        IntUnaryOperator summerSale = price -> price * 90 / 100;
        check(summerSale.applyAsInt(200) == 180, "one method and no state: a lambda is enough");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
