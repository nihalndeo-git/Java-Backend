import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** L005: the four ideas of OOP, including where inheritance goes wrong. Run: ./run.sh 5 */
public class L005_OOPEncapsulationInheritancePolymorphismAbstraction {

    // --- Encapsulation: the object guards its own rules ----------------------------------

    static final class Wallet {
        private long paise; // money as a whole number of the smallest unit

        void deposit(long amount) {
            require(amount > 0, "deposit must be positive");
            paise = Math.addExact(paise, amount);
        }

        void withdraw(long amount) {
            require(amount > 0 && amount <= paise, "insufficient funds or bad amount");
            paise -= amount;
        }

        long balance() {
            return paise;
        }
    }

    // --- Inheritance: the fragile base class ---------------------------------------------

    /** Counts additions by extending HashSet. It looks right and is wrong. */
    static class CountingSetByInheritance<E> extends HashSet<E> {
        int added;

        @Override
        public boolean add(E e) {
            added++;
            return super.add(e);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            added += c.size();
            return super.addAll(c); // which calls add() for each element
        }
    }

    /** The same feature by holding a set instead of being one. */
    static final class CountingSetByComposition<E> {
        private final Set<E> set = new HashSet<>();
        int added;

        void add(E e) {
            added++;
            set.add(e);
        }

        void addAll(Collection<? extends E> c) {
            added += c.size();
            set.addAll(c);
        }
    }

    // --- Abstraction and polymorphism ----------------------------------------------------

    interface PaymentMethod {
        long fee(long amount);

        default String describe(long amount) {
            return getClass().getSimpleName() + " fee on " + amount + " = " + fee(amount);
        }
    }

    static final class Upi implements PaymentMethod {
        public long fee(long amount) {
            return 0;
        }
    }

    static final class Card implements PaymentMethod {
        public long fee(long amount) {
            return amount * 2 / 100;
        }
    }

    /** New payment methods need no change here. */
    static long totalFees(List<PaymentMethod> methods, long amount) {
        return methods.stream().mapToLong(m -> m.fee(amount)).sum();
    }

    // --- What is dispatched at run time, and what is not ----------------------------------

    static class Parent {
        String field = "parent field";

        static String staticName() {
            return "parent static";
        }

        String instanceName() {
            return "parent method";
        }
    }

    static class Child extends Parent {
        String field = "child field"; // hides, does not override

        static String staticName() {
            return "child static";
        }

        @Override
        String instanceName() {
            return "child method";
        }
    }

    public static void main(String[] args) {
        System.out.println("-- Encapsulation --");
        Wallet wallet = new Wallet();
        wallet.deposit(500);
        check(rejects(() -> wallet.withdraw(900)), "overdraft refused");
        check(rejects(() -> wallet.deposit(-100)), "negative deposit refused");
        check(wallet.balance() == 500, "failed calls left the balance alone");

        System.out.println("\n-- Inheritance trap --");
        var inherited = new CountingSetByInheritance<String>();
        inherited.addAll(List.of("a", "b", "c"));
        System.out.println("added 3, inherited version counted " + inherited.added);
        check(inherited.added == 6, "counted twice: addAll calls the overridden add");

        var composed = new CountingSetByComposition<String>();
        composed.addAll(List.of("a", "b", "c"));
        check(composed.added == 3, "composition does not depend on how HashSet works inside");

        System.out.println("\n-- Polymorphism --");
        List<PaymentMethod> methods = new ArrayList<>(List.of(new Upi(), new Card()));
        methods.forEach(m -> System.out.println(m.describe(10_000)));
        check(totalFees(methods, 10_000) == 200, "each object ran its own fee()");

        PaymentMethod wire = amount -> 50; // a third kind, without touching totalFees
        methods.add(wire);
        check(totalFees(methods, 10_000) == 250, "extended without modification");

        System.out.println("\n-- Run time or compile time? --");
        Parent p = new Child();
        check(p.instanceName().equals("child method"), "methods: chosen by the object");
        check(p.field.equals("parent field"), "fields: chosen by the variable's type");
        check(Parent.staticName().equals("parent static"), "static methods belong to the class named");
        System.out.println("All checks passed.");
    }

    static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    static boolean rejects(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
