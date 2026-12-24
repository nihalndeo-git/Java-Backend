import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** L066: queues, frames, compressed headers, and what one lost packet does. Run: ./run.sh 66 */
public class L066_HTTP11HTTP2AndHTTP3 {

    // ---------- 1. A page with many files ----------
    /** HTTP/1.1: each connection handles one request after the other. @return when each file is finished (ms). */
    static int[] http11(int[] serverMs, int connections, int rtt) {
        int[] freeAt = new int[connections];
        int[] done = new int[serverMs.length];
        for (int i = 0; i < serverMs.length; i++) {
            int c = 0;
            for (int k = 1; k < connections; k++) {
                c = freeAt[k] < freeAt[c] ? k : c;
            }
            freeAt[c] += rtt + serverMs[i];
            done[i] = freeAt[c];
        }
        return done;
    }

    /** HTTP/2: all requests at once on one connection (transfer time left out). */
    static int[] http2(int[] serverMs, int rtt) {
        return Arrays.stream(serverMs).map(ms -> rtt + ms).toArray();
    }

    // ---------- 2. Frames: several answers mixed on one connection ----------
    record Frame(int stream, boolean last, String data) {
        byte[] encode() { // the real 9-byte header of HTTP/2, type DATA
            byte[] d = data.getBytes(StandardCharsets.UTF_8);
            return ByteBuffer.allocate(9 + d.length)
                    .put((byte) (d.length >> 16)).putShort((short) d.length) // 24 bits of length
                    .put((byte) 0)                                          // type 0 = DATA
                    .put((byte) (last ? 1 : 0))                             // flag END_STREAM
                    .putInt(stream).put(d).array();
        }

        static Frame decode(ByteBuffer in) {
            int length = (in.get() & 0xff) << 16 | in.getShort() & 0xffff;
            in.get();
            boolean last = (in.get() & 1) == 1;
            int stream = in.getInt() & 0x7fffffff;
            byte[] d = new byte[length];
            in.get(d);
            return new Frame(stream, last, new String(d, StandardCharsets.UTF_8));
        }
    }

    // ---------- 3. Header compression, the idea of HPACK ----------
    static final class HeaderTable {
        private final Map<String, Integer> known = new HashMap<>();

        /** @return bytes needed: a known pair costs one byte, a new one is written out and remembered. */
        int encodedSize(Map<String, String> headers) {
            int bytes = 0;
            for (var h : headers.entrySet()) {
                String pair = h.getKey() + ": " + h.getValue();
                if (known.containsKey(pair)) {
                    bytes += 1;
                } else {
                    known.put(pair, known.size());
                    bytes += 3 + h.getKey().length() + h.getValue().length();
                }
            }
            return bytes;
        }
    }

    static int plainSize(Map<String, String> headers) {
        return headers.entrySet().stream().mapToInt(h -> h.getKey().length() + h.getValue().length() + 4).sum();
    }

    // ---------- 4. One lost packet ----------
    record Packet(int stream, int arrivesAt) {}

    /** TCP hands data over only in order: a gap holds back EVERYTHING behind it. */
    static Map<Integer, Integer> finishedWithTcp(List<Packet> packets) {
        var done = new LinkedHashMap<Integer, Integer>();
        int readableAt = 0;
        for (Packet p : packets) {
            readableAt = Math.max(readableAt, p.arrivesAt());
            done.merge(p.stream(), readableAt, Math::max);
        }
        return done;
    }

    /** QUIC keeps order per stream only. */
    static Map<Integer, Integer> finishedWithQuic(List<Packet> packets) {
        var done = new LinkedHashMap<Integer, Integer>();
        packets.forEach(p -> done.merge(p.stream(), p.arrivesAt(), Math::max));
        return done;
    }

    static int max(int[] v) {
        return Arrays.stream(v).max().orElseThrow();
    }

    public static void main(String[] args) {
        System.out.println("-- 31 files, round trip 50 ms; the first takes 500 ms on the server, the others 10 --");
        int[] files = new int[31];
        Arrays.fill(files, 10);
        files[0] = 500;
        int one = max(http11(files, 1, 50));
        int six = max(http11(files, 6, 50));
        int two = max(http2(files, 50));
        System.out.printf("  HTTP/1.1, 1 connection: %d ms; 6 connections: %d ms; HTTP/2: %d ms%n", one, six, two);
        check(one == 2_350 && six == 550 && two == 550, "with 6 connections the slow file dominates here");
        check(http11(files, 1, 50)[1] == 610 && http2(files, 50)[1] == 60, "1 connection: the second file waits behind the slow first one: 610 against 60 ms");
        int[] small = new int[120];
        Arrays.fill(small, 10);
        check(max(http11(small, 6, 50)) == 1_200 && max(http2(small, 50)) == 60, "120 small files: 1200 against 60 ms");

        System.out.println("\n-- Two answers mixed on one connection --");
        var wire = ByteBuffer.allocate(1_000);
        for (Frame f : List.of(new Frame(1, false, "<html>"), new Frame(3, false, "body{"), new Frame(3, true, "}"), new Frame(1, true, "</html>"))) {
            wire.put(f.encode());
        }
        wire.flip();
        var streams = new HashMap<Integer, StringBuilder>();
        var finished = new ArrayList<Integer>();
        while (wire.hasRemaining()) {
            Frame f = Frame.decode(wire);
            streams.computeIfAbsent(f.stream(), s -> new StringBuilder()).append(f.data());
            if (f.last()) {
                finished.add(f.stream());
            }
        }
        check(streams.get(1).toString().equals("<html></html>") && streams.get(3).toString().equals("body{}"), "the stream number puts them back together");
        check(finished.equals(List.of(3, 1)), "the second request was finished first");

        System.out.println("\n-- Headers --");
        var headers = new LinkedHashMap<>(Map.of("cookie", "s".repeat(400), "user-agent", "u".repeat(120), "accept", "*/*", "authority", "shop.test"));
        var table = new HeaderTable();
        int plain = 0;
        int packed = 0;
        for (int i = 0; i < 50; i++) {
            headers.put("path", "/img/" + i);
            plain += plainSize(headers);
            packed += table.encodedSize(headers);
        }
        System.out.println("  50 requests: " + plain + " bytes as text, " + packed + " with a table");
        check(packed * 10 < plain, "less than a tenth, because cookie and user-agent are sent only once");

        System.out.println("\n-- One packet of stream 1 is lost and comes 100 ms later --");
        var packets = List.of(new Packet(1, 150), new Packet(3, 51), new Packet(5, 52), new Packet(3, 53), new Packet(5, 54));
        check(finishedWithTcp(packets).equals(Map.of(1, 150, 3, 150, 5, 150)), "HTTP/2 over TCP: all three wait until 150 ms");
        check(finishedWithQuic(packets).equals(Map.of(1, 150, 3, 53, 5, 54)), "HTTP/3 over QUIC: only stream 1 waits");

        System.out.println("\n-- Round trips before the first request --");
        var trips = Map.of("TCP + TLS 1.2", 3, "TCP + TLS 1.3", 2, "QUIC", 1, "QUIC, known server", 0);
        trips.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(e -> System.out.printf("  %-20s %d x 100 ms%n", e.getKey(), e.getValue()));
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
