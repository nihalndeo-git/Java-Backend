import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** L052: Adapter makes a foreign interface fit; Facade makes a complicated one simple. Run: ./run.sh 52 */
public class L052_AdapterAndFacade {

    // ---------- What WE want: our words, our types, our errors ----------
    record Money(long cents, String currency) {}

    sealed interface PaymentResult permits Paid, Declined {}

    record Paid(String reference) implements PaymentResult {}

    record Declined(String reason) implements PaymentResult {}

    interface PaymentGateway {
        PaymentResult charge(String customerId, Money amount);
    }

    // ---------- What the vendors sell: we cannot change these ----------
    static final class PayFastSdk { // decimal strings and numeric status codes
        Map<String, Object> doPayment(Map<String, String> request) {
            var response = new HashMap<String, Object>();
            boolean tooMuch = Double.parseDouble(request.get("amt")) > 1_000;
            response.put("status", tooMuch ? 51 : 0);
            response.put("txn", tooMuch ? null : "PF-" + request.get("cust"));
            return response;
        }
    }

    static final class OldBankApi { // whole cents, but reports errors by exception
        String debit(long amountInCents, String account) throws Exception {
            if (amountInCents > 100_000) {
                throw new Exception("LIMIT_EXCEEDED");
            }
            return "BANK/" + account;
        }
    }

    // ---------- Adapters: translation and nothing else ----------
    static final class PayFastAdapter implements PaymentGateway {
        private final PayFastSdk sdk = new PayFastSdk();

        public PaymentResult charge(String customerId, Money amount) {
            String decimal = amount.cents() / 100 + "." + String.format("%02d", amount.cents() % 100);
            var response = sdk.doPayment(Map.of("cust", customerId, "amt", decimal, "cur", amount.currency()));
            return switch ((int) response.get("status")) {
                case 0 -> new Paid((String) response.get("txn"));
                case 51 -> new Declined("limit exceeded");
                default -> throw new IllegalStateException("unknown status " + response.get("status"));
            };
        }
    }

    static final class OldBankAdapter implements PaymentGateway {
        private final OldBankApi bank = new OldBankApi();

        public PaymentResult charge(String customerId, Money amount) {
            try {
                return new Paid(bank.debit(amount.cents(), customerId));
            } catch (Exception e) {
                if ("LIMIT_EXCEEDED".equals(e.getMessage())) {
                    return new Declined("limit exceeded"); // the same reason as the other vendor
                }
                throw new IllegalStateException("bank failed", e);
            }
        }
    }

    // ---------- Facade: one simple door in front of several subsystems ----------
    static final class Stock {
        final Map<String, Integer> left = new HashMap<>(Map.of("BOOK", 1));

        boolean reserve(String sku) {
            int n = left.getOrDefault(sku, 0);
            if (n == 0) {
                return false;
            }
            left.put(sku, n - 1);
            return true;
        }

        void release(String sku) {
            left.merge(sku, 1, Integer::sum);
        }
    }

    static final class CheckoutFacade {
        private final Stock stock;
        private final PaymentGateway payments;
        final List<String> shipped = new ArrayList<>();

        CheckoutFacade(Stock stock, PaymentGateway payments) {
            this.stock = stock;
            this.payments = payments;
        }

        /** Callers need to know neither the steps, nor their order, nor how to undo them. */
        String buy(String customer, String sku, Money price) {
            if (!stock.reserve(sku)) {
                return "SOLD_OUT";
            }
            return switch (payments.charge(customer, price)) {
                case Paid p -> {
                    shipped.add(sku + " to " + customer);
                    yield "OK " + p.reference();
                }
                case Declined d -> {
                    stock.release(sku);
                    yield "DECLINED " + d.reason();
                }
            };
        }
    }

    public static void main(String[] args) {
        System.out.println("-- Adapter: two vendors, one behaviour --");
        var small = new Money(1_905, "EUR");
        var large = new Money(200_000, "EUR");
        for (PaymentGateway g : List.of(new PayFastAdapter(), new OldBankAdapter())) { // one contract test for all
            String name = g.getClass().getSimpleName();
            check(g.charge("c1", small) instanceof Paid, name + " accepts a small amount");
            check(g.charge("c1", large).equals(new Declined("limit exceeded")), name + " declines in OUR words");
        }
        var seen = new ArrayList<String>();
        long cents = 1_905;
        seen.add(cents / 100 + "." + cents % 100);
        seen.add(cents / 100 + "." + String.format("%02d", cents % 100));
        check(seen.equals(List.of("19.5", "19.05")), "why the translation needs tests: 19.05 is not 19.5");

        System.out.println("\n-- Facade: one call instead of three --");
        var stock = new Stock();
        var shop = new CheckoutFacade(stock, new PayFastAdapter());
        check(shop.buy("c1", "BOOK", large).startsWith("DECLINED"), "payment declined");
        check(stock.left.get("BOOK") == 1, "the facade released the reservation");
        check(shop.buy("c1", "BOOK", small).equals("OK PF-c1"), "bought");
        check(shop.buy("c2", "BOOK", small).equals("SOLD_OUT") && stock.left.get("BOOK") == 0, "sold out, stock never negative");
        check(shop.shipped.equals(List.of("BOOK to c1")), "shipped exactly once");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
