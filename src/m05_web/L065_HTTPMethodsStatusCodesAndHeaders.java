import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;

/** L065: a small API that uses methods, status codes and headers properly. Run: ./run.sh 65 */
public class L065_HTTPMethodsStatusCodesAndHeaders {

    record Note(String text, int version) {
        String etag() {
            return "\"" + version + "\"";
        }
    }

    static final class NotesApi {
        private final Map<Integer, Note> notes = new TreeMap<>();
        private int nextId = 1;

        synchronized void handle(HttpExchange x) throws IOException {
            try (x) {
                String body = new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String[] path = x.getRequestURI().getPath().split("/"); // "", "notes", "7"
                if (path.length == 2) {
                    collection(x, body);
                } else if (path.length == 3 && path[2].matches("\\d{1,9}")) {
                    single(x, Integer.parseInt(path[2]), body);
                } else {
                    send(x, 404, "");
                }
            }
        }

        private void collection(HttpExchange x, String body) throws IOException {
            switch (x.getRequestMethod()) {
                case "GET" -> send(x, 200, String.join("\n", notes.values().stream().map(Note::text).toList()));
                case "POST" -> {
                    String type = x.getRequestHeaders().getFirst("Content-Type");
                    if (type == null || !type.startsWith("text/plain")) {
                        send(x, 415, "send text/plain");
                    } else if (body.isBlank()) {
                        send(x, 422, "text must not be empty");
                    } else {
                        int id = nextId++;
                        notes.put(id, new Note(body, 1));
                        x.getResponseHeaders().set("Location", "/notes/" + id);
                        send(x, 201, "");
                    }
                }
                default -> notAllowed(x, "GET, POST");
            }
        }

        private void single(HttpExchange x, int id, String body) throws IOException {
            Note old = notes.get(id);
            switch (x.getRequestMethod()) {
                case "GET" -> {
                    if (old == null) {
                        send(x, 404, "");
                        return;
                    }
                    x.getResponseHeaders().set("ETag", old.etag());
                    boolean unchanged = old.etag().equals(x.getRequestHeaders().getFirst("If-None-Match"));
                    send(x, unchanged ? 304 : 200, unchanged ? "" : old.text());
                }
                case "PUT" -> {
                    String expected = x.getRequestHeaders().getFirst("If-Match");
                    if (expected != null && (old == null || !old.etag().equals(expected))) {
                        send(x, 412, "changed in the meantime");
                        return;
                    }
                    var fresh = new Note(body, old == null ? 1 : old.version() + 1);
                    notes.put(id, fresh);
                    nextId = Math.max(nextId, id + 1);
                    x.getResponseHeaders().set("ETag", fresh.etag());
                    send(x, old == null ? 201 : 204, "");
                }
                case "DELETE" -> send(x, notes.remove(id) == null ? 404 : 204, "");
                default -> notAllowed(x, "GET, PUT, DELETE");
            }
        }

        private void notAllowed(HttpExchange x, String allowed) throws IOException {
            x.getResponseHeaders().set("Allow", allowed);
            send(x, 405, "");
        }

        private void send(HttpExchange x, int status, String text) throws IOException {
            byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
            x.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length); // -1 = no body
            if (bytes.length > 0) {
                x.getResponseBody().write(bytes);
            }
        }
    }

    static HttpClient client = HttpClient.newHttpClient();
    static String base;

    static HttpResponse<String> call(String method, String path, String body, String... headers) throws Exception {
        var b = HttpRequest.newBuilder(URI.create(base + path)).method(method, HttpRequest.BodyPublishers.ofString(body));
        if (headers.length > 0) {
            b.headers(headers);
        }
        return client.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    static String header(HttpResponse<?> r, String name) {
        return r.headers().firstValue(name).orElse("");
    }

    public static void main(String[] args) throws Exception {
        var api = new NotesApi();
        var server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/notes", api::handle);
        server.start();
        base = "http://127.0.0.1:" + server.getAddress().getPort();
        String[] text = {"Content-Type", "text/plain"};
        try {
            System.out.println("-- Creating and reading --");
            var created = call("POST", "/notes", "buy tea", text);
            check(created.statusCode() == 201 && header(created, "Location").equals("/notes/1"), "POST: 201 and where the new thing is");
            var read = call("GET", "/notes/1", "");
            check(read.statusCode() == 200 && read.body().equals("buy tea"), "GET: 200");

            System.out.println("\n-- Repeating a request --");
            call("POST", "/notes", "buy tea", text);
            check(call("GET", "/notes", "").body().equals("buy tea\nbuy tea"), "POST twice: two notes");
            call("PUT", "/notes/9", "call Ana");
            call("PUT", "/notes/9", "call Ana");
            check(call("GET", "/notes", "").body().endsWith("buy tea\ncall Ana"), "PUT twice: one note");
            check(call("DELETE", "/notes/2", "").statusCode() == 204 && call("DELETE", "/notes/2", "").statusCode() == 404,
                    "DELETE twice: 204, then 404. The state is the same, so it is still idempotent");

            System.out.println("\n-- Saying precisely what is wrong --");
            check(call("GET", "/notes/77", "").statusCode() == 404, "404: does not exist");
            var wrong = call("PATCH", "/notes/1", "x");
            check(wrong.statusCode() == 405 && header(wrong, "Allow").equals("GET, PUT, DELETE"), "405, and what would be allowed");
            check(call("POST", "/notes", "{}", "Content-Type", "application/json").statusCode() == 415, "415: this format is not accepted");
            check(call("POST", "/notes", " ", text).statusCode() == 422, "422: understood, but the content is not valid");

            System.out.println("\n-- Saving bandwidth: ETag and 304 --");
            String etag = header(call("GET", "/notes/1", ""), "ETag");
            var cached = call("GET", "/notes/1", "", "If-None-Match", etag);
            check(cached.statusCode() == 304 && cached.body().isEmpty(), "\"I have version " + etag + "\": 304, no body");

            System.out.println("\n-- Two people edit the same note --");
            check(call("PUT", "/notes/1", "buy green tea", "If-Match", etag).statusCode() == 204, "Ana saves first");
            check(call("PUT", "/notes/1", "buy coffee", "If-Match", etag).statusCode() == 412, "Ben has an old version: 412 instead of overwriting Ana");
            check(call("GET", "/notes/1", "").body().equals("buy green tea"), "nothing is lost");
        } finally {
            server.stop(0);
        }
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
