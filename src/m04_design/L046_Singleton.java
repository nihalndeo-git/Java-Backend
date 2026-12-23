import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.function.Supplier;

/** L046: five singletons, and how threads, reflection and serialisation break them. Run: ./run.sh 46 */
public class L046_Singleton {

    static void pause() {
        try {
            Thread.sleep(5); // a slow constructor makes the race easy to see
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static final class Naive {
        private static Naive instance;

        private Naive() {
            pause();
        }

        static Naive get() {
            if (instance == null) {
                instance = new Naive();
            }
            return instance;
        }
    }

    static final class DoubleChecked {
        private static volatile DoubleChecked instance; // volatile is essential

        private DoubleChecked() {
            pause();
        }

        static DoubleChecked get() {
            DoubleChecked local = instance;
            if (local == null) {
                synchronized (DoubleChecked.class) {
                    local = instance;
                    if (local == null) {
                        instance = local = new DoubleChecked();
                    }
                }
            }
            return local;
        }
    }

    static final class Holder implements Serializable {
        static boolean created;

        private Holder() {
            created = true;
            pause();
        }

        private static final class Lazy {
            static final Holder INSTANCE = new Holder();
        }

        static Holder get() {
            return Lazy.INSTANCE; // the JVM loads Lazy on first use, under its own lock
        }
    }

    enum Registry {
        INSTANCE;

        int counter;
    }

    static int distinctFrom16Threads(Supplier<?> source) throws InterruptedException {
        Set<Object> seen = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
        CountDownLatch go = new CountDownLatch(1);
        Thread[] threads = new Thread[16];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                try {
                    go.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                seen.add(source.get());
            });
            threads[i].start();
        }
        go.countDown();
        for (Thread t : threads) {
            t.join();
        }
        return seen.size();
    }

    static Object copyBySerialisation(Object original) throws Exception {
        var bytes = new ByteArrayOutputStream();
        try (var out = new ObjectOutputStream(bytes)) {
            out.writeObject(original);
        }
        try (var in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return in.readObject();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- Sixteen threads ask at once --");
        int naive = distinctFrom16Threads(Naive::get);
        System.out.println("naive version created " + naive + " objects");
        check(naive > 1, "check-then-act: several 'single' objects");
        check(distinctFrom16Threads(DoubleChecked::get) == 1, "double-checked locking with volatile: one");
        check(!Holder.created, "holder: nothing is created before the first use");
        check(distinctFrom16Threads(Holder::get) == 1, "holder: one, with no lock in our code");
        check(distinctFrom16Threads(() -> Registry.INSTANCE) == 1, "enum: one");

        System.out.println("\n-- Two attacks --");
        Constructor<Holder> constructor = Holder.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        check(constructor.newInstance() != Holder.get(), "reflection ignores 'private'");
        check(copyBySerialisation(Holder.get()) != Holder.get(), "deserialising builds a second object");

        check(copyBySerialisation(Registry.INSTANCE) == Registry.INSTANCE, "an enum survives serialisation");
        boolean refused = false;
        try {
            var c = Registry.class.getDeclaredConstructor(String.class, int.class);
            c.setAccessible(true);
            c.newInstance("SECOND", 1);
        } catch (IllegalArgumentException | InvocationTargetException e) {
            refused = true;
        }
        check(refused, "and the JVM refuses to create enum objects by reflection");

        System.out.println("\n-- The deeper problem: hidden shared state --");
        Registry.INSTANCE.counter++;   // test one
        check(Registry.INSTANCE.counter != 0, "test two starts with test one's leftovers");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
