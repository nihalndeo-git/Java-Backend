# L042 · Virtual Threads

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | advanced |
| **Asked in interviews** | very often for Java 21 roles |
| **Code** | [`L042_VirtualThreads.java`](./L042_VirtualThreads.java) · `./run.sh 42` |

---

## 1. The problem in plain words

A request that waits on a database keeps an operating system thread idle. You run out of threads long before CPU. Asynchronous code solves it, at the price of readability.

---

## 2. Mental model

A few taxis (**carriers**), thousands of passengers. A passenger who stops to shop gets out; the taxi takes someone else.

---

## 3. Under the hood

A virtual thread is managed by the JVM. When it blocks, its stack is saved on the heap and it is **unmounted**; the carrier runs another. When the data arrives it is mounted again, perhaps on a different carrier.

| | Platform | Virtual |
|---|---|---|
| Managed by | OS | JVM |
| Cost | ~1 MB stack reserved | small, grows as needed |
| How many | thousands | millions |
| Pool them? | yes | **no** |

**Pinning:** in Java 21, blocking inside `synchronized` or in native code keeps the carrier occupied. Java 24 removed the `synchronized` case.

---

## 4. The journey

**Before:** small pool, or callbacks and reactive pipelines.

**Now:** one virtual thread per task, plain blocking code, readable stack traces.

**Production:** limit scarce resources with semaphores or connection pools, avoid heavy `ThreadLocal`s, check libraries for pinning. Spring Boot can enable them with `spring.threads.virtual.enabled=true`.

---

## 5. Watch it happen

10,000 waiting tasks: about 5 seconds on 200 threads, a fraction of a second on virtual ones. For computing tasks, no gain.

---

## 6. Traps

| Trap | Truth |
|---|---|
| "Faster" | higher **throughput** for waiting work, same latency per call |
| Pooling virtual threads | defeats the design |
| Unlimited concurrency to a database | the pool or database is the limit |
| CPU-heavy work | use platform threads sized to cores |

---

## 7. Interview questions

**Q1. Virtual against platform thread?**
Scheduled by the JVM onto carriers, against mapped one to one to OS threads.

**Q2. When do they not help?**
CPU-bound work, or when a small resource is the bottleneck.

**Q3. Do they replace reactive programming?**
For most request-per-thread services; reactive still offers stream backpressure operators.

---

## 8. Cheat-sheet

> - One per task, never pooled
> - Cheap to block
> - Guard resources with semaphores
> - **#1 trap:** expecting CPU speed-up

---

## 9. Try it yourself

1. Raise to 100,000 waiting tasks.
2. Put the sleep inside `synchronized(new Object())` and compare on Java 21.
3. Print `Thread.currentThread()` before and after a sleep. Did the carrier change?
