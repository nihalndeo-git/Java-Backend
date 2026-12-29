# L152 · CAP and PACELC

| | |
|---|---|
| **Module** | Distributed Systems |
| **Level** | core |
| **Code** | [`L152_CAPAndPACELC.java`](./L152_CAPAndPACELC.java) · `./run.sh 152` |

---

## 1. The problem in plain words

Data is copied to two places and the link between them breaks. A write arrives at one side. **Accept it** (copies now disagree) or **refuse it** (unavailable)? There is no third answer.

## 2. CAP

During a network **Partition**, choose **Consistency** (every read sees the latest write) or **Availability** (every working node answers). Partitions happen, so "choose two of three" is misleading: P is not optional.

| | During a partition | Examples of the usual leaning |
|---|---|---|
| CP | minority side refuses | ZooKeeper, etcd |
| AP | all sides answer, repair later | Cassandra or Dynamo with low quorums |

Many systems are configurable per request.

## 3. PACELC

**E**lse, with no partition, choose **L**atency or **C**onsistency. Waiting for replicas costs time every day, not only during failures.

## 4. In real backend work

Decide **per operation**. A bank withdrawal or the last seat: consistency. A like counter or product views: availability. Ask what a user sees when the data is a few seconds old.

## 5. Traps

| Trap | Effect |
|---|---|
| "We are CA" | you have simply not planned for a partition |
| One choice for the whole system | needless unavailability or needless risk |
| Confusing CAP's C with ACID's C | different ideas entirely |

## 6. Interview questions

**Q1. What does C mean in CAP?** Linearizability.

**Q2. AP system, two sides accepted writes. Then?** Resolve: last write wins (loses data), merge, CRDTs, or ask the user.

## 7. Cheat-sheet

> - Partition: C or A
> - Otherwise: L or C
> - Choose per operation
> - **#1 trap:** "pick two"

## 8. Try it yourself

1. Merge the two carts instead of using last write wins.
2. Place a bank, a feed and DNS in the table.
