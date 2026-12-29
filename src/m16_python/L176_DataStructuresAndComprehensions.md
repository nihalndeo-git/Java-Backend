# L176 · Data Structures and Comprehensions

| | |
|---|---|
| **Module** | Python for AI |
| **Level** | basic |
| **Code** | [`L176_DataStructuresAndComprehensions.py`](./L176_DataStructuresAndComprehensions.py) · `./run.sh 176` |

---

## 1. The problem in plain words

Most data work is taking a collection and making another: filter, transform, group, count. Python's built-ins make each a line.

## 2. The four containers

| Type | Ordered | Lookup | Use |
|---|---|---|---|
| `list` | yes | O(n) by value | sequence |
| `tuple` | yes | O(n) | fixed record |
| `set` | no | O(1) | membership, uniqueness |
| `dict` | insertion order | O(1) | key to value |

## 3. Comprehensions

```python
orders = [("asha", 30), ("ben", 5), ("asha", 12)]
big = [amount for _, amount in orders if amount > 10]
names = {name for name, _ in orders}
squares = {n: n * n for n in range(4)}
print(big, names, squares)
```

Keep to one loop and one condition; beyond that, write the loop.

## 4. The standard library does the rest

```python
from collections import Counter, defaultdict

words = "a b a c a b".split()
print(Counter(words).most_common(2))
groups = defaultdict(list)
for w in ["apple", "avocado", "banana"]:
    groups[w[0]].append(w)
print(dict(groups))
```

Also `heapq` (priority queue, a min-heap), `deque` (fast at both ends), `itertools`, and `sorted(key=...)`, which is stable.

## 5. Traps

| Trap | Effect |
|---|---|
| `x in big_list` inside a loop | quadratic; make a set |
| Changing a list while iterating it | skipped elements |
| `list.pop(0)` for a queue | O(n) each; use `deque` |
| `d[key]` for a missing key | `KeyError`; use `get` |

## 6. Interview questions

**Q1. What can be a dict key?** Hashable objects: immutable values, not lists.

**Q2. Top k of a large stream?** A min-heap of size k: O(n log k).

## 7. Cheat-sheet

> - Set for membership
> - `Counter` and `defaultdict`
> - `deque` for queues
> - **#1 trap:** list lookup in a loop

## 8. Try it yourself

1. Group orders by customer and total them.
2. Find duplicates in one pass.
