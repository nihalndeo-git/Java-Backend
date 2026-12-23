# L036 · Sizing Thread Pools

| | |
|---|---|
| **Module** | Concurrency |
| **Level** | advanced |
| **Asked in interviews** | often |
| **Code** | [`L036_SizingThreadPools.java`](./L036_SizingThreadPools.java) · `./run.sh 36` |

---

## 1. The problem in plain words

`newFixedThreadPool(???)`. Too few and requests queue while CPUs idle; too many and you waste memory and overload whatever you call.

---

## 2. Mental model

Waiters who spend most of their time waiting for the kitchen can each serve many tables. Cooks cannot outnumber the stoves.

---

## 3. The rules

| Work | Threads |
|---|---|
| **CPU-bound** | about the number of cores |
| **IO-bound** | cores × target utilisation × (1 + wait / compute) |

Cross-check with **Little's law**: threads busy = arrival rate × time each holds one. 500 requests/s × 0.1 s = 50.

The formula gives a **starting point**. Then load test.

---

## 4. The journey

**Naive:** 500, "to be safe".

**Better:** apply the formula.

**Production:** measure wait and compute, respect **downstream limits** (database pool, a partner's rate limit), separate pools per kind of work, and watch queue depth and latency.

---

## 5. Watch it happen

For sleeping tasks, 200 threads finish many times faster than one per core. For computing tasks, eight times more threads is no help. And with only 10 connections, 200 threads behave like 10.

**Starting threads is not free.** With 20 ms tasks, an earlier version of this program took about 310 ms on 14 threads and still about 165 ms on 200, although the waiting itself needs only 20 ms: most of that time went on creating the threads. Pools exist so that you pay this once.

---

## 6. Containers

`availableProcessors()` follows the container's CPU limit on modern JVMs. A limit of 0.5 CPU reports 1, and common pools shrink to match. Check what your service actually sees.

---

## 7. Traps

| Trap | Truth |
|---|---|
| Sizing for average load | peaks and slow dependencies matter |
| One pool for everything | one slow dependency takes every thread |
| Raising pool size when the database is slow | more load on the database |
| Copying numbers between services | the wait ratio differs |

---

## 8. Interview questions

**Q1. How many threads for a CPU-bound task on 8 cores?**
About 8 (some add one).

**Q2. Calls wait 200 ms on an API and compute 5 ms. Pool for 100 requests/s?**
About 100 × 0.205 ≈ 21 busy on average; add headroom for bursts and slowness.

**Q3. Do virtual threads remove the question?**
You stop pooling threads, but you still limit concurrency to the scarce resource.

---

## 9. Cheat-sheet

> - CPU: cores. IO: cores × (1 + W/C)
> - Little's law to sanity check
> - Smallest limit wins
> - **#1 trap:** ignoring the database pool

---

## 10. Try it yourself

1. Make the waiting tasks 20 ms. Why does the big pool gain so much less? *(Creating 200 threads now costs more than the wait it saves.)*
2. Set semaphore permits to 50 and predict the time.
3. For your own service, estimate wait and compute from logs.
