import java.util.*;
import java.io.*;

/** L123: protobuf field numbers on the wire, and N+1 against batched loading. Run: ./run.sh 123 */
public class L123_GRPCAndGraphQL {

    static void varint(ByteArrayOutputStream out, long value) {
        while ((value & ~0x7FL) != 0) {
            out.write((int) ((value & 0x7F) | 0x80));
            value >>>= 7;
        }
        out.write((int) value);
    }

    static byte[] encode(Map<Integer, Long> fields) {
        var out = new ByteArrayOutputStream();
        fields.forEach((number, value) -> {
            varint(out, (long) number << 3); // wire type 0: varint
            varint(out, value);
        });
        return out.toByteArray();
    }

    static long readVarint(ByteArrayInputStream in) {
        long result = 0;
        for (int shift = 0; ; shift += 7) {
            int b = in.read();
            result |= (long) (b & 0x7F) << shift;
            if ((b & 0x80) == 0) return result;
        }
    }

    static Map<Integer, Long> decode(byte[] bytes, Set<Integer> known) {
        var in = new ByteArrayInputStream(bytes);
        Map<Integer, Long> result = new TreeMap<>();
        while (in.available() > 0) {
            int number = (int) (readVarint(in) >>> 3);
            long value = readVarint(in);
            if (known.contains(number)) result.put(number, value);
        }
        return result;
    }

    static int queries = 0;

    static Map<Integer, String> customers(Collection<Integer> ids) {
        queries++;
        Map<Integer, String> found = new HashMap<>();
        ids.forEach(id -> found.put(id, "customer-" + id));
        return found;
    }

    public static void main(String[] args) {
        byte[] one = encode(Map.of(1, 150L));
        check(HexFormat.of().formatHex(one).equals("089601"), "field 1 = 150 is three bytes: 08 96 01");

        byte[] fromNewServer = encode(new TreeMap<>(Map.of(1, 42L, 2, 3L, 9, 999L)));
        check(decode(fromNewServer, Set.of(1, 2)).equals(Map.of(1, 42L, 2, 3L)), "an old reader skips field 9");

        System.out.println("\n-- Resolvers --");
        List<Integer> customerIds = java.util.stream.IntStream.rangeClosed(1, 50).boxed().toList();
        customerIds.forEach(id -> customers(List.of(id)));
        check(queries == 50, "one query per order");
        queries = 0;
        customers(new LinkedHashSet<>(customerIds));
        check(queries == 1, "a loader batches the ids into one query");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
