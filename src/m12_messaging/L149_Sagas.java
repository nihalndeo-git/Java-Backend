import java.util.*;
import java.util.function.*;

/** L149: an orchestrated saga compensating in reverse order. Run: ./run.sh 149 */
public class L149_Sagas {

    record Step(String name, BooleanSupplier action, Runnable compensation) {}

    static final List<String> journal = new ArrayList<>();

    static boolean run(List<Step> steps) {
        Deque<Step> done = new ArrayDeque<>();
        for (Step step : steps) {
            if (step.action().getAsBoolean()) {
                journal.add(step.name());
                done.push(step);
            } else {
                journal.add(step.name() + " failed");
                while (!done.isEmpty()) {
                    Step undo = done.pop();
                    undo.compensation().run();
                    journal.add("undo " + undo.name());
                }
                return false;
            }
        }
        return true;
    }

    public static void main(String[] args) {
        int[] money = {100}, stock = {0};
        Step pay = new Step("pay", () -> {
            money[0] -= 50;
            return true;
        }, () -> money[0] += 50);
        Step reserve = new Step("reserve", () -> {
            if (stock[0] == 0) return false;
            stock[0]--;
            return true;
        }, () -> stock[0]++);
        Step voucher = new Step("voucher", () -> true, () -> {});

        check(!run(List.of(voucher, pay, reserve)), "no stock, so the saga fails");
        check(journal.equals(List.of("voucher", "pay", "reserve failed", "undo pay", "undo voucher")),
                "compensations run in reverse");
        check(money[0] == 100, "the money is back");

        stock[0] = 1;
        journal.clear();
        check(run(List.of(voucher, pay, reserve)) && money[0] == 50 && stock[0] == 0, "with stock it completes");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
