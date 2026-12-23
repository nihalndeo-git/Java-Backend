# L012 · HashMap Internals

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | core |
| **Asked in interviews** | almost always, often in depth |
| **Code** | [`L012_HashMapInternals.java`](./L012_HashMapInternals.java) · `./run.sh 12` |

---

## 1. The problem in plain words

Find the value for a key among millions, without looking through them. Turn the key into a number, and use the number as the position.

---

## 2. Mental model

A cloakroom with numbered hooks. Your ticket number says which hook. If two coats share a hook, the attendant checks the name tags.

---

## 3. Under the hood

```
table (length is a power of 2)
[0] ─▶ null
[1] ─▶ (k1,v1) ─▶ (k7,v7)          a chain: collisions
[2] ─▶ null
[3] ─▶ red-black tree              a very long chain, treeified
```

**put / get**
1. `h = key.hashCode()`
2. spread: `h ^ (h >>> 16)`
3. bucket: `h & (length - 1)`
4. walk the bucket: compare the stored hash, then `==` or `equals`

| Number | Value | Meaning |
|---|---|---|
| default capacity | 16 | buckets |
| load factor | 0.75 | resize when size passes capacity × 0.75 |
| treeify threshold | 8 | a chain this long becomes a tree... |
| minimum table for trees | 64 | ...only if the table is at least this big; otherwise it resizes |
| untreeify | 6 | on resize, a small tree becomes a chain again |

**Resize** doubles the table. Because capacity is a power of two, each entry either stays at its index or moves by exactly the old capacity.

---

## 4. The journey

**Naive:** a list of pairs, O(n) per lookup.

**Better:** buckets with chains, O(1) on average, **O(n) if every key collides**.

**Production (Java 8+):** long chains become trees, so the worst case is O(log n), provided keys are `Comparable`. This also blunts attacks that send many keys with the same hash.

---

## 5. Watch it happen

The program inserts 1,000 keys into the mini map and counts seven doublings (16 → 2,048). Then all keys are forced into one bucket of the real `HashMap`, and the comparisons are counted with and without `Comparable`.

---

## 6. Traps

| Trap | Truth |
|---|---|
| `new HashMap<>(1000)` holds 1,000 without resizing | that is **capacity**; it resizes after 768 (rounded capacity 1,024). Use `HashMap.newHashMap(1000)` (Java 19+) |
| `HashMap` shared between threads | lost updates and corrupt state; use `ConcurrentHashMap` |
| Mutable keys | the entry is in the old bucket (lesson 3) |
| "Lookups are O(1)" | on average, given a decent hash |
| Iteration order | not defined |

`HashMap` allows one `null` key (bucket 0) and many null values. `ConcurrentHashMap` allows neither.

---

## 7. In a real backend

Pre-size maps built from large result sets; bound maps used as caches; and remember that every entry costs a node object plus boxed keys and values, which matters at millions of entries.

---

## 8. Interview questions

**Q1. What happens on `put`?**
The four steps above, then add to the chain or tree, then resize if past the threshold.

**Q2. Why a power-of-two table?**
The index is a cheap bit mask, and resizing splits each bucket in two predictably.

**Q3. Why XOR the high bits down?**
Small tables use only the low bits.

**Q4. Why 0.75?**
A trade-off between wasted space and longer chains.

**Q5. How is `HashSet` implemented?**
A `HashMap` whose values are a dummy object.

**Q6. What does `ConcurrentHashMap` do differently?**
Compare-and-swap for empty buckets, a lock per bucket for others, and no lock for reads (module 3).

---

## 9. Cheat-sheet

> - spread → mask → chain → `equals`
> - 16, 0.75, 8, 64, 6
> - Resize doubles; entry stays or moves by old capacity
> - **#1 trap:** the constructor argument is capacity, not expected size

---

## 10. Try it yourself

1. Add `remove` to `MiniMap`. *(Keep the previous node while walking; unlink it.)*
2. Change `spread` to return `h` and use keys `i << 16`. What happens to the chains? *(All in bucket 0.)*
3. At what size does a default map first resize? *(On adding the 13th entry.)*
