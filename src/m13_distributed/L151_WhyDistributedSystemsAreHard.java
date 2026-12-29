import java.util.*;

/** L151: what a timeout cannot tell you, and how failures multiply. Run: ./run.sh 151 */
public class L151_WhyDistributedSystemsAreHard {

    static int applied = 0;

    static String call(String fault) {
        if (fault.equals("request lost")) return null;
        applied++;
        return fault.equals("reply lost") ? null : "ok";
    }

    public static void main(String[] args) {
        String a = call("request lost");
        int afterFirst = applied;
        String b = call("reply lost");
        check(a == null && b == null, "the caller sees the same silence");
        check(afterFirst == 0 && applied == 1, "yet once nothing happened and once it did");

        double chain = Math.pow(0.999, 5);
        System.out.printf("five dependencies at 99.9%% give %.2f%%%n", chain * 100);
        check(chain < 0.9951 && chain > 0.995, "availabilities multiply");

        double anySlow = 1 - Math.pow(0.99, 100);
        System.out.printf("chance a 100-way fan-out hits a slow server: %.0f%%%n", anySlow * 100);
        check(anySlow > 0.6, "a rare delay becomes the common case");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
