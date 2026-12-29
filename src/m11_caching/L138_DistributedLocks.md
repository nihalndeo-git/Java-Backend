# L138 · Distributed Locks

| | |
|---|---|
| **Module** | Caching and Redis |
| **Level** | advanced |
| **Code** | [`L138_DistributedLocks.java`](./L138_DistributedLocks.java) · `./run.sh 138` |

---

## 1. The problem in plain words

Several servers, one job that only one may do at a time. `synchronized` stops at the edge of a single process, so the lock has to live somewhere shared.

## 2. The Redis lock

```
SET lock:report <random-token> NX PX 30000
```

`NX`: only if absent. `PX`: expires, so a dead owner cannot hold it for ever. Release **only if the token is still yours**, atomically, with a Lua script:

```lua
if redis.call("get", KEYS[1]) == ARGV[1] then return redis.call("del", KEYS[1]) end
```

## 3. The hole

A holder pauses (long GC, slow network) past the expiry. Someone else takes the lock. Now **two** believe they hold it. No expiry time fixes this.

## 4. Fencing tokens

The lock service gives an **increasing number** with each grant. The protected resource rejects any number lower than one it has already seen. The stale holder's write fails.

## 5. Choosing

| Purpose | Use |
|---|---|
| Efficiency: avoid doing work twice | a simple Redis lock |
| **Correctness**: two holders would corrupt data | a database constraint or row lock, or etcd / ZooKeeper **with** fencing |

Redlock, which locks several independent Redis nodes, is debated exactly on this point: it relies on timing.

## 6. In real backend work

Often you need no lock: `UPDATE … WHERE version = ?`, a unique index, or one consumer per partition. For scheduled jobs, ShedLock is a common library.

## 7. Traps

| Trap | Effect |
|---|---|
| `DEL` without checking the token | you release someone else's lock |
| `SETNX` then `EXPIRE` | a crash between them locks for ever |
| TTL shorter than the job | overlap is certain |

## 8. Interview questions

**Q1. Why a random token?** To prove ownership at release.

**Q2. Can a lock alone guarantee mutual exclusion here?** Not with expiry and unbounded pauses; the resource has to check too.

## 9. Cheat-sheet

> - `SET NX PX` + token
> - Compare and delete atomically
> - Fence when correctness matters
> - **#1 trap:** assuming you still hold it

## 10. Try it yourself

1. Add lock renewal, and explain why it does not remove the hole.
2. Replace the lock with a version column.
