import java.util.*;

/** L102: a small router with path variables, status codes and response types. Run: ./run.sh 102 */
public class L102_RESTControllers {

    record Response(int status, String location, String body) {}

    record Order(long id, String item, String internalNote) {}

    record OrderResponse(long id, String item) {}

    static final Map<Long, Order> DB = new HashMap<>();

    static Response handle(String method, String path, String body) {
        if (method.equals("POST") && path.equals("/orders")) {
            if (body == null || body.isBlank()) {
                return new Response(400, null, "item is required");
            }
            long id = DB.size() + 1;
            DB.put(id, new Order(id, body, "margin 40%"));
            return new Response(201, "/orders/" + id, toJson(DB.get(id)));
        }
        if (method.equals("GET") && path.startsWith("/orders/")) {
            try {
                Order o = DB.get(Long.parseLong(path.substring("/orders/".length())));
                return o == null ? new Response(404, null, "no such order") : new Response(200, null, toJson(o));
            } catch (NumberFormatException e) {
                return new Response(400, null, "id must be a number");
            }
        }
        return new Response(404, null, "no route");
    }

    static String toJson(Order o) {
        OrderResponse r = new OrderResponse(o.id(), o.item());
        return "{\"id\":" + r.id() + ",\"item\":\"" + r.item() + "\"}";
    }

    public static void main(String[] args) {
        Response created = handle("POST", "/orders", "pen");
        check(created.status() == 201 && created.location().equals("/orders/1"), "201 with Location");
        check(handle("GET", "/orders/1", null).status() == 200, "read it back");
        check(!handle("GET", "/orders/1", null).body().contains("margin"), "internal fields stay inside");
        check(handle("GET", "/orders/9", null).status() == 404, "unknown id");
        check(handle("GET", "/orders/abc", null).status() == 400, "not a number is the client's mistake");
        check(handle("POST", "/orders", " ").status() == 400, "invalid body");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
