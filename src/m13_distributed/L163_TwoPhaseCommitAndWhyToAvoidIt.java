import java.util.*;

/** L163: two-phase commit, and the participants stuck when the coordinator dies. Run: ./run.sh 163 */
public class L163_TwoPhaseCommitAndWhyToAvoidIt {

    static final class Participant {
        final boolean willing;
        String state = "idle";

        Participant(boolean willing) {
            this.willing = willing;
        }

        boolean prepare() {
            state = willing ? "prepared" : "aborted";
            return willing;
        }

        void finish(String outcome) {
            state = outcome;
        }

        boolean locked() {
            return state.equals("prepared");
        }
    }

    static void run(List<Participant> all, boolean coordinatorDies) {
        boolean yes = true;
        for (Participant p : all) yes &= p.prepare();
        if (coordinatorDies) return;
        String outcome = yes ? "committed" : "aborted";
        all.forEach(p -> p.finish(outcome));
    }

    public static void main(String[] args) {
        var good = List.of(new Participant(true), new Participant(true));
        run(good, false);
        check(good.stream().allMatch(p -> p.state.equals("committed")), "all yes: all commit");

        var mixed = List.of(new Participant(true), new Participant(false));
        run(mixed, false);
        check(mixed.stream().allMatch(p -> p.state.equals("aborted")), "one no: all abort");

        var stuck = List.of(new Participant(true), new Participant(true));
        run(stuck, true);
        check(stuck.stream().allMatch(Participant::locked), "coordinator gone: both hold locks and cannot decide");
        stuck.forEach(p -> p.finish("committed"));
        check(stuck.stream().noneMatch(Participant::locked), "only its recovery releases them");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
