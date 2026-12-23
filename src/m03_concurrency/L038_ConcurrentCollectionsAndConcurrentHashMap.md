# L038 · Concurrent Collections and ConcurrentHashMap

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | advanced |
| **Asked in interviews** | almost always |
| **Code** | [`L038_ConcurrentCollectionsAndConcurrentHashMap.java`](./L038_ConcurrentCollectionsAndConcurrentHashMap.java) · `./run.sh 38` |

---

## 1. The problem in plain words

A `HashMap` shared by threads can lose entries or corrupt itself. Locking the whole map makes everyone queue. Concurrent collections are built for sharing.

---

## 2. Mental model

A library with one front desk (synchronised map) against a library where each aisle has its own assistant.

---

## 3. ConcurrentHashMap under the hood (Java 8+)

- reads take **no lock**; values and next pointers are volatile;
- inserting into an **empty** bucket uses CAS;
- otherwise it locks **only that bucket's first node**;
- resizing is shared: threads that arrive help move buckets;
- `size()` sums several counter cells and is only an estimate during updates;
- long chains become trees, as in `HashMap`.

(Java 7 used a fixed number of segments, a common interview follow-up.)

| Atomic method | Use |
|---|---|
| `putIfAbsent` | first writer wins |
| `computeIfAbsent` | create once |
| `compute`, `merge` | update in place |
| `replace(k, old, new)` | compare and set |

---

## 4. Other collections

| Collection | Best when |
|---|---|
| `CopyOnWriteArrayList` | many reads, very rare writes (listeners) |
| `ConcurrentSkipListMap` | sorted and concurrent |
| `ConcurrentLinkedQueue` | lock-free unbounded queue |
| `BlockingQueue` | handing work over (lesson 34) |
| `ConcurrentHashMap.newKeySet()` | a concurrent set |

---

## 5. Watch it happen

Get-then-put loses counts even on a synchronised map. `merge` gets exactly 160,000.

---

## 6. Traps

| Trap | Effect |
|---|---|
| Two calls where one atomic method exists | lost updates |
| Slow work inside `computeIfAbsent` | blocks other writers to that bucket |
| Modifying the same map inside its compute function | exception or hang |
| Using `size()` for logic | it may be out of date |
| Copy-on-write with frequent writes | copies the whole array every time |

---

## 7. Interview questions

**Q1. Why is `ConcurrentHashMap` faster than a synchronised map?**
No lock for reads and per-bucket locking for writes.

**Q2. Why no null keys or values?**
`get` returning null could not be told apart from absence, and you cannot check again atomically.

**Q3. Is iteration safe?**
Yes, and it may or may not reflect concurrent changes.

---

## 8. Cheat-sheet

> - Use the atomic methods
> - CAS for empty bucket, lock per bucket
> - No nulls
> - **#1 trap:** check-then-act on a concurrent map

---

## 9. Try it yourself

1. Build a thread-safe memoiser with `computeIfAbsent`. Why not for recursion? *(Recursive updates of the same map are not allowed.)*
2. Time reads on a synchronised map against `ConcurrentHashMap` with 16 threads.
3. Implement a concurrent rate counter per user.
