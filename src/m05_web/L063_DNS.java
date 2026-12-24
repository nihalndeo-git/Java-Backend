import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;

/** L063: a real DNS question over UDP, the way through the hierarchy, and caching. Run: ./run.sh 63 */
public class L063_DNS {

    // ---------- 1. The packet ----------
    static void writeName(DataOutputStream out, String name) throws IOException {
        for (String label : name.split("\\.")) {
            out.writeByte(label.length()); // 3www7example3com0
            out.write(label.getBytes(StandardCharsets.US_ASCII));
        }
        out.writeByte(0);
    }

    static byte[] question(int id, String name) throws IOException {
        var bytes = new ByteArrayOutputStream();
        var out = new DataOutputStream(bytes);
        out.writeShort(id);
        out.writeShort(0x0100); // "please ask the others for me"
        out.writeShort(1);      // one question
        out.writeShort(0);
        out.writeShort(0);
        out.writeShort(0);
        writeName(out, name);
        out.writeShort(1);      // type A: IPv4 address
        out.writeShort(1);      // class IN
        return bytes.toByteArray();
    }

    static String readName(ByteBuffer in) {
        var labels = new ArrayList<String>();
        for (int length = in.get(); length > 0; length = in.get()) {
            byte[] label = new byte[length];
            in.get(label);
            labels.add(new String(label, StandardCharsets.US_ASCII));
        }
        return String.join(".", labels);
    }

    record Answer(String ip, int ttl) {} // ip null = the name does not exist

    static byte[] answer(byte[] question, int length, Map<String, Answer> zone) throws IOException {
        var in = ByteBuffer.wrap(question, 0, length);
        int id = in.getShort() & 0xffff;
        in.position(12);
        String name = readName(in);
        Answer a = zone.get(name);
        var bytes = new ByteArrayOutputStream();
        var out = new DataOutputStream(bytes);
        out.writeShort(id);
        out.writeShort(a == null ? 0x8183 : 0x8180); // 3 = NXDOMAIN
        out.writeShort(1);
        out.writeShort(a == null ? 0 : 1);
        out.writeShort(0);
        out.writeShort(0);
        out.write(question, 12, length - 12); // repeat the question
        if (a != null) {
            out.writeShort(0xC00C);           // compression: "the name is at position 12"
            out.writeShort(1);
            out.writeShort(1);
            out.writeInt(a.ttl());
            out.writeShort(4);
            out.write(InetAddress.getByName(a.ip()).getAddress());
        }
        return bytes.toByteArray();
    }

    static Answer ask(DatagramSocket socket, int serverPort, int id, String name) throws IOException {
        byte[] q = question(id, name);
        socket.send(new DatagramPacket(q, q.length, InetAddress.getLoopbackAddress(), serverPort));
        var p = new DatagramPacket(new byte[512], 512);
        socket.receive(p);
        var in = ByteBuffer.wrap(p.getData(), 0, p.getLength());
        if ((in.getShort() & 0xffff) != id) {
            throw new IOException("answer to another question");
        }
        if ((in.getShort() & 0xf) == 3) {
            return new Answer(null, 0);
        }
        in.position(12);
        readName(in);
        in.position(in.position() + 4 + 2 + 4); // type+class of the question, pointer, type+class of the answer
        int ttl = in.getInt();
        in.getShort();
        byte[] ip = new byte[4];
        in.get(ip);
        return new Answer(InetAddress.getByAddress(ip).getHostAddress(), ttl);
    }

    // ---------- 2. The hierarchy ----------
    static final Map<String, Map<String, String>> SERVERS = Map.of(
            "root", Map.of("com", "NS com-server", "org", "NS org-server"),
            "com-server", Map.of("example.com", "NS example-server"),
            "org-server", Map.of(),
            "example-server", Map.of("example.com", "A 93.0.0.1", "www.example.com", "CNAME example.com", "api.example.com", "A 93.0.0.7"));

    static String resolve(String name, List<String> way) {
        String server = "root";
        while (true) {
            way.add(server);
            String best = null;
            for (String suffix = name; best == null; suffix = suffix.substring(suffix.indexOf('.') + 1)) { // longest match first
                String entry = SERVERS.get(server).get(suffix);
                if (entry != null && (entry.startsWith("NS") || suffix.equals(name))) {
                    best = entry;
                } else if (!suffix.contains(".")) {
                    return "NXDOMAIN";
                }
            }
            String value = best.substring(best.indexOf(' ') + 1);
            if (best.startsWith("A ")) {
                return value;
            }
            if (best.startsWith("CNAME")) {
                name = value; // a second name: start again with the real one
                server = "root";
            } else {
                server = value;
            }
        }
    }

    // ---------- 3. A cache that respects the TTL ----------
    static final class Cache {
        private record Entry(String ip, long until) {}

        private final Map<String, Entry> entries = new HashMap<>();
        private final LongSupplier clockSeconds;
        int asked;

        Cache(LongSupplier clockSeconds) {
            this.clockSeconds = clockSeconds;
        }

        String get(String name, Map<String, Answer> zone) {
            Entry e = entries.get(name);
            if (e != null && clockSeconds.getAsLong() < e.until()) {
                return e.ip();
            }
            asked++;
            Answer a = zone.get(name);
            entries.put(name, new Entry(a.ip(), clockSeconds.getAsLong() + a.ttl()));
            return a.ip();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- A real question over UDP --");
        var zone = new HashMap<>(Map.of("www.example.com", new Answer("93.0.0.1", 300)));
        try (var server = new DatagramSocket(0, InetAddress.getLoopbackAddress()); var client = new DatagramSocket()) {
            client.setSoTimeout(2_000); // UDP: the answer may never come
            Thread.ofVirtual().start(() -> {
                var p = new DatagramPacket(new byte[512], 512);
                try {
                    while (true) {
                        p.setLength(512);
                        server.receive(p);
                        byte[] a = answer(p.getData(), p.getLength(), zone);
                        server.send(new DatagramPacket(a, a.length, p.getSocketAddress()));
                    }
                } catch (IOException e) {
                    // socket closed
                }
            });
            check(question(1, "www.example.com").length == 33, "the whole question is 33 bytes long");
            check(ask(client, server.getLocalPort(), 7, "www.example.com").equals(new Answer("93.0.0.1", 300)), "address 93.0.0.1, may be remembered for 300 s");
            check(ask(client, server.getLocalPort(), 8, "wwww.example.com").ip() == null, "typing error: NXDOMAIN");
        }

        System.out.println("\n-- Who knows it? --");
        var way = new ArrayList<String>();
        check(resolve("api.example.com", way).equals("93.0.0.7"), "way: " + way);
        check(way.equals(List.of("root", "com-server", "example-server")), "from right to left: com, example, api");
        way.clear();
        check(resolve("www.example.com", way).equals("93.0.0.1") && way.size() == 6, "a CNAME needs a second search: 6 questions");
        check(resolve("nobody.org", new ArrayList<>()).equals("NXDOMAIN"), "does not exist");

        System.out.println("\n-- The TTL decides how long a change takes --");
        var now = new long[1];
        var cache = new Cache(() -> now[0]);
        for (int i = 0; i < 1_000; i++) {
            cache.get("www.example.com", zone);
        }
        check(cache.asked == 1, "1000 lookups, one question");
        zone.put("www.example.com", new Answer("93.0.0.2", 300)); // server moved
        now[0] = 299;
        check(cache.get("www.example.com", zone).equals("93.0.0.1"), "after 299 s: still the OLD address");
        now[0] = 300;
        check(cache.get("www.example.com", zone).equals("93.0.0.2"), "after 300 s: the new one");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
