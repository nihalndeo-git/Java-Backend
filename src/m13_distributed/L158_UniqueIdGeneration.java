import java.util.*;

/** L158: a Snowflake generator: unique, ordered, and strict about clocks. Run: ./run.sh 158 */
public class L158_UniqueIdGeneration {

    static final class Snowflake {
        final long machine;
        long clock = -1, last = -1, sequence = 0;

        Snowflake(long machine) {
            this.machine = machine;
        }

        synchronized long next(long millis) {
            if (millis < clock) throw new IllegalStateException("clock moved backwards");
            clock = millis;
            if (millis > last) {
                last = millis;
                sequence = 0;
            } else if (++sequence == 4096) {
                last++; // full: borrow the next millisecond
                sequence = 0;
            }
            return (last << 22) | (machine << 12) | sequence;
        }
    }

    public static void main(String[] args) {
        var a = new Snowflake(1);
        var b = new Snowflake(2);
        Set<Long> ids = new HashSet<>();
        long previous = 0;
        boolean increasing = true;
        for (int i = 0; i < 10_000; i++) {
            long id = a.next(1_000);
            increasing &= id > previous;
            previous = id;
            ids.add(id);
            ids.add(b.next(1_000));
        }
        check(ids.size() == 20_000, "20,000 ids from two machines, no collisions");
        check(increasing, "each machine's ids only rise, even past 4,096 in one millisecond");
        boolean refused = false;
        try {
            a.next(500);
        } catch (IllegalStateException e) {
            refused = true;
        }
        check(refused, "a backwards clock is refused");
        long big = (1L << 53) + 1;
        check((long) (double) big != big, "a double cannot hold every 64-bit id");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
