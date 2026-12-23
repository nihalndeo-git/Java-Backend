# L039 · Semaphores, Latches and Barriers

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | core |
| **Asked in interviews** | often |
| **Code** | [`L039_SemaphoresLatchesAndBarriers.java`](./L039_SemaphoresLatchesAndBarriers.java) · `./run.sh 39` |

---

## 1. The problem in plain words

Not every coordination problem is "one at a time". Sometimes it is "at most three", "wait until everything has started", or "nobody continues until all arrive".

---

## 2. Mental model

| Tool | Everyday |
|---|---|
| **Semaphore** | a car park with 3 spaces |
| **CountDownLatch** | a launch countdown |
| **CyclicBarrier** | friends waiting at each checkpoint on a walk |
| **Phaser** | the same walk where people may join or leave |

---

## 3. Comparison

| | Semaphore | CountDownLatch | CyclicBarrier |
|---|---|---|---|
| Counts | permits | events left | threads arrived |
| Who waits | those wanting a permit | those calling `await` | the arriving threads |
| Reusable | yes | **no** | yes |
| Typical use | limit concurrency | start-up, tests | parallel phases |

---

## 4. Uses in a backend

- Semaphore as a **bulkhead**: at most 20 calls to a slow partner.
- Latch to hold test threads at a start line and release them together.
- With virtual threads, semaphores replace "pool size" as the limit.

---

## 5. Watch it happen

Twenty tasks, ten threads, three permits: the peak is three. Releasing a permit you never acquired silently raises the limit.

---

## 6. Traps

| Trap | Effect |
|---|---|
| `release` not in `finally` | permits leak until everything stops |
| `release` without `acquire` | the limit grows |
| `countDown` skipped by an exception | `await` hangs; put it in `finally`, and use a timeout |
| One barrier party dies | the others get `BrokenBarrierException` |
| Binary semaphore used as a lock | no ownership, not reentrant |

---

## 7. Interview questions

**Q1. Semaphore against lock?**
A lock is owned by one thread; a semaphore counts permits that any thread may release.

**Q2. Latch against barrier?**
Latch: others wait for events, once. Barrier: the threads wait for one another, repeatedly.

**Q3. Run three tasks, then a fourth?**
A latch, or `CompletableFuture.allOf(...).thenRun(...)`.

---

## 8. Cheat-sheet

> - Semaphore limits, latch waits, barrier meets
> - Always `finally`, always timeouts
> - **#1 trap:** leaked permits

---

## 9. Try it yourself

1. Use `tryAcquire` to reject instead of waiting.
2. Release 100 threads at once with a latch and find a race from lesson 28.
3. Simulate matrix rows processed in two phases with a barrier.
