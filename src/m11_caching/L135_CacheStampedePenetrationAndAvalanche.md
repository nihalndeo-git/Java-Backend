# L135 · Cache Stampede, Penetration and Avalanche

| | |
|---|---|
| **Module** | Caching and Redis |
| **Level** | advanced |
| **Code** | [`L135_CacheStampedePenetrationAndAvalanche.java`](./L135_CacheStampedePenetrationAndAvalanche.java) · `./run.sh 135` |

---

## 1. The problem in plain words

A cache protects the database. These three failures are the moments the protection disappears.

| Failure | What happens | Main fixes |
|---|---|---|
| **Stampede** | one hot key expires, thousands reload it at once | single flight, early refresh |
| **Penetration** | requests for keys that do not exist always reach the DB | cache "not found", Bloom filter |
| **Avalanche** | many keys expire together, or the cache dies | TTL jitter, replicas, load shedding |

## 2. Single flight

The first caller loads; everyone else waits for **that** result. In one process a map of futures does it. Across instances use a short lock, or serve the stale value while one worker refreshes.

## 3. Negative caching

Store "there is no user 999" with a **short** TTL, and remove it when that user is created.

## 4. Jitter

`ttl = base + random(0 … base/10)` spreads expiry out.

## 5. In real backend work

Caffeine's `refreshAfterWrite` and Spring's `@Cacheable(sync = true)` help within one instance. Also protect the database itself: connection pool limits and timeouts mean a cache outage degrades the service instead of destroying it.

## 6. Traps

| Trap | Effect |
|---|---|
| Lock with no timeout | a dead loader blocks everyone |
| Caching errors like real answers | the failure outlives the outage |
| Warming every key at startup with one TTL | a scheduled avalanche |
| Rejecting nothing for random ids | cheap way to attack you |

## 7. Interview questions

**Q1. The cache cluster restarts at peak. What now?** Limit traffic to the database, warm the hottest keys first, ramp up.

**Q2. Why can a Bloom filter help?** It says "definitely not present" cheaply; false positives only cost a normal lookup.

## 8. Cheat-sheet

> - Stampede: one loader
> - Penetration: cache the absence
> - Avalanche: jitter
> - **#1 trap:** identical TTLs

## 9. Try it yourself

1. Serve stale data while refreshing.
2. Remove a failed future from the map so the next caller retries.
