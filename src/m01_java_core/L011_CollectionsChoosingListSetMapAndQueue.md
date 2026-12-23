# L011 · Collections: Choosing List, Set, Map and Queue

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | basic |
| **Asked in interviews** | almost always |
| **Code** | [`L011_CollectionsChoosingListSetMapAndQueue.java`](./L011_CollectionsChoosingListSetMapAndQueue.java) · `./run.sh 11` |

---

## 1. The problem in plain words

The same data, held differently, is a thousand times faster or slower to use. Choose by **what you will do with it**, not by habit.

---

## 2. Mental model

| Shape | Everyday thing | Question it answers |
|---|---|---|
| **List** | a numbered queue of tickets | "what is at position 5?" |
| **Set** | a guest list | "is this one in?" |
| **Map** | a phone book | "what goes with this key?" |
| **Queue** | a line at a counter | "who is next?" |

---

## 3. The choosing table

| Need | Use | Cost |
|---|---|---|
| ordered, indexed | `ArrayList` | get O(1), append O(1) amortised, search O(n) |
| membership | `HashSet` | O(1) average |
| membership + insertion order | `LinkedHashSet` | O(1) |
| sorted, range and nearest queries | `TreeSet` / `TreeMap` | O(log n) |
| key → value | `HashMap` | O(1) average |
| enum keys | `EnumMap` | O(1), compact |
| stack or FIFO | `ArrayDeque` | O(1) at both ends |
| smallest first | `PriorityQueue` | add and poll O(log n), peek O(1) |
| shared between threads | `ConcurrentHashMap`, `BlockingQueue` | see module 3 |

**`LinkedList` is rarely the answer.** Inserting in the middle is O(1) only once you are there, and getting there is O(n) through nodes scattered in memory.

---

## 4. The journey

**Naive:** `ArrayList` for everything, `contains` inside a loop: O(n²).

**Better:** a `HashSet` for the membership test: O(n).

**Production:** also think about size limits (an unbounded collection is a memory leak waiting), thread safety, and whether callers may modify what you return.

---

## 5. Watch it happen

The program times 2,000 lookups in 100,000 elements. Then it builds an LRU cache in five lines. Note the heap: **printing it does not show sorted order**; only `poll` does.

---

## 6. Traps

| Trap | Truth |
|---|---|
| `list.remove(1)` on `List<Integer>` | removes by **index** |
| Removing inside for-each | `ConcurrentModificationException`; use `removeIf` |
| Relying on `HashMap` order | unspecified; it can change as the map grows |
| `Arrays.asList` thought to be a new list | a fixed-size view |
| `Map.get` returning null | absent, or stored null? `containsKey`, or `getOrDefault` |
| `Stack` and `Vector` | old synchronised classes; use `ArrayDeque` |
| `TreeSet` with a comparator that ignores fields | "equal" by comparator means one of them is dropped |

---

## 7. In a real backend

- Group rows: `map.computeIfAbsent(key, k -> new ArrayList<>()).add(row)`.
- Count: `map.merge(key, 1, Integer::sum)`.
- Return `List.copyOf(...)` so callers cannot edit your state.

---

## 8. Interview questions

**Q1. `ArrayList` against `LinkedList`?**
Array-backed with fast indexing and good locality, against nodes with O(1) insertion at a known position. `ArrayList` wins most real workloads.

**Q2. `HashMap`, `LinkedHashMap`, `TreeMap`?**
No order; insertion or access order; sorted by key.

**Q3. How does `ArrayList` grow?**
It allocates a bigger array (about 1.5×) and copies, so appends are O(1) amortised.

**Q4. Fail-fast against weakly consistent iterators?**
Ordinary collections throw on concurrent change, on a best-effort basis; concurrent ones tolerate it and may or may not show new elements.

---

## 9. Cheat-sheet

> - Pick by operation: index, membership, order, priority
> - `ArrayList`, `HashMap`, `HashSet`, `ArrayDeque` as defaults
> - `removeIf`, `merge`, `computeIfAbsent`
> - **#1 trap:** `contains` on a list inside a loop

---

## 10. Try it yourself

1. Find the first repeated element of a list in one pass. *(`if (!seen.add(x)) return x;`)*
2. Keep only the 3 largest of a stream of numbers. *(A min-heap of size 3: add, then poll if larger than 3.)*
3. Make the LRU cache thread-safe in the simplest way. What does it cost? *(`Collections.synchronizedMap`; every access takes one lock, and in access order even `get` writes.)*
