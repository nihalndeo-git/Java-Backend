# L023 · Modern Collectors: G1 and ZGC

| | |
|---|---|
| **Module** | JVM and Performance |
| **Level** | advanced |
| **Asked in interviews** | often for senior roles |
| **Code** | [`L023_ModernCollectorsG1AndZGC.java`](./L023_ModernCollectorsG1AndZGC.java) · `./run.sh 23` |

---

## 1. The problem in plain words

A service promises answers within 200 ms. A collection that stops every thread for a second breaks the promise, however rare. Collectors differ in **what they optimise**.

---

## 2. Mental model

Cleaning a restaurant: close and clean everything at once (fast overall, guests wait), or clean one table at a time while serving (never closed, more effort in total).

---

## 3. The three goals

**Throughput** (CPU for your work), **latency** (short pauses), **footprint** (memory). You cannot maximise all three.

| Collector | Aim | How | Choose when |
|---|---|---|---|
| Serial | footprint | one thread, stops all | tiny heaps, single core |
| Parallel | throughput | many threads, stops all | batch jobs |
| **G1** (default) | balance | heap in **regions**; collects the most garbage-rich first towards a pause target | most services |
| **ZGC** | very short pauses | marks and moves **concurrently** with the application | large heaps, strict latency |

**G1:** equal-sized regions play the roles of eden, survivor and old. `-XX:MaxGCPauseMillis=200` is a **goal**, not a guarantee. A "humongous" object is over half a region and is handled specially.

**ZGC:** uses coloured pointers and load barriers so objects can move while threads run; pauses are typically well under 10 ms and do not grow with heap size. It needs spare memory and CPU. Java 21 added a generational mode (`-XX:+ZGenerational`), and later releases made it the only one.

---

## 4. Watch it happen

The same program runs four times, in separate JVMs. "Worst stall" is the longest gap between two loop steps, so it includes any other interruption on the machine. Do not memorise your numbers; learn to produce them.

---

## 5. The journey of tuning

**Naive:** copy twenty flags from a blog.

**Better:** set heap size, keep G1.

**Production:** enable GC logs (`-Xlog:gc*:file=gc.log`), find whether the problem is allocation rate, live set or pause, change **one** thing, measure again. Often the fix is in the code: allocate less.

---

## 6. Traps

| Trap | Truth |
|---|---|
| "ZGC is faster" | shorter pauses, often somewhat less throughput and more memory |
| A very low G1 pause target | more frequent collections, less throughput, or full GCs |
| `Full GC` in G1 logs | a warning sign: the heap or the code needs attention |
| Tuning before measuring | you cannot tell whether it helped |

Parallel was the default until Java 8; G1 since Java 9. CMS was removed in Java 14.

---

## 7. Interview questions

**Q1. How does G1 choose what to collect?**
It tracks garbage per region and takes the best regions within the pause budget.

**Q2. When ZGC?**
Large heap and a latency target G1 cannot meet, with memory to spare.

**Q3. Frequent long GCs after a release: what do you check?**
Heap after GC over time (leak), allocation rate, new caches, and take a heap dump.

---

## 8. Cheat-sheet

> - G1 by default; ZGC for latency; Parallel for batch
> - Set the heap first
> - GC logs on
> - **#1 trap:** tuning flags without measurements

---

## 9. Try it yourself

1. Halve the heap to 256 MB and compare collection counts.
2. Add `-XX:+ZGenerational` to the ZGC run.
3. Add `-Xlog:gc` to a run and find the longest pause.
