import java.util.*;

/** L107: the rollback rules and propagation, rebuilt by hand. Run: ./run.sh 107 */
public class L107_TransactionalDeepDive {

    static final class Db {
        final List<String> committed = new ArrayList<>();
    }

    interface Work {
        void run(List<String> tx) throws Exception;
    }

    /** What the proxy does: commit unless an unchecked exception escapes. */
    static void transactional(Db db, Work work) {
        List<String> tx = new ArrayList<>();
        try {
            work.run(tx);
        } catch (RuntimeException e) {
            return; // rollback
        } catch (Exception e) {
            db.committed.addAll(tx); // checked: commits by default
            return;
        }
        db.committed.addAll(tx);
    }

    public static void main(String[] args) {
        Db db = new Db();
        transactional(db, tx -> {
            tx.add("a");
            throw new IllegalStateException();
        });
        check(db.committed.isEmpty(), "unchecked exception: rolled back");

        transactional(db, tx -> {
            tx.add("b");
            throw new java.io.IOException("file missing");
        });
        check(db.committed.equals(List.of("b")), "checked exception: committed anyway");

        transactional(db, tx -> {
            tx.add("c");
            try {
                throw new IllegalStateException();
            } catch (IllegalStateException swallowed) {
                // the proxy never hears of it
            }
        });
        check(db.committed.contains("c"), "swallowed: committed");

        transactional(db, tx -> {
            transactional(db, audit -> audit.add("audit"));   // REQUIRES_NEW: its own transaction
            tx.add("payment");
            throw new IllegalStateException();
        });
        check(db.committed.contains("audit") && !db.committed.contains("payment"), "the audit row survives");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
