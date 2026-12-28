import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.List;

/** L069: one thread serving many connections with a selector. Run: ./run.sh 69 */
public class L069_BlockingNonBlockingAndEventLoops {

    /** A single-threaded echo server. */
    static void loop(Selector selector, ServerSocketChannel server) {
        try {
            while (server.isOpen()) {
                selector.select();
                var keys = selector.selectedKeys().iterator();
                while (keys.hasNext()) {
                    SelectionKey key = keys.next();
                    keys.remove();
                    if (key.isAcceptable()) {
                        SocketChannel client = server.accept();
                        client.configureBlocking(false);
                        client.register(selector, SelectionKey.OP_READ);
                    } else if (key.isReadable()) {
                        SocketChannel client = (SocketChannel) key.channel();
                        ByteBuffer buffer = ByteBuffer.allocate(256);
                        if (client.read(buffer) == -1) {
                            client.close();
                            continue;
                        }
                        buffer.flip();
                        while (buffer.hasRemaining()) {
                            client.write(buffer); // tiny messages; a real server waits for OP_WRITE
                        }
                    }
                }
            }
        } catch (IOException | java.nio.channels.ClosedSelectorException e) {
            // shutting down
        }
    }

    public static void main(String[] args) throws IOException {
        Selector selector = Selector.open();
        ServerSocketChannel server = ServerSocketChannel.open();
        server.bind(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 512);
        server.configureBlocking(false);
        server.register(selector, SelectionKey.OP_ACCEPT);
        int port = ((InetSocketAddress) server.getLocalAddress()).getPort();
        Thread loop = Thread.ofPlatform().daemon().start(() -> loop(selector, server));

        List<Socket> clients = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            Socket s = new Socket(InetAddress.getLoopbackAddress(), port);
            s.setSoTimeout(5_000);
            clients.add(s);
        }
        check(clients.size() == 200 && loop.isAlive(), "200 open connections, one server thread");

        // Only the last one speaks; the 199 silent ones are in nobody's way.
        check(echo(clients.get(199), "last").equals("last"), "idle connections block nothing");
        int right = 0;
        for (int i = 0; i < clients.size(); i++) {
            if (echo(clients.get(i), "c" + i).equals("c" + i)) {
                right++;
            }
        }
        check(right == 200, "every client got its own answer");

        for (Socket s : clients) {
            s.close();
        }
        server.close();
        selector.close();
        System.out.println("All checks passed.");
    }

    static String echo(Socket s, String text) throws IOException {
        s.getOutputStream().write(text.getBytes());
        return new String(s.getInputStream().readNBytes(text.getBytes().length));
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
