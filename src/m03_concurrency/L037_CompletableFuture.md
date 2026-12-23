# L037 · CompletableFuture

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | core |
| **Asked in interviews** | very often |
| **Code** | [`L037_CompletableFuture.java`](./L037_CompletableFuture.java) · `./run.sh 37` |

---

## 1. The problem in plain words

A page needs the user, the orders and recommendations. One after another takes the sum of their times. A plain `Future` lets you start them, but the only way to use a result is to block and wait.

---

## 2. Mental model

A recipe with arrows: "when the pasta **and** the sauce are ready, plate it; if the sauce burns, use the jar."

---

## 3. The operations

| Want | Method |
|---|---|
| start with a result | `supplyAsync(supplier, executor)` |
| transform | `thenApply` |
| chain another async call | `thenCompose` |
| merge two | `thenCombine` |
| wait for all / first | `allOf` / `anyOf` |
| recover | `exceptionally`, `handle`, `whenComplete` |
| time limit | `orTimeout`, `completeOnTimeout` |

Methods ending `Async` run the next step on a pool; without it, the step runs on whichever thread completed the stage, or on the caller if already done.

**Always pass your own executor** for blocking work. The default is the common fork/join pool, sized for CPU work and shared by the whole JVM.

---

## 4. The journey

**Naive:** sequential calls.

**Better:** `Future` per call, then `get` each.

**Production:** composed stages with timeouts, fallbacks for optional parts and a dedicated pool. Or virtual threads with plain sequential-looking code (lesson 42).

---

## 5. Watch it happen

Two 100 ms calls finish in about 100 ms. A failed stage skips the `thenApply` after it and lands in `exceptionally`.

---

## 6. Traps

| Trap | Effect |
|---|---|
| Never calling `join`/handling errors | failures disappear |
| `get()` inside a stage on a small pool | threads wait on each other |
| `orTimeout` believed to stop the work | the task keeps running |
| `cancel(true)` expected to interrupt | it does not interrupt the running thread |
| `ThreadLocal` context (user, trace id) | not carried to pool threads |

---

## 7. Interview questions

**Q1. `thenApply` against `thenCompose`?**
`map` against `flatMap`.

**Q2. Call three services, tolerate one failing?**
Each with its own timeout and `exceptionally`, then `allOf`.

**Q3. `join` against `get`?**
`join` throws unchecked `CompletionException`; `get` throws checked exceptions and accepts a timeout.

---

## 8. Cheat-sheet

> - apply = map, compose = flatMap, combine = zip
> - Own executor for IO
> - Timeout + fallback
> - **#1 trap:** blocking the common pool

---

## 9. Try it yourself

1. Add a third optional call that always fails and keep the page working.
2. Remove the executor and see which threads run the stages.
3. Write `retryAsync(supplier, attempts)`.
