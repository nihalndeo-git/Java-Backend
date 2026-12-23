# L041 · ThreadLocal

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | advanced |
| **Asked in interviews** | often |
| **Code** | [`L041_ThreadLocal.java`](./L041_ThreadLocal.java) · `./run.sh 41` |

---

## 1. The problem in plain words

Every layer of a request wants the current user and trace id. Passing them through every method is tedious. A `ThreadLocal` is a variable with **one value per thread**.

---

## 2. Mental model

A personal locker at work. Convenient, until the next shift gets your locker with your things still in it.

---

## 3. Under the hood

Each `Thread` holds its own map from `ThreadLocal` to value. The key is weakly referenced, the value is **not**: on a long-lived thread the value stays until `remove()`.

---

## 4. Where it is used

- Security context and transaction context in Spring.
- Log context (the MDC) for trace ids.
- Reusing non-thread-safe objects. For dates, prefer the immutable `DateTimeFormatter`.

---

## 5. The journey

**Naive:** a static field for the current user: all requests overwrite each other.

**Better:** `ThreadLocal`.

**Production:** set and **remove in `finally`** at one place (a filter); copy context explicitly when handing work to another thread. Newer Java offers **scoped values** for this, final in Java 25.

---

## 6. Watch it happen

A pooled thread serves "ana", then an anonymous request, which sees "ana". That is a real class of security bug.

---

## 7. Traps

| Trap | Effect |
|---|---|
| No `remove` | data leak and memory leak |
| Expecting it in `@Async` or `CompletableFuture` | different thread |
| `InheritableThreadLocal` with pools | copied only at thread creation |
| Expensive objects per virtual thread | millions of copies |
| Hidden dependencies | code is hard to test |

---

## 8. Interview questions

**Q1. How does it work?**
A map inside each thread, keyed by the ThreadLocal.

**Q2. How can it leak?**
Pooled threads keep values alive.

**Q3. How do you pass a trace id to an executor?**
Wrap the task: capture, set, run, clear.

---

## 9. Cheat-sheet

> - One value per thread
> - set … finally remove
> - Does not cross threads
> - **#1 trap:** pools reuse threads

---

## 10. Try it yourself

1. Write `Runnable wrap(Runnable)` that carries `traceId` to a pool.
2. Add the leak check from lesson 24 to prove `remove` frees memory.
3. Replace the ThreadLocal formatter with `DateTimeFormatter`.
