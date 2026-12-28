# L096 · Replication

| | |
|---|---|
| **Module** | Transactions and Storage |
| **Level** | core |
| **Code** | [`L096_Replication.java`](./L096_Replication.java) · `./run.sh 96` |

---

## 1. The problem in plain words

Keep copies of the database on other machines: to survive a failure and to serve more reads.

## 2. Forms

| Form | Writes go to | Note |
|---|---|---|
| Single leader | one node | simple, the usual choice |
| Multi leader | several | conflicts must be resolved |
| Leaderless | any, with quorums | Cassandra, Dynamo style |

| Commit waits for replicas? | |
|---|---|
| Synchronous | no loss on failover, slower, stalls if the replica is down |
| Asynchronous | fast, **replicas lag**, recent writes can be lost |

## 3. What lag breaks

You save your profile and reload from a replica: the old value. Fixes: read your own recent writes from the leader, or wait until the replica has reached your write's log position.

Failover risks: losing unreplicated writes, and two leaders (**split brain**), prevented by fencing and majority election.

Replication is **not backup**: a `DELETE` is replicated too.

## 4. Cheat-sheet

> - Read replicas scale reads, not writes
> - Async means lag
> - Read your own writes
> - **#1 trap:** treating a replica as a backup

## 5. Try it yourself

1. Make it synchronous: what happens when the replica is down?
2. How would a session remember its last write position?
3. Plan a failover and name what can be lost.
