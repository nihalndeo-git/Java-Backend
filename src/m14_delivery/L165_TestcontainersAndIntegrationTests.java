import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;

/** L165: why test isolation matters, and waiting for readiness instead of sleeping. Run: ./run.sh 165 */
public class L165_TestcontainersAndIntegrationTests {

    static boolean waitFor(BooleanSupplier ready, long timeoutMillis) throws InterruptedException {
        long deadline = System.nanoTime() + timeoutMillis * 1_000_000;
        while (System.nanoTime() < deadline) {
            if (ready.getAsBoolean()) return true;
            Thread.sleep(5);
        }
        return false;
    }

    static boolean createsUser(Set<String> database, String email) {
        return database.add(email);
    }

    public static void main(String[] args) throws Exception {
        Set<String> shared = new HashSet<>();
        check(createsUser(shared, "a@x.io"), "test one passes");
        check(!createsUser(shared, "a@x.io"), "test two fails only because of test one's row");
        check(createsUser(new HashSet<>(), "a@x.io"), "with fresh data each test stands alone");

        AtomicBoolean up = new AtomicBoolean();
        Thread container = new Thread(() -> {
            try {
                Thread.sleep(150);
            } catch (InterruptedException ignored) {
                return;
            }
            up.set(true);
        });
        container.start();
        check(waitFor(up::get, 5_000), "polling continues the moment it is ready");
        check(!waitFor(() -> false, 50), "and gives up with a clear failure otherwise");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
