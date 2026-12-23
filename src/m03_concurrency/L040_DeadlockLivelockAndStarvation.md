# L040 · Deadlock, Livelock and Starvation

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | core |
| **Asked in interviews** | almost always |
| **Code** | [`L040_DeadlockLivelockAndStarvation.java`](./L040_DeadlockLivelockAndStarvation.java) · `./run.sh 40` |

---

## 1. The problem in plain words

Thread 1 holds A and wants B. Thread 2 holds B and wants A. Both wait forever. No error, no CPU use, just silence.

---

## 2. Mental model

| Failure | Picture |
|---|---|
| **deadlock** | two cars nose to nose on a narrow bridge, neither reversing |
| **livelock** | two people stepping aside the same way again and again |
| **starvation** | never getting a turn at a busy counter |

---

## 3. The four conditions for deadlock

All must hold:
1. **mutual exclusion**
2. **hold and wait**
3. **no preemption**
4. **circular wait**

Break **any one**.

| Break | How |
|---|---|
| circular wait | **global lock order** |
| hold and wait | acquire all at once, or release and retry |
| no preemption | `tryLock` with timeout |
| mutual exclusion | immutable or lock-free data |

---

## 4. The journey

**Naive:** lock source then target.

**Better:** timeouts, so a hang becomes an error.

**Production:** one documented lock order (by id), hold locks briefly, never call unknown code while holding one; better still, avoid needing two.

---

## 5. Watch it happen

The naive version is forced into the trap with a latch and escapes only because of the 200 ms limit. Both fixes then run 4,000 opposite transfers and keep the total at 20,000.

---

## 6. Where else it happens

- **Database:** two transactions updating rows in opposite order. The database detects it and kills one; **retry** that transaction (module 7).
- **Thread pools:** tasks waiting for tasks in the same pool.
- **Connection pools:** each request holds one connection and waits for a second.
- **Services:** A calls B which calls back A on a bounded pool.

Finding one: thread dump (lesson 25).

---

## 7. Traps

| Trap | Truth |
|---|---|
| Retrying at once after `tryLock` fails | livelock; add randomness |
| Lock order by hash code alone | ties need a tie-breaker |
| "Rare, so ignore" | it arrives under load |

---

## 8. Interview questions

**Q1. Write code that deadlocks.**
Two threads, two locks, opposite order.

**Q2. How do you prevent it?**
Lock ordering first; timeouts as a safety net.

**Q3. Deadlock against livelock?**
Blocked, against busy and making no progress.

---

## 9. Cheat-sheet

> - Four conditions; break one
> - Order by id
> - Back off with randomness
> - **#1 trap:** nested locks in caller-chosen order

---

## 10. Try it yourself

1. Replace `tryLock` in `naive` with `lock` and take a thread dump.
2. Remove the sleep in `backingOff`. Does it still finish? How many retries?
3. Extend `ordered` to three accounts.
