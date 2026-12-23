# L014 · Streams

| | |
|---|---|
| **Module** | Java Core for Backend |
| **Level** | core |
| **Asked in interviews** | almost always |
| **Code** | [`L014_Streams.java`](./L014_Streams.java) · `./run.sh 14` |

---

## 1. The problem in plain words

"Total spend per customer for orders over 400, biggest first." With loops that is temporary maps, ifs and a sort, and the intent is buried. A stream states the steps.

---

## 2. Mental model

An assembly line that only starts when someone at the end asks for a product. Each item travels the whole line before the next one starts.

---

## 3. Under the hood

```
source ──▶ intermediate ──▶ intermediate ──▶ terminal
list       filter            map              toList
           (lazy)            (lazy)           (starts everything)
```

| Intermediate | Terminal |
|---|---|
| `filter`, `map`, `flatMap`, `distinct`, `sorted`, `limit`, `peek` | `toList`, `collect`, `reduce`, `count`, `forEach`, `findFirst`, `anyMatch` |

`sorted` and `distinct` are **stateful**: `sorted` must see everything before emitting anything.

**Collectors to know:** `groupingBy` (with `counting`, `summingLong`, `mapping`), `partitioningBy`, `toMap` (with a merge function), `joining`.

`toList()` returns an unmodifiable list; `Collectors.toList()` makes no promise either way.

---

## 4. The journey

**Naive:** nested loops with several mutable collections.

**Better:** a stream that pushes into outside lists with `forEach`. Still mutation, now hidden.

**Production:** let the terminal operation build the result (`collect`), keep lambdas free of side effects, and use a plain loop when it reads better.

---

## 5. Watch it happen

Predict the trace for `findFirst`. It is **not** "filter all five, then map": only three calls happen.

The last part adds to an `ArrayList` from parallel threads. The number of failed runs depends on the machine, so it is printed and not asserted. Any non-zero number is a lost-data bug that tests often miss.

---

## 6. Traps

| Trap | Fix |
|---|---|
| Reusing a stream | build a new one |
| `toMap` with duplicate keys | pass a merge function |
| Side effects in `map` | they may not run, or run in another order |
| `.parallel()` to "go faster" | it shares one pool across the JVM; measure, and never use it for blocking calls |
| A query inside `map` | one database call per element (N+1) |
| Loading a million rows into a list to stream them | filter and aggregate in the database |

---

## 7. In a real backend

Mapping entities to DTOs, grouping rows, building lookup maps: `toMap(User::id, Function.identity())`. Close streams that hold resources (`Files.lines`, repository streams) with try-with-resources.

---

## 8. Interview questions

**Q1. `map` against `flatMap`?**
One result per element, against a stream per element flattened into one.

**Q2. What is lazy evaluation here?**
Intermediate steps only describe; a terminal operation drives them, and can stop early.

**Q3. When would you use a parallel stream?**
Large in-memory data, CPU-bound, independent elements, splittable source, and a measurement that shows a gain.

**Q4. Write "second highest amount".**
`orders.stream().map(Order::amount).distinct().sorted(Comparator.reverseOrder()).skip(1).findFirst()`

---

## 9. Cheat-sheet

> - Lazy; one use
> - No side effects
> - `groupingBy` + downstream collector
> - **#1 trap:** shared mutable state with `parallel()`

---

## 10. Try it yourself

1. Total spend per **city**, highest first.
2. The most ordered item. *(Count, then `max(Map.Entry.comparingByValue())`.)*
3. Move `sorted()` before `findFirst` in the laziness example. How many filter calls now? *(All five.)*
