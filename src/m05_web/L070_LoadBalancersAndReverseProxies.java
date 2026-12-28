import java.util.List;
import java.util.PriorityQueue;
import java.util.function.Function;

/** L070: simulated balancing. One server is slow; which algorithm copes? Run: ./run.sh 70 */
public class L070_LoadBalancersAndReverseProxies {

    static final class Server {
        final int duration;
        int active;
        int served;
        int peak;

        Server(int duration) {
            this.duration = duration;
        }
    }

    record Done(int at, Server server) {}

    /** One request arrives per tick. */
    static void simulate(List<Server> servers, int requests, Function<List<Server>, Server> choose) {
        var running = new PriorityQueue<Done>((a, b) -> Integer.compare(a.at(), b.at()));
        for (int tick = 0; tick < requests; tick++) {
            while (!running.isEmpty() && running.peek().at() <= tick) {
                running.poll().server().active--;
            }
            Server s = choose.apply(servers);
            s.active++;
            s.served++;
            s.peak = Math.max(s.peak, s.active);
            running.add(new Done(tick + s.duration, s));
        }
    }

    static List<Server> fleet() {
        return List.of(new Server(2), new Server(2), new Server(40));
    }

    static String clientIp(String forwardedFor, int trustedProxies) {
        String[] parts = forwardedFor.split(",\\s*");
        return parts[parts.length - trustedProxies];
    }

    public static void main(String[] args) {
        List<Server> rr = fleet();
        int[] next = {0};
        simulate(rr, 3_000, s -> s.get(next[0]++ % s.size()));
        List<Server> lc = fleet();
        simulate(lc, 3_000, s -> s.stream().min((a, b) -> Integer.compare(a.active, b.active)).orElseThrow());

        System.out.println("slow server, round robin: served " + rr.get(2).served + ", peak " + rr.get(2).peak);
        System.out.println("slow server, least conn:  served " + lc.get(2).served + ", peak " + lc.get(2).peak);
        check(rr.get(2).served == 1_000, "round robin gives the slow server its full third");
        check(lc.get(2).served < rr.get(2).served / 3, "least connections sends it far less");
        check(lc.get(2).peak < rr.get(2).peak, "and it piles up less there");

        System.out.println("\n-- a broken server that fails fast --");
        List<Server> fast = List.of(new Server(5), new Server(5), new Server(0)); // 0: instant error
        simulate(fast, 900, s -> s.stream().min((a, b) -> Integer.compare(a.active, b.active)).orElseThrow());
        check(fast.get(2).served > 300, "it always looks idle and attracts traffic: health checks needed");

        System.out.println("\n-- X-Forwarded-For --");
        String header = "6.6.6.6, 203.0.113.9"; // the client wrote 6.6.6.6 itself; our proxy appended the rest
        check(clientIp(header, 1).equals("203.0.113.9"), "take the entry added by the proxy you trust");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
