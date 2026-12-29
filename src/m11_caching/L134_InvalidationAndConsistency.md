# L134 · Invalidation and Consistency

| | |
|---|---|
| **Module** | Caching and Redis |
| **Level** | advanced |
| **Code** | [`L134_InvalidationAndConsistency.java`](./L134_InvalidationAndConsistency.java) · `./run.sh 134` |

---

## 1. The problem in plain words

The data lives in two places and you cannot update both at the same instant. Somewhere there is a window where the cache is wrong. The job is to make it **short and bounded**.

## 2. The usual rule

Write the database, **then delete** the cache key.

## 3. The race that remains

```
reader: cache miss, reads version 1 from the DB … (pauses)
writer: writes version 2, deletes the key
reader: … now stores version 1 in the cache
```

The cache is stale until something removes it, which without a TTL means **for ever**.

## 4. Defences

| Defence | Idea |
|---|---|
| **TTL** | bounds every mistake; always have one |
| Versioned writes | the cache refuses an older version |
| Delayed second delete | delete again shortly afterwards |
| Lease | only the holder of the miss token may fill |
| Change data capture | invalidate from the database's log, so no write path is missed |

## 5. In real backend work

Invalidate **after commit** (`@TransactionalEventListener`): deleting inside the transaction lets another reader refill the old row before you commit. Decide per data type how stale is acceptable, and read directly from the database where the answer must be exact.

## 6. Traps

| Trap | Effect |
|---|---|
| Update the cache, then the DB fails | cache holds data that never existed |
| One write path that skips invalidation (admin script) | mysterious staleness |
| Many derived keys (lists, counts) | you forget one |
| Assuming a delete cannot fail | retry it, or rely on CDC |

## 7. Interview questions

**Q1. Strong consistency with a cache?** It needs coordination on every read or write and gives up much of the benefit. Usually bypass the cache instead.

**Q2. How do you invalidate list pages?** Put a version number in their keys and bump it.

**Q3. Delete or update?** Delete: it is idempotent and order-independent.

## 8. Cheat-sheet

> - Commit, then delete
> - TTL as the safety net
> - Versions beat late writers
> - **#1 trap:** the slow reader

## 9. Try it yourself

1. Add a TTL with an injected clock.
2. Why does the versioned cache keep a marker after invalidation?
