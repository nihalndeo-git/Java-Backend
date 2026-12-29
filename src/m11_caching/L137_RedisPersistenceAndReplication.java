import java.util.*;

/** L137: what a snapshot and a log recover, and how cluster slots are computed. Run: ./run.sh 137 */
public class L137_RedisPersistenceAndReplication {

    static int crc16(String s) {
        int crc = 0;
        for (byte b : s.getBytes()) {
            crc ^= (b & 0xFF) << 8;
            for (int i = 0; i < 8; i++) {
                crc = (crc & 0x8000) != 0 ? (crc << 1) ^ 0x1021 : crc << 1;
                crc &= 0xFFFF;
            }
        }
        return crc;
    }

    static int slot(String key) {
        int open = key.indexOf('{');
        int close = key.indexOf('}', open + 1);
        if (open >= 0 && close > open + 1) key = key.substring(open + 1, close);
        return crc16(key) % 16384;
    }

    public static void main(String[] args) {
        Map<String, Integer> memory = new HashMap<>(), snapshot = new HashMap<>();
        List<Map.Entry<String, Integer>> log = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            memory.put("k" + i, i);
            log.add(Map.entry("k" + i, i));
            if (i == 3) snapshot.putAll(memory);
        }
        memory.clear(); // crash
        check(snapshot.size() == 3, "the snapshot brings back three of five writes");
        Map<String, Integer> replayed = new HashMap<>();
        log.forEach(e -> replayed.put(e.getKey(), e.getValue()));
        check(replayed.size() == 5, "replaying the log brings back all five");

        check(crc16("123456789") == 0x31C3, "the CRC matches the standard check value");
        check(slot("foo") == 12182, "foo lives in slot 12182, as CLUSTER KEYSLOT reports");
        check(slot("{user42}:cart") == slot("{user42}:profile"), "a hash tag keeps related keys together");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
