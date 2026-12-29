import java.util.*;
import java.security.*;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** L125: why a fast unsalted hash is cracked at once, and salted PBKDF2 is not. Run: ./run.sh 125 */
public class L125_PasswordStorage {

    static String sha256(String password) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(password.getBytes(StandardCharsets.UTF_8)));
    }

    static byte[] pbkdf2(String password, byte[] salt, int iterations) throws Exception {
        var spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
    }

    static byte[] salt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- Unsalted fast hash --");
        Map<String, String> leaked = Map.of("asha", sha256("sunshine"), "ben", sha256("sunshine"));
        check(leaked.get("asha").equals(leaked.get("ben")), "equal passwords are visible as equal hashes");
        String cracked = null;
        for (String guess : List.of("123456", "password", "sunshine", "qwerty")) {
            if (sha256(guess).equals(leaked.get("asha"))) cracked = guess;
        }
        check("sunshine".equals(cracked), "a short word list recovers it");

        System.out.println("\n-- Salted and slow --");
        byte[] saltA = salt(), saltB = salt();
        long start = System.nanoTime();
        byte[] asha = pbkdf2("sunshine", saltA, 600_000);
        System.out.println("one hash took " + (System.nanoTime() - start) / 1_000_000 + " ms");
        byte[] ben = pbkdf2("sunshine", saltB, 600_000);
        check(!Arrays.equals(asha, ben), "the same password now looks different per user");
        check(MessageDigest.isEqual(asha, pbkdf2("sunshine", saltA, 600_000)), "the right password verifies");
        check(!MessageDigest.isEqual(asha, pbkdf2("Sunshine", saltA, 600_000)), "a wrong one does not");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
