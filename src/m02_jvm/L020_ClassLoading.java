import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.ToolProvider;

/** L020: who loads a class, when it is initialised, and how one name can be two classes. Run: ./run.sh 20 */
public class L020_ClassLoading {

    static final List<String> events = new ArrayList<>();

    static class Parent {
        static {
            events.add("parent static");
        }
    }

    static class Child extends Parent {
        static final String CONSTANT = "compile-time";
        static int counter = 1;
        static {
            events.add("child static");
        }
    }

    static class Broken {
        static final int VALUE = Integer.parseInt("not a number");

        static void touch() {
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("-- Three loaders --");
        System.out.println("String     : " + String.class.getClassLoader() + " (null means bootstrap)");
        System.out.println("this class : " + L020_ClassLoading.class.getClassLoader().getClass().getSimpleName());
        check(String.class.getClassLoader() == null, "core classes come from the bootstrap loader");
        check(ClassLoader.getSystemClassLoader().getParent() == ClassLoader.getPlatformClassLoader(),
                "application loader's parent is the platform loader");

        System.out.println("\n-- Initialisation is lazy --");
        String copied = Child.CONSTANT;
        check(events.isEmpty() && copied.length() > 0, "a compile-time constant does not initialise the class");
        Child[] array = new Child[3];
        check(events.isEmpty() && array.length == 3, "neither does creating an array of it");
        int value = Child.counter;
        check(value == 1 && events.equals(List.of("parent static", "child static")),
                "first real use: parent first, then child");

        System.out.println("\n-- A failed initialiser poisons the class --");
        Throwable first = failureOf(Broken::touch);
        Throwable second = failureOf(Broken::touch);
        System.out.println(first.getClass().getSimpleName() + ", then " + second.getClass().getSimpleName());
        check(first instanceof ExceptionInInitializerError, "the real reason appears only the first time");
        check(second instanceof NoClassDefFoundError, "afterwards just 'could not initialize class'");

        System.out.println("\n-- Same file, two classes --");
        Path dir = Files.createTempDirectory("l020");
        Path source = dir.resolve("Plugin.java");
        Files.writeString(source, "public class Plugin {}");
        int result = ToolProvider.getSystemJavaCompiler().run(null, null, null, "-d", dir.toString(), source.toString());
        check(result == 0, "compiled a tiny plugin");
        URL[] path = {dir.toUri().toURL()};
        try (var one = new URLClassLoader(path, ClassLoader.getPlatformClassLoader());
             var two = new URLClassLoader(path, ClassLoader.getPlatformClassLoader())) {
            Class<?> a = one.loadClass("Plugin");
            Class<?> b = two.loadClass("Plugin");
            check(a.getName().equals(b.getName()) && a != b, "identity is the name PLUS the loader");
            Object fromOne = a.getDeclaredConstructor().newInstance();
            check(!b.isInstance(fromOne), "an object of one is not an instance of the other");
            check(one.loadClass("java.lang.String") == String.class, "delegation: ask the parent first");
        }
        System.out.println("All checks passed.");
    }

    static Throwable failureOf(Runnable action) {
        try {
            action.run();
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    static void check(boolean condition, String claim) {
        if (!condition) {
            throw new AssertionError("FAILED: " + claim);
        }
        System.out.println("  ok: " + claim);
    }
}
