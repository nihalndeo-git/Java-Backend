import java.util.*;
import java.util.function.*;

/** L140: an edge cache that obeys Cache-Control, and what a wrong header leaks. Run: ./run.sh 140 */
public class L140_CDNs {

    record Response(String body, String cacheControl) {}

    static final class Edge {
        record Stored(Response response, long expires) {}

        final Map<String, Stored> store = new HashMap<>();
        int originCalls = 0;

        String get(String url, long now, Supplier<Response> origin) {
            Stored hit = store.get(url);
            if (hit != null && now < hit.expires()) return hit.response().body();
            originCalls++;
            Response r = origin.get();
            long ttl = 0;
            for (String d : r.cacheControl().split(",\\s*")) {
                if (d.startsWith("max-age=") && ttl == 0) ttl = Long.parseLong(d.substring(8));
                if (d.startsWith("s-maxage=")) ttl = Long.parseLong(d.substring(9));
            }
            boolean shareable = !r.cacheControl().contains("private") && !r.cacheControl().contains("no-store");
            if (shareable && ttl > 0) store.put(url, new Stored(r, now + ttl));
            return r.body();
        }
    }

    public static void main(String[] args) {
        var edge = new Edge();
        Supplier<Response> catalogue = () -> new Response("catalogue", "max-age=10, s-maxage=60");
        for (int t = 0; t < 30; t++) edge.get("/catalogue", t, catalogue);
        check(edge.originCalls == 1, "30 requests, one reached the origin");
        edge.get("/catalogue", 61, catalogue);
        check(edge.originCalls == 2, "after s-maxage it is fetched again");

        edge.get("/me", 0, () -> new Response("Asha's account", "private, max-age=60"));
        String ben = edge.get("/me", 1, () -> new Response("Ben's account", "private, max-age=60"));
        check(ben.equals("Ben's account"), "private responses are not shared");

        edge.get("/bill", 0, () -> new Response("Asha's bill", "public, max-age=60"));
        String leaked = edge.get("/bill", 1, () -> new Response("Ben's bill", "public, max-age=60"));
        check(leaked.equals("Asha's bill"), "one wrong header and Ben sees Asha's bill");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
