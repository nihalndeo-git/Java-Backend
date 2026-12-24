import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.crypto.KeyAgreement;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManagerFactory;

/** L064: first the idea with bare keys, then a real TLS connection. Run: ./run.sh 64 */
public class L064_TLSAndHTTPS {

    // ---------- 1. The idea ----------
    static KeyPair newKeys(String algorithm) throws GeneralSecurityException {
        return KeyPairGenerator.getInstance(algorithm).generateKeyPair();
    }

    /** Diffie-Hellman: my private key + your public key = a secret that both can compute. */
    static byte[] sharedSecret(KeyPair mine, PublicKey theirs) throws GeneralSecurityException {
        var agreement = KeyAgreement.getInstance("X25519");
        agreement.init(mine.getPrivate());
        agreement.doPhase(theirs, true);
        return MessageDigest.getInstance("SHA-256").digest(agreement.generateSecret());
    }

    static byte[] sign(KeyPair keys, byte[] data) throws GeneralSecurityException {
        var s = Signature.getInstance("Ed25519");
        s.initSign(keys.getPrivate());
        s.update(data);
        return s.sign();
    }

    static boolean verify(PublicKey key, byte[] data, byte[] signature) throws GeneralSecurityException {
        var s = Signature.getInstance("Ed25519");
        s.initVerify(key);
        s.update(data);
        return s.verify(signature);
    }

    // ---------- 2. The real thing ----------
    static final char[] PASSWORD = "changeit".toCharArray();

    static KeyStore selfSigned(Path dir, String host) throws Exception {
        Path file = dir.resolve(host + ".p12");
        Process p = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "keytool").toString(),
                "-genkeypair", "-alias", "server", "-keyalg", "EC", "-groupname", "secp256r1", "-validity", "2",
                "-dname", "CN=" + host, "-ext", "san=dns:" + host, "-storetype", "PKCS12",
                "-keystore", file.toString(), "-storepass", new String(PASSWORD))
                .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
        if (!p.waitFor(60, TimeUnit.SECONDS) || p.exitValue() != 0) {
            throw new IllegalStateException("keytool failed");
        }
        return KeyStore.getInstance(file.toFile(), PASSWORD);
    }

    static SSLContext serverContext(KeyStore keys) throws GeneralSecurityException {
        var kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(keys, PASSWORD);
        var context = SSLContext.getInstance("TLS");
        context.init(kmf.getKeyManagers(), null, null);
        return context;
    }

    static SSLContext clientTrusting(X509Certificate certificate) throws Exception {
        var trust = KeyStore.getInstance(KeyStore.getDefaultType());
        trust.load(null, null);
        trust.setCertificateEntry("ca", certificate);
        var tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(trust);
        var context = SSLContext.getInstance("TLS");
        context.init(null, tmf.getTrustManagers(), null);
        return context;
    }

    /** @return "protocol cipher answer", or the reason for the refusal. */
    static String connect(SSLContext client, int port, String expectedHost) throws IOException {
        try (var plain = new Socket(InetAddress.getLoopbackAddress(), port);
             var s = (SSLSocket) client.getSocketFactory().createSocket(plain, expectedHost, port, true)) {
            s.setSoTimeout(10_000);
            // the bare socket checks only the chain; the NAME check has to be switched on (HTTP clients do it for you)
            var parameters = s.getSSLParameters();
            parameters.setEndpointIdentificationAlgorithm("HTTPS");
            s.setSSLParameters(parameters);
            s.startHandshake();
            s.getOutputStream().write('?');
            int answer = s.getInputStream().read();
            return s.getSession().getProtocol() + " " + s.getSession().getCipherSuite() + " " + (char) answer;
        } catch (SSLException e) {
            return "refused: " + e.getMessage();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- Agreeing on a secret in public --");
        KeyPair browser = newKeys("X25519");
        KeyPair server = newKeys("X25519");
        byte[] a = sharedSecret(browser, server.getPublic());
        byte[] b = sharedSecret(server, browser.getPublic());
        check(Arrays.equals(a, b), "both compute the same key, and it was never sent");

        System.out.println("\n-- The man in the middle --");
        KeyPair attacker = newKeys("X25519");
        byte[] withAttacker = sharedSecret(browser, attacker.getPublic());
        check(Arrays.equals(withAttacker, sharedSecret(attacker, browser.getPublic())),
                "without proof of identity the browser agrees on a key with the attacker");
        KeyPair certificateKey = newKeys("Ed25519"); // its public half is in the certificate
        byte[] proof = sign(certificateKey, server.getPublic().getEncoded());
        check(verify(certificateKey.getPublic(), server.getPublic().getEncoded(), proof), "the real server signs its part");
        check(!verify(certificateKey.getPublic(), attacker.getPublic().getEncoded(), proof), "the attacker's key does not fit the signature");

        System.out.println("\n-- Fresh keys for every connection --");
        byte[] next = sharedSecret(newKeys("X25519"), newKeys("X25519").getPublic());
        check(!Arrays.equals(a, next), "stealing the certificate key later does not open recorded traffic (forward secrecy)");

        System.out.println("\n-- A real TLS connection --");
        Path dir = Files.createTempDirectory("tls");
        KeyStore shop = selfSigned(dir, "shop.test");
        var certificate = (X509Certificate) shop.getCertificate("server");
        try (var listener = (SSLServerSocket) serverContext(shop).getServerSocketFactory()
                .createServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            Thread.ofVirtual().start(() -> {
                while (!listener.isClosed()) {
                    try (var s = listener.accept()) {
                        if (s.getInputStream().read() == '?') {
                            s.getOutputStream().write('!');
                        }
                    } catch (IOException e) {
                        // a client refused us, or the server was closed
                    }
                }
            });
            int port = listener.getLocalPort();
            String ok = connect(clientTrusting(certificate), port, "shop.test");
            System.out.println("  " + ok);
            check(ok.startsWith("TLSv1.3") && ok.endsWith("!"), "TLS 1.3, encrypted question and answer");
            String wrongName = connect(clientTrusting(certificate), port, "bank.test");
            System.out.println("  " + wrongName);
            check(wrongName.startsWith("refused") && wrongName.contains("bank.test"), "trusted certificate, wrong name: refused");
            String unknown = connect(SSLContext.getDefault(), port, "shop.test");
            System.out.println("  " + unknown);
            check(unknown.startsWith("refused") && unknown.contains("PKIX path building failed"), "signed by nobody we trust: refused");
        }
        long days = TimeUnit.MILLISECONDS.toDays(certificate.getNotAfter().getTime() - certificate.getNotBefore().getTime());
        check(days == 2, "and it expires after " + days + " days: renew automatically");
        for (Path p : List.of(dir.resolve("shop.test.p12"), dir)) {
            Files.delete(p);
        }
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
