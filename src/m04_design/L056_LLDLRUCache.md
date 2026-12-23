# L056 · LLD: LRU Cache

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | core |
| **Asked in interviews** | extremely often (LeetCode 146) |
| **Code** | [`L056_LLDLRUCache.java`](./L056_LLDLRUCache.java) · `./run.sh 56` |

> **Stop.** Write `get` and `put` in O(1) yourself first. 25 minutes.

---

## 1. The problem in plain words

A cache with limited space. When it is full and something new comes in, one entry must go: the one that was **least recently used**. The hope: what was not needed for a long time will not be needed soon.

`get(key)` and `put(key, value)` must both be **O(1)**.

---

## 2. Questions to ask first

- Does overwriting count as "used"? *(Usually yes.)*
- What does `get` return for a missing key? *(null, Optional or -1.)*
- Capacity as a number of entries, or in bytes?
- Several threads? Expiry by time?

---

## 3. Mental model

A pile of papers on the desk. Whatever you use goes **on top**. If the pile gets too high, you throw away the **bottom** one.

---

## 4. Why two data structures

| Needed | Hash map alone | List alone |
|---|---|---|
| find a key | O(1) | O(n) |
| know the oldest | O(n) | O(1) |
| move to the top | – | O(1), **if** you already hold the node |

The solution is the last line: the map stores the **node** of the list. Then no search is needed.

```
map:   A ─┐        B ─┐        C ─┐
          ▼           ▼           ▼
oldest ⇄ [A] ⇄ ⇄ ⇄  [B] ⇄ ⇄ ⇄  [C] ⇄ newest
(sentinel)                       (sentinel)
```

**Why doubly linked?** To cut out a node, you need its predecessor.
**Why sentinels?** Then every real node always has two neighbours, and all `if (head == null)` cases disappear.
**Why is the key in the node?** On eviction you start from the list and have to delete from the **map**. This is the question that shows whether someone has understood it.

---

## 5. Dry run, capacity 2

| Operation | Oldest → newest | Note |
|---|---|---|
| put A, put B | A, B | |
| get A | B, A | A moves to the top |
| put C | A, C | full: B goes |
| put A (new value) | C, A | overwriting counts |
| put D | A, D | C goes |

---

## 6. The journey

**Naive:** map + `LinkedList<K>`, `order.remove(key)`. Correct, but O(n) per access.

**Interview:** map + own doubly linked list: O(1).

**Everyday Java:** `LinkedHashMap` with `accessOrder = true` and `removeEldestEntry`. Five lines. Mention it, and then offer to build it by hand.

**Production:** Caffeine. It uses W-TinyLFU: it also looks at **how often** something is used, not only when.

---

## 7. Thread safety

`get` **changes** the list. So:
- `ConcurrentHashMap` alone does not help: map and list must change together.
- A `ReadWriteLock` does not help either: `get` would need the write lock.

Simple and right: one lock around everything. If that becomes the bottleneck: split into for example 16 caches by hash (**sharding**), each with its own lock; the LRU order is then only right within a shard. Caffeine notes accesses in buffers and updates the order later.

---

## 8. Traps

| Trap | Effect |
|---|---|
| Not removing the victim from the map | memory leak, and old values come back |
| Evicting although only a value was overwritten | loses an entry for no reason |
| Capacity 0 | the sentinel is evicted; refuse it in the constructor |
| Someone reads the whole table once (scan) | LRU throws out everything useful |
| Tests with `sleep()` | slow and flaky; inject the clock |

---

## 9. Interview questions

**Q1. LRU against LFU?**
LFU throws out what was used least **often**. Good for stable popularity, but old stars stay too long. LRU adapts quickly, but is weak against scans.

**Q2. How do you add expiry?**
Store the end time with the value and check on `get` (lazy). In addition a sweeper, so that entries nobody asks for do not occupy memory.

**Q3. How would you do it across several servers?**
Redis with `maxmemory-policy allkeys-lru`. Redis does not keep an exact order, but takes a few random keys and removes the oldest among them.

---

## 10. Cheat-sheet

> - Map key → node, doubly linked list, two sentinels
> - Node knows its key
> - `get` writes: so an ordinary lock
> - **#1 trap:** forgetting to delete from the map

---

## 11. Try it yourself

1. Write it again without looking. Three helper methods are enough: `unlink`, `linkAsNewest`, `evict`.
2. Limit by **bytes** instead of entries. What changes in `put`? *(`while` instead of `if`: one large value may push out several small ones.)*
3. Build LFU in O(1) (LeetCode 460). *(Map of frequency → list, plus the smallest frequency.)*
