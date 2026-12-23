import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** L053: a stand-in that controls access. We build our own @Transactional. Run: ./run.sh 53 */
public class L053_Proxy {

    static final List<String> LOG = new ArrayList<>();

    // ---------- 1. Virtual proxy: create the expensive object only when it is needed ----------
    interface Report {
        String title();

        String body();
    }

    static final class LazyReport implements Report {
        private final String title;
        private final Supplier<String> loader;
        private String body;

        LazyReport(String title, Supplier<String> loader) {
            this.title = title;
            this.loader = loader;
        }

        public String title() {
            return title; // cheap: no loading
        }

        public String body() {
            if (body == null) {
                body = loader.get();
            }
            return body;
        }
    }

    // ---------- 2. Dynamic proxy: one handler for every interface ----------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Transactional {}

    static class NoMoneyException extends Exception {}

    interface Accounts {
        void transfer(int cents) throws NoMoneyException;

        void transferAll(int... cents) throws NoMoneyException;

        int balance();
    }

    static final class AccountService implements Accounts {
        private int balance = 100;

        @Transactional
        public void transfer(int cents) throws NoMoneyException {
            if (cents > balance) {
                throw new NoMoneyException();
            }
            balance -= cents;
            LOG.add("transfer " + cents);
        }

        public void transferAll(int... cents) throws NoMoneyException { // NOT annotated
            for (int c : cents) {
                transfer(c); // this.transfer(c): does not go through the proxy
            }
        }

        public int balance() {
            return balance;
        }
    }

    static <T> T transactional(Class<T> type, T target, boolean unwrap) {
        InvocationHandler handler = (proxy, method, args) -> {
            var real = target.getClass().getMethod(method.getName(), method.getParameterTypes());
            if (!real.isAnnotationPresent(Transactional.class)) {
                return method.invoke(target, args);
            }
            LOG.add("BEGIN");
            try {
                Object result = method.invoke(target, args);
                LOG.add("COMMIT");
                return result;
            } catch (InvocationTargetException e) { // reflection wraps the real exception
                LOG.add("ROLLBACK");
                throw unwrap ? e.getCause() : e;
            }
        };
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler));
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- Virtual proxy --");
        var loads = new int[1];
        Report report = new LazyReport("Sales 2026", () -> {
            loads[0]++;
            return "10 MB of numbers";
        });
        check(report.title().equals("Sales 2026") && loads[0] == 0, "showing the title loads nothing");
        report.body();
        report.body();
        check(loads[0] == 1, "the body is loaded once, on first use");

        System.out.println("\n-- Our own @Transactional --");
        Accounts accounts = transactional(Accounts.class, new AccountService(), true);
        accounts.transfer(30);
        check(LOG.equals(List.of("BEGIN", "transfer 30", "COMMIT")), "the proxy wrapped the call: " + LOG);
        check(Proxy.isProxyClass(accounts.getClass()) && !(accounts instanceof AccountService),
                "the caller holds a generated class, " + accounts.getClass().getSimpleName());

        LOG.clear();
        check(accounts.balance() == 70 && LOG.isEmpty(), "a method without the annotation starts no transaction");

        boolean ownException = false;
        try {
            accounts.transfer(1_000);
        } catch (NoMoneyException e) {
            ownException = true;
        }
        check(ownException && LOG.equals(List.of("BEGIN", "ROLLBACK")), "failure: rollback, and the caller sees the real exception");

        System.out.println("\n-- Trap 1: self-invocation --");
        LOG.clear();
        accounts.transferAll(10, 20);
        check(LOG.equals(List.of("transfer 10", "transfer 20")), "transferAll -> this.transfer: NO transaction at all");

        System.out.println("\n-- Trap 2: forgetting to unwrap the exception --");
        boolean strange = false;
        try {
            transactional(Accounts.class, new AccountService(), false).transfer(1_000);
        } catch (UndeclaredThrowableException e) {
            strange = e.getCause() instanceof InvocationTargetException;
        }
        check(strange, "the caller gets UndeclaredThrowableException instead of NoMoneyException");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
