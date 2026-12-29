import java.util.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** L126: signing and verifying a token, and why sessions revoke instantly. Run: ./run.sh 126 */
public class L126_AuthenticationWithSessionsAndJWT {

    static final Base64.Encoder B64 = Base64.getUrlEncoder().withoutPadding();
    static final byte[] KEY = "a-demo-key-that-is-32-bytes-long".getBytes(StandardCharsets.UTF_8);

    static String text(String base64) {
        return new String(Base64.getUrlDecoder().decode(base64), StandardCharsets.UTF_8);
    }

    static String encode(String json) {
        return B64.encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    static String hmac(String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(KEY, "HmacSHA256"));
        return B64.encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }

    static String sign(String user, long exp) throws Exception {
        String body = encode("{\"alg\":\"HS256\"}") + "." + encode("{\"sub\":\"" + user + "\",\"exp\":" + exp + "}");
        return body + "." + hmac(body);
    }

    static boolean verify(String token, long now) throws Exception {
        String[] parts = token.split("\\.", -1);
        if (parts.length != 3) return false;
        // the algorithm is fixed here: the header gets no say
        byte[] expected = hmac(parts[0] + "." + parts[1]).getBytes();
        if (!MessageDigest.isEqual(expected, parts[2].getBytes())) return false;
        String payload = text(parts[1]);
        long exp = Long.parseLong(payload.replaceAll(".*\"exp\":(\\d+).*", "$1"));
        return now < exp;
    }

    static boolean naiveVerify(String token) throws Exception {
        String[] parts = token.split("\\.", -1);
        if (text(parts[0]).contains("none")) return true; // trusts the attacker's header
        return hmac(parts[0] + "." + parts[1]).equals(parts[2]);
    }

    public static void main(String[] args) throws Exception {
        String token = sign("asha", 2_000);
        String[] parts = token.split("\\.");
        check(text(parts[1]).contains("asha"), "anyone can read the payload");
        check(verify(token, 1_000), "a genuine token verifies");
        check(!verify(token, 2_000), "an expired one does not");

        String tampered = parts[0] + "." + encode("{\"sub\":\"admin\",\"exp\":2000}") + "." + parts[2];
        check(!verify(tampered, 1_000), "editing the payload breaks the signature");

        String unsigned = encode("{\"alg\":\"none\"}") + "." + encode("{\"sub\":\"admin\",\"exp\":2000}") + ".";
        check(naiveVerify(unsigned), "a verifier that trusts the header accepts a forgery");
        check(!verify(unsigned, 1_000), "a verifier with a fixed algorithm rejects it");

        System.out.println("\n-- Sessions --");
        Map<String, String> sessions = new HashMap<>();
        String sid = UUID.randomUUID().toString();
        sessions.put(sid, "asha");
        sessions.remove(sid);
        check(!sessions.containsKey(sid), "logout takes effect at once");
        check(verify(token, 1_000), "a signed token stays valid until it expires");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
