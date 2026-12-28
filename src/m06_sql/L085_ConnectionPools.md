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

## 6. In real backend work

HikariCP is the Spring Boot default (maximum pool size 10, acquire timeout 30 s unless changed). Watch active, idle and **pending** connections; pending above zero for long means hold times or size are wrong.

---

## 7. Traps

| Trap | Effect |
|---|---|
| Remote call inside `@Transactional` | connections held while waiting |
| A request that needs two connections at once | pool deadlock under load |
| Open-session-in-view left on | connections held during response rendering |
| Autoscaling instances without recounting | database refuses connections |

---

## 8. Interview questions

**Q1. "Connection is not available, request timed out". What do you check?**
Pool metrics, long transactions, slow queries, leaks; the pool size last.

**Q2. Why can a smaller pool be faster?**
Less contention inside the database for CPU, locks and disk.

**Q3. What does a proxy pooler add?**
Many client connections share few database ones, useful with many instances.

---

## 9. Cheat-sheet

> - Small pool, short hold times
> - Instances × pool ≤ database limit
> - No network calls inside a transaction
> - **#1 trap:** raising the pool size to cure slow queries

## 10. Try it yourself

1. Why does pool exhaustion look like a slow application everywhere?
2. Compute the pool for 500 q/s at 40 ms.
3. What does a proxy such as PgBouncer add?
