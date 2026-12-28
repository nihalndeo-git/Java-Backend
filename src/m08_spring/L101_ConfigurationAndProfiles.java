import java.util.*;

/** L101: layered properties, relaxed names and validation at start. Run: ./run.sh 101 */
public class L101_ConfigurationAndProfiles {

    static String envName(String property) {
        return property.toUpperCase().replace('.', '_').replace("-", "");
    }

    static String lookup(String key, Map<String, String> env, Map<String, String> profile, Map<String, String> base) {
        if (env.containsKey(envName(key))) {
            return env.get(envName(key));
        }
        return profile.getOrDefault(key, base.get(key));
    }

    record Payment(String url, java.time.Duration timeout, int retries) {
        Payment {
            if (url == null || url.isBlank()) {
                throw new IllegalArgumentException("app.payment.url is required");
            }
            if (retries < 0) {
                throw new IllegalArgumentException("retries cannot be negative");
            }
        }
    }

    public static void main(String[] args) {
        Map<String, String> base = Map.of("app.payment.url", "http://localhost", "app.payment.timeout", "PT5S");
        Map<String, String> prod = Map.of("app.payment.url", "https://pay.example.com");
        check(lookup("app.payment.url", Map.of(), Map.of(), base).equals("http://localhost"), "default");
        check(lookup("app.payment.url", Map.of(), prod, base).startsWith("https://pay"), "profile overrides");
        check(lookup("app.payment.url", Map.of("APP_PAYMENT_URL", "http://stub"), prod, base).equals("http://stub"),
                "environment variable overrides both");
        check(lookup("app.payment.timeout", Map.of(), prod, base).equals("PT5S"), "unset in the profile: base value");

        boolean refused = false;
        try {
            new Payment("", java.time.Duration.ofSeconds(5), 3);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check(refused, "bad configuration stops the start, not the first payment");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
