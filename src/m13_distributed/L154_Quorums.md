# L154 · Quorums

| | |
|---|---|
| **Module** | Distributed Systems |
| **Level** | advanced |
| **Code** | [`L154_Quorums.java`](./L154_Quorums.java) · `./run.sh 154` |

---

## 1. The problem in plain words

With several copies, how many must answer before you trust a write or a read? Too few and you read old data; too many and one dead node stops you.

## 2. The rule

With **N** replicas, a write waiting for **W** and a read asking **R**: if **R + W > N**, every read set overlaps every write set, so at least one answer is current. Version numbers tell which.

| N=3 | Writes survive | Reads survive | Character |
|---|---|---|---|
| W=3, R=1 | 0 down | 2 down | fast reads |
| **W=2, R=2** | 1 down | 1 down | balanced |
| W=1, R=1 | 2 down | 2 down | fast, may be stale |

## 3. Repairing copies

**Read repair** updates stale replicas seen during a read. **Hinted handoff** holds a write for a node that is down. **Anti-entropy** compares replicas in the background, often with Merkle trees.

## 4. Limits

Overlap is not linearizability. Concurrent writes, a partly failed write, or a **sloppy quorum** (accepting stand-in nodes) can still show surprises.

## 5. In real backend work

Cassandra's `QUORUM` and `LOCAL_QUORUM` are these numbers. Majority quorums also underpin consensus: 3 nodes tolerate 1 failure, 5 tolerate 2.

## 6. Traps

| Trap | Effect |
|---|---|
| Even number of voters | no extra tolerance over one fewer |
| Assuming a failed write did not happen | some replicas may have it |
| Cross-region quorum on every request | latency of the far region |

## 7. Interview questions

**Q1. N=5, W=3. Smallest safe R?** 3.

**Q2. Why not W=N?** One slow or dead node blocks all writes.

## 8. Cheat-sheet

> - R + W > N
> - Majority of 2f+1 tolerates f
> - Versions pick the winner
> - **#1 trap:** quorum is not transactions

## 9. Try it yourself

1. Add read repair.
2. Check every W and R for N=5.
