import java.util.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/** L127: the PKCE code exchange: a stolen code is useless without the verifier. Run: ./run.sh 127 */
public class L127_OAuth20AndOpenIDConnect {

    static String challenge(String verifier) throws Exception {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(
                MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)));
    }

    record Grant(String client, String redirect, String challenge) {}

    static final Map<String, Grant> codes = new HashMap<>();
    static final Map<String, String> registered = Map.of("calendar-app", "https://app.example/cb");

    static String authorize(String client, String redirect, String codeChallenge) {
        if (!redirect.equals(registered.get(client))) return null; // exact match only
        String code = UUID.randomUUID().toString();
        codes.put(code, new Grant(client, redirect, codeChallenge));
        return code;
    }

    static String token(String client, String code, String verifier) throws Exception {
        Grant grant = codes.remove(code); // single use, even when the attempt fails
        if (grant == null || !grant.client().equals(client) || !grant.challenge().equals(challenge(verifier))) {
            return null;
        }
        return "access-token-for-" + client;
    }

    public static void main(String[] args) throws Exception {
        check(challenge("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk")
                .equals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM"), "matches the example in RFC 7636");

        String verifier = UUID.randomUUID() + "-" + UUID.randomUUID();
        String redirect = registered.get("calendar-app");

        check(authorize("calendar-app", "https://evil.example/cb", challenge(verifier)) == null,
                "an unregistered redirect URI is refused");

        String stolen = authorize("calendar-app", redirect, challenge(verifier));
        check(token("calendar-app", stolen, "guess") == null, "a stolen code without the verifier is useless");

        String code = authorize("calendar-app", redirect, challenge(verifier));
        check(token("calendar-app", code, verifier) != null, "the real client gets a token");
        check(token("calendar-app", code, verifier) == null, "the code works only once");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
