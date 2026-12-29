import java.util.*;
import java.nio.ByteBuffer;
import java.security.MessageDigest;

/** L157: modulo hashing against a ring with virtual nodes. Run: ./run.sh 157 */
public class L157_ConsistentHashing {

    static long hash(String s) {
        try {
            byte[] d = MessageDigest.getInstance("MD5").digest(s.getBytes());
            return ByteBuffer.wrap(d).getLong();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    static TreeMap<Long, String> ring(int servers, int points) {
        TreeMap<Long, String> ring = new TreeMap<>();
        for (int s = 0; s < servers; s++)
            for (int p = 0; p < points; p++) ring.put(hash("server-" + s + "#" + p), "server-" + s);
        return ring;
    }

    static String owner(TreeMap<Long, String> ring, String key) {
        var e = ring.ceilingEntry(hash(key));
        return (e != null ? e : ring.firstEntry()).getValue();
    }

    static int busiest(TreeMap<Long, String> ring) {
        Map<String, Integer> load = new HashMap<>();
        for (int i = 0; i < 10_000; i++) load.merge(owner(ring, "key" + i), 1, Integer::sum);
        return Collections.max(load.values());
    }

    public static void main(String[] args) {
        int modMoved = 0, ringMoved = 0;
        var before = ring(9, 200);
        var after = ring(10, 200);
        boolean onlyToNew = true;
        for (int i = 0; i < 10_000; i++) {
            String key = "key" + i;
            if (Math.floorMod(hash(key), 9L) != Math.floorMod(hash(key), 10L)) modMoved++;
            if (!owner(before, key).equals(owner(after, key))) {
                ringMoved++;
                onlyToNew &= owner(after, key).equals("server-9");
            }
        }
        System.out.println("moved with modulo: " + modMoved + ", with the ring: " + ringMoved);
        check(modMoved > 8_500, "modulo remaps about nine in ten");
        check(ringMoved < 1_400, "the ring remaps about one in ten");
        check(onlyToNew, "and only onto the new server");
        check(busiest(ring(10, 200)) < busiest(ring(10, 1)), "virtual nodes even out the load");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
