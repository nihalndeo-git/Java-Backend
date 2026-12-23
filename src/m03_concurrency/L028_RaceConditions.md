# L028 · Race Conditions

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | core |
| **Asked in interviews** | almost always |
| **Code** | [`L028_RaceConditions.java`](./L028_RaceConditions.java) · `./run.sh 28` |

---

## 1. The problem in plain words

Two people book the last seat at the same moment, and both succeed. The result depends on **who happens to run first**: a race condition.

---

## 2. Mental model

Two flatmates check the fridge, both see no milk, both go to buy it.

---

## 3. Under the hood

`count++` is three steps:

```
thread A: read 5
thread B: read 5
thread A: write 6
thread B: write 6      ← one increment lost
```

| Kind | Shape | Fix |
|---|---|---|
| **read-modify-write** | `count++`, `total += x` | atomics or a lock |
| **check-then-act** | `if (absent) create` | make both one atomic step |

Code that touches shared **mutable** state is a **critical section**. **Thread-safe** code stays correct however threads interleave.

---

## 4. The journey: three ways to be safe

1. **Do not share:** local variables, one object per thread or request.
2. **Share only immutable** things (lesson 16).
3. **Synchronise** access to what remains.

Prefer them in that order.

---

## 5. Watch it happen

The plain counter usually ends below 800,000; how far depends on the machine, so only "not above" is checked. The check-then-act race is widened with a `sleep` so it happens every time. **The bug exists without the sleep**: it is only rarer, which is why tests pass and production fails.

---

## 6. Across servers

A lock in Java protects **one process**. With two instances of your service, put the guarantee in the shared store:

```sql
UPDATE item SET stock = stock - 1 WHERE id = ? AND stock > 0;   -- check that 1 row changed
```
or a unique constraint, or optimistic locking with a version column (module 7).

---

## 7. Traps

| Trap | Truth |
|---|---|
| "Concurrent collection, so my code is safe" | each **method** is; your sequence of calls is not |
| "It never failed in testing" | timing-dependent |
| Synchronising writes but not reads | readers can see stale values (lesson 30) |
| A singleton service with a mutable field | every request shares it |

---

## 8. Interview questions

**Q1. What is a race condition?**
Correctness depends on the relative timing of threads.

**Q2. Race condition against data race?**
A data race is unsynchronised access to the same memory with at least one write; a race condition is a logic error from ordering. You can have either without the other.

**Q3. How do you find them?**
Review shared mutable state; stress tests; the bug rarely appears on demand.

---

## 9. Cheat-sheet

> - `++` is not atomic
> - Check and act together
> - Do not share → immutable → synchronise
> - Many servers: the database decides
> - **#1 trap:** two safe calls making an unsafe whole

---

## 10. Try it yourself

1. Remove the `sleep` in check-then-act and run 20 times. How often is stock oversold?
2. Fix the sale with `AtomicInteger.getAndUpdate(s -> s > 0 ? s - 1 : 0)`.
3. Find the race in a lazy singleton written with `if (instance == null)`.
