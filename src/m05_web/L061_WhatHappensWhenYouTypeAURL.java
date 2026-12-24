import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** L061: a browser in miniature: URL, name, connection, request, answer. Run: ./run.sh 61 */
public class L061_WhatHappensWhenYouTypeAURL {

    record Response(int status, Map<String, String> headers, String body) {}

    /** The server: answers each connection with one page, then closes it. */
    static Thread startServer(ServerSocket server, List<String> seen) {
        return Thread.ofVirtual().start(() -> {
            while (!server.isClosed()) {
                try (Socket s = server.accept()) {
                    var in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.US_ASCII));
                    String requestLine = in.readLine();
                    for (String line = in.readLine(); line != null && !line.isEmpty(); line = in.readLine()) {
                        if (line.toLowerCase().startsWith("host:")) {
                            requestLine += " | " + line;
                        }
                    }
                    seen.add(requestLine);
                    String body = requestLine.contains("/old") ? "" : "<h1>Hëllo</h1>"; // ë is TWO bytes in UTF-8
                    byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                    String head = requestLine.contains("/old")
                            ? "HTTP/1.1 301 Moved Permanently\r\nLocation: /shop?q=tea\r\n"
                            : "HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\n";
                    s.getOutputStream().write((head + "Content-Length: " + bytes.length + "\r\nConnection: close\r\n\r\n")
                            .getBytes(StandardCharsets.US_ASCII));
                    s.getOutputStream().write(bytes);
                } catch (IOException e) {
                    return; // the server was closed
                }
            }
        });
    }

    static Response fetch(URI url, List<String> steps) throws IOException {
        long start = System.nanoTime();
        InetAddress ip = InetAddress.getByName(url.getHost());
        steps.add("name " + url.getHost() + " -> " + ip.getHostAddress() + "  " + micros(start) + " us");

        start = System.nanoTime();
        try (Socket s = new Socket(ip, url.getPort())) {
            steps.add("TCP connected from port " + s.getLocalPort() + "  " + micros(start) + " us");
            start = System.nanoTime();
            String target = url.getRawPath() + (url.getRawQuery() == null ? "" : "?" + url.getRawQuery()); // no #fragment!
            s.getOutputStream().write(("GET " + target + " HTTP/1.1\r\nHost: " + url.getHost() + "\r\nConnection: close\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            byte[] all = s.getInputStream().readAllBytes();
            steps.add("request and answer  " + micros(start) + " us");
            String text = new String(all, StandardCharsets.ISO_8859_1); // one char per byte
            int split = text.indexOf("\r\n\r\n");
            String[] lines = text.substring(0, split).split("\r\n");
            var headers = new LinkedHashMap<String, String>();
            for (int i = 1; i < lines.length; i++) {
                int colon = lines[i].indexOf(':');
                headers.put(lines[i].substring(0, colon).toLowerCase(), lines[i].substring(colon + 1).trim());
            }
            String body = new String(all, split + 4, all.length - split - 4, StandardCharsets.UTF_8);
            return new Response(Integer.parseInt(lines[0].split(" ")[1]), headers, body);
        }
    }

    static long micros(long since) {
        return (System.nanoTime() - since) / 1_000;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- Taking the URL apart --");
        URI u = URI.create("https://shop.example.com:8443/tea/green?sort=price&page=2#reviews");
        check(u.getScheme().equals("https") && u.getHost().equals("shop.example.com") && u.getPort() == 8443, "scheme, host, port");
        check(u.getPath().equals("/tea/green") && u.getQuery().equals("sort=price&page=2"), "path and query: go to the server");
        check(u.getFragment().equals("reviews"), "fragment: stays in the browser");
        check(URI.create("https://example.com/").getPort() == -1, "no port given: the scheme decides, 443 for https");

        var seen = new java.util.concurrent.CopyOnWriteArrayList<String>();
        try (var server = new ServerSocket(0, 50, InetAddress.getByName("localhost"))) {
            startServer(server, seen);
            String base = "http://localhost:" + server.getLocalPort();

            System.out.println("\n-- One page --");
            var steps = new ArrayList<String>();
            Response r = fetch(URI.create(base + "/shop?q=tea#top"), steps);
            steps.forEach(s -> System.out.println("  " + s));
            check(r.status() == 200 && r.body().equals("<h1>Hëllo</h1>"), "200 and the page");
            check(seen.get(0).equals("GET /shop?q=tea HTTP/1.1 | Host: localhost"), "the server saw: " + seen.get(0));
            check(r.headers().get("content-length").equals("15") && r.body().length() == 14, "Content-Length counts bytes (15), not characters (14)");

            System.out.println("\n-- A redirect --");
            Response moved = fetch(URI.create(base + "/old"), steps);
            check(moved.status() == 301, "301: look somewhere else");
            URI next = URI.create(base + "/old").resolve(moved.headers().get("location"));
            check(fetch(next, steps).status() == 200 && seen.size() == 3, "the browser asks again: a second round trip");
        }

        System.out.println("\n-- First visit, server 50 ms away (round trip 100 ms) --");
        int rtt = 100;
        int dns = 20;
        int server = 30;
        int first = dns + rtt + rtt + rtt + server; // TCP, TLS 1.3, HTTP
        int second = rtt + server;                  // name cached, connection still open
        check(first == 350 && second == 130, "first request 350 ms, the next one on the same connection 130 ms");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
