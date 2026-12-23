# L034 · Producer and Consumer with BlockingQueue

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | core |
| **Asked in interviews** | very often |
| **Code** | [`L034_ProducerAndConsumerWithBlockingQueue.java`](./L034_ProducerAndConsumerWithBlockingQueue.java) · `./run.sh 34` |

---

## 1. The problem in plain words

One part of a program makes work faster than another can do it, at least some of the time. Put a safe queue between them, and make sure it cannot grow without limit.

---

## 2. Mental model

A conveyor belt of fixed length. When it is full the loader must wait: that waiting is **backpressure**.

---

## 3. Under the hood

| Behaviour when full/empty | Insert | Remove |
|---|---|---|
| throw | `add` | `remove` |
| special value | `offer` | `poll` |
| block | `put` | `take` |
| timeout | `offer(x, t, u)` | `poll(t, u)` |

| Queue | Notes |
|---|---|
| `ArrayBlockingQueue` | bounded, one lock |
| `LinkedBlockingQueue` | separate locks for ends; **unbounded unless you give a size** |
| `SynchronousQueue` | no capacity, direct hand-off |
| `PriorityBlockingQueue` | by priority, unbounded |
| `DelayQueue` | available after a delay |

---

## 4. The journey

**Naive:** a list, a lock and a busy loop.

**Better:** `wait`/`notify` by hand (lesson 33).

**Production:** a bounded `BlockingQueue`, a decided behaviour when full (block, reject, drop), and a clean shutdown.

---

## 5. Watch it happen

100,000 items pass three consumers while the queue never exceeds 100. One **poison pill** per consumer, placed behind the real work, stops them after it is done.

---

## 6. Traps

| Trap | Effect |
|---|---|
| Unbounded queue | memory grows until the process dies |
| One poison pill for three consumers | two never stop |
| Consumer thread dies on an exception | catch per item, or the queue fills |
| Work only in memory | lost on restart; use a durable broker (module 12) |
| `PriorityBlockingQueue` under constant load | low priority starves |

---

## 7. In a real backend

Log appenders, request buffering before a slow resource, the work queue inside every thread pool.

---

## 8. Interview questions

**Q1. What is backpressure?**
Slowing or refusing the producer when the consumer cannot keep up.

**Q2. `put` or `offer` in a web request?**
Usually a timed `offer`, returning an error, so request threads do not all block.

**Q3. How do you shut down consumers?**
Poison pills, or interrupt and drain.

---

## 9. Cheat-sheet

> - Always bound it
> - Decide: block, reject or drop
> - One pill each
> - **#1 trap:** `new LinkedBlockingQueue<>()` with no size

---

## 10. Try it yourself

1. Make consumers slow and print the queue size over time.
2. Drop the oldest item when full. Which call pattern does that?
3. Build a retry queue with `DelayQueue` and doubling delays.
