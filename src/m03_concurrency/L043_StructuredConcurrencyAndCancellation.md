# L043 · Structured Concurrency and Cancellation

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | advanced |
| **Code** | [`L043_StructuredConcurrencyAndCancellation.java`](./L043_StructuredConcurrencyAndCancellation.java) · `./run.sh 43` |

---

## 1. The problem in plain words

A request starts three tasks. One fails, the response is an error, and the other two keep running for nothing, holding connections. Under load these orphans pile up.

---

## 2. Mental model

A team on an expedition: they leave together and return together. If the mission is off, everyone is called back.

---

## 3. The principle

**A task must not outlive the block that started it.** Then:
- failures reach the parent;
- cancelling the parent cancels the children;
- the code's shape shows the lifetimes.

Cancellation in Java is **interruption**: it works only if children respond (lesson 27).

---

## 4. The tools

| Tool | Gives |
|---|---|
| `try (var executor = ...)` | `close()` waits for all tasks |
| `invokeAll(tasks, timeout)` | a group deadline, unfinished ones cancelled |
| `invokeAny` | first success, others cancelled |
| `ExecutorCompletionService` | handle results as they finish |
| `StructuredTaskScope` | the language-level form; a **preview** API in Java 21, and its shape has changed since, so check your version |

---

## 5. The journey

**Naive:** submit to a shared pool and `get` in order: you notice the failure of task 3 only after waiting for 1 and 2.

**Better:** `CompletableFuture.allOf`: still does not cancel.

**Production:** a scope per request, cancel on first failure, one deadline for the whole request.

---

## 6. Watch it happen

The payment fails after 50 ms; the 2 second report is interrupted and the method returns quickly.

---

## 7. Traps

| Trap | Effect |
|---|---|
| Child swallows `InterruptedException` | cannot be cancelled |
| Blocking IO that ignores interrupts | set socket and query timeouts too |
| Per-call timeouts only | five calls of 1 s each may take 5 s: use a deadline |
| Cancelling a payment already sent | cancellation does not undo effects |

---

## 8. Interview questions

**Q1. How do you cancel a running task?**
`future.cancel(true)` interrupts; the task must cooperate.

**Q2. What is a deadline against a timeout?**
A fixed end time for the whole operation, against a limit per step.

---

## 9. Cheat-sheet

> - Children end with the parent
> - Fail fast, cancel siblings
> - Deadline for the group
> - **#1 trap:** fire and forget

---

## 10. Try it yourself

1. Make the slow task catch and ignore the interrupt. What does `close()` do?
2. Implement "first successful of two replicas" with `invokeAny`.
3. Pass a remaining-time budget down two levels of calls.
