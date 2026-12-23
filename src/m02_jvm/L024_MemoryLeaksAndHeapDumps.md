# L024 · Memory Leaks and Heap Dumps

| | |
|---|---|
| **Module** | JVM and Performance |
| **Level** | advanced |
| **Asked in interviews** | very often for experienced roles |
| **Code** | [`L024_MemoryLeaksAndHeapDumps.java`](./L024_MemoryLeaksAndHeapDumps.java) · `./run.sh 24` |

---

## 1. The problem in plain words

A service runs well for three days, slows down, then dies with `OutOfMemoryError`. A restart "fixes" it. In Java a leak means objects you **no longer need** are still **reachable**.

---

## 2. Mental model

A drawer you keep putting receipts in. Each one is technically still yours. The drawer eventually will not close.

---

## 3. The usual causes

| Cause | Fix |
|---|---|
| static or long-lived collection that only grows | bound it: size limit and expiry |
| listener or callback never removed | unregister; close what you open |
| `ThreadLocal` on pooled threads | `remove()` in `finally` |
| keys with no or changed `equals`/`hashCode` | every put adds a new entry (lesson 3) |
| unclosed resources | try-with-resources |
| unbounded queue | bound it and reject |
| `WeakHashMap` value referencing its key | hold the value weakly, or remove explicitly |

---

## 4. Finding one

1. **Confirm:** heap **after** full collections keeps rising. A saw-tooth with a flat floor is healthy.
2. **Dump:** `jcmd <pid> GC.heap_dump heap.hprof`, or start with `-XX:+HeapDumpOnOutOfMemoryError`.
3. **Analyse** (Eclipse MAT): the **dominator tree** shows which object retains the most; **path to GC roots** shows why it is still alive.
4. **Compare** two dumps, or class histograms: `jcmd <pid> GC.class_histogram`.

**Shallow size** is the object itself; **retained size** is everything that would be freed with it.

A heap dump pauses the application and contains **real data**, including passwords and personal details. Handle it as a secret.

---

## 5. Watch it happen

Each of four leaks is shown with a `WeakReference` as a probe: it tells you whether an object can still be reached. Note number 3: it is also a **security** bug, since the next request sees the previous one's data.

---

## 6. Traps

| Trap | Truth |
|---|---|
| "Increase the heap" | delays the crash |
| Restarting on a schedule | hides the cause |
| Reading only the biggest class (`byte[]`) | ask who holds it |
| A cache with no eviction | is a leak with a good name |

---

## 7. Interview questions

**Q1. Can Java leak memory?**
Yes: reachable but useless objects.

**Q2. How would you debug an OOM in production?**
The four steps above, plus what changed in the last release.

**Q3. Soft references for caching?**
The collector decides when to drop them, which is hard to predict; an explicit bounded cache is usually better.

---

## 8. Cheat-sheet

> - Leak = reachable and unwanted
> - Heap after GC rising
> - Dump → dominator tree → path to roots
> - Bound every collection that lives long
> - **#1 trap:** `ThreadLocal` without `remove`

---

## 9. Try it yourself

1. Comment out the final `remove` calls and dump the heap. Find the 1 MB arrays in MAT.
2. Replace `requestCache` with an LRU `LinkedHashMap` (lesson 11).
3. Run with `-Xmx64m` and add to the map in a loop. Read the error.
