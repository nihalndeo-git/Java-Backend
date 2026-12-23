# L020 · Class Loading

| | |
|---|---|
| **Module** | JVM and Performance |
| **Level** | advanced |
| **Asked in interviews** | often for senior roles |
| **Code** | [`L020_ClassLoading.java`](./L020_ClassLoading.java) · `./run.sh 20` |

---

## 1. The problem in plain words

A program has thousands of classes. The JVM does not load them all at start; it finds each one when needed. Errors such as `ClassNotFoundException`, `NoSuchMethodError` and "X cannot be cast to X" all come from this process.

---

## 2. Mental model

A library with three librarians. A request goes to the most senior first; a junior fetches the book only if the seniors do not have it.

---

## 3. Under the hood

**Loaders (Java 9+)**

```
bootstrap (core: java.base)
   └── platform (other JDK modules)
          └── application (your class path)
                 └── custom loaders (servers, plugins)
```
**Parent delegation:** a loader asks its parent first, so nobody can replace `java.lang.String` with their own.

**Phases**

| Phase | What happens |
|---|---|
| Loading | find the bytes, create the `Class` object |
| Linking: verify | check the bytecode is safe |
| Linking: prepare | static fields get default values |
| Linking: resolve | symbolic references become real ones (may be lazy) |
| Initialisation | static initialisers run, in order, once |

Initialisation is **thread-safe**: the JVM locks it. It is triggered by creating an instance, calling a static method, or reading or writing a non-constant static field.

---

## 4. Watch it happen

Predict the `events` list after each step. Then watch a broken static initialiser: the second failure hides the cause, which is why you search logs for the **first** one.

Finally one class file is loaded by two loaders and becomes two unrelated types.

The program prints `MemoryClassLoader` as its own loader because `run.sh` launches the source file directly, which compiles it in memory. A normal build would show the application loader.

---

## 5. A useful idiom

```java
class Config {
    private static class Holder { static final Config INSTANCE = load(); }
    static Config get() { return Holder.INSTANCE; }
}
```
Lazy and thread-safe without locks, because `Holder` initialises on first use.

---

## 6. Traps

| Error | Usual cause |
|---|---|
| `ClassNotFoundException` | asked by name, not on the class path |
| `NoClassDefFoundError` | present at compile time, missing at run time, **or** its initialiser failed earlier |
| `NoSuchMethodError` | two versions of a library; an older one won |
| `ClassCastException: X cannot be cast to X` | two loaders |
| Metaspace grows on redeploy | something still references the old loader |

Find duplicate versions with `mvn dependency:tree` or `gradle dependencies`.

---

## 7. Interview questions

**Q1. What is parent delegation and why?**
Ask the parent first: safety and a single copy of core classes.

**Q2. When is a class initialised?**
At first active use, not at load time.

**Q3. `Class.forName` against `ClassLoader.loadClass`?**
`forName` initialises by default; `loadClass` does not.

**Q4. Why can a static singleton exist twice?**
One per class loader.

---

## 8. Cheat-sheet

> - bootstrap → platform → application
> - load, verify, prepare, resolve, initialise
> - Constants do not trigger initialisation
> - Identity = name + loader
> - **#1 trap:** reading only the second error

---

## 9. Try it yourself

1. Remove `final` from `CONSTANT`. Which check fails, and why?
2. Give loader `two` loader `one` as its parent. Are `a` and `b` the same now? *(Yes.)*
3. Run any program with `-verbose:class` and count the classes loaded.
