# L136 · Redis Data Structures

| | |
|---|---|
| **Module** | Caching and Redis |
| **Level** | core |
| **Code** | [`L136_RedisDataStructures.java`](./L136_RedisDataStructures.java) · `./run.sh 136` |

---

## 1. The problem in plain words

Redis is more than `get` and `set`: it gives you **data structures on a server**. Picking the right one often replaces a lot of code.

## 2. The types

| Type | Commands | Use |
|---|---|---|
| String | `SET`, `INCR` | cache, counters |
| Hash | `HSET`, `HGETALL` | an object's fields |
| List | `LPUSH`, `BRPOP` | simple queues, recent items |
| Set | `SADD`, `SINTER` | unique members, tags |
| **Sorted set** | `ZADD`, `ZRANGE … REV` | leaderboards, schedules, sliding windows |
| Bitmap | `SETBIT`, `BITCOUNT` | one yes/no per numbered user |
| HyperLogLog | `PFADD`, `PFCOUNT` | approximate unique count in about 12 KB |
| Stream | `XADD`, `XREADGROUP` | a log with consumer groups |

## 3. Why it is fast, and the catch

Data is in memory, and commands run **one at a time** on a single thread, so each is atomic. The catch: one slow command stalls everyone. Never run `KEYS *` in production; use `SCAN`.

## 4. Atomic groups

`INCR` is atomic; `GET` then `SET` is not. Use `MULTI`/`EXEC`, `WATCH` for optimistic locking, or a **Lua script**. **Pipelining** saves round trips but is not a transaction.

## 5. Traps

| Trap | Effect |
|---|---|
| Huge single key | slow commands, hard to spread across a cluster |
| `HGETALL` on a million fields | everything waits |
| `INCR` then `EXPIRE` separately | a crash in between leaves the key for ever |
| No key naming scheme | nobody dares delete anything |

## 6. Interview questions

**Q1. What is inside a sorted set?** A hash for member to score, and a skip list for order: updates are O(log n).

**Q2. Count daily active users in little memory?** Bitmap if ids are dense; HyperLogLog if approximate is fine.

## 7. Cheat-sheet

> - Sorted set for anything ranked or timed
> - Single thread: atomic, and blockable
> - `SCAN`, not `KEYS`
> - **#1 trap:** the giant key

## 8. Try it yourself

1. Return a player's rank.
2. Build a delayed queue with timestamps as scores.
