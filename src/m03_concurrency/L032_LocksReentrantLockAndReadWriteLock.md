# L032 · Locks: ReentrantLock and ReadWriteLock

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | core |
| **Asked in interviews** | very often |
| **Code** | [`L032_LocksReentrantLockAndReadWriteLock.java`](./L032_LocksReentrantLockAndReadWriteLock.java) · `./run.sh 32` |

---

## 1. The problem in plain words

`synchronized` waits forever, cannot be interrupted while waiting, and lets only one reader in at a time. Sometimes you need more control.

---

## 2. Mental model

`synchronized` is a queue you cannot leave. `ReentrantLock` lets you glance at it and walk away. A read/write lock is a museum: many may look, but to rehang a painting the room must be empty.

---

## 3. Under the hood

| Feature | synchronized | ReentrantLock |
|---|---|---|
| release | automatic | you call `unlock` in `finally` |
| try / timeout | no | `tryLock` |
| interruptible wait | no | `lockInterruptibly` |
| fairness option | no | yes (slower) |
| several wait queues | one | `newCondition()` |

These are built on `AbstractQueuedSynchronizer`: an integer state changed by CAS plus a queue of parked threads. The same base supports semaphores and latches.

**ReadWriteLock:** many readers **or** one writer. Worth it only when reads are much more frequent **and** hold the lock long enough; otherwise its overhead loses.

**StampedLock** adds optimistic reads. It is **not reentrant**.

---

## 4. The pattern

```java
lock.lock();
try {
    // critical section
} finally {
    lock.unlock();
}
```

---

## 5. Watch it happen

Four readers of 100 ms each take about 400 ms with an exclusive lock and about 100 ms with a read lock. Upgrading read → write is refused; trying it with `lock()` would **deadlock** the thread against itself. Downgrading (take read while holding write, then release write) is allowed.

---

## 6. Traps

| Trap | Effect |
|---|---|
| `unlock` not in `finally` | one exception and the lock is held for ever |
| `lock()` inside `try` | `finally` may unlock a lock never taken |
| Read lock then write lock | self-deadlock |
| Fair lock by habit | much lower throughput |
| A read/write lock around a tiny read | slower than a plain lock |

---

## 7. Interview questions

**Q1. When ReentrantLock over synchronized?**
Timeouts, interruption, several conditions, or virtual threads on Java 21.

**Q2. How do you avoid deadlock with `tryLock`?**
If the second lock is unavailable, release the first, wait a random moment, retry.

**Q3. Can writers starve?**
They can under constant reading in some policies; fairness settings address it at a cost.

---

## 8. Cheat-sheet

> - lock; try; finally unlock
> - `tryLock` to avoid waiting forever
> - Read/write only for read-heavy, longer reads
> - No read → write upgrade
> - **#1 trap:** missing `finally`

---

## 9. Try it yourself

1. Write a bank transfer using `tryLock` on two accounts, retrying on failure.
2. Build a thread-safe cache with a read/write lock, then compare with `ConcurrentHashMap`.
3. Make the lock fair and time 1,000,000 lock/unlock pairs across 4 threads.
