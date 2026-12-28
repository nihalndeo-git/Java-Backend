import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** L067: a server session and a signed token side by side. For learning; use a library in real code. */
public class L067_CookiesSessionsAndTokens {

    static final byte[] KEY = "a-demo-key-never-hard-code-one!!".getBytes(StandardCharsets.UTF_8);
    static final Base64.Encoder B64 = Base64.getUrlEncoder().withoutPadding();

    static String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(KEY, "HmacSHA256"));
            return B64.encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    /** payload is "user|expiresAt" */
    static String issue(String user, long expiresAt) {
        String payload = B64.encodeToString((user + "|" + expiresAt).getBytes(StandardCharsets.UTF_8));
        return payload + "." + sign(payload);
    }

    /** Returns the user, or null. */
    static String verify(String token, long now) {
        String[] parts = token.split("\\.");
        if (parts.length != 2
                || !MessageDigest.isEqual(sign(parts[0]).getBytes(), parts[1].getBytes())) {
            return null;
        }
        String[] claims = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8).split("\\|");
        return now < Long.parseLong(claims[1]) ? claims[0] : null;
    }

    public static void main(String[] args) {
        System.out.println("-- server session --");
        Map<String, String> sessions = new HashMap<>();
        byte[] random = new byte[32];
        new SecureRandom().nextBytes(random);
        String sid = HexFormat.of().formatHex(random);
        sessions.put(sid, "asha");
        System.out.println("Set-Cookie: sid=" + sid.substring(0, 12) + "...; HttpOnly; Secure; SameSite=Lax");
        check("asha".equals(sessions.get(sid)), "the id means nothing by itself; the server looks it up");
        sessions.remove(sid);
        check(sessions.get(sid) == null, "log out is immediate");

        System.out.println("\n-- signed token --");
        String token = issue("asha", 1_000);
        check("asha".equals(verify(token, 500)), "verified without any lookup");
        String readable = new String(Base64.getUrlDecoder().decode(token.split("\\.")[0]), StandardCharsets.UTF_8);
        check(readable.equals("asha|1000"), "anyone can read the payload: signed, not secret");

        String forged = B64.encodeToString("admin|1000".getBytes(StandardCharsets.UTF_8))
                + "." + token.split("\\.")[1];
        check(verify(forged, 500) == null, "a changed payload fails the signature");
        check(verify(token.split("\\.")[0], 500) == null, "an unsigned token is rejected");
        check(verify(token, 1_000) == null, "expired");
        check("asha".equals(verify(token, 999)), "but until then nobody can take it back");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
