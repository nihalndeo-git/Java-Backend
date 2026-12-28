import java.util.*;

/** L095: a tiny LSM store with flush and compaction. Run: ./run.sh 95 */
public class L095_BTreesVsLSMTrees {

    static TreeMap<String, String> memtable = new TreeMap<>();
    static final Deque<TreeMap<String, String>> FILES = new ArrayDeque<>(); // newest first
    static int filesRead;

    static void put(String k, String v) {
        memtable.put(k, v);
        if (memtable.size() == 3) {
            FILES.addFirst(memtable);
            memtable = new TreeMap<>();
        }
    }

    static String get(String k) {
        filesRead = 0;
        if (memtable.containsKey(k)) {
            return memtable.get(k);
        }
        for (var file : FILES) {
            filesRead++;
            if (file.containsKey(k)) {
                return file.get(k);
            }
        }
        return null;
    }

    static void compact() {
        TreeMap<String, String> merged = new TreeMap<>();
        FILES.descendingIterator().forEachRemaining(merged::putAll); // oldest first, newer overwrite
        FILES.clear();
        FILES.add(merged);
    }

    public static void main(String[] args) {
        put("old", "1");
        for (int i = 0; i < 12; i++) {
            put("k" + i, "v" + i);
        }
        put("k0", "new");
        check(get("k0").equals("new"), "the newest value wins");
        get("old");
        int before = filesRead;
        check(before >= 4, "an old key means looking through " + before + " files");
        compact();
        check(get("old").equals("1") && filesRead == 1, "after compaction: one file");
        check(get("k0").equals("new"), "compaction kept the newest value");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
