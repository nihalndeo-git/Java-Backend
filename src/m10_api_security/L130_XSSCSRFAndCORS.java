import java.util.*;

/** L130: output encoding, CSRF tokens and a strict CORS allow-list. Run: ./run.sh 130 */
public class L130_XSSCSRFAndCORS {

    static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    static boolean transfer(String cookie, String formToken, Map<String, String> csrfBySession) {
        String expected = csrfBySession.get(cookie);
        return expected != null && expected.equals(formToken);
    }

    static final Set<String> ALLOWED = Set.of("https://app.example.com");

    static Map<String, String> cors(String origin) {
        if (!ALLOWED.contains(origin)) return Map.of();
        return Map.of("Access-Control-Allow-Origin", origin,
                "Access-Control-Allow-Credentials", "true", "Vary", "Origin");
    }

    public static void main(String[] args) {
        String comment = "<img src=x onerror=alert(1)>";
        String unsafe = "<p>" + comment + "</p>";
        String safe = "<p>" + escape(comment) + "</p>";
        check(unsafe.contains("<img"), "raw input becomes a live element");
        check(!safe.contains("<img"), "encoded input is only text");

        Map<String, String> tokens = Map.of("sid-asha", "t-9f2c");
        check(transfer("sid-asha", "t-9f2c", tokens), "our own form carries the token");
        check(!transfer("sid-asha", null, tokens), "a forged cross-site post has the cookie but no token");

        check(!cors("https://app.example.com").isEmpty(), "our front end is allowed");
        check(cors("https://evilexample.com").isEmpty(), "a look-alike domain is not");
        check("https://evilexample.com".endsWith("example.com"), "which a suffix check would have accepted");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
