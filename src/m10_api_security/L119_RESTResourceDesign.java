import java.util.*;

/** L119: offset against cursor pagination, idempotent methods and ETags. Run: ./run.sh 119 */
public class L119_RESTResourceDesign {

    static final List<Integer> FEED = new ArrayList<>(List.of(6, 5, 4, 3, 2, 1)); // newest first

    static List<Integer> byOffset(int offset, int limit) {
        return List.copyOf(FEED.subList(offset, Math.min(offset + limit, FEED.size())));
    }

    static List<Integer> after(int cursor, int limit) {
        return FEED.stream().filter(id -> id < cursor).limit(limit).toList();
    }

    record Doc(String body, int version) {
        String etag() {
            return "v" + version;
        }
    }

    static Doc doc = new Doc("draft", 1);

    static int put(String body, String ifMatch) {
        if (!doc.etag().equals(ifMatch)) return 412;
        doc = new Doc(body, doc.version() + 1);
        return 200;
    }

    public static void main(String[] args) {
        System.out.println("-- Pagination while new items arrive --");
        List<Integer> first = byOffset(0, 2);
        FEED.add(0, 7); // someone posts between the two requests
        List<Integer> offsetPage = byOffset(2, 2);
        List<Integer> cursorPage = after(first.get(first.size() - 1), 2);
        System.out.println("page 1 " + first + ", offset page 2 " + offsetPage + ", cursor page 2 " + cursorPage);
        check(offsetPage.contains(5), "offset paging showed item 5 twice");
        check(cursorPage.equals(List.of(4, 3)), "cursor paging continued exactly where it stopped");

        System.out.println("\n-- PUT and POST, sent twice --");
        Map<Integer, String> byId = new HashMap<>();
        byId.put(42, "book");
        byId.put(42, "book");
        List<String> created = new ArrayList<>();
        created.add("book");
        created.add("book");
        check(byId.size() == 1, "PUT twice leaves one order");
        check(created.size() == 2, "POST twice made two orders");

        System.out.println("\n-- Two editors, one document --");
        String seenByBoth = doc.etag();
        check(put("Asha's edit", seenByBoth) == 200, "the first writer succeeds");
        check(put("Ben's edit", seenByBoth) == 412, "the second is told the document changed");
        check(doc.body().equals("Asha's edit"), "no update was lost");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
