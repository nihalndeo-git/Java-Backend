# L144 · Kafka: Ordering, Offsets and Rebalancing

| | |
|---|---|
| **Module** | Messaging and Async Processing |
| **Level** | advanced |
| **Code** | [`L144_KafkaOrderingOffsetsAndRebalancing.java`](./L144_KafkaOrderingOffsetsAndRebalancing.java) · `./run.sh 144` |

---

## 1. The problem in plain words

Partitions keep order, but consumers crash, join and leave. **Offsets** say where to resume; **rebalancing** hands partitions to whoever is alive.

## 2. Offsets

The committed offset is the **next** message to read. Each group stores its own, in an internal topic.

| Commit style | Behaviour |
|---|---|
| Auto (timer) | easy; can lose or repeat around failures |
| `commitSync` after processing | safe, slower |
| `commitAsync` | faster; finish with a sync commit on shutdown |

**Lag** = latest offset − committed offset. It is the first number to watch.

## 3. Rebalancing

Triggered by members joining or leaving, or partitions being added. A consumer is judged dead if heartbeats stop, or if it takes longer than `max.poll.interval.ms` between polls. **Cooperative** rebalancing (and the newer consumer protocol) moves only what must move instead of stopping everyone.

## 4. What breaks order

- Processing one partition's records on several threads.
- Sending a failed message to a retry topic while later ones continue.
- Producer retries without idempotence (on by default in current clients).

## 5. In real backend work

Commit after processing, make handlers idempotent, keep processing per batch short, and use the revoke callback to commit before giving a partition up.

## 6. Traps

| Trap | Effect |
|---|---|
| Slow handler | evicted, partition moves, work repeats, repeats again |
| `auto.offset.reset=latest` on a new group | older messages are skipped |
| Offsets older than retention | silent jump according to that setting |

## 7. Interview questions

**Q1. A consumer dies mid-batch. What happens?** The partition is reassigned and resumes at the last commit, repeating the uncommitted part.

**Q2. Need order **and** parallelism?** Run different keys in parallel, each key serially.

## 8. Cheat-sheet

> - Commit = next to read
> - Watch lag
> - Rebalance means duplicates are possible
> - **#1 trap:** slow poll loop

## 9. Try it yourself

1. Commit every message instead of every five and compare duplicates.
2. Implement per-key serial executors.
