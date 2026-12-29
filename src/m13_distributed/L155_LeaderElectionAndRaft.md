# L155 · Leader Election and Raft

| | |
|---|---|
| **Module** | Distributed Systems |
| **Level** | advanced |
| **Code** | [`L155_LeaderElectionAndRaft.java`](./L155_LeaderElectionAndRaft.java) · `./run.sh 155` |

---

## 1. The problem in plain words

Several servers must agree on one history, even while some are down. **Consensus** does that. **Raft** is the version designed to be understood: elect a leader, and let it order everything.

## 2. Terms and elections

Time is divided into numbered **terms**. A follower that hears nothing from a leader becomes a candidate, raises the term and asks for votes. Each node votes **once per term**; a **majority** wins. Random timeouts make ties rare.

## 3. Replication

The leader appends an entry and sends it to followers. Once a majority stores it, it is **committed**. A candidate only gets votes if its log is at least as up to date, so committed entries are never lost.

## 4. Why majorities

Two majorities of the same group share a member, so there cannot be two leaders in one term. A cut-off old leader cannot commit anything.

`2f + 1` nodes tolerate `f` failures.

## 5. In real backend work

You rarely write it. You use it: etcd (behind Kubernetes), ZooKeeper (a related protocol, Zab), Consul, Kafka's KRaft, many distributed databases. Use them for leader election, locks and configuration, not as a high-volume database.

## 6. Traps

| Trap | Effect |
|---|---|
| Two nodes | losing either stops the cluster |
| Spread across two data centres | losing the larger half stops it |
| Old leader still acting on the outside world | needs fencing by term |

## 7. Interview questions

**Q1. What is split brain?** Two leaders at once. Majorities and terms prevent it.

**Q2. Why not nine nodes?** More acknowledgements per write, so slower.

## 8. Cheat-sheet

> - One vote per term
> - Committed = on a majority
> - Odd sizes: 3 or 5
> - **#1 trap:** consensus without a majority

## 9. Try it yourself

1. Add the log-up-to-date rule to voting.
2. Simulate a healed partition: the old leader sees a higher term and steps down.
