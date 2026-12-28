import java.util.*;

/** L116: version checks across two editors. Run: ./run.sh 116 */
public class L116_LockingAndVersioningInJPA {

    record Row(String note, int version) {}

    static Row table = new Row("original", 1);

    static boolean update(String note, int expectedVersion) {
        if (table.version() != expectedVersion) {
            return false;
        }
        table = new Row(note, expectedVersion + 1);
        return true;
    }

    public static void main(String[] args) {
        Row tabOne = table;
        Row tabTwo = table;
        check(update("from tab one", tabOne.version()), "first save");
        check(!update("from tab two", tabTwo.version()), "second save carries an old version: conflict");
        check(table.note().equals("from tab one"), "nothing was lost");

        // the mistake: read again on the server and use that version
        check(update("from tab two", table.version()), "this succeeds and silently overwrites tab one");
        check(table.note().equals("from tab two"), "so the version must come from the client");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
