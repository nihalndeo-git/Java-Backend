import java.util.HashMap;
import java.util.Map;

/** L012: build a hash map, then show what Java's does about collisions. Run: ./run.sh 12 */
public class L012_HashMapInternals {

    static final class MiniMap<K, V> {
        static final class Node<K, V> {
            final int hash;
            final K key;
            V value;
            Node<K, V> next;

            Node(int hash, K key, V value, Node<K, V> next) {
                this.hash = hash;
                this.key = key;
                this.value = value;
                this.next = next;
            }
        }

        @SuppressWarnings("unchecked")
        Node<K, V>[] table = (Node<K, V>[]) new Node[16];
        int size;
        int resizes;

        static int spread(Object key) {
            int h = key.hashCode();
            return h ^ (h >>> 16); // let the high bits affect the bucket
        }

        void put(K key, V value) {
            int hash = spread(key);
            int index = hash & (table.length - 1);
            for (Node<K, V> n = table[index]; n != null; n = n.next) {
                if (n.hash == hash && n.key.equals(key)) {
                    n.value = value;
                    return;
                }
            }
            table[index] = new Node<>(hash, key, value, table[index]);
            if (++size > table.length * 3 / 4) {
                resize();
            }
        }

        V get(K key) {
            int hash = spread(key);
            for (Node<K, V> n = table[hash & (table.length - 1)]; n != null; n = n.next) {
                if (n.hash == hash && n.key.equals(key)) {
                    return n.value;
                }
            }
            return null;
        }

        @SuppressWarnings("unchecked")
        private void resize() {
            Node<K, V>[] old = table;
            table = (Node<K, V>[]) new Node[old.length * 2];
            resizes++;
            for (Node<K, V> head : old) {
                for (Node<K, V> n = head; n != null; ) {
                    Node<K, V> next = n.next;
                    int index = n.hash & (table.length - 1);
                    n.next = table[index];
                    table[index] = n;
                    n = next;
                }
            }
        }
    }

    static long equalsCalls;
    static long compareCalls;

    /** Every key collides. */
    static class Colliding {
        final int id;

        Colliding(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 7;
        }

        @Override
        public boolean equals(Object o) {
            equalsCalls++;
            return o instanceof Colliding c && c.id == id;
        }
    }

    /** Every key collides too, but the keys can be ordered. */
    static final class Sortable extends Colliding implements Comparable<Sortable> {
        Sortable(int id) {
            super(id);
        }

        @Override
        public int compareTo(Sortable other) {
            compareCalls++;
            return Integer.compare(id, other.id);
        }
    }

    public static void main(String[] args) {
        System.out.println("-- A hash map in 60 lines --");
        MiniMap<String, Integer> mini = new MiniMap<>();
        for (int i = 0; i < 1_000; i++) {
            mini.put("key" + i, i);
        }
        mini.put("key5", 500);
        System.out.println("size " + mini.size + ", buckets " + mini.table.length + ", resizes " + mini.resizes);
        check(mini.get("key999") == 999 && mini.get("key5") == 500, "lookup and replace work");
        check(mini.size == 1_000, "replacing does not add");
        check(mini.table.length == 2_048 && mini.resizes == 7, "doubled 16 -> 2048 to stay under 0.75 full");

        System.out.println("\n-- Index arithmetic --");
        int h = 0x12340005;
        check((h & 15) == Math.floorMod(h, 16), "for a power of two, & (n-1) is the remainder");
        check((0x10000 & 15) == 0 && (0x20000 & 15) == 0, "high bits alone would all land in bucket 0");
        check(((0x10000 ^ (0x10000 >>> 16)) & 15) == 1, "spreading separates them");

        System.out.println("\n-- 5,000 colliding keys, 5,000 lookups --");
        int n = 5_000;
        Map<Colliding, Integer> plain = new HashMap<>();
        Map<Colliding, Integer> sorted = new HashMap<>();
        for (int i = 0; i < n; i++) {
            plain.put(new Colliding(i), i);
            sorted.put(new Sortable(i), i);
        }
        equalsCalls = 0;
        for (int i = 0; i < n; i++) {
            plain.get(new Colliding(i));
        }
        long plainWork = equalsCalls;
        equalsCalls = 0;
        compareCalls = 0;
        for (int i = 0; i < n; i++) {
            sorted.get(new Sortable(i));
        }
        long sortedWork = equalsCalls + compareCalls;
        System.out.printf("not comparable: %,d comparisons; comparable: %,d%n", plainWork, sortedWork);
        check(sortedWork < n * 40L, "a tree bucket needs only about log2(n) steps per lookup");
        check(plainWork > sortedWork * 10, "without an order the tree has to search both sides");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
