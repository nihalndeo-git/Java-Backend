# L022 · Garbage Collection Basics

| | |
|---|---|
| **Module** | JVM and Performance |
| **Level** | core |
| **Asked in interviews** | almost always |
| **Code** | [`L022_GarbageCollectionBasics.java`](./L022_GarbageCollectionBasics.java) · `./run.sh 22` |

---

## 1. The problem in plain words

Objects are created constantly. Something must reclaim those no longer needed. In C you do it by hand and get leaks and crashes. Java does it for you, at a price in CPU time and pauses.

---

## 2. Mental model

A cleaner who starts from the things you are holding, follows every string tied to them, and throws away whatever is not connected.

---

## 3. Under the hood

**GC roots:** local variables on thread stacks, static fields, active threads, native references. An object is **alive** if a path leads to it from a root.

**Mark** the reachable, then **sweep** (free the rest), **compact** (slide survivors together) or **copy** (move survivors elsewhere).

**Generational hypothesis:** most objects die young.

```
allocate in EDEN ─▶ young GC copies survivors ─▶ SURVIVOR ─▶ after several ─▶ OLD
```
A young collection costs in proportion to the **survivors**, not the garbage, so short-lived objects are cheap.

**Stop-the-world:** application threads are paused at safe points while some of the work happens.

---

## 4. Watch it happen

Two objects referencing each other are still collected. Then about 5 GB is allocated while almost nothing stays alive, so a few quick collections are enough.

`System.gc()` is only a **request**. It is used here to demonstrate; do not call it in services.

---

## 5. The journey

**Naive:** "Java has GC, so memory is not my problem."

**Better:** avoid obviously keeping references too long.

**Production:** watch allocation rate, pause times and heap **after** collection; size the heap from measurements; fix leaks by cutting paths from roots.

---

## 6. Traps

| Trap | Truth |
|---|---|
| "Cycles leak in Java" | only if reachable from a root |
| "Set variables to null to help GC" | rarely useful; scope does it |
| Object pools for ordinary objects | they keep objects alive and often cost more |
| `finalize()` | deprecated: unpredictable and slow |
| Using `Cleaner` to close files | use try-with-resources; a cleaner is a last resort |

**Reference types:** strong (normal), soft (kept until memory is short), weak (collected when only weakly reachable), phantom (for clean-up bookkeeping).

---

## 7. Interview questions

**Q1. How does the JVM know an object is garbage?**
It is unreachable from the roots.

**Q2. Minor against full GC?**
The young generation only, against the whole heap, which is far longer.

**Q3. What causes premature promotion?**
Survivor space too small or allocation too fast, pushing short-lived objects into old.

---

## 8. Cheat-sheet

> - Alive = reachable from a root
> - Most objects die young
> - Pauses are the price
> - `System.gc` is a hint
> - **#1 trap:** a long-lived collection that only grows

---

## 9. Try it yourself

1. Add `static Node root = ...` pointing to the cycle. Is it collected? *(No.)*
2. Run with `-Xlog:gc` and read one line: what was before, after, and how long?
3. Keep every thousandth array in a list. How does the collection count change?
