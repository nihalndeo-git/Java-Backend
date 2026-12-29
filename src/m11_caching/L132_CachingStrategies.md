# L132 · Caching Strategies

| | |
|---|---|
| **Module** | Caching and Redis |
| **Level** | core |
| **Code** | [`L132_CachingStrategies.java`](./L132_CachingStrategies.java) · `./run.sh 132` |

---

## 1. The problem in plain words

The database is far away and busy. A **cache** keeps copies of answers close by. The strategy decides who fills it and when writes reach the database.

## 2. The patterns

| Pattern | Read miss | Write | Risk |
|---|---|---|---|
| **Cache-aside** | app loads from DB, fills cache | DB, then delete key | first read is slow; brief staleness |
| Read-through | cache loads it | with one of the below | cache needs to know the DB |
| Write-through | | cache and DB together | slower writes |
| **Write-behind** | | cache now, DB later | **data lost** if the cache dies |
| Write-around | | DB only | fresh data misses first |
| Refresh-ahead | reload hot keys before expiry | | wasted loads |

Cache-aside is the usual default.

## 3. Is it worth caching?

Good: read often, changed rarely, expensive to build, staleness acceptable. Bad: balances used for decisions, data read once.

Average latency = `hit × cache + (1 − hit) × (cache + db)`. With 1 ms cache and 50 ms database, a 90% hit rate gives 6 ms.

## 4. In real backend work

```java
@Cacheable(value = "product", key = "#id")
Product find(long id) { ... }

@CacheEvict(value = "product", key = "#product.id")
void update(Product product) { ... }
```

Name keys with a version (`product:v2:42`) so a changed shape cannot break new code. Always set a TTL, and keep working when the cache is down.

## 5. Traps

| Trap | Effect |
|---|---|
| No TTL | stale data for ever |
| Key missing the tenant or language | one user sees another's data |
| Cache used as the only copy | a restart loses it |
| Caching to hide a missing index | the miss is still slow |

## 6. Interview questions

**Q1. Local or shared cache?** Local is fastest but each instance differs; shared (Redis) is consistent across instances.

**Q2. Why delete instead of update on write?** Two writers can apply cache updates in the wrong order.

**Q3. What if Redis is down?** Fall back to the database, with a limit so it is not overwhelmed.

## 7. Cheat-sheet

> - Default: cache-aside + TTL
> - Write-behind is fast and lossy
> - Hit rate decides the value
> - **#1 trap:** incomplete keys

## 8. Try it yourself

1. Compute the latency at 99% hit rate. *(1.5 ms.)*
2. Add read-through to the program.
