# L153 · Consistency Models

| | |
|---|---|
| **Module** | Distributed Systems |
| **Level** | advanced |
| **Code** | [`L153_ConsistencyModels.java`](./L153_ConsistencyModels.java) · `./run.sh 153` |

---

## 1. The problem in plain words

"Consistent" is not one thing. A **consistency model** says what a reader is allowed to see after someone writes.

## 2. From strong to weak

| Model | Promise |
|---|---|
| **Linearizable** | behaves like one copy; after a write completes, everyone sees it |
| Sequential | one order for all, not necessarily real time |
| **Causal** | if B was caused by A, nobody sees B without A |
| Read your writes | you see your own changes |
| Monotonic reads | you never go back in time |
| **Eventual** | if writes stop, copies converge. No timing promise |

Stronger means more coordination, so more latency and less availability.

## 3. The familiar bug

You update your profile, the next page reads from a lagging replica, and your change has "vanished".

## 4. Fixes

- Read from the primary for a few seconds after writing.
- Remember the write's **position** and use only replicas that have reached it.
- Route one user to one replica (helps monotonic reads).

## 5. In real backend work

Read replicas, caches and search indexes are all eventually consistent views. Say so in the design, and give the screens that need it read-your-writes.

## 6. Traps

| Trap | Effect |
|---|---|
| Reading a replica to validate a write | decisions on old data |
| Random replica per request | values flicker backwards |
| "Eventual means a few ms" | lag can be minutes under load |

## 7. Interview questions

**Q1. Linearizable against serializable?** One is about single objects in real time; the other about transactions behaving as if run one at a time.

**Q2. Example needing causal order?** A reply must not appear before its question.

## 8. Cheat-sheet

> - Name the guarantee you need
> - Session guarantees fix most user complaints
> - Replicas lag
> - **#1 trap:** read-after-write on a replica

## 9. Try it yourself

1. Add the sticky-replica rule.
2. Which model does your cache give?
