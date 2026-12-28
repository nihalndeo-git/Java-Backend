import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** L068: a working HTTP server and a client for it, using only sockets. Run: ./run.sh 68 */
public class L068_BuildAnHTTPServerFromSockets {

    static void handle(Socket socket) {
        try (socket) {
            socket.setSoTimeout(5_000);
            var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII));
            String requestLine = in.readLine();
            if (requestLine == null) {
                return;
            }
            String header;
            while ((header = in.readLine()) != null && !header.isEmpty()) {
                // headers ignored here
            }
            String[] parts = requestLine.split(" ");
            if (parts.length != 3) {
                respond(socket.getOutputStream(), "400 Bad Request", "bad request line");
            } else if (!parts[0].equals("GET")) {
                respond(socket.getOutputStream(), "405 Method Not Allowed", "only GET");
            } else if (parts[1].equals("/hello")) {
                respond(socket.getOutputStream(), "200 OK", "héllo");
            } else {
                respond(socket.getOutputStream(), "404 Not Found", "no such page");
            }
        } catch (IOException e) {
            System.out.println("  connection ended: " + e.getMessage());
        }
    }

    static void respond(OutputStream out, String status, String text) throws IOException {
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        String head = "HTTP/1.1 " + status + "\r\n"
                + "Content-Type: text/plain; charset=utf-8\r\n"
                + "Content-Length: " + body.length + "\r\n" // bytes, not characters
                + "Connection: close\r\n\r\n";
        out.write(head.getBytes(StandardCharsets.US_ASCII));
        out.write(body);
        out.flush();
    }

    static String call(int port, String raw) throws IOException {
        try (Socket s = new Socket(InetAddress.getLoopbackAddress(), port)) {
            s.setSoTimeout(5_000);
            s.getOutputStream().write(raw.getBytes(StandardCharsets.US_ASCII));
            return new String(s.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(0, 50, InetAddress.getLoopbackAddress())) {
            Thread.ofVirtual().start(() -> {
                while (!server.isClosed()) {
                    try {
                        Socket socket = server.accept();
                        Thread.ofVirtual().start(() -> handle(socket));
                    } catch (IOException e) {
                        return; // closed
                    }
                }
            });
            int port = server.getLocalPort();

            String ok = call(port, "GET /hello HTTP/1.1\r\nHost: x\r\n\r\n");
            System.out.println(ok);
            check(ok.startsWith("HTTP/1.1 200"), "200 for a known path");
            check(ok.contains("Content-Length: 6"), "five characters, six bytes");
            check(call(port, "GET /nope HTTP/1.1\r\n\r\n").startsWith("HTTP/1.1 404"), "404");
            check(call(port, "POST /hello HTTP/1.1\r\n\r\n").startsWith("HTTP/1.1 405"), "405");
            check(call(port, "nonsense\r\n\r\n").startsWith("HTTP/1.1 400"), "400");

            try (Socket slow = new Socket(InetAddress.getLoopbackAddress(), port)) {
                slow.getOutputStream().write("GET /hel".getBytes(StandardCharsets.US_ASCII)); // and then nothing
                check(call(port, "GET /hello HTTP/1.1\r\n\r\n").contains("200"), "a slow client blocks nobody");
            }
            System.out.println("All checks passed.");
        }
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
