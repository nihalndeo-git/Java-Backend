import java.util.*;

/** L174: error budgets and burn-rate alerting. Run: ./run.sh 174 */
public class L174_SLOsAlertingAndIncidents {

    static double budgetMinutes(double slo) {
        return (1 - slo) * 30 * 24 * 60;
    }

    static String alert(long total, long bad, double slo) {
        double burn = ((double) bad / total) / (1 - slo);
        if (burn >= 14.4) return "page";
        return burn >= 1 ? "ticket" : "quiet";
    }

    public static void main(String[] args) {
        check(Math.abs(budgetMinutes(0.999) - 43.2) < 0.001, "99.9% allows 43 minutes a month");
        check(Math.abs(budgetMinutes(0.9999) - 4.32) < 0.001, "99.99% allows about four");

        check(alert(100_000, 20, 0.999).equals("quiet"), "0.02% errors is within budget");
        check(alert(100_000, 300, 0.999).equals("ticket"), "0.3% burns three times too fast: ticket");
        check(alert(100_000, 2_000, 0.999).equals("page"), "2% burns twenty times too fast: page");
        double daysToEmpty = 30 / ((2_000 / 100_000.0) / 0.001);
        check(Math.abs(daysToEmpty - 1.5) < 1e-9, "at that rate the month's budget lasts 36 hours");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
