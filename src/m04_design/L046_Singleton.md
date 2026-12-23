# L046 · Singleton

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | core |
| **Asked in interviews** | almost always, usually "write it thread-safe" |
| **Code** | [`L046_Singleton.java`](./L046_Singleton.java) · `./run.sh 46` |

---

## 1. The problem in plain words

Some things should exist once: a connection pool, a metrics registry. The Singleton pattern makes the **class itself** enforce that.

---

## 2. Mental model

A building has one reception desk. The easy part is having one. The hard part is making sure two managers opening the building at the same moment do not each set one up.

---

## 3. The versions

| Version | Lazy | Thread-safe | Comment |
|---|---|---|---|
| `if (instance == null)` | yes | **no** | the classic wrong answer |
| `static final` field | no | yes | fine when creation is cheap |
| `synchronized get()` | yes | yes | takes a lock on every call |
| double-checked locking | yes | yes, **with `volatile`** | know it for interviews |
| **static holder class** | yes | yes | the best class-based form |
| **enum** | on class load | yes | also resists reflection and serialisation |

### Why `volatile` in double-checked locking?
`instance = new X()` is three steps: allocate, run the constructor, store the reference. Without `volatile`, another thread may see the **reference before the fields are written** and use a half-built object (lesson 30).

### Why the holder works
The JVM initialises a class on first use and guarantees it happens once, under an internal lock (lesson 20).

---

## 4. The journey

**Naive:** a null check.

**Better:** holder or enum.

**Production:** usually **neither**. Write an ordinary class, create it once, and inject it. "Single" becomes a decision of the wiring, not of the class. That is what a Spring singleton bean is: one per container, not one per JVM.

---

## 5. Watch it happen

Sixteen threads start together and the naive version hands out several different "single" objects. Then two attacks: reflection calls the private constructor, and serialisation makes a copy. The enum resists both.

---

## 6. Why many people call it an anti-pattern

- **Hidden dependency:** nothing in the constructor says the class uses it.
- **Global mutable state:** one test affects the next.
- **Hard to replace** with a fake.
- "Exactly one" often stops being true (a second database, a tenant each).

---

## 7. Traps

| Trap | Truth |
|---|---|
| Double-checked locking without `volatile` | usually works on your laptop, and is still broken |
| Singleton means one per cluster | one per class loader; three servers have three |
| Scheduled job in a singleton | runs on every server; needs a distributed lock |
| Thread-safe creation = thread-safe object | its methods still need care |

---

## 8. Interview questions

**Q1. Write a thread-safe lazy singleton.**
Write the holder version, then explain double-checked locking when asked.

**Q2. How can a singleton be broken, and which form resists?**
Reflection, serialisation, cloning, several class loaders. Enum resists the first three.

**Q3. Singleton pattern against Spring singleton?**
The class enforces it, against one instance per container and bean definition.

---

## 9. Cheat-sheet

> - Holder or enum
> - Double-checked needs `volatile`
> - Prefer injecting one ordinary object
> - **#1 trap:** global mutable state in disguise

---

## 10. Try it yourself

1. Add `readResolve()` to `Holder` and rerun the serialisation check. *(It returns `get()`, so the copy is discarded.)*
2. Make the constructor throw if an instance exists. Does it stop reflection? *(Only if the real one was created first.)*
3. Rewrite `Registry` as a normal class that is injected, and write two independent tests.
