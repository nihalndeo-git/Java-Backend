import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** L062: TCP is a stream of bytes, UDP is single letters. Run: ./run.sh 62 */
public class L062_TCPAndUDP {

    static final InetAddress LOCAL = InetAddress.getLoopbackAddress();

    interface Exchange {
        void run(Socket client, Socket server) throws IOException;
    }

    static void overTcp(Exchange e) throws IOException {
        try (var listener = new ServerSocket(0, 1, LOCAL);
             var client = new Socket(LOCAL, listener.getLocalPort());
             var server = listener.accept()) {
            e.run(client, server);
        }
    }

    static void sendFrame(DataOutputStream out, String message) throws IOException {
        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
        out.writeInt(bytes.length); // first the length, then the content
        out.write(bytes);
    }

    static String readFrame(DataInputStream in) throws IOException {
        int length = in.readInt();
        if (length < 0 || length > 1_000_000) { // never trust a length from the network
            throw new IOException("frame of " + length + " bytes");
        }
        return new String(in.readNBytes(length), StandardCharsets.UTF_8);
    }

    static DatagramPacket packet(String s, int port) {
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        return new DatagramPacket(b, b.length, LOCAL, port);
    }

    static String receive(DatagramSocket s, int bufferSize) throws IOException {
        var p = new DatagramPacket(new byte[bufferSize], bufferSize);
        s.receive(p);
        return new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8);
    }

    /** What TCP does for us: numbers, confirmations, repetition. The line loses 30 % in each direction. */
    static List<String> reliableOverLossyLine(List<String> messages, Random random, int[] sent) {
        var received = new ArrayList<String>();
        for (int seq = 0; seq < messages.size(); seq++) {
            boolean confirmed = false;
            while (!confirmed) {
                sent[0]++;
                if (random.nextDouble() < 0.3) {
                    continue; // packet lost: timer runs out, send again
                }
                if (seq == received.size()) {
                    received.add(messages.get(seq)); // new
                } // otherwise a duplicate: recognised by its number, confirmed again, not stored twice
                confirmed = random.nextDouble() >= 0.3; // the confirmation may get lost as well
            }
        }
        return received;
    }

    static double megabitPerSecond(int windowBytes, double rttSeconds) {
        return windowBytes * 8 / rttSeconds / 1_000_000;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- TCP does not know messages --");
        overTcp((client, server) -> {
            client.getOutputStream().write("PAY 100".getBytes());
            client.getOutputStream().write("PAY 200".getBytes());
            client.shutdownOutput();
            String all = new String(server.getInputStream().readAllBytes());
            check(all.equals("PAY 100PAY 200"), "two writes arrive as one text: " + all);
        });
        overTcp((client, server) -> {
            client.getOutputStream().write("PAY 100".getBytes());
            byte[] small = new byte[5];
            int n = server.getInputStream().read(small);
            check(n <= 5 && "PAY 100".startsWith(new String(small, 0, n)), "one read may return only a part: " + new String(small, 0, n));
        });

        System.out.println("\n-- Solution: frames with a length --");
        overTcp((client, server) -> {
            var out = new DataOutputStream(client.getOutputStream());
            sendFrame(out, "PAY 100");
            sendFrame(out, "");
            sendFrame(out, "PAY 200 €");
            var in = new DataInputStream(server.getInputStream());
            check(List.of(readFrame(in), readFrame(in), readFrame(in)).equals(List.of("PAY 100", "", "PAY 200 €")), "three messages, exactly as sent");
        });
        boolean refused = false;
        try {
            readFrame(new DataInputStream(new ByteArrayInputStream(new byte[] {127, 0, 0, 0})));
        } catch (IOException e) {
            refused = true;
        }
        check(refused, "a length of 2 GB from a stranger is refused, not reserved in memory");

        System.out.println("\n-- UDP keeps the borders, and promises nothing else --");
        try (var receiver = new DatagramSocket(0, LOCAL); var sender = new DatagramSocket()) {
            receiver.setSoTimeout(2_000);
            sender.send(packet("one", receiver.getLocalPort()));
            sender.send(packet("two", receiver.getLocalPort()));
            check(receive(receiver, 100).equals("one") && receive(receiver, 100).equals("two"), "two sends, two receives");
            sender.send(packet("a long message", receiver.getLocalPort()));
            check(receive(receiver, 6).equals("a long"), "buffer too small: the rest is thrown away, without an error");
        }
        int closedPort;
        try (var s = new DatagramSocket(0, LOCAL)) {
            closedPort = s.getLocalPort();
        }
        try (var sender = new DatagramSocket()) {
            sender.send(packet("anybody there?", closedPort));
            check(true, "UDP to a closed port: send() reports success");
        }
        boolean connectionRefused = false;
        try (var ignored = new Socket(LOCAL, closedPort)) {
            System.out.println("  somebody took the port in the meantime");
        } catch (IOException e) {
            connectionRefused = true;
        }
        check(connectionRefused, "TCP to a closed port: refused at once");

        System.out.println("\n-- Reliability built by hand --");
        var messages = new ArrayList<String>();
        for (int i = 0; i < 1_000; i++) {
            messages.add("m" + i);
        }
        int[] sent = new int[1];
        check(reliableOverLossyLine(messages, new Random(62), sent).equals(messages), "30 % loss each way: all 1000, in order, none twice");
        check(sent[0] > 1_800 && sent[0] < 2_300, "price: " + sent[0] + " packets for 1000 messages");

        System.out.println("\n-- Why distance limits the speed --");
        double near = megabitPerSecond(65_536, 0.001);
        double far = megabitPerSecond(65_536, 0.1);
        System.out.printf("  window 64 KB: %.0f Mbit/s at 1 ms, %.1f Mbit/s at 100 ms%n", near, far);
        check(near > 500 && far < 6, "same line, same window, 100 times slower: the sender mostly waits for confirmations");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
