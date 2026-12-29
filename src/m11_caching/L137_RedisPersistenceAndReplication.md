# L137 · Redis Persistence and Replication

| | |
|---|---|
| **Module** | Caching and Redis |
| **Level** | advanced |
| **Code** | [`L137_RedisPersistenceAndReplication.java`](./L137_RedisPersistenceAndReplication.java) · `./run.sh 137` |

---

## 1. The problem in plain words

Redis keeps data in memory. What survives a restart or a dead server depends on what you configured, and the default answer is often "not everything".

## 2. Persistence

| | RDB snapshot | AOF (append-only file) |
|---|---|---|
| What | whole dataset at intervals | every write command |
| Loss window | since the last snapshot | `always`, `everysec` (about a second), or `no` |
| Restart | fast | slower (the file is rewritten to stay small) |

Many setups use both. A pure cache may use neither.

## 3. Replication and failover

Replication is **asynchronous**: the primary answers before replicas have the write. A failover can therefore **lose acknowledged writes**. `WAIT` narrows the window but does not make Redis strongly consistent.

## 4. Two ways to run more than one node

| | Sentinel | Cluster |
|---|---|---|
| Gives | automatic failover | sharding **and** failover |
| Data | one full copy per node | split over **16,384 hash slots** |

A key's slot is `CRC16(key) mod 16384`. Multi-key commands need keys in the same slot; a **hash tag** `{user42}:cart` and `{user42}:profile` forces that.

## 5. In real backend work

Ask first: is this a cache (losing it is fine) or a store (it is not)? For a store, decide the loss you accept and test a failover. Leave memory headroom: snapshots fork the process.

## 6. Traps

| Trap | Effect |
|---|---|
| Believing a replica is a backup | a `FLUSHALL` replicates too |
| One hash tag for everything | one node does all the work |
| Never testing restore | the backup may not work |

## 7. Interview questions

**Q1. Can Redis lose data after saying OK?** Yes: between fsyncs, or on failover.

**Q2. Why slots rather than `hash mod nodes`?** Slots can move between nodes a few at a time.

## 8. Cheat-sheet

> - RDB: points in time · AOF: every write
> - Replication is async
> - Cluster: 16,384 slots
> - **#1 trap:** treating it as durable by default

## 9. Try it yourself

1. Add `everysec` behaviour to the simulation.
2. Which slot do `{a}x` and `{a}y` share? Check with the program.
