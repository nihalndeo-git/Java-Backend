# L031 · Atomics and Compare-And-Swap

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | core |
| **Asked in interviews** | very often |
| **Code** | [`L031_AtomicsAndCompareAndSwap.java`](./L031_AtomicsAndCompareAndSwap.java) · `./run.sh 31` |

---

## 1. The problem in plain words

Locking for a single `count++` is heavy: threads queue and sleep. The processor offers one instruction that does "change it only if nobody else has".

---

## 2. Mental model

Editing a shared page: "replace line 3 **only if it still says what I read**". If not, read again and retry.

---

## 3. Under the hood

`compareAndSet(expected, new)` is atomic, supported directly by the CPU.

```
do {
    current = value.get();
    next = f(current);
} while (!value.compareAndSet(current, next));
```
| | Lock | CAS |
|---|---|---|
| Attitude | pessimistic: exclude first | optimistic: try, then check |
| On conflict | wait (sleep) | retry (spin) |
| Deadlock | possible | not possible |
| Heavy contention | queueing | wasted retries |

`updateAndGet` and `accumulateAndGet` write the loop for you. The function **may run more than once**, so it must have no side effects.

**LongAdder** keeps several cells; threads update different ones and `sum()` adds them: much less contention for counters that are written often and read seldom.

---

## 4. The journey

**Naive:** `count++` (lost updates).

**Better:** `synchronized`.

**Production:** `AtomicInteger`, `AtomicReference` with an immutable holder, `LongAdder` for metrics.

---

## 5. Watch it happen

The hand-written loop reports how often it had to retry. Then the **ABA** case: value A → B → A, and CAS happily succeeds. That matters when "same value" does not mean "nothing happened", as with reused nodes in a lock-free stack. A stamp or version fixes it.

The same idea in a database is optimistic locking: `UPDATE ... WHERE id = ? AND version = ?`.

---

## 6. Traps

| Trap | Truth |
|---|---|
| Two atomics updated one after the other | not atomic together; use one immutable object |
| `if (a.get() > 0) a.decrementAndGet()` | check-then-act again; use a CAS loop |
| `LongAdder.sum()` while threads write | not a snapshot |
| Side effects inside `updateAndGet` | repeated on retry |
| Assuming lock-free is always faster | measure |

---

## 7. Interview questions

**Q1. How does `AtomicInteger.incrementAndGet` work?**
A hardware atomic add or a CAS retry loop.

**Q2. What is the ABA problem?**
A value changes and returns, and CAS cannot detect it.

**Q3. Optimistic against pessimistic?**
Assume no conflict and verify, against lock before touching.

---

## 8. Cheat-sheet

> - CAS: swap only if unchanged
> - Loop: read, compute, try
> - Group related state in one immutable object
> - `LongAdder` for hot counters
> - **#1 trap:** composing atomics and calling it atomic

---

## 9. Try it yourself

1. Write `decrementIfPositive(AtomicInteger)`.
2. Implement a lock-free stack with `AtomicReference<Node>`.
3. Run with 1 thread and 32 threads and compare retries.
