# L085 · Connection Pools

| | |
|---|---|
| **Module** | Databases and SQL |
| **Level** | core |
| **Code** | [`L085_ConnectionPools.py`](./L085_ConnectionPools.py) · `./run.sh 85` |

---

## 1. The problem in plain words

Opening a database connection costs a TCP handshake, TLS, login and server memory. A **pool** keeps a few open and lends them out.

## 2. How it behaves

```
borrow → use → return        all busy → wait up to a timeout → fail
```

## 3. How big?

Bigger is **not** faster. The database has a limited number of cores and disks; extra concurrent queries only queue inside it and contend.

A starting point often quoted for HikariCP with PostgreSQL: `cores × 2 + effective spindles`. Then measure.

**Little's law:** connections in use = queries per second × seconds per query. 200 q/s × 0.01 s = 2.

Count **all instances**: 20 pods × pool 30 = 600 connections, more than many databases accept.

## 4. Settings that matter

| Setting | Why |
|---|---|
| Acquire timeout | fail fast instead of piling up threads |
| Max lifetime | recycle before the network or server cuts it |
| Leak detection | log connections held too long |

## 5. Why the pool runs out

A connection held during a remote HTTP call · a long transaction · a leak on an error path · a slow query after data grew.

## 6. Cheat-sheet

> - Small pool, short hold times
> - Instances × pool ≤ database limit
> - No network calls inside a transaction
> - **#1 trap:** raising the pool size to cure slow queries

## 7. Try it yourself

1. Why does pool exhaustion look like a slow application everywhere?
2. Compute the pool for 500 q/s at 40 ms.
3. What does a proxy such as PgBouncer add?
