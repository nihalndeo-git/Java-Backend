import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.stream.Stream;

/** L018: streaming files, buffering, charsets, atomic replace and path traversal. Run: ./run.sh 18 */
public class L018_FilesIOAndNIO {

    static long writeByteByByte(OutputStream out, int count) throws IOException {
        long start = System.nanoTime();
        try (out) {
            for (int i = 0; i < count; i++) {
                out.write('x');
            }
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    /** Readers see the old file or the new one, never half of each. */
    static void replaceAtomically(Path target, String content) throws IOException {
        Path temp = Files.createTempFile(target.getParent(), "tmp", ".part");
        Files.writeString(temp, content);
        Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }

    /** Resolves a user-supplied name and refuses anything that leaves the base directory. */
    static Path safeResolve(Path base, String userInput) {
        Path resolved = base.resolve(userInput).normalize();
        if (!resolved.startsWith(base)) {
            throw new IllegalArgumentException("path escapes the folder: " + userInput);
        }
        return resolved;
    }

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("l018").toRealPath();
        try {
            System.out.println("-- Reading line by line --");
            Path log = dir.resolve("app.log");
            try (var writer = Files.newBufferedWriter(log)) {
                for (int i = 0; i < 200_000; i++) {
                    writer.write((i % 1_000 == 0 ? "ERROR " : "INFO ") + i + "\n");
                }
            }
            long errors;
            try (Stream<String> lines = Files.lines(log)) { // lazy, and must be closed
                errors = lines.filter(line -> line.startsWith("ERROR")).count();
            }
            check(errors == 200, "scanned without loading the whole file");
            try (BufferedReader reader = Files.newBufferedReader(log)) {
                check(reader.readLine().equals("ERROR 0"), "or read one line at a time");
            }

            System.out.println("\n-- Buffering --");
            long unbuffered = writeByteByByte(Files.newOutputStream(dir.resolve("a")), 200_000);
            long buffered = writeByteByByte(
                    new BufferedOutputStream(Files.newOutputStream(dir.resolve("b"))), 200_000);
            System.out.println("200,000 single bytes: unbuffered " + unbuffered + " ms, buffered " + buffered + " ms");
            check(unbuffered > buffered * 3, "each unbuffered write is a trip to the operating system");

            System.out.println("\n-- Bytes are not text --");
            byte[] utf8 = "café".getBytes(StandardCharsets.UTF_8);
            check(utf8.length == 5, "4 characters, 5 bytes");
            check(!new String(utf8, StandardCharsets.ISO_8859_1).equals("café"), "wrong charset, garbled text");

            System.out.println("\n-- NIO buffers --");
            ByteBuffer buffer = ByteBuffer.allocate(16);
            buffer.putInt(42).putInt(7);
            buffer.flip(); // switch from writing to reading
            check(buffer.getInt() == 42 && buffer.remaining() == 4, "position and limit track progress");

            System.out.println("\n-- Safe replace and safe paths --");
            Path config = dir.resolve("config.txt");
            replaceAtomically(config, "v1");
            replaceAtomically(config, "v2");
            check(Files.readString(config).equals("v2"), "swapped in one step");
            check(safeResolve(dir, "report.pdf").startsWith(dir), "a normal name is fine");
            boolean blocked = false;
            try {
                safeResolve(dir, "../../etc/passwd");
            } catch (IllegalArgumentException e) {
                blocked = true;
            }
            check(blocked, "../ cannot climb out");
        } finally {
            try (Stream<Path> paths = Files.walk(dir)) {
                paths.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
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
