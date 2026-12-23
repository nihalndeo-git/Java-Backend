import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.TreeMap;

/** L059: shared expenses: exact splitting, balances, and few payments at the end. Run: ./run.sh 59 */
public class L059_LLDSplitwise {

    // ---------- How an expense is divided: a sealed set of rules ----------
    sealed interface Split permits Equal, Exact, Percent {
        /** Shares in cents. Their sum is ALWAYS exactly the total. */
        Map<String, Long> shares(long total);
    }

    record Equal(List<String> people) implements Split {
        public Map<String, Long> shares(long total) {
            var weights = new LinkedHashMap<String, Long>();
            people.forEach(p -> weights.put(p, 1L));
            return byWeight(total, weights);
        }
    }

    record Percent(Map<String, Long> percent) implements Split {
        Percent {
            if (sum(percent.values()) != 100) {
                throw new IllegalArgumentException("percentages add up to " + sum(percent.values()));
            }
        }

        public Map<String, Long> shares(long total) {
            return byWeight(total, new TreeMap<>(percent));
        }
    }

    record Exact(Map<String, Long> cents) implements Split {
        public Map<String, Long> shares(long total) {
            if (sum(cents.values()) != total) {
                throw new IllegalArgumentException("parts add up to " + sum(cents.values()) + ", not " + total);
            }
            return cents;
        }
    }

    /** Rounds down, then hands out the missing cents one by one to the largest remainders. */
    static Map<String, Long> byWeight(long total, Map<String, Long> weights) {
        long all = sum(weights.values());
        var shares = new LinkedHashMap<String, Long>();
        weights.forEach((p, w) -> shares.put(p, total * w / all));
        long missing = total - sum(shares.values());
        weights.entrySet().stream()
                .sorted(Comparator.comparingLong(e -> -(total * e.getValue() % all))) // stable: ties keep their order
                .limit(missing)
                .forEach(e -> shares.merge(e.getKey(), 1L, Long::sum));
        return shares;
    }

    static long sum(Collection<Long> values) {
        return values.stream().mapToLong(Long::longValue).sum();
    }

    record Expense(String title, String paidBy, long cents, Split split) {}

    record Payment(String from, String to, long cents) {}

    static final class Group {
        private final List<Expense> expenses = new ArrayList<>(); // the truth; balances are computed from it

        void add(Expense e) {
            if (e.cents() <= 0) {
                throw new IllegalArgumentException("amount " + e.cents());
            }
            e.split().shares(e.cents()); // validate before storing
            expenses.add(e);
        }

        /** plus = gets money back, minus = owes. */
        Map<String, Long> balances() {
            var b = new TreeMap<String, Long>();
            for (Expense e : expenses) {
                b.merge(e.paidBy(), e.cents(), Long::sum);
                e.split().shares(e.cents()).forEach((p, share) -> b.merge(p, -share, Long::sum));
            }
            return b;
        }
    }

    // ---------- Settling: largest debtor pays largest creditor ----------
    static List<Payment> settle(Map<String, Long> balances) {
        record Side(String name, long cents) {}
        var byAmount = Comparator.comparingLong(Side::cents).reversed().thenComparing(Side::name);
        var creditors = new PriorityQueue<Side>(byAmount);
        var debtors = new PriorityQueue<Side>(byAmount);
        balances.forEach((p, c) -> {
            if (c > 0) {
                creditors.add(new Side(p, c));
            } else if (c < 0) {
                debtors.add(new Side(p, -c));
            }
        });
        var out = new ArrayList<Payment>();
        while (!debtors.isEmpty()) {
            Side d = debtors.poll();
            Side c = creditors.poll();
            long pay = Math.min(d.cents(), c.cents());
            out.add(new Payment(d.name(), c.name(), pay));
            if (d.cents() > pay) {
                debtors.add(new Side(d.name(), d.cents() - pay));
            }
            if (c.cents() > pay) {
                creditors.add(new Side(c.name(), c.cents() - pay));
            }
        }
        return out;
    }

    /** The true minimum: people minus the largest number of groups that settle among themselves. Exponential. */
    static int fewestPayments(Map<String, Long> balances) {
        long[] v = balances.values().stream().mapToLong(Long::longValue).filter(x -> x != 0).toArray();
        int n = v.length;
        long[] total = new long[1 << n];
        int[] groups = new int[1 << n]; // most zero-sum groups that can be cut off inside this set
        for (int set = 1; set < 1 << n; set++) {
            int low = Integer.numberOfTrailingZeros(set);
            total[set] = total[set & (set - 1)] + v[low];
            for (int i = 0; i < n; i++) {
                if ((set >> i & 1) == 1) {
                    groups[set] = Math.max(groups[set], groups[set ^ 1 << i]);
                }
            }
            if (total[set] == 0) {
                groups[set]++;
            }
        }
        return n - groups[(1 << n) - 1];
    }

    static boolean settles(Map<String, Long> balances, List<Payment> payments) {
        var b = new TreeMap<>(balances);
        for (Payment p : payments) {
            b.merge(p.from(), p.cents(), Long::sum);
            b.merge(p.to(), -p.cents(), Long::sum);
        }
        return b.values().stream().allMatch(x -> x == 0);
    }

    public static void main(String[] args) {
        System.out.println("-- 100.00 for three people --");
        double third = Math.round(100.0 / 3 * 100) / 100.0;
        check(third * 3 < 100, "with rounded doubles: 3 x " + third + ", one cent is missing");
        var shares = new Equal(List.of("Ana", "Ben", "Cy")).shares(10_000);
        check(shares.equals(Map.of("Ana", 3_334L, "Ben", 3_333L, "Cy", 3_333L)) && sum(shares.values()) == 10_000,
                "in cents: " + shares);
        var percent = new Percent(Map.of("Ana", 50L, "Ben", 25L, "Cy", 25L)).shares(999);
        check(sum(percent.values()) == 999, "percentages too: " + percent);
        boolean refused = false;
        try {
            new Percent(Map.of("Ana", 50L, "Ben", 40L));
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check(refused, "90 % is not accepted");

        System.out.println("\n-- A trip --");
        var trip = new Group();
        trip.add(new Expense("hotel", "Ana", 30_000, new Equal(List.of("Ana", "Ben", "Cy"))));
        trip.add(new Expense("fuel", "Ben", 6_000, new Equal(List.of("Ana", "Ben", "Cy"))));
        trip.add(new Expense("dinner", "Cy", 5_000, new Exact(Map.of("Ana", 2_000L, "Ben", 3_000L))));
        var b = trip.balances();
        check(b.equals(Map.of("Ana", 16_000L, "Ben", -9_000L, "Cy", -7_000L)), "balances: " + b);
        check(sum(b.values()) == 0, "they always add up to 0");
        var payments = settle(b);
        check(payments.equals(List.of(new Payment("Ben", "Ana", 9_000), new Payment("Cy", "Ana", 7_000))), "two payments settle everything");

        System.out.println("\n-- A chain of debts --");
        var chain = new Group();
        chain.add(new Expense("lunch", "Ben", 1_000, new Exact(Map.of("Ana", 1_000L)))); // Ana owes Ben
        chain.add(new Expense("taxi", "Cy", 1_000, new Exact(Map.of("Ben", 1_000L))));  // Ben owes Cy
        check(settle(chain.balances()).equals(List.of(new Payment("Ana", "Cy", 1_000))), "Ana pays Cy directly, Ben has nothing to do");

        System.out.println("\n-- 2000 random groups --");
        var random = new Random(59);
        int notOptimal = 0;
        boolean fine = true;
        for (int t = 0; t < 2_000; t++) {
            var g = new Group();
            var names = Arrays.asList("A", "B", "C", "D", "E", "F", "G");
            for (int i = 0; i < 6; i++) {
                var who = names.subList(0, 1 + random.nextInt(7));
                g.add(new Expense("x", names.get(random.nextInt(7)), 1 + random.nextInt(20), new Equal(who)));
            }
            var balances = g.balances();
            long people = balances.values().stream().filter(x -> x != 0).count();
            var paid = settle(balances);
            int best = fewestPayments(balances);
            fine &= settles(balances, paid) && paid.size() >= best && paid.size() <= Math.max(0, people - 1);
            notOptimal += paid.size() > best ? 1 : 0;
        }
        check(fine, "greedy always settles, with at most (people - 1) payments");
        check(notOptimal > 0, "but in " + notOptimal + " of 2000 cases fewer payments were possible");

        var example = new TreeMap<>(Map.of("A", 5L, "B", 4L, "C", -3L, "D", -3L, "E", -3L));
        example.put("F", 0L);
        var tricky = new TreeMap<>(Map.of("P", 6L, "Q", 5L, "R", 4L, "S", -4L, "T", -5L, "U", -6L));
        check(settle(tricky).size() == fewestPayments(tricky) && fewestPayments(tricky) == 3, "equal partners are found: 3 payments for 6 people");
        check(fewestPayments(example) == 4, "no subgroup adds up to 0: 5 people need 4 payments");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
