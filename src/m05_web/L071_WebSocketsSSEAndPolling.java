import java.util.ArrayList;
import java.util.List;

/** L071: request counts and delays of polling against push, and SSE replay. Run: ./run.sh 71 */
public class L071_WebSocketsSSEAndPolling {

    record Cost(int requests, double averageDelay) {}

    /** Events happen at the given seconds; the client asks every `every` seconds for one hour. */
    static Cost shortPolling(List<Integer> events, int every) {
        int requests = 3_600 / every;
        double delay = events.stream().mapToInt(t -> (every - t % every) % every).average().orElse(0);
        return new Cost(requests, delay);
    }

    static String sse(int id, String data) {
        return "id: " + id + "\ndata: " + data + "\n\n";
    }

    static String replayAfter(List<String> log, int lastEventId) {
        StringBuilder out = new StringBuilder();
        for (int id = lastEventId + 1; id <= log.size(); id++) {
            out.append(sse(id, log.get(id - 1)));
        }
        return out.toString();
    }

    public static void main(String[] args) {
        List<Integer> events = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            events.add(7 + i * 290);
        }
        Cost every5 = shortPolling(events, 5);
        Cost every60 = shortPolling(events, 60);
        System.out.println("every 5 s:  " + every5);
        System.out.println("every 60 s: " + every60);
        check(every5.requests() == 720, "720 requests for 12 events");
        check(every5.requests() - events.size() > 700, "almost all of them find nothing");
        check(every60.requests() < every5.requests() && every60.averageDelay() > every5.averageDelay(),
                "fewer requests are paid for with delay");
        System.out.println("push: 1 connection, 12 messages, delay close to the network time");

        System.out.println("\n-- SSE reconnect --");
        List<String> log = List.of("a", "b", "c");
        String resumed = replayAfter(log, 1);
        System.out.print(resumed);
        check(!resumed.contains("data: a") && resumed.contains("data: c"), "only what was missed is sent again");
        check(resumed.endsWith("\n\n"), "an empty line ends every event");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
