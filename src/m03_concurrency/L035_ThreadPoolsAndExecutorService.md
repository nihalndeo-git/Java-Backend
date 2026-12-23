# L035 · Thread Pools and ExecutorService

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | core |
| **Asked in interviews** | almost always |
| **Code** | [`L035_ThreadPoolsAndExecutorService.java`](./L035_ThreadPoolsAndExecutorService.java) · `./run.sh 35` |

---

## 1. The problem in plain words

Creating a thread per task costs time and memory, and has no limit. Keep a fixed team and hand them tasks.

---

## 2. Mental model

A call centre: some staff always present, a waiting line, extra staff only when the line is full, and after that "please call later".

---

## 3. The rule everyone gets wrong

```
new task:
  fewer than core threads?  → start a thread
  else queue has room?      → queue it
  else fewer than max?      → start a thread
  else                      → reject
```
So with an **unbounded queue, `max` is never used**.

| Factory | Hidden risk |
|---|---|
| `newFixedThreadPool` | unbounded queue |
| `newCachedThreadPool` | unbounded threads |
| `newSingleThreadExecutor` | unbounded queue |
| `newScheduledThreadPool` | a task that throws is **not rescheduled** |

| Rejection policy | Effect |
|---|---|
| `AbortPolicy` (default) | throws |
| `CallerRunsPolicy` | the submitter does it: slows intake |
| `DiscardPolicy` / `DiscardOldestPolicy` | silently loses work |

---

## 4. The journey

**Naive:** `new Thread` per request.

**Better:** `Executors.newFixedThreadPool`.

**Production:** an explicit `ThreadPoolExecutor` with bounded queue, named threads, a chosen rejection policy, metrics on queue size, and graceful shutdown. Use **separate pools** for work with different speeds, so slow calls cannot starve fast ones.

---

## 5. Watch it happen

Seven blocking tasks on a pool of core 2, max 4, queue 2. Predict the thread and queue counts after each before reading the output.

---

## 6. Shutdown

```java
pool.shutdown();                                   // no new tasks, finish the rest
if (!pool.awaitTermination(30, TimeUnit.SECONDS))
    pool.shutdownNow();                            // interrupt the stragglers
```

---

## 7. Traps

| Trap | Effect |
|---|---|
| `submit` and ignore the `Future` | failures vanish |
| A task waiting on another task in the same pool | **pool deadlock** |
| A new pool per request | thread leak |
| `ThreadLocal` left set | leaks into the next task |
| Never shutting down | the JVM does not exit |

---

## 8. Interview questions

**Q1. Explain the constructor parameters.**
Core, max, keep-alive, unit, queue, thread factory, rejection handler.

**Q2. `execute` against `submit`?**
`execute` passes an uncaught exception to the handler; `submit` stores it in the Future.

**Q3. What happens when the queue is full and all threads busy?**
The rejection policy.

---

## 9. Cheat-sheet

> - core → queue → max → reject
> - Bound the queue
> - Handle Future failures
> - Shut down gracefully
> - **#1 trap:** unbounded queue behind `Executors` factories

---

## 10. Try it yourself

1. Change the queue to unbounded and rerun the first part. How many threads? *(2.)*
2. Write a `ThreadFactory` that names threads `orders-1`, `orders-2`.
3. Create the pool deadlock with a pool of 1, and fix it.
