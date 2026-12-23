import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** L001: watch Java load, initialise and speed up code. Run: ./run.sh 1 */
public class L001_HowJavaRunsJavacBytecodeJVMJIT {

    static final List<String> events = new ArrayList<>();

    static class Payment {
        static final String CURRENCY = "INR";                  // compile-time constant
        static final long STARTED = System.currentTimeMillis(); // computed at run time

        static {
            events.add("Payment initialised");
        }
    }

    public static void main(String[] args) throws IOException {
        System.out.println("Java " + Runtime.version() + " on " + System.getProperty("os.name"));
        System.out.println("JVM: " + System.getProperty("java.vm.name"));
        whatIsInAClassFile();
        classesInitialiseOnFirstRealUse();
        watchTheJitWork();
        System.out.println("All checks passed.");
    }

    /** Every .class file starts with the same four bytes and a format version. */
    static void whatIsInAClassFile() throws IOException {
        System.out.println("\n-- Inside String.class --");
        try (InputStream raw = String.class.getResourceAsStream("String.class");
             DataInputStream in = new DataInputStream(raw)) {
            int magic = in.readInt();
            int minor = in.readUnsignedShort();
            int major = in.readUnsignedShort();
            System.out.printf("magic=%08X  version=%d.%d  (Java %d)%n", magic, major, minor, major - 44);
            check(magic == 0xCAFEBABE, "class files start with CAFEBABE");
            check(major - 44 == Runtime.version().feature(), "the JDK's classes match its own version");
        }
    }

    static void classesInitialiseOnFirstRealUse() {
        System.out.println("\n-- When does a class initialise? --");
        check(events.isEmpty(), "declaring Payment does not initialise it");

        String currency = Payment.CURRENCY; // javac copied "INR" into THIS class
        System.out.println("read constant " + currency + " -> events: " + events);
        check(events.isEmpty(), "reading a compile-time constant does not touch Payment");

        long started = Payment.STARTED; // needs the real class
        System.out.println("read STARTED=" + started + " -> events: " + events);
        check(events.equals(List.of("Payment initialised")), "first real use initialises, once");
    }

    /** The same method, timed again and again. Early rounds are interpreted; later ones compiled. */
    static void watchTheJitWork() {
        System.out.println("\n-- Warm-up (times vary by machine) --");
        long expected = sumOfSquares(1_000);
        for (int round = 1; round <= 8; round++) {
            long start = System.nanoTime();
            long result = 0;
            for (int i = 0; i < 2_000; i++) {
                result = sumOfSquares(1_000);
            }
            long micros = (System.nanoTime() - start) / 1_000;
            System.out.println("round " + round + ": " + micros + " us");
            check(result == expected, "compiled code gives the same answer as interpreted code");
        }
    }

    static long sumOfSquares(int n) {
        long total = 0;
        for (int i = 1; i <= n; i++) {
            total += (long) i * i;
        }
        return total;
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
