import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/** L019: write a tiny validator and a tiny transaction proxy, the way frameworks do. Run: ./run.sh 19 */
public class L019_AnnotationsAndReflection {

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface NotBlank {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Max {
        int value();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Tx {
    }

    @Retention(RetentionPolicy.CLASS) // the default: gone as far as reflection is concerned
    @interface Invisible {
    }

    @Invisible
    static final class Signup {
        @NotBlank
        private final String email;
        @Max(120)
        private final int age;

        Signup(String email, int age) {
            this.email = email;
            this.age = age;
        }
    }

    static List<String> validate(Object target) throws IllegalAccessException {
        List<String> problems = new ArrayList<>();
        for (Field field : target.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            Object value = field.get(target);
            if (field.isAnnotationPresent(NotBlank.class) && (value == null || value.toString().isBlank())) {
                problems.add(field.getName() + " is blank");
            }
            Max max = field.getAnnotation(Max.class);
            if (max != null && (int) value > max.value()) {
                problems.add(field.getName() + " is over " + max.value());
            }
        }
        return problems;
    }

    interface Accounts {
        @Tx
        void transfer();

        @Tx
        void transferTwice();

        void ping();
    }

    static final class AccountsImpl implements Accounts {
        public void transfer() {
        }

        public void transferTwice() {
            transfer(); // calls itself directly: the proxy never sees this
            transfer();
        }

        public void ping() {
        }
    }

    static Accounts transactional(Accounts target, List<String> log) {
        InvocationHandler handler = (proxy, method, args) -> {
            Method declared = Accounts.class.getMethod(method.getName(), method.getParameterTypes());
            boolean tx = declared.isAnnotationPresent(Tx.class);
            if (tx) {
                log.add("BEGIN " + method.getName());
            }
            Object result = method.invoke(target, args);
            if (tx) {
                log.add("COMMIT " + method.getName());
            }
            return result;
        };
        return (Accounts) Proxy.newProxyInstance(
                Accounts.class.getClassLoader(), new Class<?>[] {Accounts.class}, handler);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- An annotation does nothing by itself --");
        check(validate(new Signup("a@b.c", 30)).isEmpty(), "valid input passes");
        List<String> problems = validate(new Signup(" ", 200));
        System.out.println(problems);
        check(problems.size() == 2, "our own code read the annotations and acted");
        check(Signup.class.getAnnotation(Invisible.class) == null, "without RUNTIME retention it is invisible");

        System.out.println("\n-- A proxy adds behaviour around calls --");
        List<String> log = new ArrayList<>();
        Accounts accounts = transactional(new AccountsImpl(), log);
        accounts.transfer();
        accounts.ping();
        check(log.equals(List.of("BEGIN transfer", "COMMIT transfer")), "only annotated methods are wrapped");

        log.clear();
        accounts.transferTwice();
        System.out.println(log);
        check(log.equals(List.of("BEGIN transferTwice", "COMMIT transferTwice")),
                "the two inner transfers were NOT wrapped");
        System.out.println("All checks passed.");
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
