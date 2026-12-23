# L027 · Threads and Their Lifecycle

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | basic |
| **Asked in interviews** | almost always |
| **Code** | [`L027_ThreadsAndTheirLifecycle.java`](./L027_ThreadsAndTheirLifecycle.java) · `./run.sh 27` |

---

## 1. The problem in plain words

A server handles many requests. If it finished one completely before looking at the next, everyone would wait for the slowest. A **thread** is an independent line of execution inside one program.

---

## 2. Mental model

Cooks in one kitchen: each follows their own recipe, and they share the fridge. Sharing the fridge is where all the trouble comes from.

---

## 3. Under the hood

A thread has its own **stack** and program counter; it shares the **heap**. The operating system's scheduler decides which run on which CPU core, and switching between them (**context switch**) costs time.

```
NEW ──start()──▶ RUNNABLE ⇄ BLOCKED / WAITING / TIMED_WAITING
                     │
                     └──▶ TERMINATED
```

| Method | Does |
|---|---|
| `start()` | creates the new thread, which then calls `run()` |
| `join()` | waits for it to finish |
| `interrupt()` | sets a flag; wakes blocking calls with an exception |
| `sleep()` | pauses the current thread, **keeping** any locks |

---

## 4. The journey

**Naive:** `new Thread(...)` per request. Under load: thousands of threads, memory gone, endless switching.

**Better:** a fixed **thread pool** (lesson 35).

**Production:** pools or virtual threads (lesson 42), named threads, timeouts, and a clean way to stop.

---

## 5. Cancellation

Java cannot safely kill a thread from outside. You ask; the thread cooperates:

```java
catch (InterruptedException e) {
    Thread.currentThread().interrupt();   // restore the flag
    return;                                // and stop
}
```

---

## 6. Watch it happen

`run()` executes on `main`: the classic mistake. Catching the interrupt leaves the flag **false**. An exception in a thread never reaches the code that started it.

---

## 7. Traps

| Trap | Truth |
|---|---|
| Calling `run()` | no new thread |
| Swallowing `InterruptedException` | the thread cannot be stopped |
| Expecting start order to be run order | the scheduler decides |
| `sleep` to "wait for" another thread | use `join`, latches or futures |
| Daemon thread writing a file | it may be cut off at exit |

---

## 8. Interview questions

**Q1. Process against thread?**
A process has its own memory; threads of one process share it.

**Q2. `Runnable` against extending `Thread`?**
`Runnable` separates the task from how it runs, and keeps your one superclass free.

**Q3. `sleep` against `wait`?**
`sleep` keeps locks; `wait` releases the monitor and must be called while holding it.

**Q4. How do you stop a thread?**
Interrupt it, and have it check.

---

## 9. Cheat-sheet

> - `start`, not `run`
> - Interrupt = request; restore the flag
> - Exceptions stay in their thread
> - **#1 trap:** unbounded thread creation

---

## 10. Try it yourself

1. Start three threads that print their names. Run several times and compare the order.
2. Remove the `isInterrupted` check from the spinning thread.
3. How many platform threads can you start before trouble? Try 5,000 sleeping ones and watch memory.
