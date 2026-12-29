import java.util.*;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.AEADBadTagException;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.GCMParameterSpec;

/** L131: AES-GCM, what a repeated nonce leaks, and envelope encryption. Run: ./run.sh 131 */
public class L131_SecretsAndEncryption {

    static final SecureRandom RANDOM = new SecureRandom();

    static byte[] random(int n) {
        byte[] b = new byte[n];
        RANDOM.nextBytes(b);
        return b;
    }

    static byte[] gcm(int mode, byte[] key, byte[] nonce, byte[] data) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, nonce));
        return cipher.doFinal(data);
    }

    static byte[] xor(byte[] a, byte[] b, int n) {
        byte[] out = new byte[n];
        for (int i = 0; i < n; i++) out[i] = (byte) (a[i] ^ b[i]);
        return out;
    }

    public static void main(String[] args) throws Exception {
        byte[] dataKey = random(32), nonce = random(12);
        byte[] plain = "salary=90000".getBytes();
        byte[] sealed = gcm(Cipher.ENCRYPT_MODE, dataKey, nonce, plain);
        check(Arrays.equals(gcm(Cipher.DECRYPT_MODE, dataKey, nonce, sealed), plain), "the key opens it");

        byte[] tampered = sealed.clone();
        tampered[0] ^= 1;
        boolean rejected = false;
        try {
            gcm(Cipher.DECRYPT_MODE, dataKey, nonce, tampered);
        } catch (AEADBadTagException e) {
            rejected = true;
        }
        check(rejected, "one flipped bit is detected");

        byte[] other = "salary=12000".getBytes();
        byte[] reused = gcm(Cipher.ENCRYPT_MODE, dataKey, nonce, other);
        check(Arrays.equals(xor(sealed, reused, plain.length), xor(plain, other, plain.length)),
                "a repeated nonce leaks how the two messages differ");

        System.out.println("\n-- Envelope encryption --");
        byte[] master1 = random(32), master2 = random(32), n1 = random(12), n2 = random(12);
        byte[] wrapped = gcm(Cipher.ENCRYPT_MODE, master1, n1, dataKey);
        byte[] rewrapped = gcm(Cipher.ENCRYPT_MODE, master2, n2, gcm(Cipher.DECRYPT_MODE, master1, n1, wrapped));
        byte[] recovered = gcm(Cipher.DECRYPT_MODE, master2, n2, rewrapped);
        check(Arrays.equals(gcm(Cipher.DECRYPT_MODE, recovered, nonce, sealed), plain),
                "the master key rotated and the data was never re-encrypted");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
