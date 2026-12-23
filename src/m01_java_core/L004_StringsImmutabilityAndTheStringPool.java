import java.util.Arrays;

/** L004: the string pool, immutability, and the cost of += in a loop. Run: ./run.sh 4 */
public class L004_StringsImmutabilityAndTheStringPool {

    public static void main(String[] args) {
        immutability();
        thePool();
        buildingStrings();
        charactersAreNotWhatYouThink();
        System.out.println("All checks passed.");
    }

    static void immutability() {
        System.out.println("-- A String never changes --");
        String name = "payment";
        String upper = name.toUpperCase();
        check(name.equals("payment") && upper.equals("PAYMENT"), "toUpperCase made a new String");

        String trimmed = "  id  ";
        trimmed.strip(); // result thrown away: a common bug
        check(trimmed.equals("  id  "), "ignoring the result changes nothing");
    }

    static void thePool() {
        System.out.println("\n-- The pool --");
        String literal1 = "payment";
        String literal2 = "payment";
        String created = new String("payment");
        check(literal1 == literal2, "equal literals are one object");
        check(literal1 != created, "new always makes another object");
        check(literal1 == created.intern(), "intern() returns the pooled one");
        check(literal1.equals(created), "equals compares the characters");

        String folded = "pay" + "ment";
        check(folded == literal1, "constants are joined by javac, so this is the literal");

        String part = "pay";
        String atRuntime = part + "ment";
        check(atRuntime != literal1, "joined at run time: a new object");

        final String constantPart = "pay";
        check(constantPart + "ment" == literal1, "a final constant is folded again");
    }

    static void buildingStrings() {
        System.out.println("\n-- Building a string in a loop --");
        int n = 20_000;

        long start = System.nanoTime();
        String slow = "";
        for (int i = 0; i < n; i++) {
            slow += 'x'; // copies everything built so far, every time
        }
        long plusMicros = (System.nanoTime() - start) / 1_000;

        start = System.nanoTime();
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < n; i++) {
            builder.append('x');
        }
        String fast = builder.toString();
        long builderMicros = (System.nanoTime() - start) / 1_000;

        System.out.println("+= took " + plusMicros + " us, StringBuilder took " + builderMicros + " us");
        System.out.printf("characters copied by +=: about %,d%n", (long) n * (n + 1) / 2);
        check(slow.equals(fast), "same result");
        check(plusMicros > builderMicros * 3, "+= in a loop is far slower");

        check(String.join(",", Arrays.asList("a", "b", "c")).equals("a,b,c"), "join handles separators");
    }

    static void charactersAreNotWhatYouThink() {
        System.out.println("\n-- length() counts UTF-16 units --");
        String rocket = "go\uD83D\uDE80"; // "go" followed by one rocket emoji
        System.out.println("length=" + rocket.length()
                + " codePoints=" + rocket.codePointCount(0, rocket.length())
                + " utf8Bytes=" + rocket.getBytes(java.nio.charset.StandardCharsets.UTF_8).length);
        check(rocket.length() == 4, "the emoji takes two chars");
        check(rocket.codePointCount(0, rocket.length()) == 3, "but it is one code point");
        check(!Character.isLetter(rocket.charAt(2)), "charAt can give you half a character");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
