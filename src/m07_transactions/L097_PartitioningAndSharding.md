# L097 · Partitioning and Sharding

| | |
|---|---|
| **Module** | Transactions and Storage |
| **Level** | advanced |
| **Code** | [`L097_PartitioningAndSharding.java`](./L097_PartitioningAndSharding.java) · `./run.sh 97` |

---

## 1. The problem in plain words

One machine cannot hold or write everything. **Partitioning** splits a table; **sharding** puts the parts on different machines.

## 2. Ways to split

| By | Good | Bad |
|---|---|---|
| Range (date, id) | range queries, cheap dropping of old data | new data hits one part |
| Hash of key | even spread | range queries hit all parts |
| Directory (lookup table) | move tenants freely | the table must be available |

## 3. Choosing the key

Pick what most queries filter by, with many distinct values and even load: `tenant_id` or `user_id` are common. Queries without it go to **every** shard; joins and transactions across shards become hard.

## 4. Before sharding

Indexes, query fixes, caching, a bigger machine, read replicas, and partitioning within one database. Sharding is hard to undo.

## 5. In real backend work

Start with declarative partitioning by date to drop old data cheaply. Note that in PostgreSQL a unique constraint on a partitioned table must include the partition key. For sharding, tools such as Vitess or Citus route queries so the application need not.

---

## 6. Traps

| Trap | Effect |
|---|---|
| Auto-increment ids on each shard | duplicates |
| Query without the shard key | fans out to all |
| One tenant far larger than others | hot shard |
| Resharding left unplanned | painful migration under load |

---

## 7. Interview questions

**Q1. Partitioning against sharding?**
Partitions live in one database server; shards are on different ones.

**Q2. How do you reshard without downtime?**
Many logical shards from the start, move some to new machines: copy, follow changes, switch.

**Q3. Cross-shard reporting?**
Feed an analytics store and query that.

---

## 8. Cheat-sheet

> - Key decides everything
> - Range: scans, hot end · hash: even, no ranges
> - Avoid cross-shard work
> - **#1 trap:** sharding by timestamp for a write-heavy table

## 9. Try it yourself

1. Add a fifth shard with `hash % n`: how many rows move?
2. How do you split one huge tenant?
3. Where do unique constraints stop working?
