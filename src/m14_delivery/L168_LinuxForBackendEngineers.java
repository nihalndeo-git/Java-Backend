import java.util.*;
import java.util.stream.Collectors;

/** L168: the classic log pipeline in Java, permission bits and a shutdown hook. Run: ./run.sh 168 */
public class L168_LinuxForBackendEngineers {

    static String permissions(int mode) {
        StringBuilder s = new StringBuilder();
        for (int shift = 6; shift >= 0; shift -= 3) {
            int bits = mode >> shift & 7;
            s.append((bits & 4) != 0 ? 'r' : '-').append((bits & 2) != 0 ? 'w' : '-').append((bits & 1) != 0 ? 'x' : '-');
        }
        return s.toString();
    }

    public static void main(String[] args) throws Exception {
        List<String> log = List.of(
                "GET /cart 200", "GET /pay 500", "GET /pay 503", "GET /home 200", "GET /cart 500", "GET /pay 500");
        var failures = log.stream().map(l -> l.split(" "))
                .filter(f -> Integer.parseInt(f[2]) >= 500)
                .collect(Collectors.groupingBy(f -> f[1], TreeMap::new, Collectors.counting()));
        check(failures.equals(Map.of("/cart", 1L, "/pay", 3L)), "filter, group and count: awk | sort | uniq -c");

        check(permissions(0640).equals("rw-r-----"), "640");
        check(permissions(0750).equals("rwxr-x---"), "750");
        check(128 + 9 == 137, "exit code of a process ended by SIGKILL");

        List<String> events = Collections.synchronizedList(new ArrayList<>());
        Thread inFlight = new Thread(() -> events.add("request finished"));
        Thread shutdown = new Thread(() -> {
            events.add("stop accepting");
            inFlight.start();
            try {
                inFlight.join();
            } catch (InterruptedException ignored) {
                return;
            }
            events.add("close pool");
        });
        shutdown.start();
        shutdown.join();
        check(events.equals(List.of("stop accepting", "request finished", "close pool")), "graceful shutdown order");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
