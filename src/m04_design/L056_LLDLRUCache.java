import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.BiConsumer;
import java.util.function.LongSupplier;

/** L056: a cache that throws out what was not used for the longest time. Run: ./run.sh 56 */
public class L056_LLDLRUCache {

    interface Cache<K, V> {
        V get(K key); // null if absent

        void put(K key, V value);

        int size();
    }

    // ---------- NAIVE: a list keeps the order, every touch searches it ----------
    static final class ListLru<K, V> implements Cache<K, V> {
        private final int capacity;
        private final Map<K, V> map = new HashMap<>();
        private final LinkedList<K> order = new LinkedList<>(); // last = newest

        ListLru(int capacity) {
            this.capacity = capacity;
        }

        public V get(K key) {
            if (map.containsKey(key)) {
                order.remove(key); // O(n): walks through the list
                order.addLast(key);
            }
            return map.get(key);
        }

        public void put(K key, V value) {
            if (map.put(key, value) != null) {
                order.remove(key);
            }
            order.addLast(key);
            if (map.size() > capacity) {
                map.remove(order.removeFirst());
            }
        }

        public int size() {
            return map.size();
        }
    }

    // ---------- THE INTERVIEW ANSWER: hash map + doubly linked list ----------
    static final class Lru<K, V> implements Cache<K, V> {
        private static final class Node<K, V> {
            final K key; // needed to delete from the map when this node is evicted
            V value;
            Node<K, V> prev;
            Node<K, V> next;

            Node(K key, V value) {
                this.key = key;
                this.value = value;
            }
        }

        private final int capacity;
        private final Map<K, Node<K, V>> map = new HashMap<>();
        private final Node<K, V> oldest = new Node<>(null, null); // sentinels: no null checks anywhere
        private final Node<K, V> newest = new Node<>(null, null);
        private final BiConsumer<K, V> onEvict;

        Lru(int capacity, BiConsumer<K, V> onEvict) {
            if (capacity < 1) {
                throw new IllegalArgumentException("capacity " + capacity);
            }
            this.capacity = capacity;
            this.onEvict = onEvict;
            oldest.next = newest;
            newest.prev = oldest;
        }

        public V get(K key) {
            Node<K, V> n = map.get(key);
            if (n == null) {
                return null;
            }
            unlink(n);
            linkAsNewest(n);
            return n.value;
        }

        public void put(K key, V value) {
            Node<K, V> n = map.get(key);
            if (n != null) {
                n.value = value;
                unlink(n);
                linkAsNewest(n);
                return;
            }
            if (map.size() == capacity) {
                Node<K, V> victim = oldest.next;
                unlink(victim);
                map.remove(victim.key);
                onEvict.accept(victim.key, victim.value);
            }
            n = new Node<>(key, value);
            map.put(key, n);
            linkAsNewest(n);
        }

        V remove(K key) {
            Node<K, V> n = map.remove(key);
            if (n == null) {
                return null;
            }
            unlink(n);
            return n.value;
        }

        public int size() {
            return map.size();
        }

        private void unlink(Node<K, V> n) {
            n.prev.next = n.next;
            n.next.prev = n.prev;
        }

        private void linkAsNewest(Node<K, V> n) {
            n.prev = newest.prev;
            n.next = newest;
            newest.prev.next = n;
            newest.prev = n;
        }

        List<K> keysOldestFirst() {
            var out = new ArrayList<K>();
            for (Node<K, V> n = oldest.next; n != newest; n = n.next) {
                out.add(n.key);
            }
            return out;
        }
    }

    // ---------- THE JDK ANSWER ----------
    static final class JdkLru<K, V> extends LinkedHashMap<K, V> {
        private final int capacity;

        JdkLru(int capacity) {
            super(16, 0.75f, true); // true = order by access
            this.capacity = capacity;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > capacity;
        }
    }

    // ---------- FOLLOW-UPS: thread safety and expiry, as wrappers (lesson 51) ----------
    static final class Locked<K, V> implements Cache<K, V> {
        private final Cache<K, V> inner;
        private final ReentrantLock lock = new ReentrantLock(); // not a read lock: get() changes the list!

        Locked(Cache<K, V> inner) {
            this.inner = inner;
        }

        public V get(K key) {
            lock.lock();
            try {
                return inner.get(key);
            } finally {
                lock.unlock();
            }
        }

        public void put(K key, V value) {
            lock.lock();
            try {
                inner.put(key, value);
            } finally {
                lock.unlock();
            }
        }

        public int size() {
            lock.lock();
            try {
                return inner.size();
            } finally {
                lock.unlock();
            }
        }
    }

    static final class Expiring<K, V> {
        private record Timed<V>(V value, long expiresAt) {}

        private final Lru<K, Timed<V>> inner;
        private final long ttl;
        private final LongSupplier clock; // injected: tests need no sleep()

        Expiring(int capacity, long ttl, LongSupplier clock) {
            this.inner = new Lru<>(capacity, (k, v) -> {});
            this.ttl = ttl;
            this.clock = clock;
        }

        V get(K key) {
            Timed<V> t = inner.get(key);
            if (t == null) {
                return null;
            }
            if (t.expiresAt() <= clock.getAsLong()) {
                inner.remove(key);
                return null;
            }
            return t.value();
        }

        void put(K key, V value) {
            inner.put(key, new Timed<>(value, clock.getAsLong() + ttl));
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- Dry run, capacity 2 --");
        var evicted = new ArrayList<String>();
        var cache = new Lru<String, Integer>(2, (k, v) -> evicted.add(k));
        cache.put("A", 1);
        cache.put("B", 2);
        check(cache.get("A") == 1 && cache.keysOldestFirst().equals(List.of("B", "A")), "reading A makes B the oldest");
        cache.put("C", 3);
        check(cache.get("B") == null && evicted.equals(List.of("B")), "C pushes out B, not A");
        cache.put("A", 10);
        cache.put("D", 4);
        check(cache.keysOldestFirst().equals(List.of("A", "D")), "overwriting counts as use too: C had to go");

        System.out.println("\n-- 20000 random operations: three implementations, one behaviour --");
        var random = new Random(56);
        for (int capacity : new int[] {1, 2, 7}) {
            var naive = new ListLru<Integer, Integer>(capacity);
            var ours = new Lru<Integer, Integer>(capacity, (k, v) -> {});
            var jdk = new JdkLru<Integer, Integer>(capacity);
            boolean same = true;
            for (int i = 0; i < 20_000; i++) {
                int key = random.nextInt(12);
                if (random.nextBoolean()) {
                    naive.put(key, i);
                    ours.put(key, i);
                    jdk.put(key, i);
                } else {
                    Integer expected = jdk.get(key);
                    same &= java.util.Objects.equals(expected, ours.get(key)) && java.util.Objects.equals(expected, naive.get(key));
                }
                same &= ours.keysOldestFirst().equals(new ArrayList<>(jdk.keySet()));
            }
            check(same, "capacity " + capacity + ": same values and same order at every step");
        }

        System.out.println("\n-- Eight threads --");
        var shared = new Locked<>(new Lru<Integer, Integer>(100, (k, v) -> {}));
        var wrong = new java.util.concurrent.atomic.AtomicInteger();
        try (var pool = Executors.newFixedThreadPool(8)) {
            for (int t = 0; t < 8; t++) {
                int seed = t;
                pool.submit(() -> {
                    var r = new Random(seed);
                    for (int i = 0; i < 50_000; i++) {
                        int key = r.nextInt(300);
                        shared.put(key, key * 7);
                        Integer v = shared.get(r.nextInt(300));
                        if (v != null && v % 7 != 0) {
                            wrong.incrementAndGet();
                        }
                    }
                });
            }
            pool.shutdown();
            check(pool.awaitTermination(60, TimeUnit.SECONDS), "all threads finished");
        }
        check(shared.size() == 100 && wrong.get() == 0, "never over capacity, no wrong value");

        System.out.println("\n-- Expiry with a clock we control --");
        var now = new long[1];
        var ttl = new Expiring<String, String>(10, 1_000, () -> now[0]);
        ttl.put("token", "abc");
        now[0] = 999;
        check("abc".equals(ttl.get("token")), "still valid at 999 ms");
        now[0] = 1_000;
        check(ttl.get("token") == null, "gone at 1000 ms, without a single sleep()");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
