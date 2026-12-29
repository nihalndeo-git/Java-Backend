# L139 · Distributed Rate Limiting

| | |
|---|---|
| **Module** | Caching and Redis |
| **Level** | advanced |
| **Code** | [`L139_DistributedRateLimiting.java`](./L139_DistributedRateLimiting.java) · `./run.sh 139` |

---

## 1. The problem in plain words

"100 requests a minute per user" is easy on one server. With ten servers, each counting alone, a user gets 1,000.

## 2. Algorithms

| Algorithm | Memory | Behaviour |
|---|---|---|
| Fixed window | one counter | allows **twice** the limit around a boundary |
| Sliding log | one timestamp per request | exact, costly |
| Sliding window counter | two counters | close estimate |
| **Token bucket** | tokens + last time | steady rate with a controlled burst |

## 3. Making it distributed

Keep the state in Redis and change it **atomically** (`INCR`, or a Lua script that reads, refills and writes). Use the Redis server's time or one clock, not each server's.

## 4. Decisions to state

- **Key:** user, API key, IP or tenant?
- **When the limiter is down:** fail open (stay available) or fail closed (stay protected)? Login usually closed, reads usually open.
- **The answer:** `429` with `Retry-After`.
- **Where:** gateway for coarse limits, service for business limits.

## 5. At very large scale

A round trip per request costs time. Let each instance take tokens in small batches from the shared bucket, trading a little accuracy.

## 6. Traps

| Trap | Effect |
|---|---|
| Limiting only by IP | offices share one; attackers use many |
| `GET` then `SET` | concurrent requests slip through |
| Counter without expiry | memory grows for ever |
| Clients retrying at once on `429` | a synchronised wave |

## 7. Interview questions

**Q1. Why token bucket?** It is small and allows short bursts while holding the average.

**Q2. Where does the boundary problem come from?** Two windows count separately, however close the requests are.

## 8. Cheat-sheet

> - Shared state, atomic update
> - Token bucket by default
> - 429 + Retry-After
> - **#1 trap:** per-instance counters

## 9. Try it yourself

1. Implement the sliding window counter.
2. Compute `Retry-After` from the bucket's refill rate.
