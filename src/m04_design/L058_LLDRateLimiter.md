# L058 · LLD: Rate Limiter

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | core |
| **Asked in interviews** | very often, as LLD and as system design |
| **Code** | [`L058_LLDRateLimiter.java`](./L058_LLDRateLimiter.java) · `./run.sh 58` |

> **Stop.** 30 minutes: an interface, a token bucket, one limit per user, thread-safe.

Here it is about the **classes** inside one process. The distributed version is in SYSTEMDESIGNMASTER.

---

## 1. The problem in plain words

At most 100 requests per minute per user. Whoever asks more often is refused, with a hint when it works again.

**Questions:** per user, IP or API key? Are short bursts allowed? Exact, or is approximately enough? One server or many? What happens if the limiter itself fails: let through, or block?

---

## 2. Mental model

A bucket with coins. Every request costs one coin. A new coin drops in every 100 ms until the bucket is full. Empty means: wait.

---

## 3. The four algorithms

| Algorithm | Memory per user | Exact? | Burst |
|---|---|---|---|
| **Fixed window** | 1 counter | no: up to **double** at the border | at the border |
| **Sliding log** | every request | yes | up to the limit |
| **Sliding counter** | 2 counters | nearly | up to the limit |
| **Token bucket** | 2 numbers | yes, for its own rule | up to the capacity, on purpose |

**Default answer:** token bucket. Little memory, allows normal bursts, and has two understandable settings.

---

## 4. The design

```
RateLimiter (registry) ──per key──► Limiter (interface)
   │  thread safety, clock,             ├── FixedWindow
   │  forgetting idle keys              ├── SlidingLog
   └──► Supplier<Limiter> (factory)     ├── SlidingCounter
                                        └── TokenBucket
```
Two decisions worth explaining:

1. **The algorithm knows no threads.** The registry makes each key safe with `ConcurrentHashMap.compute`. So the four classes stay simple.
2. **The return value is not a `boolean`** but `Decision(allowed, retryAfterMs)`. The caller needs the time for the header `Retry-After`.

---

## 5. The core of the token bucket

```java
long fresh = (now - lastRefill) / msPerToken;
tokens = min(capacity, tokens + fresh);
lastRefill += fresh * msPerToken;      // NOT = now
```
- **No timer.** Refilling is computed on access. A million users need no threads.
- **Keep the remainder.** With `lastRefill = now` at every refill, the started part is lost each time: asking every 30 ms gives a token only every 120 ms instead of 100. And if you set it on **every** access, even when no token was added, such a user **never** gets a new token.

---

## 6. Watch it happen

- 10 requests at 990 ms and 10 at 1010 ms: the fixed window lets 20 through within 20 ms.
- The bucket says "in 70 ms", and at exactly that moment it works, not one earlier.
- 16 threads, 1000 requests per user: exactly 100 pass.
- Deleting an **empty** bucket would give the user a full one. Only a full bucket may be forgotten.

---

## 7. Traps

| Trap | Effect |
|---|---|
| `get`, check, `put` on a `ConcurrentHashMap` | race: more than allowed; use `compute` |
| One lock for all users | everyone waits for everyone |
| Never deleting keys | memory grows with every IP address |
| `currentTimeMillis` jumping back | negative time; use `nanoTime` inside one process |
| `Retry-After` of the sliding counter | only an estimate: the old window still counts a little at that moment |
| Slow work inside `compute` | blocks other keys in the same bin |

---

## 8. Interview questions

**Q1. Leaky bucket against token bucket?**
The leaky bucket sends requests out at a constant speed (a queue that drips). It smooths. The token bucket lets bursts through and limits only the average.

**Q2. How does it work with 20 servers?**
A shared counter in Redis, changed atomically with a Lua script. Or each server gets a twentieth of the limit: no network, but inexact when the load is uneven.

**Q3. Different limits per customer?**
The factory gets the key: `Function<String, Limiter>`. The limits come from configuration.

**Q4. Which HTTP answer?**
`429 Too Many Requests` with `Retry-After`.

---

## 9. Cheat-sheet

> - Token bucket: capacity = burst, refill = average
> - Compute on access, keep the remainder
> - `compute` per key; delete idle keys
> - **#1 trap:** the window border of the fixed window

---

## 10. Try it yourself

1. Change `lastRefill += ...` to `lastRefill = now` and run. Which check fails, and what number do you get? *(The "10 s at 10 per second" one: with requests every 30 ms, a token is given only every 120 ms.)*
2. Add `tryAcquire(int cost)`: expensive requests cost more. What if `cost > capacity`? *(It can never succeed: throw an exception.)*
3. Two rules at the same time: 10 per second **and** 1000 per day. Why must you not simply call one after the other? *(If the second refuses, the first has already taken a token.)*
