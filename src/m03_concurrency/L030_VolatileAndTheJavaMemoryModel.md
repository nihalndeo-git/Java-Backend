# L030 · volatile and the Java Memory Model

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | advanced |
| **Asked in interviews** | very often |
| **Code** | [`L030_VolatileAndTheJavaMemoryModel.java`](./L030_VolatileAndTheJavaMemoryModel.java) · `./run.sh 30` |

---

## 1. The problem in plain words

One thread sets `stop = true`. The other keeps running forever. The write happened; the reader never looked again.

---

## 2. Mental model

Each worker keeps a private notepad. Unless there is an agreed moment to copy to and from the shared board, they can work from old notes indefinitely.

---

## 3. Under the hood

Compilers and CPUs cache values and **reorder** instructions, as long as a single thread cannot tell. Other threads can.

The **Java Memory Model** says when one thread is guaranteed to see another's writes: when there is a **happens-before** relationship.

| Creates happens-before |
|---|
| earlier statements to later ones in the same thread |
| releasing a monitor → later acquiring the same one |
| writing a `volatile` → later reading it |
| `Thread.start()` → everything in the new thread |
| everything in a thread → a successful `join()` on it |
| putting into a concurrent collection → taking it out |

It is **transitive**, which is why a volatile flag also publishes the ordinary data written before it.

---

## 4. volatile, precisely

| Gives | Does not give |
|---|---|
| visibility | atomicity of `++` |
| ordering around the access | mutual exclusion |

**Use it for:** a stop flag, publishing a freshly built immutable object, and double-checked locking:

```java
private static volatile Config instance;
static Config get() {
    Config local = instance;
    if (local == null) {
        synchronized (Config.class) {
            local = instance;
            if (local == null) instance = local = load();
        }
    }
    return local;
}
```
Without `volatile`, another thread could see the reference before the object is fully built. (The holder idiom of lesson 20 is simpler.)

---

## 5. Watch it happen

The plain flag line is **printed, not checked**: on a server JVM the loop often never stops, but no rule says either way. That is the danger: code that works by luck.

---

## 6. Traps

| Trap | Truth |
|---|---|
| "volatile makes it thread-safe" | only visibility and ordering |
| Volatile reference to a mutable list | the reference is volatile, the contents are not |
| Testing on one machine | CPU architectures reorder differently |
| Adding a `println` "fixes" it | it synchronises internally, hiding the bug |

---

## 7. Interview questions

**Q1. volatile against synchronized?**
Visibility only, against visibility plus mutual exclusion.

**Q2. What is happens-before?**
The guarantee that one action's effects are visible to, and ordered before, another.

**Q3. Why must the singleton field be volatile in double-checked locking?**
To forbid publishing a partly constructed object.

---

## 8. Cheat-sheet

> - No happens-before, no guarantee
> - volatile: flags and publication
> - Atomics for read-modify-write
> - **#1 trap:** `volatile count++`

---

## 9. Try it yourself

1. Run with `-Xint`. Does the plain flag stop now?
2. Put `System.out.print("")` in the plain loop. What happens, and why is that not a fix?
3. Write a `Holder`-idiom singleton and explain why it needs no `volatile`.
